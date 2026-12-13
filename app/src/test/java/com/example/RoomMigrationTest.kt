package com.example

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.local.ClaimedWorldChestEntity
import com.example.data.local.SavedActiveRunEntity
import com.example.data.local.TempleDatabase
import com.example.data.local.UnlockedWorldGateEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class RoomMigrationTest {

    @Test
    fun migration1To2PreservesAllExistingUserDataAndAddsNewTables() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "migration_test_forgotten_temple.db"
        context.deleteDatabase(dbName)

        // 1. Create an authentic v1 database with legacy user progress
        val v1Helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `player_profile` (
                                `id` INTEGER NOT NULL,
                                `coins` INTEGER NOT NULL,
                                `gems` INTEGER NOT NULL,
                                `masterKeyCharges` INTEGER NOT NULL,
                                `torchUpgradeLevel` INTEGER NOT NULL,
                                `chestUpgradeLevel` INTEGER NOT NULL,
                                `toolUpgradeLevel` INTEGER NOT NULL,
                                `starterPackPurchased` INTEGER NOT NULL,
                                `explorerPassPremium` INTEGER NOT NULL,
                                `claimedFreePassTiers` TEXT NOT NULL,
                                `claimedPremiumPassTiers` TEXT NOT NULL,
                                `soundMuted` INTEGER NOT NULL,
                                `activeLevelId` INTEGER NOT NULL,
                                `totalChestsOpened` INTEGER NOT NULL,
                                `totalGatesUnlocked` INTEGER NOT NULL,
                                `totalShrinesUsed` INTEGER NOT NULL,
                                `totalToolsUsed` INTEGER NOT NULL,
                                `flawlessLevelsCleared` INTEGER NOT NULL,
                                `totalStepsTaken` INTEGER NOT NULL,
                                PRIMARY KEY(`id`)
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `level_progress` (
                                `levelId` INTEGER NOT NULL,
                                `isUnlocked` INTEGER NOT NULL,
                                `isCompleted` INTEGER NOT NULL,
                                `bestStars` INTEGER NOT NULL,
                                `bestTorchesRemaining` INTEGER NOT NULL,
                                `relicCollected` INTEGER NOT NULL,
                                PRIMARY KEY(`levelId`)
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `discovered_lore` (
                                `loreId` TEXT NOT NULL,
                                `unlockedAtMillis` INTEGER NOT NULL,
                                PRIMARY KEY(`loreId`)
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `claimed_achievements` (
                                `achievementId` TEXT NOT NULL,
                                `claimedAtMillis` INTEGER NOT NULL,
                                PRIMARY KEY(`achievementId`)
                            )
                            """.trimIndent()
                        )

                        // Seed legacy v1 data
                        db.execSQL(
                            """
                            INSERT INTO player_profile VALUES (
                                1, 777, 88, 3, 2, 1, 1, 1, 0, '1,2', '', 1, 3, 4, 2, 3, 5, 1, 42
                            )
                            """.trimIndent()
                        )
                        db.execSQL("INSERT INTO level_progress VALUES (1, 1, 1, 3, 11, 1)")
                        db.execSQL("INSERT INTO level_progress VALUES (2, 1, 1, 2, 7, 1)")
                        db.execSQL("INSERT INTO level_progress VALUES (3, 1, 0, 0, 0, 0)")
                        db.execSQL("INSERT INTO discovered_lore VALUES ('lore_1', 1000)")
                        db.execSQL("INSERT INTO discovered_lore VALUES ('lore_2', 2000)")
                        db.execSQL("INSERT INTO claimed_achievements VALUES ('ach_first_relic', 3000)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        v1Helper.writableDatabase.close()
        v1Helper.close()

        // 2. Open the same database with Room v2 and MIGRATION_1_2
        val migratedDb = Room.databaseBuilder(context, TempleDatabase::class.java, dbName)
            .addMigrations(TempleDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = migratedDb.templeDao()
            val profile = dao.getPlayerProfile()
            assertNotNull("v1 profile must survive migration", profile)
            assertEquals(777, profile!!.coins)
            assertEquals(88, profile.gems)
            assertEquals(3, profile.masterKeyCharges)
            assertEquals(2, profile.torchUpgradeLevel)
            assertTrue(profile.starterPackPurchased)
            assertTrue(profile.soundMuted)
            assertEquals(3, profile.activeLevelId)

            val allLevels = dao.getAllLevels().associateBy { it.levelId }
            val lv1 = allLevels[1]
            assertNotNull(lv1)
            assertTrue(lv1!!.isCompleted)
            assertEquals(3, lv1.bestStars)
            assertFalse("New flawlessCleared column should default to false cleanly", lv1.flawlessCleared)

            val lore = dao.observeDiscoveredLore().first()
            assertEquals(2, lore.size)
            val claimed = dao.observeClaimedAchievements().first()
            assertTrue(claimed.any { it.achievementId == "ach_first_relic" })

            // 3. Verify all new v2 tables accept writes & reads cleanly
            val chestInsert = dao.insertClaimedWorldChest(ClaimedWorldChestEntity("1_0_3"))
            assertTrue(chestInsert > 0L)
            assertTrue(dao.isWorldChestClaimed("1_0_3"))

            val gateInsert = dao.insertUnlockedWorldGate(UnlockedWorldGateEntity("2_2_3"))
            assertTrue(gateInsert > 0L)
            assertEquals(-1L, dao.insertUnlockedWorldGate(UnlockedWorldGateEntity("2_2_3")))

            dao.upsertSavedActiveRun(
                SavedActiveRunEntity(
                    levelId = 3,
                    hesamRow = 2,
                    hesamCol = 1,
                    currentTorches = 17,
                    maxTorches = 20,
                    movesCount = 3,
                    trapsTriggeredInRun = 0,
                    runCoinsEarned = 50,
                    runGemsEarned = 0,
                    openedChestsCsv = "",
                    usedShrinesCsv = "2:1",
                    revealedTrapsCsv = "",
                    triggeredTrapsCsv = "",
                    unlockedGatesCsv = ""
                )
            )
            val savedRun = dao.getSavedActiveRun()
            assertNotNull(savedRun)
            assertEquals(3, savedRun!!.levelId)
            assertEquals(17, savedRun.currentTorches)
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }
}
