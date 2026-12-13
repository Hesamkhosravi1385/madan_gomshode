package com.example.game

import java.util.PriorityQueue

data class CompassRouteResult(
    val path: List<GridPos>,
    val leadsToLockedGate: Boolean,
    val targetGatePos: GridPos? = null,
    val trapsOnPath: Set<GridPos> = emptySet(),
    val estimatedNetTorchCost: Int = 0
)

/**
 * Pure, deterministic pathfinder for the Light Compass tool.
 *
 * Strategy priority:
 * 1. Best trap-free open route directly to the Relic Altar (never crossing locked gates),
 *    optimizing net torch expenditure (preferring unused shrines when helpful).
 * 2. If no trap-free open route exists directly to the Altar, checks whether unlocking a
 *    reachable locked Rune Gate reveals a trap-free route to the Altar (e.g., Level 3).
 *    If so, guides Hesam along the safest path UP TO the tile adjacent to that locked gate
 *    without ever crossing the locked gate.
 * 3. If no trap-free route exists even after gates, chooses the minimum-torch-cost route
 *    to the Altar (weighing traps heavily) or approaches a required locked gate if sealed.
 */
object TemplePathfinder {

    private val directions = listOf(
        GridPos(-1, 0),
        GridPos(1, 0),
        GridPos(0, -1),
        GridPos(0, 1)
    )

    private data class WeightedNode(
        val pos: GridPos,
        val cost: Int,
        val steps: Int
    ) : Comparable<WeightedNode> {
        override fun compareTo(other: WeightedNode): Int {
            val c = cost.compareTo(other.cost)
            return if (c != 0) c else steps.compareTo(other.steps)
        }
    }

    fun findAdjacentLockedGate(
        pos: GridPos,
        level: LevelDefinition,
        unlockedGates: Set<GridPos>
    ): GridPos? {
        for (d in directions) {
            val nr = pos.row + d.row
            val nc = pos.col + d.col
            if (nr in 0 until level.rows && nc in 0 until level.cols) {
                val candidate = GridPos(nr, nc)
                if (level.grid[nr][nc] == TileType.RUNE_GATE && candidate !in unlockedGates) {
                    return candidate
                }
            }
        }
        return null
    }

    fun findOptimalRoute(game: ActiveGameState): CompassRouteResult {
        val level = game.level
        val start = game.hesamPos
        val goal = level.altarPos

        // Priority 1: Trap-free route directly to Altar without crossing locked gates
        val directSafe = dijkstra(
            level = level,
            start = start,
            unlockedGates = game.unlockedGates,
            usedShrines = game.usedShrines,
            allowTraps = false,
            allowLockedGates = false,
            isTarget = { it == goal }
        )
        if (directSafe.isNotEmpty()) {
            return buildResult(level, directSafe, game.usedShrines, leadsToLockedGate = false, targetGate = null)
        }

        // Priority 2: Check if a trap-free route exists if locked Rune Gates are unlocked!
        // If yes, guide Hesam along a trap-free path up to the tile BEFORE the first locked gate on that route.
        val virtualSafeThroughGates = dijkstra(
            level = level,
            start = start,
            unlockedGates = game.unlockedGates,
            usedShrines = game.usedShrines,
            allowTraps = false,
            allowLockedGates = true,
            isTarget = { it == goal }
        )
        if (virtualSafeThroughGates.isNotEmpty()) {
            val firstLockedIndex = virtualSafeThroughGates.indexOfFirst { pos ->
                level.grid[pos.row][pos.col] == TileType.RUNE_GATE && pos !in game.unlockedGates
            }
            if (firstLockedIndex >= 0) {
                val gatePos = virtualSafeThroughGates[firstLockedIndex]
                val approachPrefix = virtualSafeThroughGates.take(firstLockedIndex)
                if (approachPrefix.isNotEmpty()) {
                    return buildResult(
                        level = level,
                        path = approachPrefix,
                        usedShrines = game.usedShrines,
                        leadsToLockedGate = true,
                        targetGate = gatePos
                    )
                } else {
                    // Already standing right next to the locked gate!
                    return CompassRouteResult(
                        path = listOf(gatePos),
                        leadsToLockedGate = true,
                        targetGatePos = gatePos,
                        trapsOnPath = emptySet(),
                        estimatedNetTorchCost = 0
                    )
                }
            }
        }

        // Priority 3: Open route to Altar allowing traps (minimizing total torch + trap cost)
        val directWithTraps = dijkstra(
            level = level,
            start = start,
            unlockedGates = game.unlockedGates,
            usedShrines = game.usedShrines,
            allowTraps = true,
            allowLockedGates = false,
            isTarget = { it == goal }
        )
        if (directWithTraps.isNotEmpty()) {
            return buildResult(level, directWithTraps, game.usedShrines, leadsToLockedGate = false, targetGate = null)
        }

        // Priority 4: Altar is completely sealed behind locked gate(s) even with traps;
        // find best approach to a locked gate leading to Altar.
        val virtualThroughGates = dijkstra(
            level = level,
            start = start,
            unlockedGates = game.unlockedGates,
            usedShrines = game.usedShrines,
            allowTraps = true,
            allowLockedGates = true,
            isTarget = { it == goal }
        )
        if (virtualThroughGates.isNotEmpty()) {
            val firstLockedIndex = virtualThroughGates.indexOfFirst { pos ->
                level.grid[pos.row][pos.col] == TileType.RUNE_GATE && pos !in game.unlockedGates
            }
            if (firstLockedIndex >= 0) {
                val gatePos = virtualThroughGates[firstLockedIndex]
                val approachPrefix = virtualThroughGates.take(firstLockedIndex)
                return if (approachPrefix.isNotEmpty()) {
                    buildResult(level, approachPrefix, game.usedShrines, leadsToLockedGate = true, targetGate = gatePos)
                } else {
                    CompassRouteResult(
                        path = listOf(gatePos),
                        leadsToLockedGate = true,
                        targetGatePos = gatePos,
                        trapsOnPath = emptySet(),
                        estimatedNetTorchCost = 0
                    )
                }
            }
        }

        return CompassRouteResult(path = emptyList(), leadsToLockedGate = false)
    }

