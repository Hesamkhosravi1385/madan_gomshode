package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.ActiveModal
import com.example.game.AppScreen
import com.example.game.JournalTab
import com.example.game.StoreTab
import com.example.game.TempleViewModel
import com.example.ui.modals.ChapterMapModal
import com.example.ui.modals.DemoCheckoutDialog
import com.example.ui.modals.ExplorerJournalModal
import com.example.ui.modals.FontAuditModal
import com.example.ui.modals.GuardianRescueModal
import com.example.ui.modals.RuneDialModal
import com.example.ui.modals.TempleStoreModal
import com.example.ui.modals.VictoryModal
import com.example.ui.screens.GameScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.theme.ForgottenTempleTheme
import com.example.ui.theme.MysticCyanBright
import com.example.ui.theme.MysticTurquoise
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.TempleObsidian

class MainActivity : ComponentActivity() {

    private val viewModel: TempleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ForgottenTempleTheme {
                ForgottenTempleRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ForgottenTempleRoot(viewModel: TempleViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = uiState.currentScreen,
            label = "screen_crossfade"
        ) { screen ->
            when (screen) {
                AppScreen.MENU -> MenuScreen(
                    uiState = uiState,
                    onContinuePlay = viewModel::startContinueExpedition,
                    onOpenChapterMap = { viewModel.openModal(ActiveModal.ChapterMap) },
                    onOpenStore = { viewModel.openModal(ActiveModal.TempleStore(StoreTab.SPECIAL_BUNDLES)) },
                    onOpenJournal = { viewModel.openModal(ActiveModal.ExplorerJournal(JournalTab.LORE_PAGES)) },
                    onToggleMute = viewModel::toggleSoundMute
                )

                AppScreen.GAME -> GameScreen(
                    uiState = uiState,
                    onTileTapped = viewModel::onTileTapped,
                    onSwipeDirection = viewModel::onSwipeDirection,
                    onUseCompass = viewModel::useLightCompass,
                    onUseHourglass = viewModel::useHourglassUndo,
                    onUseMasterKey = { viewModel.useMasterKey(null) },
                    onOpenStore = { viewModel.openModal(ActiveModal.TempleStore(StoreTab.SPECIAL_BUNDLES)) },
                    onOpenJournal = { viewModel.openModal(ActiveModal.ExplorerJournal(JournalTab.LORE_PAGES)) },
                    onRestartLevel = viewModel::restartActiveLevel,
                    onBackToMenu = viewModel::returnToMenu,
                    onToggleMute = viewModel::toggleSoundMute
                )
            }
        }

        // Active Modals
        when (val modal = uiState.activeModal) {
            ActiveModal.None -> Unit

            is ActiveModal.RuneDial -> RuneDialModal(
                state = modal.state,
                freeMasterKeys = uiState.profile.masterKeyCharges,
                masterKeyGemCost = uiState.masterKeyCostGems,
                isBusy = uiState.isTransactionBusy,
                onRotateRing = viewModel::rotateRuneRing,
                onUseMasterKey = { viewModel.useMasterKey(modal.state.gatePos) },
                onDismiss = viewModel::closeModal
            )

            ActiveModal.GuardianRescue -> GuardianRescueModal(
                gemsAvailable = uiState.profile.gems,
                isBusy = uiState.isTransactionBusy,
                onRescueWithGems = viewModel::rescueWithGems,
                onRestart = viewModel::restartActiveLevel
            )

            is ActiveModal.Victory -> VictoryModal(
                victory = modal,
                isBusy = uiState.isTransactionBusy,
                onNextLevel = { viewModel.startLevel((modal.levelId + 1).coerceAtMost(5)) },
                onReplayLevel = { viewModel.startLevel(modal.levelId) },
                onOpenJournal = { viewModel.openModal(ActiveModal.ExplorerJournal(JournalTab.LORE_PAGES)) },
                onBackToMenu = viewModel::returnToMenu
            )

            is ActiveModal.TempleStore -> TempleStoreModal(
                uiState = uiState,
                initialTab = modal.tab,
                onRequestCheckout = viewModel::requestDemoCheckout,
                onClaimPassTier = viewModel::claimExplorerPassTier,
                onPurchaseUpgrade = viewModel::purchasePermanentUpgrade,
                onTabSound = viewModel::playClickSound,
                onDismiss = viewModel::closeModal
            )

            ActiveModal.ChapterMap -> ChapterMapModal(
                uiState = uiState,
                isBusy = uiState.isTransactionBusy,
                onSelectLevel = viewModel::startLevel,
                onDismiss = viewModel::closeModal
            )

            is ActiveModal.ExplorerJournal -> ExplorerJournalModal(
                uiState = uiState,
                initialTab = modal.tab,
                onClaimAchievement = viewModel::claimAchievementReward,
                onOpenFontAudit = { viewModel.openModal(ActiveModal.FontAudit) },
                onTabSound = viewModel::playClickSound,
                onDismiss = viewModel::closeModal
            )

            is ActiveModal.DemoCheckout -> DemoCheckoutDialog(
                checkout = modal,
                isBusy = uiState.isTransactionBusy,
                onConfirm = viewModel::confirmDemoCheckout,
                onDismiss = { viewModel.openModal(ActiveModal.TempleStore(StoreTab.GEM_CHESTS)) }
            )

            ActiveModal.FontAudit -> FontAuditModal(
                onDismiss = viewModel::closeModal
            )
        }

        // Floating Persian Notification Banner
        AnimatedVisibility(
            visible = uiState.statusBanner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            val text = uiState.statusBanner.orEmpty()
            Box(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TempleObsidian.copy(alpha = 0.95f))
                    .border(1.4.dp, MysticTurquoise, RoundedCornerShape(14.dp))
                    .clickable(onClick = viewModel::clearBanner)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = MysticCyanBright,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
