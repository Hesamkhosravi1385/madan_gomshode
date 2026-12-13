package com.example.ui.modals

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.RuneDialState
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
import com.example.ui.theme.TorchFlameGold
import com.example.util.toPersianDigits
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RuneDialModal(
    state: RuneDialState,
    freeMasterKeys: Int,
    masterKeyGemCost: Int,
    isBusy: Boolean,
    onRotateRing: (Int) -> Unit,
    onUseMasterKey: () -> Unit,
    onDismiss: () -> Unit
) {
    val outerAngle by animateFloatAsState(
        targetValue = state.outerStep * 60f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "outer_angle"
    )
    val middleAngle by animateFloatAsState(
        targetValue = state.middleStep * 60f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "middle_angle"
    )
    val innerAngle by animateFloatAsState(
        targetValue = state.innerStep * 60f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "inner_angle"
    )

    Dialog(
        onDismissRequest = { if (!isBusy && !state.isSolved) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CarvedStoneCard(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .widthIn(max = 440.dp),
            borderColor = if (state.isSolved) ShrineEmerald else MysticTurquoise,
            containerColor = TempleStoneDark.copy(alpha = 0.98f),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "قفل کتیبه باستانی",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ParchmentInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (state.isSolved) {
                            "خطوط فیروزه‌ای هم‌راستا شدند!"
                        } else {
                            "هر ۳ حلقه را بچرخانید تا نشانگر فیروزه‌ای در بالا تراز شود"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.isSolved) ShrineEmerald else MysticCyanBright
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TempleStoneMid)
                        .border(1.dp, TempleStoneBorder, CircleShape)
                        .clickable(enabled = !isBusy && !state.isSolved, onClick = onDismiss)
                        .testTag("close_rune_dial_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "بستن",
                        tint = SandstoneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Concentric Rune Dial Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(230.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val center = Offset(cx, cy)

                    // Top 12 o'clock alignment crest
                    drawLine(
                        color = if (state.isAligned) ShrineEmerald else TorchFlameGold,
                        start = Offset(cx, 2f),
                        end = Offset(cx, 28f),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )

                    val radii = listOf(size.minDimension * 0.43f, size.minDimension * 0.30f, size.minDimension * 0.17f)
                    val angles = listOf(outerAngle, middleAngle, innerAngle)
                    val alignedFlags = listOf(state.outerStep == 0, state.middleStep == 0, state.innerStep == 0)

                    for (idx in 0..2) {
                        val r = radii[idx]
                        val aligned = alignedFlags[idx]
                        val ringColor = if (aligned) MysticTurquoise else AncientGold

                        // Stone ring band
                        drawCircle(
                            color = TempleStoneElevated,
                            radius = r,
                            center = center,
                            style = Stroke(width = 24f)
                        )
                        drawCircle(
                            color = ringColor.copy(alpha = if (aligned) 0.9f else 0.5f),
                            radius = r,
                            center = center,
                            style = Stroke(width = 2.5f)
                        )

                        // 6 decorative Persian rune tick marks around ring
                        for (tick in 0 until 6) {
                            val rad = ((angles[idx] + tick * 60f - 90f) * PI / 180.0)
                            val isConduit = tick == 0
                            val innerR = r - 10f
                            val outerR = r + 10f
                            val p1 = Offset(
                                cx + (cos(rad) * innerR).toFloat(),
                                cy + (sin(rad) * innerR).toFloat()
                            )
                            val p2 = Offset(
                                cx + (cos(rad) * outerR).toFloat(),
                                cy + (sin(rad) * outerR).toFloat()
                            )
                            drawLine(
                                color = if (isConduit) {
                                    if (aligned) MysticCyanBright else MysticTurquoise
                                } else {
                                    AncientGold.copy(alpha = 0.32f)
                                },
                                start = p1,
                                end = p2,
                                strokeWidth = if (isConduit) 8f else 2.5f,
                                cap = StrokeCap.Round
                            )
                            if (isConduit) {
                                val midP = Offset(
                                    cx + (cos(rad) * r).toFloat(),
                                    cy + (sin(rad) * r).toFloat()
                                )
                                drawCircle(
                                    color = if (aligned) MysticCyanBright else BrightAmberGold,
                                    radius = 7f,
                                    center = midP
                                )
                            }
                        }
                    }

                    // Glowing energy beam when all 3 rings align!
                    if (state.isAligned) {
                        drawLine(
                            brush = Brush.verticalGradient(
                                listOf(MysticCyanBright, ShrineEmerald)
                            ),
                            start = Offset(cx, 12f),
                            end = center,
                            strokeWidth = 9f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Central crystal core
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (state.isAligned) MysticCyanBright else MysticTurquoise,
                                MysticTealDeep,
                                TempleObsidian
                            ),
                            center = center,
                            radius = 24f
                        ),
                        radius = 22f,
                        center = center
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3 Tactile Ring Rotation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RingControlButton(
                    label = "حلقه بیرونی",
                    isAligned = state.outerStep == 0,
                    enabled = !isBusy && !state.isSolved,
                    onClick = { onRotateRing(0) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rotate_ring_0")
                )
                RingControlButton(
                    label = "حلقه میانی",
                    isAligned = state.middleStep == 0,
                    enabled = !isBusy && !state.isSolved,
                    onClick = { onRotateRing(1) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rotate_ring_1")
                )
                RingControlButton(
                    label = "حلقه درونی",
                    isAligned = state.innerStep == 0,
                    enabled = !isBusy && !state.isSolved,
                    onClick = { onRotateRing(2) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rotate_ring_2")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Master Key Instant Unlock Option
            val keyText = if (freeMasterKeys > 0) {
                "بازگشایی فوری با شاه‌کلید (${freeMasterKeys.toPersianDigits()} عدد موجود)"
            } else {
                "بازگشایی فوری با شاه‌کلید (${masterKeyGemCost.toPersianDigits()} یاقوت)"
            }
            StoneGoldButton(
                onClick = onUseMasterKey,
                enabled = !state.isSolved && !isBusy,
                variant = StoneButtonVariant.Gold,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dial_master_key_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = null,
                    tint = TempleObsidian,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = keyText,
                    style = MaterialTheme.typography.labelLarge,
                    color = TempleObsidian,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RingControlButton(
    label: String,
    isAligned: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    StoneGoldButton(
        onClick = onClick,
        enabled = enabled,
        variant = if (isAligned) StoneButtonVariant.Turquoise else StoneButtonVariant.Stone,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.RotateRight,
                contentDescription = label,
                tint = if (isAligned) TempleObsidian else MysticTurquoise,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isAligned) TempleObsidian else ParchmentInk,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
