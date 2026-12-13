package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TempleSoundSynth
import com.example.data.TempleRepository
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SavedActiveRunEntity
import com.example.data.local.TempleDatabase
import com.example.util.toPersianDigits
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

class TempleViewModel @JvmOverloads constructor(
    application: Application,
    customDatabase: TempleDatabase? = null
) : AndroidViewModel(application) {

    private val database = customDatabase ?: TempleDatabase.getInstance(application)
    private val repository = TempleRepository(database)
    val soundSynth = TempleSoundSynth()

    private val _uiState = MutableStateFlow(TempleUiState())
    val uiState: StateFlow<TempleUiState> = _uiState.asStateFlow()

    // Coordinates ALL game state & database mutations (moves, undo, dial, tools, store, restart, exit)
    private val transactionMutex = Mutex()
    // Unique session/run token preventing stale async operations from overwriting newer runs
    private val activeRunId = AtomicLong(0L)
    private var popupIdSeq = 1L

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            val savedRun = repository.getSavedActiveRun()
            if (savedRun != null) {
                _uiState.update {
                    it.copy(
                        hasSavedActiveRun = true,
                        savedActiveRunLevelId = savedRun.levelId
                    )
                }
            }
            combine(
                repository.playerProfile,
                repository.levelProgress,
                repository.discoveredLoreIds,
                repository.claimedAchievementIds
            ) { profile, levels, loreIds, claimedAch ->
                val levelMap = levels.associateBy { it.levelId }
                soundSynth.isMuted = profile.soundMuted
                val achievements = buildAchievementItems(profile, levelMap, claimedAch)
                Quadruple(profile, levelMap, loreIds, achievements)
            }.collect { (profile, levelMap, loreIds, achievements) ->
                _uiState.update { current ->
                    val updatedGame = current.activeGame?.let { game ->
                        val newMax = TempleEconomyPolicy.computeMaxTorches(game.level, profile.torchUpgradeLevel)
                        if (newMax > game.maxTorches) {
                            val diff = newMax - game.maxTorches
                            game.copy(
                                maxTorches = newMax,
                                currentTorches = (game.currentTorches + diff).coerceAtMost(newMax)
                            )
                        } else {
                            game
                        }
                    }
                    current.copy(
                        profile = profile,
                        levelsProgress = levelMap,
                        discoveredLoreIds = loreIds,
                        achievements = achievements,
                        activeGame = updatedGame
                    )
                }
            }
        }
    }

    override fun onCleared() {
        soundSynth.release()
        super.onCleared()
    }

    private fun runSerializedAction(block: suspend () -> Unit) {
        if (!transactionMutex.tryLock()) return
        _uiState.update { it.copy(isTransactionBusy = true) }
        viewModelScope.launch {
            try {
                block()
            } finally {
                _uiState.update { it.copy(isTransactionBusy = false) }
                transactionMutex.unlock()
            }
        }
    }

    private fun buildAchievementItems(
        profile: PlayerProfileEntity,
        levels: Map<Int, LevelProgressEntity>,
        claimedIds: Set<String>
    ): List<AchievementUiItem> {
        val completedCount = levels.values.count { it.isCompleted }
        val totalStars = levels.values.sumOf { it.bestStars }
        val uniqueFlawless = levels.values.count { it.flawlessCleared }
        return TempleContentCatalog.achievements.map { def ->
            val progress = when (def.id) {
                "ach_first_relic" -> completedCount.coerceAtMost(def.target)
                "ach_chest_hunter" -> profile.totalChestsOpened.coerceAtMost(def.target)
                "ach_rune_master" -> profile.totalGatesUnlocked.coerceAtMost(def.target)
                "ach_flawless_step" -> uniqueFlawless.coerceAtMost(def.target)
                "ach_shrine_keeper" -> profile.totalShrinesUsed.coerceAtMost(def.target)
                "ach_strategist" -> profile.totalToolsUsed.coerceAtMost(def.target)
                "ach_star_collector" -> totalStars.coerceAtMost(def.target)
                "ach_temple_conqueror" -> completedCount.coerceAtMost(def.target)
                else -> 0
            }
            AchievementUiItem(
                definition = def,
                currentProgress = progress,
                isUnlocked = progress >= def.target,
                isClaimed = def.id in claimedIds
            )
        }
    }

    fun toggleSoundMute() {
        val nextMuted = !_uiState.value.profile.soundMuted
        soundSynth.isMuted = nextMuted
        if (!nextMuted) {
            soundSynth.playButtonClick()
        }
        viewModelScope.launch {
            repository.updateProfile { it.copy(soundMuted = nextMuted) }
        }
    }

    fun playClickSound() {
        soundSynth.playButtonClick()
    }

    fun startContinueExpedition() {
        runSerializedAction {
            soundSynth.playButtonClick()
            val savedRun = repository.getSavedActiveRun()
            if (savedRun != null) {
                val level = TempleContentCatalog.levels.find { it.id == savedRun.levelId }
                if (level != null) {
                    activeRunId.incrementAndGet()
                    val profile = _uiState.value.profile
                    val maxTorches = maxOf(
                        savedRun.maxTorches,
                        TempleEconomyPolicy.computeMaxTorches(level, profile.torchUpgradeLevel)
                    )
                    val restoredGame = ActiveGameState(
                        level = level,
                        hesamPos = GridPos(
                            savedRun.hesamRow.coerceIn(0, level.rows - 1),
                            savedRun.hesamCol.coerceIn(0, level.cols - 1)
                        ),
                        currentTorches = savedRun.currentTorches.coerceIn(0, maxTorches),
                        maxTorches = maxTorches,
                        movesCount = savedRun.movesCount,
                        openedChests = parsePositionsCsv(savedRun.openedChestsCsv),
                        usedShrines = parsePositionsCsv(savedRun.usedShrinesCsv),
                        revealedTraps = parsePositionsCsv(savedRun.revealedTrapsCsv),
                        triggeredTraps = parsePositionsCsv(savedRun.triggeredTrapsCsv),
                        unlockedGates = parsePositionsCsv(savedRun.unlockedGatesCsv),
                        trapsTriggeredInRun = savedRun.trapsTriggeredInRun,
                        runCoinsEarned = savedRun.runCoinsEarned,
                        runGemsEarned = savedRun.runGemsEarned,
                        dialogue = DialogueState(
                            speaker = Speaker.MAHNOUSH,
                            speakerName = "مهنوش",
                            message = "کاوش قبلی در «${level.title}» بازیابی شد! ادامه مسیرت رو با دقت انتخاب کن."
                        )
                    )
                    _uiState.update {
                        it.copy(
                            currentScreen = AppScreen.GAME,
                            activeModal = if (restoredGame.currentTorches <= 0) {
                                ActiveModal.GuardianRescue
                            } else {
                                ActiveModal.None
                            },
                            activeGame = restoredGame
                        )
                    }
                    return@runSerializedAction
                }
            }
            val activeId = _uiState.value.profile.activeLevelId.coerceIn(1, 5)
            startLevelLocked(activeId)
        }
    }

    fun startLevel(levelId: Int) {
        runSerializedAction {
            soundSynth.playButtonClick()
            startLevelLocked(levelId)
        }
    }

    private suspend fun startLevelLocked(levelId: Int) {
        activeRunId.incrementAndGet()
        val level = TempleContentCatalog.levels.find { it.id == levelId }
            ?: TempleContentCatalog.levels.first()
        val profile = _uiState.value.profile
        val maxTorches = TempleEconomyPolicy.computeMaxTorches(level, profile.torchUpgradeLevel)

        val freshGame = ActiveGameState(
            level = level,
            hesamPos = level.startPos,
            currentTorches = maxTorches,
            maxTorches = maxTorches,
            dialogue = DialogueState(
                speaker = Speaker.MAHNOUSH,
                speakerName = "مهنوش",
                message = level.introClue
            )
        )
        repository.saveActiveRun(toSavedRunEntity(freshGame))
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.GAME,
                activeModal = ActiveModal.None,
                activeGame = freshGame,
                hasSavedActiveRun = true,
                savedActiveRunLevelId = level.id
            )
        }
    }

    fun returnToMenu() {
        runSerializedAction {
            soundSynth.stopAll()
            soundSynth.playButtonClick()
            activeRunId.incrementAndGet()
            val saved = repository.getSavedActiveRun()
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.MENU,
                    activeModal = ActiveModal.None,
                    hasSavedActiveRun = saved != null,
                    savedActiveRunLevelId = saved?.levelId
                )
            }
        }
    }

    fun openModal(modal: ActiveModal) {
        if (_uiState.value.isTransactionBusy) return
        soundSynth.playButtonClick()
        _uiState.update { it.copy(activeModal = modal) }
    }

    fun closeModal() {
        if (_uiState.value.isTransactionBusy) return
        soundSynth.playButtonClick()
        _uiState.update { it.copy(activeModal = ActiveModal.None) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
        viewModelScope.launch {
            delay(2800)
            _uiState.update { current ->
                if (current.statusBanner == message) current.copy(statusBanner = null) else current
            }
        }
    }

    fun onTileTapped(target: GridPos) {
        runSerializedAction {
            val capturedRun = activeRunId.get()
            val state = _uiState.value
            val game = state.activeGame ?: return@runSerializedAction
            if (game.isVictoryReached || state.activeModal != ActiveModal.None) return@runSerializedAction

            val level = game.level
            if (target.row !in 0 until level.rows || target.col !in 0 until level.cols) return@runSerializedAction
            if (!game.hesamPos.isAdjacentTo(target)) return@runSerializedAction

            val tile = level.grid[target.row][target.col]
            if (tile == TileType.WALL) {
                soundSynth.playButtonClick()
                return@runSerializedAction
            }

            if (tile == TileType.RUNE_GATE && target !in game.unlockedGates) {
                soundSynth.playRuneRotate()
                openRuneDialForGateLocked(target, level.gateClue)
                return@runSerializedAction
            }

            if (game.currentTorches <= 0) {
                soundSynth.playGuardianWarning()
                _uiState.update { it.copy(activeModal = ActiveModal.GuardianRescue) }
                return@runSerializedAction
            }

            var newTorches = (game.currentTorches - 1).coerceAtLeast(0)
            var newTrapsTriggered = game.trapsTriggeredInRun
            val newRevealedTraps = game.revealedTraps.toMutableSet()
            val newTriggeredTraps = game.triggeredTraps.toMutableSet()
            val newOpenedChests = game.openedChests.toMutableSet()
            val newUsedShrines = game.usedShrines.toMutableSet()
            var shakeDelta = 0
            var newDialogue = game.dialogue
            val newPopups = mutableListOf<FloatingPopup>()

            soundSynth.playStoneMoveAndTorch()

            var openedChestPos: GridPos? = null
            var usedShrinePos: GridPos? = null

            when (tile) {
                TileType.TRAP -> {
                    newRevealedTraps.add(target)
                    newTriggeredTraps.add(target)
                    newTorches = (newTorches - 2).coerceAtLeast(0)
                    newTrapsTriggered += 1
                    shakeDelta = 1
                    soundSynth.playTrapTrigger()
                    newDialogue = DialogueState(
                        speaker = Speaker.MAHNOUSH,
                        speakerName = "مهنوش",
                        message = level.trapClue
                    )
                    newPopups.add(
                        FloatingPopup(
                            id = popupIdSeq++,
                            pos = target,
                            text = "−۲ مشعل",
                            isDanger = true
                        )
                    )
                }

                TileType.CHEST -> {
                    if (target !in newOpenedChests) {
                        newOpenedChests.add(target)
                        openedChestPos = target
                    }
                }

                TileType.SHRINE -> {
                    if (target !in newUsedShrines) {
                        newUsedShrines.add(target)
                        usedShrinePos = target
                        newTorches = (newTorches + 3).coerceAtMost(game.maxTorches)
                        soundSynth.playShrineRestore()
                        newPopups.add(
                            FloatingPopup(
                                id = popupIdSeq++,
                                pos = target,
                                text = "+۳ مشعل",
                                isTurquoise = true
                            )
                        )
                        newDialogue = DialogueState(
                            speaker = Speaker.MAHNOUSH,
                            speakerName = "مهنوش",
                            message = "چشمه فیروزه‌ای شعله مشعلت رو تقویت کرد! از این نور برای مسیر ایمن استفاده کن."
                        )
                    }
                }

                else -> Unit
            }

            val reachedAltar = tile == TileType.RELIC_ALTAR
            val provisionalGame = game.copy(
                hesamPos = target,
                currentTorches = newTorches,
                movesCount = game.movesCount + 1,
                openedChests = newOpenedChests,
                usedShrines = newUsedShrines,
                revealedTraps = newRevealedTraps,
                triggeredTraps = newTriggeredTraps,
                trapsTriggeredInRun = newTrapsTriggered,
                isVictoryReached = reachedAltar
            )

            // Persist step atomically inside Room transaction BEFORE releasing transactionMutex
            val moveResult = repository.recordStepTransaction(
                levelId = level.id,
                chestPosOpened = openedChestPos,
                shrineUsed = usedShrinePos != null,
                activeRunToSave = if (reachedAltar) null else toSavedRunEntity(provisionalGame)
            )

            // Guard against stale session
            if (activeRunId.get() != capturedRun) return@runSerializedAction

            val addedCoins = moveResult.coinsAwarded
            val addedGems = moveResult.gemsAwarded
            if (openedChestPos != null) {
                soundSynth.playCoinPickup()
                val popupLabel = when {
                    addedGems > 0 -> "+${addedCoins.toPersianDigits()} سکه  +${addedGems.toPersianDigits()} یاقوت"
                    moveResult.chestWasFirstEverDiscovery -> "+${addedCoins.toPersianDigits()} سکه"
                    else -> "+${addedCoins.toPersianDigits()} سکه (بازدید مجدد)"
                }
                newPopups.add(
                    FloatingPopup(
                        id = popupIdSeq++,
                        pos = target,
                        text = popupLabel,
                        isTurquoise = addedGems > 0
                    )
                )
                newDialogue = DialogueState(
                    speaker = Speaker.MAHNOUSH,
                    speakerName = "مهنوش",
                    message = if (moveResult.chestWasFirstEverDiscovery) {
                        "آفرین حسام! صندوقچه باستانی پر از سکه بود. حواست به باقی مشعل‌ها هم باشه."
                    } else {
                        "این صندوقچه قبلاً تخلیه شده بود، اما چند سکه باقی‌مانده پیدا کردیم."
                    }
                )
            }

            val snapshot = MoveSnapshot(
                hesamPos = game.hesamPos,
                torches = game.currentTorches,
                movesCount = game.movesCount,
                trapsTriggeredInRun = game.trapsTriggeredInRun,
                revealedTraps = game.revealedTraps,
                triggeredTraps = game.triggeredTraps,
                openedChests = game.openedChests,
                usedShrines = game.usedShrines,
                runCoinsEarned = game.runCoinsEarned,
                runGemsEarned = game.runGemsEarned,
                stepCoinsAwarded = addedCoins,
                stepGemsAwarded = addedGems,
                openedChestPosInStep = openedChestPos,
                chestWasFirstDiscoveryInStep = moveResult.chestWasFirstEverDiscovery,
                usedShrinePosInStep = usedShrinePos
            )

            val adjacentLockedGate = TemplePathfinder.findAdjacentLockedGate(target, level, game.unlockedGates)
            if (adjacentLockedGate != null && tile == TileType.PATH) {
                newDialogue = DialogueState(
                    speaker = Speaker.MAHNOUSH,
                    speakerName = "مهنوش",
                    message = level.gateClue
                )
            }

            val updatedCompassPath = game.compassPath.dropWhile { it == target || it == game.hesamPos }
            val updatedGame = provisionalGame.copy(
                compassPath = updatedCompassPath,
                moveHistory = (game.moveHistory + snapshot).takeLast(15),
                runCoinsEarned = game.runCoinsEarned + addedCoins,
                runGemsEarned = game.runGemsEarned + addedGems,
                dialogue = newDialogue,
                floatingPopups = game.floatingPopups + newPopups,
                shakeCounter = game.shakeCounter + shakeDelta
            )

            if (!reachedAltar) {
                repository.saveActiveRun(toSavedRunEntity(updatedGame))
            }

            _uiState.update {
                it.copy(
                    activeGame = updatedGame,
                    hasSavedActiveRun = !reachedAltar,
                    savedActiveRunLevelId = if (reachedAltar) null else level.id
                )
            }

            schedulePopupCleanup(newPopups.map { it.id }.toSet(), capturedRun)

            if (reachedAltar) {
                handleLevelVictoryLocked(updatedGame, capturedRun)
            } else if (newTorches <= 0) {
                soundSynth.playGuardianWarning()
                _uiState.update { it.copy(activeModal = ActiveModal.GuardianRescue) }
            }
        }
    }

    fun onSwipeDirection(dRow: Int, dCol: Int) {
        val game = _uiState.value.activeGame ?: return
        val target = GridPos(game.hesamPos.row + dRow, game.hesamPos.col + dCol)
        onTileTapped(target)
    }

    private fun schedulePopupCleanup(ids: Set<Long>, capturedRun: Long) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            delay(1450)
            if (activeRunId.get() != capturedRun) return@launch
            _uiState.update { curr ->
                curr.copy(
                    activeGame = curr.activeGame?.copy(
                        floatingPopups = curr.activeGame.floatingPopups.filterNot { it.id in ids }
                    )
                )
            }
        }
    }

    private fun openRuneDialForGateLocked(gatePos: GridPos, clue: String) {
        val outer = Random.nextInt(1, 6)
        val middle = Random.nextInt(1, 6)
        val inner = Random.nextInt(1, 6)
        _uiState.update { state ->
            state.copy(
                activeGame = state.activeGame?.copy(
                    dialogue = DialogueState(Speaker.MAHNOUSH, "مهنوش", clue)
                ),
                activeModal = ActiveModal.RuneDial(
                    RuneDialState(
                        gatePos = gatePos,
                        outerStep = outer,
                        middleStep = middle,
                        innerStep = inner
                    )
                )
            )
        }
    }

    /**
     * Serialized ring rotation: blocks overlapping rotations during busy/solving states and
     * verifies the Run ID after the 650ms celebration delay so exiting/restarting/Master Key
     * can never double-unlock or corrupt a newer session.
     */
    fun rotateRuneRing(ringIndex: Int) {
        runSerializedAction {
            val capturedRun = activeRunId.get()
            val modal = _uiState.value.activeModal as? ActiveModal.RuneDial ?: return@runSerializedAction
            if (modal.state.isSolved) return@runSerializedAction

            val nextState = when (ringIndex) {
                0 -> modal.state.copy(outerStep = (modal.state.outerStep + 1) % 6)
                1 -> modal.state.copy(middleStep = (modal.state.middleStep + 1) % 6)
                else -> modal.state.copy(innerStep = (modal.state.innerStep + 1) % 6)
            }

            if (nextState.isAligned) {
                soundSynth.playRuneAligned()
                val solved = nextState.copy(isSolved = true)
                _uiState.update { it.copy(activeModal = ActiveModal.RuneDial(solved)) }
                delay(650)
                if (activeRunId.get() != capturedRun) return@runSerializedAction
                unlockRuneGateLocked(solved.gatePos, usedMasterKey = false, capturedRun = capturedRun)
            } else {
                soundSynth.playRuneRotate()
                _uiState.update { it.copy(activeModal = ActiveModal.RuneDial(nextState)) }
            }
        }
    }

    private suspend fun unlockRuneGateLocked(
        gatePos: GridPos,
        usedMasterKey: Boolean,
        capturedRun: Long
    ) {
        if (activeRunId.get() != capturedRun) return
        val currentGame = _uiState.value.activeGame ?: return
        if (gatePos in currentGame.unlockedGates) {
            _uiState.update { it.copy(activeModal = ActiveModal.None) }
            return
        }

        val popup = FloatingPopup(
            id = popupIdSeq++,
            pos = gatePos,
            text = "دروازه باز شد!",
            isTurquoise = true
        )
        val updatedGame = currentGame.copy(
            unlockedGates = currentGame.unlockedGates + gatePos,
            compassPath = emptyList(),
            shakeCounter = currentGame.shakeCounter + 1,
            floatingPopups = currentGame.floatingPopups + popup,
            dialogue = DialogueState(
                speaker = Speaker.MAHNOUSH,
                speakerName = "مهنوش",
                message = if (usedMasterKey) {
                    "شاه‌کلید باستانی قفل دروازه رو در یک چشم بر هم زدن باز کرد! حالا مسیر بازه."
                } else {
                    "فوق‌العاده‌ست حسام! خطوط فیروزه‌ای هم‌راستا شدن و دروازه سنگی کنار رفت."
                }
            )
        )

        repository.recordGateUnlockIdempotent(
            levelId = currentGame.level.id,
            gatePos = gatePos,
            activeRunToSave = toSavedRunEntity(updatedGame)
        )

        if (activeRunId.get() != capturedRun) return
        _uiState.update { state ->
            state.copy(
                activeModal = ActiveModal.None,
                activeGame = updatedGame
            )
        }
        schedulePopupCleanup(setOf(popup.id), capturedRun)
    }

    private suspend fun handleLevelVictoryLocked(game: ActiveGameState, capturedRun: Long) {
        soundSynth.playVictoryFanfare()
        val stars = TempleEconomyPolicy.computeStars(
            level = game.level,
            torchesRemaining = game.currentTorches,
            trapsTriggeredInRun = game.trapsTriggeredInRun
        )
        val nextLoreId = "lore_${game.level.id + 1}"
        val newlyUnlockedLore = if (nextLoreId !in _uiState.value.discoveredLoreIds) {
            TempleContentCatalog.lorePages.find { it.id == nextLoreId }?.title
        } else null

        val result = repository.recordLevelVictory(
            levelId = game.level.id,
            starsEarned = stars,
            torchesRemaining = game.currentTorches,
            trapsTriggered = game.trapsTriggeredInRun
        )

        delay(320)
        if (activeRunId.get() != capturedRun) return

        _uiState.update {
            it.copy(
                hasSavedActiveRun = false,
                savedActiveRunLevelId = null,
                activeModal = ActiveModal.Victory(
                    levelId = game.level.id,
                    levelTitle = game.level.title,
                    relicName = game.level.relicName,
                    stars = stars,
                    coinsEarned = result.completionCoins + game.runCoinsEarned,
                    gemsEarned = result.completionGems + game.runGemsEarned,
                    torchesRemaining = game.currentTorches,
                    unlockedLoreTitle = newlyUnlockedLore
                )
            )
        }
    }

    // --- BACKPACK TOOLS (SERIALIZED, PATHFINDER-BACKED & TRANSACTION-SAFE) ---

    fun useLightCompass() {
        runSerializedAction {
            val capturedRun = activeRunId.get()
            val game = _uiState.value.activeGame ?: return@runSerializedAction
            val searchResult = TemplePathfinder.findOptimalRoute(game)
            if (searchResult.path.isEmpty()) {
                soundSynth.playButtonClick()
                showBanner("در حال حاضر مسیر قابل دسترسی یافت نشد!")
                return@runSerializedAction
            }

            val chargedCost = repository.runAtomicProfileTransaction { profile ->
                val cost = TempleEconomyPolicy.computeCompassCost(profile.toolUpgradeLevel)
                if (profile.coins < cost) {
                    null to (-cost)
                } else {
                    profile.copy(
                        coins = profile.coins - cost,
                        totalToolsUsed = profile.totalToolsUsed + 1
                    ) to cost
                }
            }

            if (chargedCost < 0) {
                soundSynth.playButtonClick()
                showBanner("سکه کافی ندارید! (${(-chargedCost).toPersianDigits()} سکه نیاز است)")
                return@runSerializedAction
            }

            if (activeRunId.get() != capturedRun) return@runSerializedAction

            soundSynth.playToolUse()
            val dialogueMessage = when {
                searchResult.leadsToLockedGate && searchResult.trapsOnPath.isNotEmpty() ->
                    "قطب‌نمای نور امن‌ترین مسیر تا کنار دروازه کتیبه‌ای را روشن کرد و تله روی همین مسیر را آشکار ساخت؛ ابتدا قفل دروازه را باز کن!"
                searchResult.leadsToLockedGate ->
                    "قطب‌نمای نور مسیر امن بدون تله تا کنار دروازه کتیبه‌ای را روشن کرد! ابتدا قفل دروازه را باز کن تا راه امن محراب گشوده شود."
                searchResult.trapsOnPath.isNotEmpty() ->
                    "قطب‌نمای نور کم‌هزینه‌ترین مسیر تا محراب را نشان داد و تلهٔ موجود روی همین مسیر را آشکار ساخت؛ با احتیاط عبور کن!"
                else ->
                    "قطب‌نمای نور امن‌ترین مسیر بدون تله تا محراب را روشن کرد! رد نور فیروزه‌ای را دنبال کن."
            }

            _uiState.update { curr ->
                curr.copy(
                    activeGame = curr.activeGame?.copy(
                        compassPath = searchResult.path,
                        revealedTraps = curr.activeGame.revealedTraps + searchResult.trapsOnPath,
                        dialogue = DialogueState(
                            speaker = Speaker.MAHNOUSH,
                            speakerName = "مهنوش",
                            message = dialogueMessage
                        )
                    )
                )
            }
        }
    }

    fun useHourglassUndo() {
        runSerializedAction {
            val capturedRun = activeRunId.get()
            val game = _uiState.value.activeGame ?: return@runSerializedAction
            val lastSnapshot = game.moveHistory.lastOrNull()
            if (lastSnapshot == null) {
                soundSynth.playButtonClick()
                showBanner("حرکتی برای بازگردانی وجود ندارد!")
                return@runSerializedAction
            }

            val openedChestInStep = lastSnapshot.openedChestPosInStep
                ?: (game.openedChests - lastSnapshot.openedChests).firstOrNull()
            val usedShrineInStep = lastSnapshot.usedShrinePosInStep
                ?: (game.usedShrines - lastSnapshot.usedShrines).firstOrNull()

            val restoredOpenedChests = if (openedChestInStep != null) {
                // Keep chest marked opened so Undo can never re-open the same chest repeatedly
                game.openedChests
            } else {
                lastSnapshot.openedChests
            }

            val revertedGame = game.copy(
                hesamPos = lastSnapshot.hesamPos,
                currentTorches = lastSnapshot.torches,
                movesCount = lastSnapshot.movesCount,
                trapsTriggeredInRun = lastSnapshot.trapsTriggeredInRun,
                revealedTraps = game.revealedTraps,
                triggeredTraps = lastSnapshot.triggeredTraps,
                openedChests = restoredOpenedChests,
                usedShrines = lastSnapshot.usedShrines,
                runCoinsEarned = lastSnapshot.runCoinsEarned,
                runGemsEarned = lastSnapshot.runGemsEarned,
                compassPath = emptyList(),
                moveHistory = game.moveHistory.dropLast(1)
            )

            val chargedCost = repository.runAtomicProfileTransaction { profile ->
                val cost = TempleEconomyPolicy.computeHourglassCost(profile.toolUpgradeLevel)
                if (profile.coins < cost) {
                    return@runAtomicProfileTransaction null to (-cost)
                }

                val coinsAfterTool = (profile.coins - cost).coerceAtLeast(0)
                val revertedCoins = (coinsAfterTool - lastSnapshot.stepCoinsAwarded).coerceAtLeast(0)
                val revertedGems = (profile.gems - lastSnapshot.stepGemsAwarded).coerceAtLeast(0)

                val updatedProfile = profile.copy(
                    coins = revertedCoins,
                    gems = revertedGems,
                    totalToolsUsed = profile.totalToolsUsed + 1,
                    totalStepsTaken = (profile.totalStepsTaken - 1).coerceAtLeast(0),
                    totalChestsOpened = if (openedChestInStep != null && lastSnapshot.chestWasFirstDiscoveryInStep) {
                        (profile.totalChestsOpened - 1).coerceAtLeast(0)
                    } else {
                        profile.totalChestsOpened
                    },
                    totalShrinesUsed = if (usedShrineInStep != null) {
                        (profile.totalShrinesUsed - 1).coerceAtLeast(0)
                    } else {
                        profile.totalShrinesUsed
                    }
                )
                updatedProfile to cost
            }

            if (chargedCost < 0) {
                soundSynth.playButtonClick()
                showBanner("سکه کافی ندارید! (${(-chargedCost).toPersianDigits()} سکه نیاز است)")
                return@runSerializedAction
            }

            if (activeRunId.get() != capturedRun) return@runSerializedAction

            repository.saveActiveRun(toSavedRunEntity(revertedGame))
            soundSynth.playToolUse()
            val popup = FloatingPopup(
                id = popupIdSeq++,
                pos = lastSnapshot.hesamPos,
                text = "بازگشت زمان!",
                isTurquoise = true
            )

            _uiState.update { curr ->
                curr.copy(
                    activeGame = revertedGame.copy(
                        floatingPopups = revertedGame.floatingPopups + popup,
                        dialogue = DialogueState(
                            speaker = Speaker.MAHNOUSH,
                            speakerName = "مهنوش",
                            message = if (openedChestInStep != null) {
                                "ساعت شنی زمان رو به عقب برگردوند و مشعلت حفظ شد؛ غنیمت حرکتِ لغوشده هم بازگردانی شد."
                            } else {
                                "ساعت شنی زمان رو به عقب برگردوند و مشعلت حفظ شد. حالا مسیر هوشمندانه‌تری انتخاب کن!"
                            }
                        )
                    )
                )
            }
            schedulePopupCleanup(setOf(popup.id), capturedRun)
        }
    }

    fun useMasterKey(explicitGatePos: GridPos? = null) {
        runSerializedAction {
            val capturedRun = activeRunId.get()
            val state = _uiState.value
            val game = state.activeGame ?: return@runSerializedAction

            // Strict priority: explicit gate -> active Rune Dial modal -> adjacent locked gate to Hesam.
            val gatePos = explicitGatePos
                ?: (state.activeModal as? ActiveModal.RuneDial)?.state?.gatePos
                ?: TemplePathfinder.findAdjacentLockedGate(game.hesamPos, game.level, game.unlockedGates)

            if (gatePos == null || gatePos in game.unlockedGates) {
                soundSynth.playButtonClick()
                showBanner("برای استفاده از شاه‌کلید، ابتدا کنار یک دروازه قفل‌شده قرار بگیرید!")
                return@runSerializedAction
            }

            val gemCost = TempleEconomyPolicy.MASTER_KEY_GEM_COST
            val paid = repository.runAtomicProfileTransaction { profile ->
                when {
                    profile.masterKeyCharges > 0 -> {
                        profile.copy(
                            masterKeyCharges = (profile.masterKeyCharges - 1).coerceAtLeast(0),
                            totalToolsUsed = profile.totalToolsUsed + 1
                        ) to true
                    }
                    profile.gems >= gemCost -> {
                        profile.copy(
                            gems = (profile.gems - gemCost).coerceAtLeast(0),
                            totalToolsUsed = profile.totalToolsUsed + 1
                        ) to true
                    }
                    else -> null to false
                }
            }

            if (!paid) {
                soundSynth.playButtonClick()
                showBanner("یاقوت کافی نیست! (${gemCost.toPersianDigits()} یاقوت یا شاه‌کلید نیاز است)")
                _uiState.update { it.copy(activeModal = ActiveModal.TempleStore(StoreTab.GEM_CHESTS)) }
                return@runSerializedAction
            }

            soundSynth.playRuneAligned()
            unlockRuneGateLocked(gatePos, usedMasterKey = true, capturedRun = capturedRun)
        }
    }

    // --- GUARDIAN RESCUE ---

    fun rescueWithGems() {
        runSerializedAction {
            val capturedRun = activeRunId.get()
            val game = _uiState.value.activeGame ?: return@runSerializedAction
            val paid = repository.runAtomicProfileTransaction { profile ->
                if (profile.gems < TempleEconomyPolicy.GUARDIAN_RESCUE_GEM_COST) {
                    null to false
                } else {
                    profile.copy(
                        gems = (profile.gems - TempleEconomyPolicy.GUARDIAN_RESCUE_GEM_COST).coerceAtLeast(0)
                    ) to true
                }
            }
            if (!paid) {
                soundSynth.playButtonClick()
                showBanner("یاقوت فیروزه‌ای کافی ندارید! از فروشگاه تهیه کنید.")
                _uiState.update { it.copy(activeModal = ActiveModal.TempleStore(StoreTab.GEM_CHESTS)) }
                return@runSerializedAction
            }

            if (activeRunId.get() != capturedRun) return@runSerializedAction
            soundSynth.playShrineRestore()
            val restored = (game.currentTorches + TempleEconomyPolicy.GUARDIAN_RESCUE_TORCHES)
                .coerceAtMost(game.maxTorches)
            val updatedGame = game.copy(
                currentTorches = restored,
                dialogue = DialogueState(
                    speaker = Speaker.GUARDIAN,
                    speakerName = "نگهبان معبد",
                    message = "نور یاقوت شعله مشعلت را زنده کرد. ۵ مشعل دیگر در اختیار داری؛ این بار خردمندانه گام بردار!"
                )
            )
            repository.saveActiveRun(toSavedRunEntity(updatedGame))
            _uiState.update {
                it.copy(
                    activeModal = ActiveModal.None,
                    activeGame = updatedGame
                )
            }
        }
    }

    fun restartActiveLevel() {
        runSerializedAction {
            soundSynth.playButtonClick()
            val levelId = _uiState.value.activeGame?.level?.id ?: 1
            startLevelLocked(levelId)
        }
    }

    // --- EXPLORER JOURNAL ACHIEVEMENT CLAIM ---

    fun claimAchievementReward(item: AchievementUiItem) {
        if (!item.isUnlocked || item.isClaimed) return
        runSerializedAction {
            val claimed = repository.claimAchievement(
                achievementId = item.definition.id,
                coinReward = item.definition.coinReward,
                gemReward = item.definition.gemReward
            )
            if (claimed) {
                soundSynth.playCoinPickup()
                showBanner(
                    "جایزه «${item.definition.title}» دریافت شد: +${item.definition.coinReward.toPersianDigits()} سکه و +${item.definition.gemReward.toPersianDigits()} یاقوت!"
                )
            }
        }
    }

    // --- TEMPLE STORE & BAZAAR DEMO CHECKOUT ---

    fun requestDemoCheckout(productId: String, title: String, description: String, tomanPrice: Int) {
        if (_uiState.value.isTransactionBusy) return
        soundSynth.playButtonClick()
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.DemoCheckout(
                    title = title,
                    description = description,
                    tomanPrice = tomanPrice,
                    productId = productId
                )
            )
        }
    }

    fun confirmDemoCheckout() {
        runSerializedAction {
            val checkout = _uiState.value.activeModal as? ActiveModal.DemoCheckout ?: return@runSerializedAction
            var bannerMessage: String? = null
            var targetTab = StoreTab.GEM_CHESTS

            when (checkout.productId) {
                "starter_pack" -> {
                    targetTab = StoreTab.SPECIAL_BUNDLES
                    val granted = repository.runAtomicProfileTransaction { profile ->
                        if (profile.starterPackPurchased) {
                            null to false
                        } else {
                            profile.copy(
                                starterPackPurchased = true,
                                gems = profile.gems + 80,
                                coins = profile.coins + 400,
                                masterKeyCharges = profile.masterKeyCharges + 2
                            ) to true
                        }
                    }
                    if (granted) {
                        soundSynth.playVictoryFanfare()
                        bannerMessage = "خرید آزمایشی موفق: بسته شروع کاوشگر فعال شد! (+۸۰ یاقوت، +۴۰۰ سکه، ۲ شاه‌کلید)"
                    }
                }

                "explorer_pass_premium" -> {
                    targetTab = StoreTab.SPECIAL_BUNDLES
                    val granted = repository.runAtomicProfileTransaction { profile ->
                        if (profile.explorerPassPremium) {
                            null to false
                        } else {
                            profile.copy(explorerPassPremium = true) to true
                        }
                    }
                    if (granted) {
                        soundSynth.playVictoryFanfare()
                        bannerMessage = "خرید آزمایشی موفق: گذرنامه ویژه کاوشگر فعال شد!"
                    }
                }

                else -> {
                    val pack = TempleContentCatalog.gemChestPacks.find { it.id == checkout.productId }
                    if (pack != null) {
                        val totalGems = pack.gemsAmount + pack.bonusGems
                        repository.updateProfile { it.copy(gems = it.gems + totalGems) }
                        soundSynth.playVictoryFanfare()
                        bannerMessage = "خرید آزمایشی موفق: +${totalGems.toPersianDigits()} یاقوت فیروزه‌ای اضافه شد!"
                    }
                }
            }

            _uiState.update { it.copy(activeModal = ActiveModal.TempleStore(targetTab)) }
            if (bannerMessage != null) {
                showBanner(bannerMessage)
            }
        }
    }

    fun claimExplorerPassTier(tier: ExplorerPassTier, isPremiumTrack: Boolean) {
        runSerializedAction {
            val state = _uiState.value
            if (state.totalStarsEarned < tier.requiredStars) return@runSerializedAction

            if (isPremiumTrack && !state.profile.explorerPassPremium) {
                _uiState.update {
                    it.copy(
                        activeModal = ActiveModal.DemoCheckout(
                            title = "گذرنامه ویژه کاوشگر",
                            description = "بازگشایی کامل جوایز طلایی شامل یاقوت فیروزه‌ای، سکه باستانی و شاه‌کلید در تمام سطوح.",
                            tomanPrice = 49_000,
                            productId = "explorer_pass_premium"
                        )
                    )
                }
                return@runSerializedAction
            }

            val claimed = repository.runAtomicProfileTransaction { profile ->
                if (isPremiumTrack && !profile.explorerPassPremium) {
                    return@runAtomicProfileTransaction null to false
                }
                val claimedCsv = if (isPremiumTrack) {
                    profile.claimedPremiumPassTiers
                } else {
                    profile.claimedFreePassTiers
                }
                val claimedSet = claimedCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
                if (tier.tier.toString() in claimedSet) {
                    return@runAtomicProfileTransaction null to false
                }
                claimedSet.add(tier.tier.toString())

                val updated = if (isPremiumTrack) {
                    profile.copy(
                        coins = profile.coins + tier.premiumCoins,
                        gems = profile.gems + tier.premiumGems,
                        masterKeyCharges = profile.masterKeyCharges + tier.premiumKeys,
                        claimedPremiumPassTiers = claimedSet.joinToString(",")
                    )
                } else {
                    profile.copy(
                        coins = profile.coins + tier.freeCoins,
                        gems = profile.gems + tier.freeGems,
                        claimedFreePassTiers = claimedSet.joinToString(",")
                    )
                }
                updated to true
            }

            if (claimed) {
                soundSynth.playCoinPickup()
                showBanner("جایزه سطح ${tier.tier.toPersianDigits()} گذرنامه کاوشگر دریافت شد!")
            }
        }
    }

    fun purchasePermanentUpgrade(upgradeType: String) {
        runSerializedAction {
            when (upgradeType) {
                "torch" -> {
                    val result = repository.runAtomicProfileTransaction { profile ->
                        if (profile.torchUpgradeLevel >= 4) return@runAtomicProfileTransaction null to 0
                        val cost = TempleEconomyPolicy.torchUpgradeCostCoins(profile.torchUpgradeLevel)
                        if (profile.coins < cost) return@runAtomicProfileTransaction null to -cost
                        profile.copy(
                            coins = profile.coins - cost,
                            torchUpgradeLevel = profile.torchUpgradeLevel + 1
                        ) to cost
                    }
                    when {
                        result > 0 -> {
                            soundSynth.playShrineRestore()
                            showBanner("ظرفیت مشعل +۵ واحد ارتقا یافت!")
                        }
                        result < 0 -> {
                            soundSynth.playButtonClick()
                            showBanner("سکه کافی ندارید! (${(-result).toPersianDigits()} سکه)")
                        }
                    }
                }

                "chest" -> {
                    val result = repository.runAtomicProfileTransaction { profile ->
                        if (profile.chestUpgradeLevel >= 4) return@runAtomicProfileTransaction null to 0
                        val cost = TempleEconomyPolicy.chestUpgradeCostCoins(profile.chestUpgradeLevel)
                        if (profile.coins < cost) return@runAtomicProfileTransaction null to -cost
                        profile.copy(
                            coins = profile.coins - cost,
                            chestUpgradeLevel = profile.chestUpgradeLevel + 1
                        ) to cost
                    }
                    when {
                        result > 0 -> {
                            soundSynth.playCoinPickup()
                            showBanner("پاداش صندوقچه‌ها +۱۵٪ افزایش یافت!")
                        }
                        result < 0 -> {
                            soundSynth.playButtonClick()
                            showBanner("سکه کافی ندارید! (${(-result).toPersianDigits()} سکه)")
                        }
                    }
                }

                "tools" -> {
                    val result = repository.runAtomicProfileTransaction { profile ->
                        if (profile.toolUpgradeLevel >= 3) return@runAtomicProfileTransaction null to 0
                        val gemCost = TempleEconomyPolicy.toolUpgradeCostGems(profile.toolUpgradeLevel)
                        if (profile.gems < gemCost) return@runAtomicProfileTransaction null to -gemCost
                        profile.copy(
                            gems = profile.gems - gemCost,
                            toolUpgradeLevel = profile.toolUpgradeLevel + 1,
                            masterKeyCharges = profile.masterKeyCharges + 1
                        ) to gemCost
                    }
                    when {
                        result > 0 -> {
                            soundSynth.playRuneAligned()
                            showBanner("کوله‌پشتی ارتقا یافت: تخفیف ۱۵٪ ابزارها + ۱ شاه‌کلید هدیه!")
                        }
                        result < 0 -> {
                            soundSynth.playButtonClick()
                            showBanner("یاقوت کافی ندارید! (${(-result).toPersianDigits()} یاقوت)")
                        }
                    }
                }
            }
        }
    }

    private fun toSavedRunEntity(game: ActiveGameState): SavedActiveRunEntity {
        return SavedActiveRunEntity(
            id = 1,
            levelId = game.level.id,
            hesamRow = game.hesamPos.row,
            hesamCol = game.hesamPos.col,
            currentTorches = game.currentTorches,
            maxTorches = game.maxTorches,
            movesCount = game.movesCount,
            trapsTriggeredInRun = game.trapsTriggeredInRun,
            runCoinsEarned = game.runCoinsEarned,
            runGemsEarned = game.runGemsEarned,
            openedChestsCsv = encodePositionsCsv(game.openedChests),
            usedShrinesCsv = encodePositionsCsv(game.usedShrines),
            revealedTrapsCsv = encodePositionsCsv(game.revealedTraps),
            triggeredTrapsCsv = encodePositionsCsv(game.triggeredTraps),
            unlockedGatesCsv = encodePositionsCsv(game.unlockedGates)
        )
    }

    private fun encodePositionsCsv(set: Set<GridPos>): String {
        return set.joinToString(";") { "${it.row},${it.col}" }
    }

    private fun parsePositionsCsv(csv: String): Set<GridPos> {
        if (csv.isBlank()) return emptySet()
        return csv.split(";").mapNotNull { entry ->
            val parts = entry.split(",")
            if (parts.size == 2) {
                val r = parts[0].toIntOrNull()
                val c = parts[1].toIntOrNull()
                if (r != null && c != null) GridPos(r, c) else null
            } else null
        }.toSet()
    }

    private data class Quadruple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
