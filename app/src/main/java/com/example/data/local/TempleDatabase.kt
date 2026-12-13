package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        LevelProgressEntity::class,
        DiscoveredLoreEntity::class,
        ClaimedAchievementEntity::class,
        ClaimedWorldChestEntity::class,
        UnlockedWorldGateEntity::class,
        SavedActiveRunEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TempleDatabase : RoomDatabase() {
    abstract fun templeDao(): TempleDao

    companion object {
        @Volatile
        private var INSTANCE: TempleDatabase? = null

        /**
         * Non-destructive migration from v1 to v2 preserving all existing player currencies,
         * upgrades, completed chapters, lore pages, and claimed achievements.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE level_progress ADD COLUMN flawlessCleared INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS claimed_world_chests (chestKey TEXT NOT NULL, PRIMARY KEY(chestKey))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS unlocked_world_gates (gateKey TEXT NOT NULL, PRIMARY KEY(gateKey))"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS saved_active_run (
                        id INTEGER NOT NULL,
                        levelId INTEGER NOT NULL,
                        hesamRow INTEGER NOT NULL,
                        hesamCol INTEGER NOT NULL,
                        currentTorches INTEGER NOT NULL,
                        maxTorches INTEGER NOT NULL,
                        movesCount INTEGER NOT NULL,
                        trapsTriggeredInRun INTEGER NOT NULL,
                        runCoinsEarned INTEGER NOT NULL,
                        runGemsEarned INTEGER NOT NULL,
                        openedChestsCsv TEXT NOT NULL,
                        usedShrinesCsv TEXT NOT NULL,
                        revealedTrapsCsv TEXT NOT NULL,
                        triggeredTrapsCsv TEXT NOT NULL,
                        unlockedGatesCsv TEXT NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): TempleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TempleDatabase::class.java,
                    "forgotten_temple_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
