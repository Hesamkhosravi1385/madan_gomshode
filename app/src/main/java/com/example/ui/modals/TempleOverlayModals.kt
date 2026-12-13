package com.example.ui.modals

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.ActiveModal
import com.example.game.TempleContentCatalog
import com.example.game.TempleUiState
import com.example.ui.components.CarvedStoneCard
import com.example.ui.components.StoneButtonVariant
import com.example.ui.components.StoneGoldButton
import com.example.ui.theme.AncientGold
import com.example.ui.theme.BrightAmberGold
import com.example.ui.theme.MysticCyanBright
import com.example.ui.theme.MysticTealDeep
import com.example.ui.theme.MysticTurquoise
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.ShrineEmerald
import com.example.ui.theme.TempleObsidian
import com.example.ui.theme.TempleStoneBorder
import com.example.ui.theme.TempleStoneDark
import com.example.ui.theme.TempleStoneElevated
import com.example.ui.theme.TempleStoneMid
import com.example.ui.theme.TorchEmberOrange
import com.example.ui.theme.TorchFlameGold
import com.example.ui.theme.TrapCrimson
import com.example.util.formatPersianNumber
import com.example.util.toPersianDigits
import kotlinx.coroutines.delay

@Composable
fun ChapterMapModal(
    uiState: TempleUiState,
    isBusy: Boolean,
    onSelectLevel: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CarvedStoneCard(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 22.dp)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .fillMaxHeight(0.84f),
            borderColor = AncientGold.copy(alpha = 0.85f),
            containerColor = TempleStoneDark.copy(alpha = 0.98f),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = null,
                        tint = TorchFlameGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "نقشه فصل‌های معبد",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ParchmentInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "۵ تالار باستانی • ${uiState.totalStarsEarned.toPersianDigits()} از ۱۵ ستاره",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandstoneMuted
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TempleStoneMid)
                        .border(1.dp, TempleStoneBorder, CircleShape)
                        .clickable(enabled = !isBusy, onClick = onDismiss)
                        .testTag("close_map_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "بستن نقشه",
                        tint = SandstoneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(TempleContentCatalog.levels, key = { it.id }) { level ->
                    val progress = uiState.levelsProgress[level.id]
                    val unlocked = progress?.isUnlocked ?: (level.id == 1)
                    val stars = progress?.bestStars ?: 0
                    val completed = progress?.isCompleted ?: false

                    CarvedStoneCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = when {
                            completed -> ShrineEmerald.copy(alpha = 0.65f)
                            unlocked -> AncientGold.copy(alpha = 0.75f)
                            else -> TempleStoneBorder.copy(alpha = 0.4f)
                        },
                        containerColor = if (unlocked) TempleStoneMid else TempleObsidian.copy(alpha = 0.7f),
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${level.id.toPersianDigits()}. ${level.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (unlocked) ParchmentInk else SandstoneMuted,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(TempleStoneElevated)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${level.rows.toPersianDigits()}×${level.cols.toPersianDigits()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MysticCyanBright
                                        )
                                    }
                                }
                                Text(
                                    text = "${level.subtitle} • یادگار: ${level.relicName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandstoneMuted
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (s in 1..3) {
                                        Icon(
                                            imageVector = if (s <= stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                            contentDescription = null,
                                            tint = if (s <= stars) BrightAmberGold else SandstoneMuted.copy(alpha = 0.45f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (unlocked) {
                                StoneGoldButton(
                                    onClick = { onSelectLevel(level.id) },
                                    enabled = !isBusy,
                                    variant = if (completed) StoneButtonVariant.Stone else StoneButtonVariant.Gold,
                                    cornerRadius = 12.dp,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("select_level_${level.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = if (completed) TorchFlameGold else TempleObsidian,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (completed) "تکرار" else "شروع",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (completed) ParchmentInk else TempleObsidian,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "قفل شده",
                                    tint = SandstoneMuted,
                                    modifier = Modifier.size(24.dp)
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
fun GuardianRescueModal(
    gemsAvailable: Int,
    isBusy: Boolean,
    onRescueWithGems: () -> Unit,
    onRestart: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        CarvedStoneCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = TrapCrimson.copy(alpha = 0.85f),
            containerColor = TempleStoneDark.copy(alpha = 0.98f),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_portrait_guardian_1797115284996),
                    contentDescription = stringResource(id = R.string.cd_guardian_portrait),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, MysticTurquoise, CircleShape)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "مشعل‌ها خاموش شدند!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TrapCrimson,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "«نگهبان: مشعل‌ها خاموش شدند... آیا با یاقوت راه را روشن می‌کنی؟»",
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = ParchmentInk,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "موجودی یاقوت شما: ${gemsAvailable.formatPersianNumber()} یاقوت فیروزه‌ای",
                    style = MaterialTheme.typography.labelMedium,
                    color = MysticCyanBright
                )

                Spacer(modifier = Modifier.height(16.dp))

                StoneGoldButton(
                    onClick = onRescueWithGems,
                    enabled = !isBusy,
                    variant = StoneButtonVariant.Turquoise,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rescue_with_gems_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = TempleObsidian,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+۵ مشعل اضطراری (۱۵ یاقوت)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TempleObsidian,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                StoneGoldButton(
                    onClick = onRestart,
                    enabled = !isBusy,
                    variant = StoneButtonVariant.Stone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rescue_restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = AncientGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "تلاش مجدد",
                        style = MaterialTheme.typography.labelLarge,
                        color = ParchmentInk
                    )
                }
            }
        }
    }
}

@Composable
fun VictoryModal(
    victory: ActiveModal.Victory,
    isBusy: Boolean,
    onNextLevel: () -> Unit,
    onReplayLevel: () -> Unit,
    onOpenJournal: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val coinAnim = remember { Animatable(0f) }
    val gemAnim = remember { Animatable(0f) }
    val starScales = remember { List(3) { Animatable(0f) } }

    LaunchedEffect(victory.levelId) {
        for (i in 0 until victory.stars) {
            delay(170)
            starScales[i].animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        coinAnim.animateTo(victory.coinsEarned.toFloat(), tween(750))
        gemAnim.animateTo(victory.gemsEarned.toFloat(), tween(550))
    }

    val levelDef = TempleContentCatalog.levels.find { it.id == victory.levelId }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        CarvedStoneCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = BrightAmberGold,
            containerColor = TempleStoneDark.copy(alpha = 0.99f),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "پیروزی در ${victory.levelTitle}!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TorchFlameGold,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "یادگار یافت‌شده: ${victory.relicName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MysticCyanBright
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Animated 3-Star Rating
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 3) {
                        val earned = i < victory.stars
                        val s = if (earned) starScales[i].value.coerceAtLeast(0.1f) else 0.9f
                        Icon(
                            imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = if (earned) BrightAmberGold else SandstoneMuted.copy(alpha = 0.35f),
                            modifier = Modifier
                                .size(if (i == 1) 52.dp else 42.dp)
                                .scale(s)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Animated Reward Tally
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(TempleStoneMid)
                        .border(1.dp, TempleStoneBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = TorchFlameGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "+${coinAnim.value.toInt().formatPersianNumber()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ParchmentInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "سکه باستانی",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandstoneMuted
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Diamond,
                            contentDescription = null,
                            tint = MysticTurquoise,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "+${gemAnim.value.toInt().formatPersianNumber()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MysticCyanBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "یاقوت فیروزه‌ای",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandstoneMuted
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = TorchEmberOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = victory.torchesRemaining.toPersianDigits(),
                            style = MaterialTheme.typography.titleMedium,
                            color = ParchmentInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "مشعل باقی‌مانده",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandstoneMuted
                        )
                    }
                }

                // Guardian Chapter Transition Quote with Temple Guardian portrait
                if (levelDef != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TempleStoneMid.copy(alpha = 0.85f))
                            .border(1.dp, MysticTurquoise.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_portrait_guardian_1797115284996),
                            contentDescription = stringResource(id = R.string.cd_guardian_portrait),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MysticTurquoise, CircleShape)
                        )
                        Text(
                            text = levelDef.guardianQuote,
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = ParchmentInk,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Newly unlocked Lore Page notification
                if (victory.unlockedLoreTitle != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MysticTealDeep.copy(alpha = 0.35f))
                            .border(1.dp, MysticTurquoise.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .clickable(enabled = !isBusy, onClick = onOpenJournal)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = TorchFlameGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "برگ جدید دفترچه باز شد: «${victory.unlockedLoreTitle}»",
                            style = MaterialTheme.typography.labelMedium,
                            color = MysticCyanBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (victory.levelId < 5) {
                    StoneGoldButton(
                        onClick = onNextLevel,
                        enabled = !isBusy,
                        variant = StoneButtonVariant.Gold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("victory_next_level_button")
                    ) {
                        Text(
                            text = "مرحله بعد",
                            style = MaterialTheme.typography.titleMedium,
                            color = TempleObsidian,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    StoneGoldButton(
                        onClick = onBackToMenu,
                        enabled = !isBusy,
                        variant = StoneButtonVariant.Gold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("victory_finish_button")
                    ) {
                        Text(
                            text = "بازگشت پیروزمندانه به معبد",
                            style = MaterialTheme.typography.titleMedium,
                            color = TempleObsidian,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StoneGoldButton(
                        onClick = onReplayLevel,
                        enabled = !isBusy,
                        variant = StoneButtonVariant.Stone,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("victory_replay_button")
                    ) {
                        Text(
                            text = "تکرار مرحله",
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentInk
                        )
                    }
                    StoneGoldButton(
                        onClick = onBackToMenu,
                        enabled = !isBusy,
                        variant = StoneButtonVariant.Stone,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("victory_menu_button")
                    ) {
                        Text(
                            text = "منوی اصلی",
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentInk
                        )
                    }
                }
            }
        }
    }
}
