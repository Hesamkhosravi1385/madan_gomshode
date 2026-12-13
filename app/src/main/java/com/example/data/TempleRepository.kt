package com.example.data

import androidx.room.withTransaction
import com.example.data.local.ClaimedAchievementEntity
import com.example.data.local.ClaimedWorldChestEntity
import com.example.data.local.DiscoveredLoreEntity
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SavedActiveRunEntity
import com.example.data.local.TempleDatabase
import com.example.data.local.UnlockedWorldGateEntity
import com.example.game.GridPos
import com.example.game.TempleEconomyPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class MovePersistenceResult(
    val coinsAwarded: Int,
    val gemsAwarded: Int,
    val chestWasFirstEverDiscovery: Boolean
)

data class VictoryPersistenceResult(
    val completionCoins: Int,
    val completionGems: Int,
    val wasReplay: Boolean
)

class TempleRepository(private val database: TempleDatabase) {

    private val dao = database.templeDao()

    val playerProfile: Flow<PlayerProfileEntity> = dao.observePlayerProfile()
        .map { it ?: PlayerProfileEntity() }

    val levelProgress: Flow<List<LevelProgressEntity>> = dao.observeAllLevels()

    val discoveredLoreIds: Flow<Set<String>> = dao.observeDiscoveredLore()
        .map { list -> list.map { it.loreId }.toSet() }

    val claimedAchievementIds: Flow<Set<String>> = dao.observeClaimedAchievements()
        .map { list -> list.map { it.achievementId }.toSet() }

    suspend fun ensureInitialized() {
        database.withTransaction {
            if (dao.getPlayerProfile() == null) {
                dao.upsertPlayerProfile(PlayerProfileEntity())
            }
            val existingLevels = dao.getAllLevels()
            if (existingLevels.isEmpty()) {
                val defaults = (1..5).map { id ->
                    LevelProgressEntity(
                        levelId = id,
                        isUnlocked = id == 1
                    )
                }
                dao.upsertLevels(defaults)
            }
            dao.insertDiscoveredLore(DiscoveredLoreEntity(loreId = "lore_1"))
        }
    }

    suspend fun getSavedActiveRun(): SavedActiveRunEntity? = dao.getSavedActiveRun()

    suspend fun saveActiveRun(run: SavedActiveRunEntity) {
        dao.upsertSavedActiveRun(run)
    }

    suspend fun clearSavedActiveRun() {
        dao.clearSavedActiveRun()
    }

    suspend fun updateProfile(transform: (PlayerProfileEntity) -> PlayerProfileEntity): PlayerProfileEntity {
        return database.withTransaction {
            val current = dao.getPlayerProfile() ?: PlayerProfileEntity()
            val updated = sanitizeProfile(transform(current))
            dao.upsertPlayerProfile(updated)
            updated
        }
    }

    suspend fun <T> runAtomicProfileTransaction(
        block: suspend (PlayerProfileEntity) -> Pair<PlayerProfileEntity?, T>
    ): T {
        return database.withTransaction {
            val current = dao.getPlayerProfile() ?: PlayerProfileEntity()
            val (updated, result) = block(current)
            if (updated != null) {
                dao.upsertPlayerProfile(sanitizeProfile(updated))
            }
            result
        }
    }

    /**
     * Atomically records a single player step: evaluates first-ever vs replay chest discovery,
     * awards deterministic coins/gems, updates lifetime counters, and persists the active run snapshot.
     */
    suspend fun recordStepTransaction(
        levelId: Int,
        chestPosOpened: GridPos?,
        shrineUsed: Boolean,
        activeRunToSave: SavedActiveRunEntity?
    ): MovePersistenceResult {
        return database.withTransaction {
            val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
            var coinsAwarded = 0
            var gemsAwarded = 0
            var firstEverChest = false

            if (chestPosOpened != null) {
                val key = TempleEconomyPolicy.chestKey(levelId, chestPosOpened)
                val insertedRow = dao.insertClaimedWorldChest(ClaimedWorldChestEntity(key))
                firstEverChest = insertedRow != -1L
                val (c, g) = TempleEconomyPolicy.computeChestReward(
                    levelId = levelId,
                    pos = chestPosOpened,
                    chestUpgradeLevel = profile.chestUpgradeLevel,
                    isFirstEverDiscovery = firstEverChest
                )
                coinsAwarded = c
                gemsAwarded = g
            }

            val updated = sanitizeProfile(
                profile.copy(
                    coins = profile.coins + coinsAwarded,
                    gems = profile.gems + gemsAwarded,
                    totalStepsTaken = profile.totalStepsTaken + 1,
                    totalChestsOpened = profile.totalChestsOpened + if (firstEverChest) 1 else 0,
                    totalShrinesUsed = profile.totalShrinesUsed + if (shrineUsed) 1 else 0
                )
            )
            dao.upsertPlayerProfile(updated)

            if (activeRunToSave != null) {
                dao.upsertSavedActiveRun(activeRunToSave)
            }

            MovePersistenceResult(
                coinsAwarded = coinsAwarded,
                gemsAwarded = gemsAwarded,
                chestWasFirstEverDiscovery = firstEverChest
            )
        }
    }

