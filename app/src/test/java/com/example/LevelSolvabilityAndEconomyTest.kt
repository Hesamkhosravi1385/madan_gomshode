package com.example

import com.example.game.GridPos
import com.example.game.LevelValidator
import com.example.game.TempleContentCatalog
import com.example.game.TempleEconomyPolicy
import com.example.util.formatPersianNumber
import com.example.util.formatToman
import com.example.util.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelSolvabilityAndEconomyTest {

    @Test
    fun allFiveLevelsAreStructurallyValidTrapFreeSolvableAndThreeStarAchievable() {
        assertEquals(5, TempleContentCatalog.levels.size)
        for (level in TempleContentCatalog.levels) {
            val report = LevelValidator.validateLevel(level)
            assertTrue(
                "Level ${level.id} (${level.title}) failed validation: ${report.issues}",
                report.isValid
            )
            assertTrue("Level ${level.id} Altar must be reachable", report.isAltarReachable)
            assertTrue("Level ${level.id} must be trap-free solvable", report.isTrapFreeSolvable)
            assertTrue(
                "Level ${level.id} must be 3-star achievable with baseTorches=${level.baseTorches} " +
                    "(max remaining=${report.maxRemainingTorchesTrapFree}, threshold=${level.threeStarTorchThreshold})",
                report.canAchieveThreeStars
            )
            assertTrue(
                "Level ${level.id} has unreachable interactables: ${report.unreachableInteractables}",
                report.unreachableInteractables.isEmpty()
            )
        }
    }

    @Test
    fun persianDigitAndTomanFormattingWorkAccurately() {
        assertEquals("۰", 0.toPersianDigits())
        assertEquals("۱۲۳۴۵۶۷۸۹۰", "1234567890".toPersianDigits())
        assertEquals("۱٬۲۵۰", 1250.formatPersianNumber())
        assertEquals("−۴۵", (-45).formatPersianNumber())
        assertEquals("۱۹٬۰۰۰ تومان", 19_000.formatToman())
        assertEquals("۲۴۹٬۰۰۰ تومان", 249_000.formatToman())
    }

    @Test
    fun economyPolicyCapsReplayRewardsAndPreventsChestFarming() {
        // First completion gives full rewards
        val (firstCoins, firstGems) = TempleEconomyPolicy.computeLevelCompletionReward(
            levelId = 1,
            starsEarned = 3,
            alreadyCompleted = false,
            previousBestStars = 0
        )
        assertEquals(145, firstCoins)
        assertEquals(20, firstGems)

        // Replay with no star improvement gives capped practice bonus only (no gems)
        val (replayCoins, replayGems) = TempleEconomyPolicy.computeLevelCompletionReward(
            levelId = 1,
            starsEarned = 3,
            alreadyCompleted = true,
            previousBestStars = 3
        )
        assertEquals(TempleEconomyPolicy.REPLAY_COMPLETION_PRACTICE_COINS, replayCoins)
        assertEquals(0, replayGems)

        // Replay improving from 1 star to 3 stars gives delta bonus + practice bonus
        val (improvedCoins, improvedGems) = TempleEconomyPolicy.computeLevelCompletionReward(
            levelId = 1,
            starsEarned = 3,
            alreadyCompleted = true,
            previousBestStars = 1
        )
        assertEquals(TempleEconomyPolicy.REPLAY_COMPLETION_PRACTICE_COINS + 40, improvedCoins)
        assertEquals(8, improvedGems)

        // Chest first discovery vs replay dust cap
        val (chestFirstCoins, _) = TempleEconomyPolicy.computeChestReward(
            levelId = 1,
            pos = GridPos(0, 3),
            chestUpgradeLevel = 2,
            isFirstEverDiscovery = true
        )
        assertTrue("First chest discovery should award upgraded coins", chestFirstCoins >= 45)

        val (chestReplayCoins, chestReplayGems) = TempleEconomyPolicy.computeChestReward(
            levelId = 1,
            pos = GridPos(0, 3),
            chestUpgradeLevel = 4,
            isFirstEverDiscovery = false
        )
        assertEquals(TempleEconomyPolicy.REPLAY_CHEST_DUST_COINS, chestReplayCoins)
        assertEquals(0, chestReplayGems)
    }

    @Test
    fun upgradeCostsAndTorchCapacitiesRespectBounds() {
        val level1 = TempleContentCatalog.levels.first()
        assertEquals(15, TempleEconomyPolicy.computeMaxTorches(level1, 0))
        assertEquals(35, TempleEconomyPolicy.computeMaxTorches(level1, 4))
        assertEquals(35, TempleEconomyPolicy.computeMaxTorches(level1, 99))

        assertEquals(50, TempleEconomyPolicy.computeCompassCost(0))
        assertTrue(TempleEconomyPolicy.computeCompassCost(3) >= 25)
        assertEquals(20, TempleEconomyPolicy.computeHourglassCost(0))
        assertTrue(TempleEconomyPolicy.computeHourglassCost(3) >= 10)
    }
}
