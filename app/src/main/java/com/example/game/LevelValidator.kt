package com.example.game

import java.util.PriorityQueue

data class LevelValidationReport(
    val levelId: Int,
    val isValid: Boolean,
    val isAltarReachable: Boolean,
    val isTrapFreeSolvable: Boolean,
    val maxRemainingTorchesTrapFree: Int,
    val canAchieveThreeStars: Boolean,
    val unreachableInteractables: List<GridPos>,
    val issues: List<String>
)

/**
 * Pure graph & torch-budget solvability analyzer for all Temple chapters.
 * Proves structural validity, interactable reachability, trap-free solvability,
 * and 3-star achievability with baseTorches.
 */
object LevelValidator {

    private val dirs = listOf(
        GridPos(-1, 0),
        GridPos(1, 0),
        GridPos(0, -1),
        GridPos(0, 1)
    )

    private data class TorchState(
        val pos: GridPos,
        val torchesLeft: Int,
        val shrinesMask: Int
    ) : Comparable<TorchState> {
        // Max-heap by torchesLeft
        override fun compareTo(other: TorchState): Int = other.torchesLeft.compareTo(this.torchesLeft)
    }

    fun validateLevel(level: LevelDefinition): LevelValidationReport {
        val issues = mutableListOf<String>()

        if (level.grid.size != level.rows) {
            issues.add("Row count ${level.grid.size} does not match declared rows ${level.rows}")
        }
        level.grid.forEachIndexed { r, row ->
            if (row.size != level.cols) {
                issues.add("Row $r column count ${row.size} does not match declared cols ${level.cols}")
            }
        }

        // BFS reachability (all non-wall tiles; rune gates can be unlocked when adjacent tile is reached)
        val reachable = mutableSetOf<GridPos>()
        val queue = ArrayDeque<GridPos>()
        reachable.add(level.startPos)
        queue.add(level.startPos)
        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            for (d in dirs) {
                val next = GridPos(curr.row + d.row, curr.col + d.col)
                if (next.row !in 0 until level.rows || next.col !in 0 until level.cols) continue
                if (next in reachable) continue
                if (level.grid[next.row][next.col] == TileType.WALL) continue
                reachable.add(next)
                queue.add(next)
            }
        }

        val isAltarReachable = level.altarPos in reachable
        if (!isAltarReachable) {
            issues.add("Relic Altar at ${level.altarPos} is unreachable from Entrance ${level.startPos}")
        }

        val unreachableInteractables = mutableListOf<GridPos>()
        val shrines = mutableListOf<GridPos>()
        for (r in 0 until level.rows) {
            for (c in 0 until level.cols) {
                val p = GridPos(r, c)
                val t = level.grid[r][c]
                if (t == TileType.SHRINE) shrines.add(p)
                if (t in setOf(TileType.CHEST, TileType.SHRINE, TileType.RUNE_GATE, TileType.RELIC_ALTAR) && p !in reachable) {
                    unreachableInteractables.add(p)
                    issues.add("Interactable tile $t at $p is unreachable")
                }
            }
        }

        val maxRemainingTrapFree = computeMaxTorchesRemainingAtAltar(level, shrines, allowTraps = false)
        val isTrapFreeSolvable = maxRemainingTrapFree >= 0
        if (!isTrapFreeSolvable) {
            issues.add("Level ${level.id} cannot be completed trap-free within baseTorches=${level.baseTorches}")
        }

        val canAchieveThreeStars = maxRemainingTrapFree >= level.threeStarTorchThreshold
        if (!canAchieveThreeStars) {
            issues.add(
                "Level ${level.id} cannot reach 3-star threshold (${level.threeStarTorchThreshold}) " +
                    "with baseTorches=${level.baseTorches} (best trap-free remaining=$maxRemainingTrapFree)"
            )
        }

        return LevelValidationReport(
            levelId = level.id,
            isValid = issues.isEmpty(),
            isAltarReachable = isAltarReachable,
            isTrapFreeSolvable = isTrapFreeSolvable,
            maxRemainingTorchesTrapFree = maxRemainingTrapFree,
            canAchieveThreeStars = canAchieveThreeStars,
            unreachableInteractables = unreachableInteractables,
            issues = issues
        )
    }

    /**
     * Exact state-space Dijkstra over (position, usedShrinesBitmask) to compute the maximum
     * remaining torches achievable when reaching the Relic Altar.
     * Returns -1 if unreachable within baseTorches.
     */
    private fun computeMaxTorchesRemainingAtAltar(
        level: LevelDefinition,
        shrines: List<GridPos>,
        allowTraps: Boolean
    ): Int {
        val shrineIndex = shrines.withIndex().associate { (i, pos) -> pos to i }
        val maxTorches = level.baseTorches
        val bestTorches = mutableMapOf<Pair<GridPos, Int>, Int>()
        val pq = PriorityQueue<TorchState>()

        val startKey = level.startPos to 0
        bestTorches[startKey] = maxTorches
        pq.add(TorchState(level.startPos, maxTorches, 0))

        while (pq.isNotEmpty()) {
            val curr = pq.poll() ?: break
            val key = curr.pos to curr.shrinesMask
            if (curr.torchesLeft < (bestTorches[key] ?: -1)) continue

            if (curr.pos == level.altarPos) {
                return curr.torchesLeft
            }
            if (curr.torchesLeft <= 0) continue

            for (d in dirs) {
                val next = GridPos(curr.pos.row + d.row, curr.pos.col + d.col)
                if (next.row !in 0 until level.rows || next.col !in 0 until level.cols) continue
                val tile = level.grid[next.row][next.col]
                if (tile == TileType.WALL) continue
                if (tile == TileType.TRAP && !allowTraps) continue

                var nextTorches = curr.torchesLeft - 1
                var nextMask = curr.shrinesMask
                if (tile == TileType.TRAP) {
                    nextTorches -= 2
                } else if (tile == TileType.SHRINE) {
                    val idx = shrineIndex[next]
                    if (idx != null && (nextMask and (1 shl idx)) == 0) {
                        nextMask = nextMask or (1 shl idx)
                        nextTorches = (nextTorches + 3).coerceAtMost(maxTorches)
                    }
                }
                if (nextTorches < 0) continue
                if (nextTorches == 0 && next != level.altarPos) continue

                val nextKey = next to nextMask
                if (nextTorches > (bestTorches[nextKey] ?: -1)) {
                    bestTorches[nextKey] = nextTorches
                    pq.add(TorchState(next, nextTorches, nextMask))
                }
            }
        }
        return -1
    }
}
