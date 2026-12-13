package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AncientGold
import com.example.ui.theme.BrightAmberGold
import com.example.ui.theme.BronzeShadow
import com.example.ui.theme.DeepBronzeBevel
import com.example.ui.theme.MysticCyanBright
import com.example.ui.theme.MysticTealDeep
import com.example.ui.theme.MysticTealShadow
import com.example.ui.theme.MysticTurquoise
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.TempleObsidian
import com.example.ui.theme.TempleStoneBorder
import com.example.ui.theme.TempleStoneDark
import com.example.ui.theme.TempleStoneElevated
import com.example.ui.theme.TempleStoneMid
import com.example.ui.theme.TorchFlameGold
import com.example.ui.theme.TrapCrimson
import com.example.ui.theme.TrapCrimsonDark
import kotlin.math.PI
import kotlin.math.sin

enum class StoneButtonVariant {
    Gold,
    Stone,
    Turquoise,
    Crimson
}

/**
 * Tactile 3D carved stone/gold button with downward press offset, collapsed bottom bevel,
 * and rapid spring scale feedback (< 100ms).
 */
@Composable
fun StoneGoldButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: StoneButtonVariant = StoneButtonVariant.Gold,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) 4.dp else 0.dp,
        animationSpec = tween(durationMillis = 80),
        label = "stone_btn_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "stone_btn_scale"
    )

    val (topColor, bottomColor, bevelColor, borderColor) = when (variant) {
        StoneButtonVariant.Gold -> QuadColor(
            Color(0xFFE5B869),
            Color(0xFFB58034),
            DeepBronzeBevel,
            TorchFlameGold
        )
        StoneButtonVariant.Stone -> QuadColor(
            TempleStoneElevated,
            TempleStoneDark,
            Color(0xFF0E0B09),
            AncientGold.copy(alpha = 0.65f)
        )
        StoneButtonVariant.Turquoise -> QuadColor(
            Color(0xFF22D3EE),
            MysticTealDeep,
            MysticTealShadow,
            MysticCyanBright
        )
        StoneButtonVariant.Crimson -> QuadColor(
            Color(0xFFDC2626),
            Color(0xFF991B1B),
            TrapCrimsonDark,
            Color(0xFFFCA5A5)
        )
    }

    val shape = RoundedCornerShape(cornerRadius)
    val effectiveAlpha = if (enabled) 1f else 0.45f

    Box(
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(bottom = 4.dp)
    ) {
        // 3D carved bevel base underneath
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(shape)
                .background(bevelColor.copy(alpha = effectiveAlpha))
        )

        // Interactive top face
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            topColor.copy(alpha = effectiveAlpha),
                            bottomColor.copy(alpha = effectiveAlpha)
                        )
                    )
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            borderColor.copy(alpha = effectiveAlpha * 0.9f),
                            BronzeShadow.copy(alpha = effectiveAlpha * 0.4f)
                        )
                    ),
                    shape = shape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

private data class QuadColor(
    val top: Color,
    val bottom: Color,
    val bevel: Color,
    val border: Color
)

@Composable
fun CarvedStoneCard(
    modifier: Modifier = Modifier,
    borderColor: Color = AncientGold.copy(alpha = 0.45f),
    containerColor: Color = TempleStoneMid.copy(alpha = 0.95f),
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun ResourcePill(
    icon: ImageVector,
    valueText: String,
    iconTint: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    badgeGlow: Boolean = false
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        TempleObsidian.copy(alpha = 0.92f),
                        TempleStoneMid.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = if (badgeGlow) 1.5.dp else 1.dp,
                color = borderColor.copy(alpha = if (badgeGlow) 0.95f else 0.55f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelLarge,
            color = ParchmentInk,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

private data class DustMote(
    val xFraction: Float,
    val yOffset: Float,
    val radius: Float,
    val speed: Float,
    val isTurquoise: Boolean
)

/**
 * Animated subterranean atmosphere: dramatic golden overhead shafts of light
 * and lazily drifting golden/turquoise dust motes.
 */
@Composable
fun TempleAtmosphereLayer(
    modifier: Modifier = Modifier,
    showLightShafts: Boolean = true,
    moteCount: Int = 22
) {
    val motes = remember(moteCount) {
        List(moteCount) { i ->
            val seed = (i * 37 + 13) % 100
            DustMote(
                xFraction = ((i * 29 + 11) % 96 + 2) / 100f,
                yOffset = (seed / 100f),
                radius = 1.8f + (i % 4) * 1.1f,
                speed = 0.5f + (i % 5) * 0.18f,
                isTurquoise = i % 5 == 0
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "temple_atmosphere")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mote_phase"
    )
    val rayPulse by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.17f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ray_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        if (showLightShafts) {
            // Left-angled golden overhead light shaft
            val shaft1 = Path().apply {
                moveTo(w * 0.25f, 0f)
                lineTo(w * 0.56f, 0f)
                lineTo(w * 0.85f, h * 0.72f)
                lineTo(w * 0.40f, h * 0.72f)
                close()
            }
            drawPath(
                path = shaft1,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BrightAmberGold.copy(alpha = rayPulse * 1.35f),
                        AncientGold.copy(alpha = rayPulse * 0.45f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.75f
                )
            )

            // Secondary subtle cyan-gold temple shaft
            val shaft2 = Path().apply {
                moveTo(w * 0.62f, 0f)
                lineTo(w * 0.78f, 0f)
                lineTo(w * 0.42f, h * 0.65f)
                lineTo(w * 0.18f, h * 0.65f)
                close()
            }
            drawPath(
                path = shaft2,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        TorchFlameGold.copy(alpha = rayPulse * 0.85f),
                        MysticTurquoise.copy(alpha = rayPulse * 0.25f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.68f
                )
            )
        }

        // Drifting dust motes
        for (mote in motes) {
            val yProgress = (1f - ((phase * mote.speed + mote.yOffset) % 1f))
            val sway = sin((phase * 2f * PI + mote.yOffset * 10f)).toFloat() * 14f
            val x = (mote.xFraction * w + sway).coerceIn(0f, w)
            val y = yProgress * h
            val alpha = sin(yProgress * PI).toFloat().coerceIn(0f, 1f) * 0.75f
            val color = if (mote.isTurquoise) MysticTurquoise else TorchFlameGold

            drawCircle(
                color = color.copy(alpha = alpha * 0.3f),
                radius = mote.radius * 2.8f,
                center = Offset(x, y)
            )
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = mote.radius,
                center = Offset(x, y)
            )
        }
    }
}
