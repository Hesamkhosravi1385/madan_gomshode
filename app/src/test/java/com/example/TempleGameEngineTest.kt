package com.example

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.audio.TempleSoundSynth
import com.example.data.local.TempleDatabase
import com.example.game.ActiveModal
import com.example.game.GridPos
import com.example.game.TempleEconomyPolicy
import com.example.game.TempleViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.time.Duration

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class TempleGameEngineTest {

    private lateinit var app: Application
    private lateinit var db: TempleDatabase
    private lateinit var viewModel: TempleViewModel

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(app, TempleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        viewModel = TempleViewModel(app, db)
        settleAsync()
    }

    @After
    fun tearDown() {
        viewModel.soundSynth.release()
        db.close()
    }

    private fun settleAsync(maxWaitMs: Long = 1800L) {
        val deadline = System.currentTimeMillis() + maxWaitMs
        while (System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(15)
            val state = viewModel.uiState.value
            if (!state.isTransactionBusy && state.levelsProgress.isNotEmpty()) {
                // One extra pump to let Flow emissions settle
                Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
                return
            }
        }
    }

    private fun waitForCondition(timeoutMs: Long = 2500L, predicate: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(25))
            Thread.sleep(15)
            if (predicate()) return
        }
        assertTrue("Condition timed out after ${timeoutMs}ms", predicate())
    }

    @Test
    fun movementWallBlockTrapDamageShrineRestoreWorkAccurately() {
        viewModel.startLevel(1)
        waitForCondition { viewModel.uiState.value.activeGame?.level?.id == 1 }

        val startGame = viewModel.uiState.value.activeGame!!
        assertEquals(GridPos(0, 0), startGame.hesamPos)
        assertEquals(15, startGame.currentTorches)

        // Move right to (0,1) [PATH] -> 14 torches
        viewModel.onTileTapped(GridPos(0, 1))
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(0, 1) }
        assertEquals(14, viewModel.uiState.value.activeGame!!.currentTorches)

        // Attempt to step onto WALL (0,2) -> position and torches unchanged
        viewModel.onTileTapped(GridPos(0, 2))
        settleAsync(150)
        assertEquals(GridPos(0, 1), viewModel.uiState.value.activeGame!!.hesamPos)
        assertEquals(14, viewModel.uiState.value.activeGame!!.currentTorches)

        // Step onto TRAP (1,1) -> -1 move -2 trap = -3 torches -> 11 torches
        viewModel.onTileTapped(GridPos(1, 1))
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(1, 1) }
        val afterTrap = viewModel.uiState.value.activeGame!!
        assertEquals(11, afterTrap.currentTorches)
        assertEquals(1, afterTrap.trapsTriggeredInRun)
        assertTrue(GridPos(1, 1) in afterTrap.revealedTraps)

        // Move down to (2,1) -> 10 torches, then right to SHRINE (2,2) -> 10 - 1 + 3 = 12 torches
        viewModel.onTileTapped(GridPos(2, 1))
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(2, 1) }
        viewModel.onTileTapped(GridPos(2, 2))
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(2, 2) }
        val afterShrine = viewModel.uiState.value.activeGame!!
        assertEquals(12, afterShrine.currentTorches)
        assertTrue(GridPos(2, 2) in afterShrine.usedShrines)
    }

    @Test
    fun hourglassUndoRollsBackChestRewardsStatsAndBlocksChestRefarming() {
        viewModel.startLevel(1)
        waitForCondition { viewModel.uiState.value.activeGame?.level?.id == 1 }

        // Level 1 chest is at (4,0): path (0,0)->(1,0)->(2,0)->(2,1)->(2,2)->(2,3)->(3,3)->(4,3)->(4,2)->(4,1)->(4,0)
        // Faster: Level 2 has a chest right at (0,2)! Path (0,0)->(0,1)->(0,2)
        viewModel.startLevel(2)
        waitForCondition { viewModel.uiState.value.activeGame?.level?.id == 2 }

        val coinsBefore = viewModel.uiState.value.profile.coins
        val gemsBefore = viewModel.uiState.value.profile.gems

        viewModel.onTileTapped(GridPos(0, 1))
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(0, 1) }
        viewModel.onTileTapped(GridPos(0, 2)) // CHEST
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(0, 2) }

        val afterChestGame = viewModel.uiState.value.activeGame!!
        val afterChestProfile = viewModel.uiState.value.profile
        assertTrue("Chest should have awarded coins", afterChestGame.runCoinsEarned > 0)
        assertEquals(coinsBefore + afterChestGame.runCoinsEarned, afterChestProfile.coins)
        assertEquals(gemsBefore + afterChestGame.runGemsEarned, afterChestProfile.gems)
        assertEquals(1, afterChestProfile.totalChestsOpened)

        // Now trigger Hourglass Undo (costs 20 coins)
        viewModel.useHourglassUndo()
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(0, 1) }

        val afterUndoGame = viewModel.uiState.value.activeGame!!
        val afterUndoProfile = viewModel.uiState.value.profile
        assertEquals(0, afterUndoGame.runCoinsEarned)
        assertEquals(0, afterUndoGame.runGemsEarned)
        assertEquals(coinsBefore - 20, afterUndoProfile.coins)
        assertEquals(gemsBefore, afterUndoProfile.gems)
        assertEquals(0, afterUndoProfile.totalChestsOpened)
        assertTrue("Chest must stay marked opened so Undo cannot farm it", GridPos(0, 2) in afterUndoGame.openedChests)

        // Stepping back onto (0,2) must NOT award any coins/gems again
        val coinsRightBeforeReentry = afterUndoProfile.coins
        viewModel.onTileTapped(GridPos(0, 2))
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(0, 2) }
        assertEquals(coinsRightBeforeReentry, viewModel.uiState.value.profile.coins)
        assertEquals(0, viewModel.uiState.value.activeGame!!.runCoinsEarned)
    }

    @Test
    fun masterKeyEnforcesStrictAdjacencyAndRuneGateUnlockIsIdempotent() {
        viewModel.startLevel(2)
        waitForCondition { viewModel.uiState.value.activeGame?.level?.id == 2 }

        // Gate in Level 2 is at (2,3); Hesam starts at (0,0) -> not adjacent!
        val keysBefore = viewModel.uiState.value.profile.masterKeyCharges
        viewModel.useMasterKey(null)
        settleAsync(150)
        assertEquals("Distant gate must not be unlocked", keysBefore, viewModel.uiState.value.profile.masterKeyCharges)
        assertTrue(viewModel.uiState.value.activeGame!!.unlockedGates.isEmpty())

        // Walk adjacent to gate (2,3): (0,0)->(0,1)->(1,1)->(2,1)->(2,2)
        listOf(GridPos(0, 1), GridPos(1, 1), GridPos(2, 1), GridPos(2, 2)).forEach { step ->
            viewModel.onTileTapped(step)
            waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == step }
        }

        // Now Master Key unlocks adjacent gate (2,3) using 1 free charge
        viewModel.useMasterKey(null)
        waitForCondition { GridPos(2, 3) in viewModel.uiState.value.activeGame!!.unlockedGates }
        assertEquals(keysBefore - 1, viewModel.uiState.value.profile.masterKeyCharges)
        assertEquals(1, viewModel.uiState.value.profile.totalGatesUnlocked)

        // Restart Level 2 and align Rune Dial manually on the same gate (2,3) -> must remain idempotent in totalGatesUnlocked
        viewModel.restartActiveLevel()
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(0, 0) }
        listOf(GridPos(0, 1), GridPos(1, 1), GridPos(2, 1), GridPos(2, 2)).forEach { step ->
            viewModel.onTileTapped(step)
            waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == step }
        }
        viewModel.onTileTapped(GridPos(2, 3)) // Opens RuneDial
        waitForCondition { viewModel.uiState.value.activeModal is ActiveModal.RuneDial }

        // Rotate rings until aligned (0,0,0)
        var safety = 0
        while (viewModel.uiState.value.activeModal is ActiveModal.RuneDial && safety < 30) {
            val modal = viewModel.uiState.value.activeModal as ActiveModal.RuneDial
            if (modal.state.isSolved) break
            when {
                modal.state.outerStep != 0 -> viewModel.rotateRuneRing(0)
                modal.state.middleStep != 0 -> viewModel.rotateRuneRing(1)
                modal.state.innerStep != 0 -> viewModel.rotateRuneRing(2)
            }
            settleAsync(120)
            safety++
        }
        // Wait past the 650ms unlock celebration delay
        waitForCondition(timeoutMs = 3000L) {
            GridPos(2, 3) in viewModel.uiState.value.activeGame!!.unlockedGates
        }
        assertEquals(
            "Re-unlocking the exact same gate on replay must not double-count totalGatesUnlocked",
            1,
            viewModel.uiState.value.profile.totalGatesUnlocked
        )
    }

    @Test
    fun level1VictoryUnlocksLevel2AndReplayCapsRewardsAndUniqueFlawlessCount() {
        val safePathLevel1 = listOf(
            GridPos(1, 0), GridPos(2, 0), GridPos(2, 1), GridPos(2, 2),
            GridPos(2, 3), GridPos(3, 3), GridPos(4, 3), GridPos(4, 4)
        )

        viewModel.startLevel(1)
        waitForCondition { viewModel.uiState.value.activeGame?.level?.id == 1 }
        safePathLevel1.forEach { pos ->
            viewModel.onTileTapped(pos)
            waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == pos }
        }

        waitForCondition(timeoutMs = 2500L) { viewModel.uiState.value.activeModal is ActiveModal.Victory }
        val firstVictory = viewModel.uiState.value.activeModal as ActiveModal.Victory
        assertEquals(3, firstVictory.stars)
        assertEquals(145, firstVictory.coinsEarned)
        assertEquals(20, firstVictory.gemsEarned)
        assertTrue(viewModel.uiState.value.levelsProgress[2]?.isUnlocked == true)
        assertTrue(viewModel.uiState.value.levelsProgress[1]?.flawlessCleared == true)
        assertEquals(1, viewModel.uiState.value.profile.flawlessLevelsCleared)
        assertTrue("lore_2" in viewModel.uiState.value.discoveredLoreIds)

        // Replay Level 1 identically -> capped practice reward only & flawless count remains 1
        val coinsAfterFirst = viewModel.uiState.value.profile.coins
        val gemsAfterFirst = viewModel.uiState.value.profile.gems
        viewModel.startLevel(1)
        waitForCondition {
            viewModel.uiState.value.activeGame?.hesamPos == GridPos(0, 0) &&
                viewModel.uiState.value.activeModal == ActiveModal.None
        }
        safePathLevel1.forEach { pos ->
            viewModel.onTileTapped(pos)
            waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == pos }
        }
        waitForCondition(timeoutMs = 2500L) { viewModel.uiState.value.activeModal is ActiveModal.Victory }
        val replayVictory = viewModel.uiState.value.activeModal as ActiveModal.Victory
        assertEquals(TempleEconomyPolicy.REPLAY_COMPLETION_PRACTICE_COINS, replayVictory.coinsEarned)
        assertEquals(0, replayVictory.gemsEarned)
        assertEquals(coinsAfterFirst + TempleEconomyPolicy.REPLAY_COMPLETION_PRACTICE_COINS, viewModel.uiState.value.profile.coins)
        assertEquals(gemsAfterFirst, viewModel.uiState.value.profile.gems)
        assertEquals(1, viewModel.uiState.value.profile.flawlessLevelsCleared)
    }

    @Test
    fun zeroTorchesOpensGuardianRescueAndRestoresFiveTorchesForFifteenGems() {
        viewModel.startLevel(1)
        waitForCondition { viewModel.uiState.value.activeGame?.level?.id == 1 }

        val gemsBefore = viewModel.uiState.value.profile.gems
        // Burn all 15 torches by oscillating between (0,0) and (0,1)
        for (step in 1..15) {
            val target = if (step % 2 == 1) GridPos(0, 1) else GridPos(0, 0)
            viewModel.onTileTapped(target)
            waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == target }
        }

        waitForCondition { viewModel.uiState.value.activeModal == ActiveModal.GuardianRescue }
        assertEquals(0, viewModel.uiState.value.activeGame!!.currentTorches)

        viewModel.rescueWithGems()
        waitForCondition { viewModel.uiState.value.activeModal == ActiveModal.None }
        assertEquals(5, viewModel.uiState.value.activeGame!!.currentTorches)
        assertEquals(gemsBefore - 15, viewModel.uiState.value.profile.gems)
    }

    @Test
    fun activeRunPersistsAndResumesAcrossViewModelRecreationAndUpgradesUpdateTorches() {
        viewModel.startLevel(1)
        waitForCondition { viewModel.uiState.value.activeGame?.level?.id == 1 }
        viewModel.onTileTapped(GridPos(1, 0))
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(1, 0) }
        viewModel.onTileTapped(GridPos(2, 0))
        waitForCondition { viewModel.uiState.value.activeGame?.hesamPos == GridPos(2, 0) }

        // Purchase torch upgrade mid-run (costs 100 coins, default coins = 120) -> maxTorches increases +5
        viewModel.purchasePermanentUpgrade("torch")
        waitForCondition { viewModel.uiState.value.profile.torchUpgradeLevel == 1 }
        assertEquals(20, viewModel.uiState.value.activeGame!!.maxTorches)

        // Simulate app restart by instantiating a brand-new ViewModel on the same Room DB
        val freshVm = TempleViewModel(app, db)
        val deadline = System.currentTimeMillis() + 2000L
        while (System.currentTimeMillis() < deadline && !freshVm.uiState.value.hasSavedActiveRun) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(15)
        }
        assertTrue("New ViewModel must detect persisted active run", freshVm.uiState.value.hasSavedActiveRun)
        assertEquals(1, freshVm.uiState.value.savedActiveRunLevelId)

        freshVm.startContinueExpedition()
        val deadline2 = System.currentTimeMillis() + 2000L
        while (System.currentTimeMillis() < deadline2 && freshVm.uiState.value.activeGame == null) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(15)
        }
        val resumed = freshVm.uiState.value.activeGame
        assertNotNull(resumed)
        assertEquals(GridPos(2, 0), resumed!!.hesamPos)
        assertEquals(2, resumed.movesCount)
        freshVm.soundSynth.release()
    }

    @Test
    fun soundSynthMuteStopAndReleaseAreSafe() {
        val synth = TempleSoundSynth()
        synth.isMuted = true
        synth.playButtonClick()
        synth.playStoneMoveAndTorch()
        synth.playCoinPickup()
        synth.playTrapTrigger()
        synth.stopAll()
        synth.release()
        // Subsequent calls after release must be safe no-ops
        synth.isMuted = false
        synth.playButtonClick()
        assertFalse(synth.isMuted)
    }
}
