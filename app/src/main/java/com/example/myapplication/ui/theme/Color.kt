package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Premium Commercial Color Palette
val EmeraldPrimary = Color(0xFF0F766E)
val EmeraldOnPrimary = Color(0xFFFFFFFF)
val EmeraldPrimaryContainer = Color(0xFFCCFBF1)
val EmeraldOnPrimaryContainer = Color(0xFF115E59)

val OceanSecondary = Color(0xFF1E40AF)
val OceanOnSecondary = Color(0xFFFFFFFF)
val OceanSecondaryContainer = Color(0xFFDBEAFE)
val OceanOnSecondaryContainer = Color(0xFF1E3A8A)

val PremiumSoftBackground = Color(0xFFF8FAFC)
val PremiumSoftSurface = Color(0xFFFFFFFF)
val PremiumSurfaceContainer = Color(0xFFF1F5F9)
val PremiumBorderStroke = Color(0xFFE2E8F0)

// Premium Dark Color Palette
val EmeraldPrimaryDark = Color(0xFF2DD4BF)
val EmeraldOnPrimaryDark = Color(0xFF042F2E)
val EmeraldPrimaryContainerDark = Color(0xFF134E4A)

val OceanSecondaryDark = Color(0xFF93C5FD)
val OceanOnSecondaryDark = Color(0xFF1E3A8A)
val OceanSecondaryContainerDark = Color(0xFF1E40AF)

val PremiumDarkBackground = Color(0xFF0F172A)
val PremiumDarkSurface = Color(0xFF1E293B)
val PremiumDarkSurfaceContainer = Color(0xFF334155)
val PremiumDarkBorderStroke = Color(0xFF475569)

// Gradient Brushes
val HeroEmeraldGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF0D9488), Color(0xFF0F766E))
)

val HeroOceanGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
)

val SoftBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFF0FDF4), Color(0xFFF8FAFC))
)