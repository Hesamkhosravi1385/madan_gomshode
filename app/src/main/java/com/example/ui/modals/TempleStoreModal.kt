package com.example.ui.modals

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
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.ActiveModal
import com.example.game.ExplorerPassTier
import com.example.game.GemChestPack
import com.example.game.StoreTab
import com.example.game.TempleContentCatalog
import com.example.game.TempleUiState
import com.example.ui.components.CarvedStoneCard
import com.example.ui.components.ResourcePill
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
import com.example.util.formatToman
import com.example.util.toPersianDigits

@Composable
fun TempleStoreModal(
    uiState: TempleUiState,
    initialTab: StoreTab,
    onRequestCheckout: (productId: String, title: String, desc: String, tomanPrice: Int) -> Unit,
    onClaimPassTier: (ExplorerPassTier, Boolean) -> Unit,
    onPurchaseUpgrade: (String) -> Unit,
    onTabSound: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }

    Dialog(
        onDismissRequest = { if (!uiState.isTransactionBusy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CarvedStoneCard(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .fillMaxHeight(0.89f),
            borderColor = AncientGold.copy(alpha = 0.85f),
            containerColor = TempleStoneDark.copy(alpha = 0.98f),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            // Header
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
                        imageVector = Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = TorchFlameGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "فروشگاه معبد",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ParchmentInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(TempleStoneMid)
                            .border(1.dp, TempleStoneBorder, CircleShape)
                            .clickable(enabled = !uiState.isTransactionBusy, onClick = onDismiss)
                            .testTag("close_store_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "بستن فروشگاه",
                            tint = SandstoneMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Bazaar Store Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StoreTabButton(
                    title = "بسته‌های ویژه",
                    icon = Icons.Filled.CardGiftcard,
                    selected = selectedTab == StoreTab.SPECIAL_BUNDLES,
                    onClick = {
                        onTabSound()
                        selectedTab = StoreTab.SPECIAL_BUNDLES
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("store_tab_bundles")
                )
                StoreTabButton(
                    title = "صندوقچه یاقوت",
                    icon = Icons.Filled.Diamond,
                    selected = selectedTab == StoreTab.GEM_CHESTS,
                    onClick = {
                        onTabSound()
                        selectedTab = StoreTab.GEM_CHESTS
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("store_tab_gems")
                )
                StoreTabButton(
                    title = "ارتقاهای دائمی",
                    icon = Icons.Filled.Upgrade,
                    selected = selectedTab == StoreTab.UPGRADES,
                    onClick = {
                        onTabSound()
                        selectedTab = StoreTab.UPGRADES
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("store_tab_upgrades")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Explicit transparency strip clarifying that Toman prices run in simulated/demo mode
            if (selectedTab == StoreTab.SPECIAL_BUNDLES || selectedTab == StoreTab.GEM_CHESTS) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MysticTealDeep.copy(alpha = 0.25f))
                        .border(1.dp, MysticTurquoise.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "حالت خرید آزمایشی (شبیه‌سازی بازار): قیمت‌های تومانی نمایشی هستند و هیچ پرداخت واقعی انجام نمی‌شود.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MysticCyanBright,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            when (selectedTab) {
                StoreTab.SPECIAL_BUNDLES -> SpecialBundlesTab(
                    uiState = uiState,
                    onRequestCheckout = onRequestCheckout,
                    onClaimPassTier = onClaimPassTier,
                    modifier = Modifier.weight(1f)
                )

                StoreTab.GEM_CHESTS -> GemChestsTab(
                    isBusy = uiState.isTransactionBusy,
                    onRequestCheckout = onRequestCheckout,
                    modifier = Modifier.weight(1f)
                )

                StoreTab.UPGRADES -> PermanentUpgradesTab(
                    uiState = uiState,
                    onPurchaseUpgrade = onPurchaseUpgrade,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StoreTabButton(
    title: String,
    icon: ImageVector,
    selected: Boolean,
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
                    Brush.verticalGradient(listOf(TempleStoneMid, TempleObsidian))
                }
            )
            .border(
                width = 1.dp,
                color = if (selected) TorchFlameGold else TempleStoneBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) TempleObsidian else MysticTurquoise,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) TempleObsidian else ParchmentInk,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SpecialBundlesTab(
    uiState: TempleUiState,
    onRequestCheckout: (String, String, String, Int) -> Unit,
    onClaimPassTier: (ExplorerPassTier, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val freeClaimed = uiState.profile.claimedFreePassTiers.split(",").filter { it.isNotBlank() }.toSet()
    val premClaimed = uiState.profile.claimedPremiumPassTiers.split(",").filter { it.isNotBlank() }.toSet()

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        // Starter Pack 80% off
        item {
            CarvedStoneCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = BrightAmberGold,
                containerColor = Color(0xFF332617),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "بسته شروع کاوشگر",
                        style = MaterialTheme.typography.titleLarge,
                        color = TorchFlameGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(TrapCrimson)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "۸۰٪ تخفیف",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "۸۰ یاقوت فیروزه‌ای + ۴۰۰ سکه باستانی + ۲ شاه‌کلید باستانی برای شروع قدرتمند سفر!",
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentInk
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (uiState.profile.starterPackPurchased) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = ShrineEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "قبلاً خریداری و فعال شده است",
                            style = MaterialTheme.typography.labelLarge,
                            color = ShrineEmerald
                        )
                    }
                } else {
                    StoneGoldButton(
                        onClick = {
                            onRequestCheckout(
                                "starter_pack",
                                "بسته شروع کاوشگر",
                                "دریافت فوری ۸۰ یاقوت فیروزه‌ای، ۴۰۰ سکه باستانی و ۲ شاه‌کلید باستانی.",
                                19_000
                            )
                        },
                        enabled = !uiState.isTransactionBusy,
                        variant = StoneButtonVariant.Gold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buy_starter_pack_button")
                    ) {
                        Text(
                            text = "خرید آزمایشی • ${19_000.formatToman()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TempleObsidian,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Explorer Pass Header
        item {
            CarvedStoneCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MysticTurquoise.copy(alpha = 0.8f),
                containerColor = Color(0xFF19272C),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "گذرنامه کاوشگر",
                            style = MaterialTheme.typography.titleLarge,
                            color = MysticCyanBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "ستاره‌های شما: ${uiState.totalStarsEarned.toPersianDigits()} / ۱۵ ⭐",
                            style = MaterialTheme.typography.labelMedium,
                            color = TorchFlameGold
                        )
                    }
                    if (!uiState.profile.explorerPassPremium) {
                        StoneGoldButton(
                            onClick = {
                                onRequestCheckout(
                                    "explorer_pass_premium",
                                    "گذرنامه ویژه کاوشگر",
                                    "بازگشایی مسیر طلایی گذرنامه با جوایز انحصاری یاقوت و شاه‌کلید.",
                                    49_000
                                )
                            },
                            enabled = !uiState.isTransactionBusy,
                            variant = StoneButtonVariant.Turquoise,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("buy_explorer_pass_button")
                        ) {
                            Text(
                                text = "دمو ویژه ${49_000.formatToman()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TempleObsidian,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    } else {
                        Text(
                            text = "ویژه فعال ✓",
                            style = MaterialTheme.typography.labelMedium,
                            color = ShrineEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (tier in TempleContentCatalog.explorerPassTiers) {
                        val reached = uiState.totalStarsEarned >= tier.requiredStars
                        val isFreeClaimed = tier.tier.toString() in freeClaimed
                        val isPremClaimed = tier.tier.toString() in premClaimed

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TempleObsidian.copy(alpha = 0.72f))
                                .border(1.dp, TempleStoneBorder, RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Star milestone badge
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(42.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (reached) BrightAmberGold else SandstoneMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = tier.requiredStars.toPersianDigits(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reached) TorchFlameGold else SandstoneMuted,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Free Track Slot
                            PassTrackPill(
                                label = "رایگان: ${tier.freeLabel}",
                                unlocked = reached,
                                claimed = isFreeClaimed,
                                isPremium = false,
                                isBusy = uiState.isTransactionBusy,
                                onClick = { onClaimPassTier(tier, false) },
                                modifier = Modifier.weight(1f)
                            )

                            // Premium Track Slot
                            PassTrackPill(
                                label = "ویژه: ${tier.premiumLabel}",
                                unlocked = reached && uiState.profile.explorerPassPremium,
                                claimed = isPremClaimed,
                                isPremium = true,
                                isBusy = uiState.isTransactionBusy,
                                onClick = { onClaimPassTier(tier, true) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PassTrackPill(
    label: String,
    unlocked: Boolean,
    claimed: Boolean,
    isPremium: Boolean,
    isBusy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        claimed -> ShrineEmerald.copy(alpha = 0.16f)
        unlocked && isPremium -> AncientGold.copy(alpha = 0.25f)
        unlocked -> MysticTealDeep.copy(alpha = 0.35f)
        else -> TempleStoneMid
    }
    val border = when {
        claimed -> ShrineEmerald
        unlocked && isPremium -> TorchFlameGold
        unlocked -> MysticTurquoise
        else -> TempleStoneBorder.copy(alpha = 0.5f)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .clickable(enabled = !isBusy && !claimed && (unlocked || isPremium), onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (claimed) ShrineEmerald else ParchmentInk,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Text(
                text = when {
                    claimed -> "دریافت شد ✓"
                    unlocked -> "دریافت"
                    isPremium -> "نیازمند ویژه"
                    else -> "قفل"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    claimed -> ShrineEmerald
                    unlocked -> TorchFlameGold
                    else -> SandstoneMuted
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun GemChestsTab(
    isBusy: Boolean,
    onRequestCheckout: (String, String, String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        items(TempleContentCatalog.gemChestPacks, key = { it.id }) { pack ->
            GemPackCard(
                pack = pack,
                isBusy = isBusy,
                onSelect = {
                    val total = pack.gemsAmount + pack.bonusGems
                    onRequestCheckout(
                        pack.id,
                        pack.title,
                        "افزودن فوری ${total.formatPersianNumber()} یاقوت فیروزه‌ای به خزانه کاوشگر (خرید آزمایشی).",
                        pack.tomanPrice
                    )
                }
            )
        }
    }
}

@Composable
private fun GemPackCard(
    pack: GemChestPack,
    isBusy: Boolean,
    onSelect: () -> Unit
) {
    CarvedStoneCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = when {
            pack.isBestValue -> BrightAmberGold
            pack.badge != null -> MysticTurquoise
            else -> TempleStoneBorder
        },
        containerColor = if (pack.isBestValue) Color(0xFF312516) else TempleStoneMid,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MysticTealDeep.copy(alpha = 0.4f))
                        .border(1.dp, MysticTurquoise, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = MysticCyanBright,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = pack.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = ParchmentInk,
                            fontWeight = FontWeight.Bold
                        )
                        if (pack.badge != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (pack.isBestValue) BrightAmberGold else MysticTurquoise)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = pack.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TempleObsidian,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    val bonusStr = if (pack.bonusGems > 0) " (+${pack.bonusGems.toPersianDigits()} هدیه)" else ""
                    Text(
                        text = "${pack.gemsAmount.formatPersianNumber()} یاقوت فیروزه‌ای$bonusStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MysticCyanBright
                    )
                }
            }

            StoneGoldButton(
                onClick = onSelect,
                enabled = !isBusy,
                variant = if (pack.isBestValue) StoneButtonVariant.Gold else StoneButtonVariant.Turquoise,
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("buy_${pack.id}")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = pack.tomanPrice.formatToman(),
                        style = MaterialTheme.typography.labelMedium,
                        color = TempleObsidian,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "خرید آزمایشی",
                        style = MaterialTheme.typography.labelSmall,
                        color = TempleObsidian.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PermanentUpgradesTab(
    uiState: TempleUiState,
    onPurchaseUpgrade: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        item {
            val cost = 100 + profile.torchUpgradeLevel * 80
            UpgradeCard(
                icon = Icons.Filled.LocalFireDepartment,
                iconTint = TorchEmberOrange,
                title = "ظرفیت مشعل باستانی",
                description = "افزایش +۵ واحد به سقف مشعل‌ها در هر فصل (فعلی: +${(profile.torchUpgradeLevel * 5).toPersianDigits()} مشعل).",
                currentLevel = profile.torchUpgradeLevel,
                maxLevel = 4,
                priceLabel = "${cost.formatPersianNumber()} سکه",
                isBusy = uiState.isTransactionBusy,
                onUpgrade = { onPurchaseUpgrade("torch") },
                testTag = "upgrade_torch_button"
            )
        }
        item {
            val cost = 120 + profile.chestUpgradeLevel * 90
            UpgradeCard(
                icon = Icons.Filled.Inventory2,
                iconTint = TorchFlameGold,
                title = "برکت گنجینه صندوقچه‌ها",
                description = "افزایش +۱۵٪ سکه دریافتی از هر صندوقچه باستانی (فعلی: +${(profile.chestUpgradeLevel * 15).toPersianDigits()}٪).",
                currentLevel = profile.chestUpgradeLevel,
                maxLevel = 4,
                priceLabel = "${cost.formatPersianNumber()} سکه",
                isBusy = uiState.isTransactionBusy,
                onUpgrade = { onPurchaseUpgrade("chest") },
                testTag = "upgrade_chest_button"
            )
        }
        item {
            val gemCost = 20 + profile.toolUpgradeLevel * 15
            UpgradeCard(
                icon = Icons.Filled.Backpack,
                iconTint = MysticTurquoise,
                title = "ظرفیت و مهارت کوله‌پشتی",
                description = "کاهش ۱۵٪ هزینه ابزارها + دریافت فوری ۱ شاه‌کلید باستانی هدیه در هر ارتقا.",
                currentLevel = profile.toolUpgradeLevel,
                maxLevel = 3,
                priceLabel = "${gemCost.formatPersianNumber()} یاقوت",
                isBusy = uiState.isTransactionBusy,
                onUpgrade = { onPurchaseUpgrade("tools") },
                testTag = "upgrade_tools_button"
            )
        }
    }
}

@Composable
private fun UpgradeCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    currentLevel: Int,
    maxLevel: Int,
    priceLabel: String,
    isBusy: Boolean,
    onUpgrade: () -> Unit,
    testTag: String
) {
    val isMaxed = currentLevel >= maxLevel
    CarvedStoneCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isMaxed) ShrineEmerald else AncientGold.copy(alpha = 0.6f),
        containerColor = TempleStoneMid,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.16f))
                    .border(1.dp, iconTint.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ParchmentInk,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SandstoneMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Level progress pips
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 1..maxLevel) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (i <= currentLevel) iconTint else TempleObsidian)
                            .border(1.dp, TempleStoneBorder, RoundedCornerShape(50))
                    )
                }
            }

            if (isMaxed) {
                Text(
                    text = "حداکثر سطح ✓",
                    style = MaterialTheme.typography.labelMedium,
                    color = ShrineEmerald,
                    fontWeight = FontWeight.Bold
                )
            } else {
                StoneGoldButton(
                    onClick = onUpgrade,
                    enabled = !isBusy,
                    variant = StoneButtonVariant.Gold,
                    cornerRadius = 10.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(
                        text = "ارتقا • $priceLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = TempleObsidian,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun DemoCheckoutDialog(
    checkout: ActiveModal.DemoCheckout,
    isBusy: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = { if (!isBusy) onDismiss() }) {
        CarvedStoneCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = MysticTurquoise,
            containerColor = TempleStoneDark.copy(alpha = 0.99f),
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBag,
                    contentDescription = null,
                    tint = TorchFlameGold,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "تأیید خرید آزمایشی بازار",
                    style = MaterialTheme.typography.titleLarge,
                    color = ParchmentInk,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = checkout.title,
                style = MaterialTheme.typography.titleMedium,
                color = TorchFlameGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = checkout.description,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentInk
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TempleStoneElevated)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "مبلغ بسته (حالت دمو):",
                        style = MaterialTheme.typography.bodySmall,
                        color = SandstoneMuted
                    )
                    Text(
                        text = checkout.tomanPrice.formatToman(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MysticCyanBright,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "این خرید در حالت شبیه‌سازی انجام می‌شود؛ هیچ وجهی کسر نمی‌گردد و آیتم‌ها بلافاصله به حساب بازی اضافه می‌شوند.",
                style = MaterialTheme.typography.labelSmall,
                color = SandstoneMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StoneGoldButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    variant = StoneButtonVariant.Stone,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cancel_checkout_button")
                ) {
                    Text(
                        text = "انصراف",
                        style = MaterialTheme.typography.labelLarge,
                        color = ParchmentInk
                    )
                }
                StoneGoldButton(
                    onClick = onConfirm,
                    enabled = !isBusy,
                    variant = StoneButtonVariant.Gold,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("confirm_checkout_button")
                ) {
                    Text(
                        text = "تأیید آزمایشی و دریافت",
                        style = MaterialTheme.typography.labelLarge,
                        color = TempleObsidian,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
