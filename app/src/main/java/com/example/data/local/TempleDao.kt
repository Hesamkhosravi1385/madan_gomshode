package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TempleDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observePlayerProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getPlayerProfile(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    fun observeAllLevels(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    suspend fun getAllLevels(): List<LevelProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevel(level: LevelProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevels(levels: List<LevelProgressEntity>)

    @Query("SELECT * FROM discovered_lore")
    fun observeDiscoveredLore(): Flow<List<DiscoveredLoreEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiscoveredLore(lore: DiscoveredLoreEntity): Long

    @Query("SELECT * FROM claimed_achievements")
    fun observeClaimedAchievements(): Flow<List<ClaimedAchievementEntity>>

    /**
     * Returns rowId (> 0) if newly inserted, or -1L if the achievement was already claimed.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaimedAchievement(achievement: ClaimedAchievementEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaimedWorldChest(chest: ClaimedWorldChestEntity): Long

    @Query("SELECT EXISTS(SELECT 1 FROM claimed_world_chests WHERE chestKey = :chestKey)")
    suspend fun isWorldChestClaimed(chestKey: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedWorldGate(gate: UnlockedWorldGateEntity): Long

    @Query("SELECT * FROM saved_active_run WHERE id = 1")
    suspend fun getSavedActiveRun(): SavedActiveRunEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedActiveRun(run: SavedActiveRunEntity)

    @Query("DELETE FROM saved_active_run WHERE id = 1")
    suspend fun clearSavedActiveRun()
}
