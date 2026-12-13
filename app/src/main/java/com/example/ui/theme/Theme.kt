package com.example.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val TempleDarkColorScheme = darkColorScheme(
    primary = AncientGold,
    onPrimary = TempleObsidian,
    primaryContainer = BronzeShadow,
    onPrimaryContainer = ParchmentInk,
    secondary = MysticTurquoise,
    onSecondary = TempleObsidian,
    secondaryContainer = MysticTealDeep,
    onSecondaryContainer = MysticCyanBright,
    tertiary = BrightAmberGold,
    onTertiary = TempleObsidian,
    tertiaryContainer = TempleStoneElevated,
    onTertiaryContainer = TorchFlameGold,
    background = TempleObsidian,
    onBackground = ParchmentInk,
    surface = TempleStoneMid,
    onSurface = ParchmentInk,
    surfaceVariant = TempleStoneElevated,
    onSurfaceVariant = SandstoneMuted,
    outline = AncientGold,
    outlineVariant = TempleStoneBorder,
    error = TrapCrimson,
    onError = ParchmentInk,
    errorContainer = TrapCrimsonDark,
    onErrorContainer = ParchmentInk
)

@Composable
fun ForgottenTempleTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = TempleDarkColorScheme,
            typography = TempleTypography
        ) {
            CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyMedium) {
                content()
            }
        }
    }
}