    private fun buildResult(
        level: LevelDefinition,
        path: List<GridPos>,
        usedShrines: Set<GridPos>,
        leadsToLockedGate: Boolean,
        targetGate: GridPos?
    ): CompassRouteResult {
        val trapsOnPath = path.filter { level.grid[it.row][it.col] == TileType.TRAP }.toSet()
        var netTorch = 0
        for (pos in path) {
            netTorch += 1
            when (level.grid[pos.row][pos.col]) {
                TileType.TRAP -> netTorch += 2
                TileType.SHRINE -> if (pos !in usedShrines) netTorch -= 3
                else -> Unit
            }
        }
        return CompassRouteResult(
            path = path,
            leadsToLockedGate = leadsToLockedGate,
            targetGatePos = targetGate,
            trapsOnPath = trapsOnPath,
            estimatedNetTorchCost = netTorch.coerceAtLeast(0)
        )
    }

    private fun dijkstra(
        level: LevelDefinition,
        start: GridPos,
        unlockedGates: Set<GridPos>,
        usedShrines: Set<GridPos>,
        allowTraps: Boolean,
        allowLockedGates: Boolean,
        isTarget: (GridPos) -> Boolean
    ): List<GridPos> {
        val pq = PriorityQueue<WeightedNode>()
        val bestCost = mutableMapOf<GridPos, Int>()
        val parent = mutableMapOf<GridPos, GridPos?>()

        bestCost[start] = 0
        parent[start] = null
        pq.add(WeightedNode(start, cost = 0, steps = 0))

        while (pq.isNotEmpty()) {
            val current = pq.poll() ?: break
            val recorded = bestCost[current.pos] ?: Int.MAX_VALUE
            if (current.cost > recorded) continue

            if (current.pos != start && isTarget(current.pos)) {
                val path = mutableListOf<GridPos>()
                var node: GridPos? = current.pos
                while (node != null && node != start) {
                    path.add(node)
                    node = parent[node]
                }
                return path.reversed()
            }

            for (d in directions) {
                val next = GridPos(current.pos.row + d.row, current.pos.col + d.col)
                if (next.row !in 0 until level.rows || next.col !in 0 until level.cols) continue
                val tile = level.grid[next.row][next.col]
                if (tile == TileType.WALL) continue

                val isLockedGate = tile == TileType.RUNE_GATE && next !in unlockedGates
                if (isLockedGate && !allowLockedGates) continue
                if (tile == TileType.TRAP && !allowTraps) continue

                // Weighted step cost: normal step = 4, unused shrine = 1 (encourages safe shrine stops),
                // locked gate (when simulating) = 5, trap = 16 (heavily penalized vs normal path).
                val stepWeight = when {
                    tile == TileType.TRAP -> 16
                    tile == TileType.SHRINE && next !in usedShrines -> 1
                    isLockedGate -> 5
                    else -> 4
                }
                val nextCost = current.cost + stepWeight
                if (nextCost < (bestCost[next] ?: Int.MAX_VALUE)) {
                    bestCost[next] = nextCost
                    parent[next] = current.pos
                    pq.add(WeightedNode(next, cost = nextCost, steps = current.steps + 1))
                }
            }
        }
        return emptyList()
    }
}
