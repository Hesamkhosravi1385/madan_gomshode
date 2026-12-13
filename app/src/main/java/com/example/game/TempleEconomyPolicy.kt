package com.example.game

import kotlin.random.Random

/**
 * Centralized, deterministic economy & reward policy preventing replay/chest/achievement farming.
 *
 * Explicit Replay Design Policy:
 * - First-time chapter completion grants full coins + gems (scaled by chapter & stars).
 * - Replaying a completed chapter grants:
 *   (a) Delta star bonus (+20 coins & +4 gems per newly improved star), plus
 *   (b) A modest capped practice bonus (+15 coins, 0 gems) so replays feel rewarding without enabling farming.
 * - First-time discovery of a specific chest (levelId, row, col) grants full coins (scaled by Chest upgrade) + gem chance.
 * - Re-opening an already discovered chest on a replay grants a small capped dust bonus (+10 coins, 0 gems)
 *   and does NOT re-increment lifetime chest achievement counters.
 */
object TempleEconomyPolicy {

    const val GUARDIAN_RESCUE_GEM_COST = 15
    const val GUARDIAN_RESCUE_TORCHES = 5
    const val MASTER_KEY_GEM_COST = 75
    const val MAX_TORCH_CAP = 50
    const val REPLAY_CHEST_DUST_COINS = 10
    const val REPLAY_COMPLETION_PRACTICE_COINS = 15

    fun computeMaxTorches(level: LevelDefinition, torchUpgradeLevel: Int): Int {
        return (level.baseTorches + torchUpgradeLevel.coerceIn(0, 4) * 5).coerceAtMost(MAX_TORCH_CAP)
    }

    fun computeCompassCost(toolUpgradeLevel: Int): Int {
        return (50 * (1.0 - toolUpgradeLevel.coerceIn(0, 3) * 0.15)).toInt().coerceAtLeast(25)
    }

    fun computeHourglassCost(toolUpgradeLevel: Int): Int {
        return (20 * (1.0 - toolUpgradeLevel.coerceIn(0, 3) * 0.15)).toInt().coerceAtLeast(10)
    }

    fun torchUpgradeCostCoins(currentLevel: Int): Int = 100 + currentLevel * 80

    fun chestUpgradeCostCoins(currentLevel: Int): Int = 120 + currentLevel * 90

    fun toolUpgradeCostGems(currentLevel: Int): Int = 20 + currentLevel * 15

    fun chestKey(levelId: Int, pos: GridPos): String = "${levelId}_${pos.row}_${pos.col}"

    fun gateKey(levelId: Int, pos: GridPos): String = "${levelId}_${pos.row}_${pos.col}"

    fun computeStars(level: LevelDefinition, torchesRemaining: Int, trapsTriggeredInRun: Int): Int {
        return when {
            torchesRemaining >= level.threeStarTorchThreshold && trapsTriggeredInRun == 0 -> 3
            torchesRemaining >= level.threeStarTorchThreshold - 3 -> 2
            else -> 1
        }
    }

    fun computeChestReward(
        levelId: Int,
        pos: GridPos,
        chestUpgradeLevel: Int,
        isFirstEverDiscovery: Boolean
    ): Pair<Int, Int> {
        if (!isFirstEverDiscovery) {
            return REPLAY_CHEST_DUST_COINS to 0
        }
        val seed = levelId * 997 + pos.row * 53 + pos.col * 17
        val rng = Random(seed)
        val baseCoins = rng.nextInt(35, 76)
        val bonusMultiplier = 1.0 + chestUpgradeLevel.coerceIn(0, 4) * 0.15
        val coins = (baseCoins * bonusMultiplier).toInt()
        val gems = if (rng.nextFloat() < 0.45f) rng.nextInt(3, 8) else 0
        return coins to gems
    }

    fun computeLevelCompletionReward(
        levelId: Int,
        starsEarned: Int,
        alreadyCompleted: Boolean,
        previousBestStars: Int
    ): Pair<Int, Int> {
        if (!alreadyCompleted) {
            val coins = 60 + levelId * 25 + starsEarned * 20
            val gems = 8 + starsEarned * 4
            return coins to gems
        }
        val starImprovement = (starsEarned - previousBestStars).coerceAtLeast(0)
        val coins = REPLAY_COMPLETION_PRACTICE_COINS + starImprovement * 20
        val gems = starImprovement * 4
        return coins to gems
    }
}
