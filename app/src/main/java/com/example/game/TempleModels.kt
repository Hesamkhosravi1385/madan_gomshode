package com.example.game

import androidx.annotation.DrawableRes
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity

enum class AppScreen {
    MENU,
    GAME
}

enum class TileType {
    ENTRANCE,
    PATH,
    WALL,
    TRAP,
    CHEST,
    SHRINE,
    RUNE_GATE,
    RELIC_ALTAR
}

data class GridPos(val row: Int, val col: Int) {
    fun isAdjacentTo(other: GridPos): Boolean {
        val dr = kotlin.math.abs(row - other.row)
        val dc = kotlin.math.abs(col - other.col)
        return (dr == 1 && dc == 0) || (dr == 0 && dc == 1)
    }
}

data class LevelDefinition(
    val id: Int,
    val title: String,
    val subtitle: String,
    val rows: Int,
    val cols: Int,
    val baseTorches: Int,
    val threeStarTorchThreshold: Int,
    val grid: List<List<TileType>>,
    val startPos: GridPos,
    val altarPos: GridPos,
    val relicName: String,
    val introClue: String,
    val trapClue: String,
    val gateClue: String,
    val guardianQuote: String
)

enum class Speaker {
    MAHNOUSH,
    HESAM,
    GUARDIAN
}

data class DialogueState(
    val speaker: Speaker,
    val speakerName: String,
    val message: String
)

data class FloatingPopup(
    val id: Long,
    val pos: GridPos,
    val text: String,
    val isTurquoise: Boolean = false,
    val isDanger: Boolean = false
)

data class RuneDialState(
    val gatePos: GridPos,
    val outerStep: Int,  // 0..5 (0 = aligned at 12 o'clock)
    val middleStep: Int, // 0..5
    val innerStep: Int,  // 0..5
    val isSolved: Boolean = false
) {
    val isAligned: Boolean
        get() = outerStep == 0 && middleStep == 0 && innerStep == 0
}

data class MoveSnapshot(
    val hesamPos: GridPos,
    val torches: Int,
    val movesCount: Int,
    val trapsTriggeredInRun: Int,
    val revealedTraps: Set<GridPos>,
    val triggeredTraps: Set<GridPos>,
    val openedChests: Set<GridPos>,
    val usedShrines: Set<GridPos>,
    val runCoinsEarned: Int,
    val runGemsEarned: Int,
    val stepCoinsAwarded: Int = 0,
    val stepGemsAwarded: Int = 0,
    val openedChestPosInStep: GridPos? = null,
    val chestWasFirstDiscoveryInStep: Boolean = false,
    val usedShrinePosInStep: GridPos? = null
)

enum class StoreTab {
    SPECIAL_BUNDLES,
    GEM_CHESTS,
    UPGRADES
}

enum class JournalTab {
    LORE_PAGES,
    CHARACTERS,
    ACHIEVEMENTS
}

sealed interface ActiveModal {
    data object None : ActiveModal
    data class RuneDial(val state: RuneDialState) : ActiveModal
    data object GuardianRescue : ActiveModal
    data class Victory(
        val levelId: Int,
        val levelTitle: String,
        val relicName: String,
        val stars: Int,
        val coinsEarned: Int,
        val gemsEarned: Int,
        val torchesRemaining: Int,
        val unlockedLoreTitle: String?
    ) : ActiveModal
    data class TempleStore(val tab: StoreTab = StoreTab.SPECIAL_BUNDLES) : ActiveModal
    data object ChapterMap : ActiveModal
    data class ExplorerJournal(val tab: JournalTab = JournalTab.LORE_PAGES) : ActiveModal
    data class DemoCheckout(
        val title: String,
        val description: String,
        val tomanPrice: Int,
        val productId: String
    ) : ActiveModal
    data object FontAudit : ActiveModal
}

data class JournalLorePage(
    val id: String,
    val chapterLabel: String,
    val title: String,
    val eraStamp: String,
    val transcript: String,
    val mahnoushReflection: String
)

data class CharacterDossier(
    val id: String,
    val name: String,
    val role: String,
    val badgeText: String,
    @DrawableRes val portraitRes: Int,
    val signatureGear: String,
    val backstory: String,
    val quote: String
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val coinReward: Int,
    val gemReward: Int
)

data class AchievementUiItem(
    val definition: AchievementDefinition,
    val currentProgress: Int,
    val isUnlocked: Boolean,
    val isClaimed: Boolean
)

data class GemChestPack(
    val id: String,
    val title: String,
    val gemsAmount: Int,
    val bonusGems: Int,
    val tomanPrice: Int,
    val badge: String? = null,
    val isBestValue: Boolean = false
)

data class ExplorerPassTier(
    val tier: Int,
    val requiredStars: Int,
    val freeLabel: String,
    val freeCoins: Int,
    val freeGems: Int,
    val premiumLabel: String,
    val premiumCoins: Int,
    val premiumGems: Int,
    val premiumKeys: Int
)

data class ActiveGameState(
    val level: LevelDefinition,
    val hesamPos: GridPos,
    val currentTorches: Int,
    val maxTorches: Int,
    val movesCount: Int = 0,
    val openedChests: Set<GridPos> = emptySet(),
    val usedShrines: Set<GridPos> = emptySet(),
    val revealedTraps: Set<GridPos> = emptySet(),
    val triggeredTraps: Set<GridPos> = emptySet(),
    val unlockedGates: Set<GridPos> = emptySet(),
    val compassPath: List<GridPos> = emptyList(),
    val moveHistory: List<MoveSnapshot> = emptyList(),
    val trapsTriggeredInRun: Int = 0,
    val runCoinsEarned: Int = 0,
    val runGemsEarned: Int = 0,
    val dialogue: DialogueState,
    val floatingPopups: List<FloatingPopup> = emptyList(),
    val shakeCounter: Int = 0,
    val isVictoryReached: Boolean = false
)

data class TempleUiState(
    val currentScreen: AppScreen = AppScreen.MENU,
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val levelsProgress: Map<Int, LevelProgressEntity> = emptyMap(),
    val discoveredLoreIds: Set<String> = setOf("lore_1"),
    val achievements: List<AchievementUiItem> = emptyList(),
    val activeGame: ActiveGameState? = null,
    val activeModal: ActiveModal = ActiveModal.None,
    val statusBanner: String? = null,
    val isTransactionBusy: Boolean = false,
    val hasSavedActiveRun: Boolean = false,
    val savedActiveRunLevelId: Int? = null
) {
    val totalStarsEarned: Int
        get() = levelsProgress.values.sumOf { it.bestStars }

    val unclaimedAchievementsCount: Int
        get() = achievements.count { it.isUnlocked && !it.isClaimed }

    val compassCostCoins: Int
        get() = TempleEconomyPolicy.computeCompassCost(profile.toolUpgradeLevel)

    val hourglassCostCoins: Int
        get() = TempleEconomyPolicy.computeHourglassCost(profile.toolUpgradeLevel)

    val masterKeyCostGems: Int
        get() = TempleEconomyPolicy.MASTER_KEY_GEM_COST

    val maxTorchCapacity: Int
        get() = (20 + profile.torchUpgradeLevel * 5).coerceAtMost(TempleEconomyPolicy.MAX_TORCH_CAP)
}
