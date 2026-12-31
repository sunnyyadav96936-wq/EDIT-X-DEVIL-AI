package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Obsidian & Gold Luxury Studio Palette
val ObsidianVoid = Color(0xFF070709)
val ObsidianBlack = Color(0xFF0A0A0C)
val ObsidianSurface = Color(0xFF121216)
val ObsidianCard = Color(0xFF17171D)
val ObsidianElevated = Color(0xFF1E1E26)
val ObsidianBorder = Color(0xFF2B271E)
val ObsidianBorderBright = Color(0xFF453C27)

// Metallic Gold Spectrum
val GoldChampagne = Color(0xFFF6D97A)
val GoldPrimary = Color(0xFFE0B84F)
val GoldRich = Color(0xFFC89B2E)
val GoldBurnished = Color(0xFF9C741A)
val GoldMuted = Color(0xFF6B5320)
val GoldTintContainer = Color(0xFF272010)
val GoldSubtleGlow = Color(0x33E0B84F)

// Semantic Accents
val AmberViral = Color(0xFFFFA93A)
val DevilCrimson = Color(0xFFE5484D)
val DevilCrimsonDark = Color(0xFF3A1416)
val EmeraldReady = Color(0xFF36C27D)
val EmeraldDark = Color(0xFF102A1E)

// Typography Neutrals
val IvoryText = Color(0xFFF7F3E8)
val SandText = Color(0xFFB5AC99)
val AshText = Color(0xFF777063)

// Signature Brushes
val GoldGradientHorizontal = Brush.horizontalGradient(
    colors = listOf(GoldChampagne, GoldPrimary, GoldRich)
)

val GoldGradientDiagonal = Brush.linearGradient(
    colors = listOf(GoldChampagne, GoldPrimary, GoldBurnished)
)

val ObsidianGoldBorderBrush = Brush.linearGradient(
    colors = listOf(GoldChampagne.copy(alpha = 0.65f), ObsidianBorder, GoldRich.copy(alpha = 0.45f))
)
