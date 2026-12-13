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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.CarvedStoneCard
import com.example.ui.theme.AncientGold
import com.example.ui.theme.MysticCyanBright
import com.example.ui.theme.MysticTurquoise
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.TempleObsidian
import com.example.ui.theme.TempleStoneBorder
import com.example.ui.theme.TempleStoneDark
import com.example.ui.theme.TempleStoneMid
import com.example.ui.theme.TorchFlameGold

object FontAuditSamples {
    val lines = listOf(
        "نشانِ معبد فراموش‌شده",
        "پژوهشگر، چالش، گنجینه، دروازه، مشعل، گنج",
        "پِژوهش، گُسترش، می‌خواهم، خانه‌ها",
        "۱۲۳۴۵۶۷۸۹۰",
        "0123456789",
        "نشانه‌ها: ؛ ، ؟ ! : ( )"
    )
}

/**
 * Internal Persian Font & RTL Verification Screen rendering all required Persian strings
 * across multiple Material 3 typography scales and all 5 real Vazirmatn weights.
 */
@Composable
fun FontAuditModal(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CarvedStoneCard(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .fillMaxHeight(0.88f)
                .testTag("font_audit_modal"),
            borderColor = MysticTurquoise,
            containerColor = TempleStoneDark.copy(alpha = 0.99f),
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
                        imageVector = Icons.Filled.FontDownload,
                        contentDescription = null,
                        tint = MysticCyanBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "آزمون فونت فارسی Vazirmatn",
                            style = MaterialTheme.typography.titleLarge,
                            color = ParchmentInk
                        )
                        Text(
                            text = "بررسی حروف فارسی، اعراب، نیم‌فاصله، اعداد و ۵ وزن واقعی",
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
                        .clickable(onClick = onDismiss)
                        .testTag("close_font_audit_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "بستن آزمون فونت",
                        tint = SandstoneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                item {
                    FontWeightBlock(
                        label = "وزن عادی (Regular • ۴۰۰) — بدنه متن",
                        weight = FontWeight.Normal,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                item {
                    FontWeightBlock(
                        label = "وزن متوسط (Medium • ۵۰۰) — زیرعنوان",
                        weight = FontWeight.Medium,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                item {
                    FontWeightBlock(
                        label = "وزن نیمه‌ضخیم (SemiBold • ۶۰۰) — عنوان کارت",
                        weight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                item {
                    FontWeightBlock(
                        label = "وزن ضخیم (Bold • ۷۰۰) — سرتیتر",
                        weight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                item {
                    FontWeightBlock(
                        label = "وزن فوق‌ضخیم (ExtraBold • ۸۰۰) — نمایشی",
                        weight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.displaySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun FontWeightBlock(
    label: String,
    weight: FontWeight,
    style: androidx.compose.ui.text.TextStyle
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TempleObsidian.copy(alpha = 0.8f))
            .border(1.dp, AncientGold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TorchFlameGold
        )
        HorizontalDivider(color = TempleStoneBorder.copy(alpha = 0.5f))
        FontAuditSamples.lines.forEach { sample ->
            Text(
                text = sample,
                style = style.copy(fontWeight = weight),
                color = ParchmentInk
            )
        }
    }
}
