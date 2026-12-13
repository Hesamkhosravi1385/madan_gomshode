package com.example

import com.example.game.ActiveGameState
import com.example.game.DialogueState
import com.example.game.GridPos
import com.example.game.Speaker
import com.example.game.TempleContentCatalog
import com.example.game.TemplePathfinder
import com.example.game.TileType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplePathfinderTest {

    private val testDialogue = DialogueState(Speaker.MAHNOUSH, "مهنوش", "آزمون مسیر‌یابی")

    @Test
    fun level1CompassFindsTrapFreeDirectPathToAltar() {
        val level1 = TempleContentCatalog.levels[0]
        val game = ActiveGameState(
            level = level1,
            hesamPos = level1.startPos,
            currentTorches = level1.baseTorches,
            maxTorches = level1.baseTorches,
            dialogue = testDialogue
        )

        val route = TemplePathfinder.findOptimalRoute(game)
        assertFalse(route.leadsToLockedGate)
        assertTrue(route.path.isNotEmpty())
        assertEquals(level1.altarPos, route.path.last())
        assertTrue("Level 1 path must avoid all traps", route.trapsOnPath.isEmpty())
    }

    @Test
    fun level3CompassPrefersSafeRuneGateApproachInsteadOfTrappedShortcut() {
        val level3 = TempleContentCatalog.levels[2]
        val game = ActiveGameState(
            level = level3,
            hesamPos = level3.startPos,
            currentTorches = level3.baseTorches,
            maxTorches = level3.baseTorches,
            dialogue = testDialogue
        )

        val route = TemplePathfinder.findOptimalRoute(game)
        assertTrue("Level 3 compass should prioritize unlocking the trap-free Rune Gate route", route.leadsToLockedGate)
        assertEquals(GridPos(2, 4), route.targetGatePos)
        assertTrue("Approach to Level 3 Rune Gate must be trap-free", route.trapsOnPath.isEmpty())
        assertFalse(
            "Compass path must never cross through a locked gate",
            route.path.any { level3.grid[it.row][it.col] == TileType.RUNE_GATE }
        )
        assertTrue(
            "Path must terminate adjacent to the locked Rune Gate (2,4)",
            route.path.last().isAdjacentTo(GridPos(2, 4))
        )
    }

    @Test
    fun level3CompassRoutesDirectlyToAltarOnceGateIsUnlocked() {
        val level3 = TempleContentCatalog.levels[2]
        val game = ActiveGameState(
            level = level3,
            hesamPos = GridPos(2, 3),
            currentTorches = level3.baseTorches,
            maxTorches = level3.baseTorches,
            unlockedGates = setOf(GridPos(2, 4)),
            dialogue = testDialogue
        )

        val route = TemplePathfinder.findOptimalRoute(game)
        assertFalse(route.leadsToLockedGate)
        assertEquals(level3.altarPos, route.path.last())
        assertTrue("Post-unlock route in Level 3 should be trap-free", route.trapsOnPath.isEmpty())
        assertTrue(GridPos(2, 4) in route.path)
    }

    @Test
    fun sealedLevels4And5NeverCrossLockedGates() {
        for (idx in listOf(3, 4)) {
            val level = TempleContentCatalog.levels[idx]
            val game = ActiveGameState(
                level = level,
                hesamPos = level.startPos,
                currentTorches = level.baseTorches,
                maxTorches = level.baseTorches,
                dialogue = testDialogue
            )
            val route = TemplePathfinder.findOptimalRoute(game)
            assertTrue("Level ${level.id} should guide toward a locked gate", route.leadsToLockedGate)
            assertTrue(route.path.isNotEmpty())
            assertFalse(
                "Level ${level.id} compass path must not step onto or beyond a locked gate",
                route.path.any { level.grid[it.row][it.col] == TileType.RUNE_GATE }
            )
            assertTrue(route.trapsOnPath.isEmpty())
        }
    }
}
