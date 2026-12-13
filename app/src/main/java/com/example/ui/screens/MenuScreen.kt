package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ActiveModal
import com.example.game.JournalTab
import com.example.game.StoreTab
import com.example.game.TempleContentCatalog
import com.example.game.TempleUiState
import com.example.ui.components.ResourcePill
import com.example.ui.components.StoneButtonVariant
import com.example.ui.components.StoneGoldButton
import com.example.ui.components.TempleAtmosphereLayer
import com.example.ui.theme.AncientGold
import com.example.ui.theme.BrightAmberGold
import com.example.ui.theme.MysticCyanBright
import com.example.ui.theme.MysticTurquoise
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.TempleObsidian
import com.example.ui.theme.TempleStoneMid
import com.example.ui.theme.TorchFlameGold
import com.example.ui.theme.TrapCrimson
import com.example.util.formatPersianNumber
import com.example.util.toPersianDigits

@Composable
fun MenuScreen(
    uiState: TempleUiState,
    onContinuePlay: () -> Unit,
    onOpenChapterMap: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenJournal: () -> Unit,
    onToggleMute: () -> Unit
) {
    val targetLevelId = if (uiState.hasSavedActiveRun && uiState.savedActiveRunLevelId != null) {
        uiState.savedActiveRunLevelId
    } else {
        uiState.profile.activeLevelId
    }
    val activeChapter = TempleContentCatalog.levels.find { it.id == targetLevelId }
        ?: TempleContentCatalog.levels.first()

    val glowTransition = rememberInfiniteTransition(label = "title_glow")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TempleObsidian)
    ) {
        // Illustrated subterranean temple backdrop featuring Hesam & Mahnoush
        Image(
            painter = painterResource(id = R.drawable.img_temple_backdrop_1797115284905),
            contentDescription = stringResource(id = R.string.cd_temple_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric top and bottom gradient vignettes for crisp Persian contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to TempleObsidian.copy(alpha = 0.88f),
                            0.26f to TempleObsidian.copy(alpha = 0.32f),
                            0.55f to Color.Transparent,
                            0.74f to TempleObsidian.copy(alpha = 0.78f),
                            1.0f to TempleObsidian.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        // Animated light shafts and drifting dust motes
        TempleAtmosphereLayer(
            showLightShafts = true,
            moteCount = 24
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: In RTL, first item is top-right (Treasury), last item is top-left (Audio Mute toggle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ResourcePill(
                        icon = Icons.Filled.MonetizationOn,
                        valueText = uiState.profile.coins.formatPersianNumber(),
                        iconTint = TorchFlameGold,
                        borderColor = AncientGold
                    )
                    ResourcePill(
                        icon = Icons.Filled.Diamond,
                        valueText = uiState.profile.gems.formatPersianNumber(),
                        iconTint = MysticTurquoise,
                        borderColor = MysticTurquoise
                    )
                    ResourcePill(
                        icon = Icons.Filled.Star,
                        valueText = "${uiState.totalStarsEarned.toPersianDigits()}/۱۵",
                        iconTint = BrightAmberGold,
                        borderColor = BrightAmberGold
                    )
                }

                // Top-left Mute/Unmute Toggle
                AudioMuteButton(
                    isMuted = uiState.profile.soundMuted,
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("audio_mute_button")
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Engraved Persian Title Crest
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                TempleObsidian.copy(alpha = 0.72f),
                                TempleStoneMid.copy(alpha = 0.45f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                AncientGold.copy(alpha = 0.8f * glowAlpha),
                                MysticTurquoise.copy(alpha = 0.7f * glowAlpha),
                                AncientGold.copy(alpha = 0.8f * glowAlpha),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MysticTurquoise.copy(alpha = glowAlpha),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "معمای باستان‌شناسی و مدیریت مشعل",
                        style = MaterialTheme.typography.labelMedium,
                        color = MysticCyanBright
                    )
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MysticTurquoise.copy(alpha = glowAlpha),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.displayMedium,
                    color = ParchmentInk,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "با همراهی حسام و دکتر مهنوش در اعماق معبد",
                    style = MaterialTheme.typography.bodySmall,
                    color = SandstoneMuted,
                    textAlign = TextAlign.Center
                )
            }

            // Generous middle breathing room to showcase Hesam & Mahnoush artwork in the ruins
            Spacer(modifier = Modifier.weight(1f))

            // Primary & Secondary Sculpted 3D Action Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Primary Play Button
                StoneGoldButton(
                    onClick = onContinuePlay,
                    enabled = !uiState.isTransactionBusy,
                    variant = StoneButtonVariant.Gold,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("play_continue_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = TempleObsidian,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = if (uiState.hasSavedActiveRun) {
                                "ادامه مرحله ذخیره‌شده"
                            } else {
                                stringResource(id = R.string.menu_play_continue)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TempleObsidian,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "فصل ${activeChapter.id.toPersianDigits()} • ${activeChapter.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TempleObsidian.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Secondary Row: Chapter Map + Temple Store
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StoneGoldButton(
                        onClick = onOpenChapterMap,
                        enabled = !uiState.isTransactionBusy,
                        variant = StoneButtonVariant.Stone,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chapter_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = null,
                            tint = AncientGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.menu_chapter_map),
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentInk
                        )
                    }

                    StoneGoldButton(
                        onClick = onOpenStore,
                        enabled = !uiState.isTransactionBusy,
                        variant = StoneButtonVariant.Stone,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("temple_store_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = MysticTurquoise,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.menu_temple_store),
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentInk
                        )
                    }
                }

                // Immersive Explorer Journal Button with unclaimed achievement badge
                Box(modifier = Modifier.fillMaxWidth()) {
                    StoneGoldButton(
                        onClick = onOpenJournal,
                        enabled = !uiState.isTransactionBusy,
                        variant = StoneButtonVariant.Stone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explorer_journal_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = TorchFlameGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.menu_explorer_journal),
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentInk
                        )
                        if (uiState.unclaimedAchievementsCount > 0) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(TrapCrimson)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${uiState.unclaimedAchievementsCount.toPersianDigits()} جایزه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentInk,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioMuteButton(
    isMuted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(TempleStoneMid.copy(alpha = 0.92f))
            .border(
                width = 1.4.dp,
                color = if (isMuted) SandstoneMuted.copy(alpha = 0.5f) else MysticTurquoise,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = stringResource(
                id = if (isMuted) R.string.cd_sound_off else R.string.cd_sound_on
            ),
            tint = if (isMuted) SandstoneMuted else MysticTurquoise,
            modifier = Modifier.size(22.dp)
        )
    }
}
