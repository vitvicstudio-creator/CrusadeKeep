package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CrusadeKeepColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = BurnishedGoldDark,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldLight,
    secondary = RoyalCobalt,
    onSecondary = RoyalCobaltDark,
    secondaryContainer = CobaltContainer,
    onSecondaryContainer = CobaltLight,
    tertiary = OasisEmerald,
    onTertiary = WalnutDarkest,
    background = WalnutDarkest,
    onBackground = ParchmentWhite,
    surface = WalnutSurface,
    onSurface = ParchmentWhite,
    surfaceVariant = WalnutHigh,
    onSurfaceVariant = SandstoneMuted,
    surfaceContainerLowest = WalnutDarkest,
    surfaceContainerLow = WalnutSurface,
    surfaceContainer = WalnutCard,
    surfaceContainerHigh = WalnutHigh,
    surfaceContainerHighest = WalnutHighest,
    outline = BrassOutline,
    outlineVariant = SubtleBrass,
    error = SiegeCrimson,
    onError = ParchmentWhite,
    errorContainer = SiegeCrimsonContainer,
    onErrorContainer = SiegeCrimsonLight,
    scrim = ScrimWalnut
)

val CrusadeKeepShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CrusadeKeepTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CrusadeKeepColorScheme,
        typography = CrusadeKeepTypography,
        shapes = CrusadeKeepShapes,
        content = content
    )
}
