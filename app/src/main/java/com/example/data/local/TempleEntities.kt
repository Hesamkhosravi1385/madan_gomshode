package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 120,
    val gems: Int = 40,
    val masterKeyCharges: Int = 1,
    val torchUpgradeLevel: Int = 0, // 0..4 (+5 max torches per level)
    val chestUpgradeLevel: Int = 0, // 0..4 (+15% chest coins per level)
    val toolUpgradeLevel: Int = 0,  // 0..3 (-15% tool cost + bonus slot)
    val starterPackPurchased: Boolean = false,
    val explorerPassPremium: Boolean = false,
    val claimedFreePassTiers: String = "",
    val claimedPremiumPassTiers: String = "",
    val soundMuted: Boolean = false,
    val activeLevelId: Int = 1,
    val totalChestsOpened: Int = 0,
    val totalGatesUnlocked: Int = 0,
    val totalShrinesUsed: Int = 0,
    val totalToolsUsed: Int = 0,
    val flawlessLevelsCleared: Int = 0,
    val totalStepsTaken: Int = 0
)

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: Int,
    val isUnlocked: Boolean,
    val isCompleted: Boolean = false,
    val bestStars: Int = 0,
    val bestTorchesRemaining: Int = 0,
    val relicCollected: Boolean = false,
    val flawlessCleared: Boolean = false
)

@Entity(tableName = "discovered_lore")
data class DiscoveredLoreEntity(
    @PrimaryKey val loreId: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "claimed_achievements")
data class ClaimedAchievementEntity(
    @PrimaryKey val achievementId: String,
    val claimedAtMillis: Long = System.currentTimeMillis()
)

/**
 * Tracks first-ever discovery of each world chest ("levelId_row_col") to prevent
 * replay chest farming and duplicate achievement counting.
 */
@Entity(tableName = "claimed_world_chests")
data class ClaimedWorldChestEntity(
    @PrimaryKey val chestKey: String
)

/**
 * Tracks first-ever unlock of each world rune gate ("levelId_row_col") to guarantee
 * idempotent gate unlock counting across replays and concurrent unlocks.
 */
@Entity(tableName = "unlocked_world_gates")
data class UnlockedWorldGateEntity(
    @PrimaryKey val gateKey: String
)

/**
 * Persists the player's current in-progress chamber run so closing the app mid-level
 * resumes seamlessly without losing progress or torches.
 */
@Entity(tableName = "saved_active_run")
data class SavedActiveRunEntity(
    @PrimaryKey val id: Int = 1,
    val levelId: Int,
    val hesamRow: Int,
    val hesamCol: Int,
    val currentTorches: Int,
    val maxTorches: Int,
    val movesCount: Int,
    val trapsTriggeredInRun: Int,
    val runCoinsEarned: Int,
    val runGemsEarned: Int,
    val openedChestsCsv: String,
    val usedShrinesCsv: String,
    val revealedTrapsCsv: String,
    val triggeredTrapsCsv: String,
    val unlockedGatesCsv: String
)
