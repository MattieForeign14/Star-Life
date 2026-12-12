package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ResonanceLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = CobaltPrimary,
    secondary = VermilionCoral,
    onSecondary = Color.White,
    secondaryContainer = CoralContainer,
    onSecondaryContainer = VermilionCoral,
    tertiary = StudioEmerald,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = StudioEmerald,
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = PureWhiteSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftStoneSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLow = SoftStoneSurface,
    surfaceContainer = SoftStoneSurface,
    surfaceContainerHigh = WarmStoneContainer,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = VermilionCoral,
    onError = Color.White
)

val ResonanceShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ResonanceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ResonanceLightColorScheme,
        typography = AppTypography,
        shapes = ResonanceShapes,
        content = content
    )
}
