package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val PoolSiyahColorScheme = darkColorScheme(
    primary = CoinGold,
    onPrimary = VaultBlack,
    primaryContainer = CoinDarkGold,
    onPrimaryContainer = TextPrimary,
    secondary = DiamondCyan,
    onSecondary = VaultBlack,
    secondaryContainer = DiamondDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = BlackMoneyCrimson,
    onTertiary = TextPrimary,
    tertiaryContainer = BlackMoneyViolet,
    onTertiaryContainer = TextPrimary,
    background = VaultBlack,
    onBackground = TextPrimary,
    surface = VaultNavy,
    onSurface = TextPrimary,
    surfaceVariant = VaultSurface,
    onSurfaceVariant = TextSecondary,
    outline = PixelBorderLight,
    outlineVariant = PixelBorderDark,
    error = BlackMoneyCrimson,
    onError = TextPrimary
)

private val PixelShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(10.dp)
)

@Composable
fun PoolSiyahTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PoolSiyahColorScheme,
        typography = PoolSiyahTypography,
        shapes = PixelShapes,
        content = content
    )
}