    /**
     * Idempotent gate unlock recording: guarantees totalGatesUnlocked increments at most once
     * per unique world gate ("levelId_row_col"), preventing duplicate counting on replays or race conditions.
     */
    suspend fun recordGateUnlockIdempotent(
        levelId: Int,
        gatePos: GridPos,
        activeRunToSave: SavedActiveRunEntity?
    ): Boolean {
        return database.withTransaction {
            val key = TempleEconomyPolicy.gateKey(levelId, gatePos)
            val insertedRow = dao.insertUnlockedWorldGate(UnlockedWorldGateEntity(key))
            val isFirstUnlock = insertedRow != -1L
            if (isFirstUnlock) {
                val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
                dao.upsertPlayerProfile(
                    sanitizeProfile(profile.copy(totalGatesUnlocked = profile.totalGatesUnlocked + 1))
                )
            }
            if (activeRunToSave != null) {
                dao.upsertSavedActiveRun(activeRunToSave)
            }
            isFirstUnlock
        }
    }

    /**
     * Atomically records level completion with anti-farming replay policy, unique flawless tracking,
     * next chapter & lore unlocks, and clears the saved active run.
     */
    suspend fun recordLevelVictory(
        levelId: Int,
        starsEarned: Int,
        torchesRemaining: Int,
        trapsTriggered: Int
    ): VictoryPersistenceResult {
        return database.withTransaction {
            val allLevels = dao.getAllLevels().associateBy { it.levelId }.toMutableMap()
            val existing = allLevels[levelId] ?: LevelProgressEntity(levelId = levelId, isUnlocked = true)

            val (completionCoins, completionGems) = TempleEconomyPolicy.computeLevelCompletionReward(
                levelId = levelId,
                starsEarned = starsEarned,
                alreadyCompleted = existing.isCompleted,
                previousBestStars = existing.bestStars
            )

            val updatedLevel = existing.copy(
                isUnlocked = true,
                isCompleted = true,
                bestStars = maxOf(existing.bestStars, starsEarned),
                bestTorchesRemaining = maxOf(existing.bestTorchesRemaining, torchesRemaining),
                relicCollected = true,
                flawlessCleared = existing.flawlessCleared || (trapsTriggered == 0)
            )
            dao.upsertLevel(updatedLevel)
            allLevels[levelId] = updatedLevel

            val nextId = levelId + 1
            if (nextId <= 5) {
                val nextLevel = allLevels[nextId] ?: LevelProgressEntity(levelId = nextId, isUnlocked = true)
                if (!nextLevel.isUnlocked) {
                    val unlockedNext = nextLevel.copy(isUnlocked = true)
                    dao.upsertLevel(unlockedNext)
                    allLevels[nextId] = unlockedNext
                }
            }

            dao.insertDiscoveredLore(DiscoveredLoreEntity(loreId = "lore_${levelId + 1}"))
            if (levelId == 5) {
                dao.insertDiscoveredLore(DiscoveredLoreEntity(loreId = "lore_6"))
            }

            val uniqueFlawlessCount = allLevels.values.count { it.flawlessCleared }
            val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
            dao.upsertPlayerProfile(
                sanitizeProfile(
                    profile.copy(
                        coins = profile.coins + completionCoins,
                        gems = profile.gems + completionGems,
                        activeLevelId = minOf(5, maxOf(profile.activeLevelId, nextId.coerceAtMost(5))),
                        flawlessLevelsCleared = uniqueFlawlessCount
                    )
                )
            )
            dao.clearSavedActiveRun()

            VictoryPersistenceResult(
                completionCoins = completionCoins,
                completionGems = completionGems,
                wasReplay = existing.isCompleted
            )
        }
    }

    suspend fun claimAchievement(achievementId: String, coinReward: Int, gemReward: Int): Boolean {
        return database.withTransaction {
            val insertedRowId = dao.insertClaimedAchievement(
                ClaimedAchievementEntity(achievementId = achievementId)
            )
            if (insertedRowId == -1L) {
                return@withTransaction false
            }
            val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
            dao.upsertPlayerProfile(
                sanitizeProfile(
                    profile.copy(
                        coins = profile.coins + coinReward,
                        gems = profile.gems + gemReward
                    )
                )
            )
            true
        }
    }

    private fun sanitizeProfile(p: PlayerProfileEntity): PlayerProfileEntity {
        return p.copy(
            coins = p.coins.coerceAtLeast(0),
            gems = p.gems.coerceAtLeast(0),
            masterKeyCharges = p.masterKeyCharges.coerceAtLeast(0),
            totalChestsOpened = p.totalChestsOpened.coerceAtLeast(0),
            totalGatesUnlocked = p.totalGatesUnlocked.coerceAtLeast(0),
            totalShrinesUsed = p.totalShrinesUsed.coerceAtLeast(0),
            totalToolsUsed = p.totalToolsUsed.coerceAtLeast(0),
            flawlessLevelsCleared = p.flawlessLevelsCleared.coerceAtLeast(0),
            totalStepsTaken = p.totalStepsTaken.coerceAtLeast(0)
        )
    }
}
