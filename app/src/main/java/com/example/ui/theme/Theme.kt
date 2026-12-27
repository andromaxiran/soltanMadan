package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SultanMineColorScheme = darkColorScheme(
    primary = OchreGold,
    onPrimary = BasaltBg,
    primaryContainer = OchreGoldDeep,
    onPrimaryContainer = WarmIvory,
    secondary = TurquoiseCopper,
    onSecondary = BasaltBg,
    secondaryContainer = TurquoiseCopperDeep,
    onSecondaryContainer = WarmIvory,
    tertiary = TerracottaIron,
    onTertiary = WarmIvory,
    background = BasaltBg,
    onBackground = WarmIvory,
    surface = BasaltSurface,
    onSurface = WarmIvory,
    surfaceVariant = BasaltSurfaceElevated,
    onSurfaceVariant = WarmSandMuted,
    surfaceContainerLowest = BasaltBg,
    surfaceContainerLow = BasaltSurface,
    surfaceContainer = BasaltSurfaceElevated,
    surfaceContainerHigh = BasaltSurfaceHigh,
    outline = BasaltBorder,
    outlineVariant = BasaltBorder.copy(alpha = 0.55f),
    error = WarningRed,
    onError = WarmIvory,
)

private val SultanMineShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SultanMineTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = SultanMineColorScheme,
            typography = AppTypography,
            shapes = SultanMineShapes,
            content = content,
        )
    }
}
