package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EditXDevilColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianVoid,
    primaryContainer = GoldTintContainer,
    onPrimaryContainer = GoldChampagne,
    secondary = AmberViral,
    onSecondary = ObsidianVoid,
    secondaryContainer = ColorTokens.AmberContainer,
    onSecondaryContainer = GoldChampagne,
    tertiary = DevilCrimson,
    onTertiary = IvoryText,
    tertiaryContainer = DevilCrimsonDark,
    onTertiaryContainer = IvoryText,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = SandText,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = ColorTokens.SurfaceHighest,
    outline = ObsidianBorderBright,
    outlineVariant = ObsidianBorder,
    error = DevilCrimson,
    onError = IvoryText,
    errorContainer = DevilCrimsonDark,
    onErrorContainer = IvoryText
)

private object ColorTokens {
    val AmberContainer = androidx.compose.ui.graphics.Color(0xFF2B1F0B)
    val SurfaceHighest = androidx.compose.ui.graphics.Color(0xFF262630)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EditXDevilTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EditXDevilColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
