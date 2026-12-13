package com.example.ui.modals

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.AchievementUiItem
import com.example.game.CharacterDossier
import com.example.game.JournalLorePage
import com.example.game.JournalTab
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
import com.example.ui.theme.TempleParchmentCard
import com.example.ui.theme.TempleParchmentDark
import com.example.ui.theme.TempleStoneBorder
import com.example.ui.theme.TempleStoneDark
import com.example.ui.theme.TempleStoneMid
import com.example.ui.theme.TorchFlameGold
import com.example.ui.theme.TrapCrimson
import com.example.util.toPersianDigits

@Composable
fun ExplorerJournalModal(
    uiState: TempleUiState,
    initialTab: JournalTab,
    onClaimAchievement: (AchievementUiItem) -> Unit,
    onOpenFontAudit: () -> Unit,
    onTabSound: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CarvedStoneCard(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 22.dp)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .fillMaxHeight(0.88f),
            borderColor = AncientGold.copy(alpha = 0.85f),
            containerColor = TempleParchmentDark.copy(alpha = 0.98f),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            // Journal Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AncientGold.copy(alpha = 0.2f))
                            .border(1.dp, AncientGold, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = TorchFlameGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "دفترچه یادداشت کاوشگر",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ParchmentInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                        val found = uiState.discoveredLoreIds.size
                        val total = TempleContentCatalog.lorePages.size
                        Text(
                            text = "اسناد کشف‌شده: ${found.toPersianDigits()} از ${total.toPersianDigits()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandstoneMuted
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(TempleStoneMid)
                            .border(1.dp, MysticTurquoise.copy(alpha = 0.6f), CircleShape)
                            .clickable(onClick = onOpenFontAudit)
                            .testTag("open_font_audit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextFields,
                            contentDescription = "آزمون فونت فارسی",
                            tint = MysticCyanBright,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(TempleStoneMid)
                            .border(1.dp, TempleStoneBorder, CircleShape)
                            .clickable(onClick = onDismiss)
                            .testTag("close_journal_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "بستن دفترچه",
                            tint = SandstoneMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Journal Codex Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                JournalTabChip(
                    title = "اسناد معبد",
                    icon = Icons.Filled.HistoryEdu,
                    selected = selectedTab == JournalTab.LORE_PAGES,
                    badgeCount = 0,
                    onClick = {
                        onTabSound()
                        selectedTab = JournalTab.LORE_PAGES
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("journal_tab_lore")
                )
                JournalTabChip(
                    title = "همسفران",
                    icon = Icons.Filled.Groups,
                    selected = selectedTab == JournalTab.CHARACTERS,
                    badgeCount = 0,
                    onClick = {
                        onTabSound()
                        selectedTab = JournalTab.CHARACTERS
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("journal_tab_characters")
                )
                JournalTabChip(
                    title = "دستاوردها",
                    icon = Icons.Filled.EmojiEvents,
                    selected = selectedTab == JournalTab.ACHIEVEMENTS,
                    badgeCount = uiState.unclaimedAchievementsCount,
                    onClick = {
                        onTabSound()
                        selectedTab = JournalTab.ACHIEVEMENTS
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("journal_tab_achievements")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tab Content Body
            when (selectedTab) {
                JournalTab.LORE_PAGES -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(TempleContentCatalog.lorePages, key = { it.id }) { page ->
                            val unlocked = page.id in uiState.discoveredLoreIds
                            LorePageCard(page = page, isUnlocked = unlocked)
                        }
                    }
                }

                JournalTab.CHARACTERS -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(TempleContentCatalog.characterDossiers, key = { it.id }) { dossier ->
                            CharacterDossierCard(dossier = dossier)
                        }
                    }
                }

                JournalTab.ACHIEVEMENTS -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(uiState.achievements, key = { it.definition.id }) { item ->
                            AchievementCard(
                                item = item,
                                isBusy = uiState.isTransactionBusy,
                                onClaim = { onClaimAchievement(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalTabChip(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) {
                    Brush.verticalGradient(listOf(AncientGold, Color(0xFF9A6F2B)))
                } else {
                    Brush.verticalGradient(listOf(TempleStoneMid, TempleStoneDark))
                }
            )
            .border(
                width = 1.dp,
                color = if (selected) TorchFlameGold else TempleStoneBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) TempleObsidian else AncientGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TempleObsidian else ParchmentInk,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(TrapCrimson),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toPersianDigits(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentInk,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LorePageCard(
    page: JournalLorePage,
    isUnlocked: Boolean
) {
    CarvedStoneCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isUnlocked) AncientGold.copy(alpha = 0.65f) else TempleStoneBorder.copy(alpha = 0.45f),
        containerColor = if (isUnlocked) TempleParchmentCard else TempleStoneDark.copy(alpha = 0.7f),
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = page.chapterLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (isUnlocked) MysticCyanBright else SandstoneMuted,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isUnlocked) page.eraStamp else "مُهر و موم شده",
                style = MaterialTheme.typography.labelSmall,
                color = SandstoneMuted
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (!isUnlocked) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = SandstoneMuted,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "با پیشروی در فصل‌های معبد و رسیدن به محراب، این سند باستانی رمزگشایی می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SandstoneMuted
                )
            }
        } else {
            Text(
                text = page.title,
                style = MaterialTheme.typography.titleMedium,
                color = TorchFlameGold,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = page.transcript,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentInk
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MysticTealDeep.copy(alpha = 0.25f))
                    .border(1.dp, MysticTurquoise.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = page.mahnoushReflection,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = MysticCyanBright
                )
            }
        }
    }
}

@Composable
private fun CharacterDossierCard(dossier: CharacterDossier) {
    CarvedStoneCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = AncientGold.copy(alpha = 0.6f),
        containerColor = TempleParchmentCard,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = dossier.portraitRes),
                contentDescription = dossier.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, AncientGold, RoundedCornerShape(16.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MysticTealDeep.copy(alpha = 0.45f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = dossier.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MysticCyanBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dossier.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = ParchmentInk,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = dossier.role,
                    style = MaterialTheme.typography.labelMedium,
                    color = TorchFlameGold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = dossier.backstory,
            style = MaterialTheme.typography.bodyMedium,
            color = ParchmentInk
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "تجهیزات ویژه: ${dossier.signatureGear}",
            style = MaterialTheme.typography.labelMedium,
            color = SandstoneMuted
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = dossier.quote,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = AncientGold
        )
    }
}

@Composable
private fun AchievementCard(
    item: AchievementUiItem,
    isBusy: Boolean,
    onClaim: () -> Unit
) {
    val def = item.definition
    val progress = (item.currentProgress.toFloat() / def.target.toFloat()).coerceIn(0f, 1f)
    val canClaim = item.isUnlocked && !item.isClaimed

    CarvedStoneCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = when {
            canClaim -> BrightAmberGold
            item.isClaimed -> ShrineEmerald.copy(alpha = 0.55f)
            else -> TempleStoneBorder
        },
        containerColor = if (canClaim) Color(0xFF362A1B) else TempleStoneMid,
        cornerRadius = 15.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (item.isClaimed) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = if (item.isClaimed) ShrineEmerald else TorchFlameGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = def.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentInk,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = def.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SandstoneMuted
                )
            }
            Text(
                text = "${item.currentProgress.toPersianDigits()} / ${def.target.toPersianDigits()}",
                style = MaterialTheme.typography.labelMedium,
                color = if (item.isUnlocked) MysticCyanBright else SandstoneMuted,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = if (item.isUnlocked) MysticTurquoise else AncientGold,
            trackColor = TempleObsidian
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = TorchFlameGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "+${def.coinReward.toPersianDigits()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TorchFlameGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = MysticTurquoise,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "+${def.gemReward.toPersianDigits()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MysticCyanBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            when {
                item.isClaimed -> {
                    Text(
                        text = "دریافت شده ✓",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShrineEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }

                canClaim -> {
                    StoneGoldButton(
                        onClick = onClaim,
                        enabled = !isBusy,
                        variant = StoneButtonVariant.Gold,
                        cornerRadius = 10.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("claim_${def.id}")
                    ) {
                        Text(
                            text = "دریافت جایزه",
                            style = MaterialTheme.typography.labelMedium,
                            color = TempleObsidian,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                else -> {
                    Text(
                        text = "در حال انجام",
                        style = MaterialTheme.typography.labelSmall,
                        color = SandstoneMuted
                    )
                }
            }
        }
    }
}
