package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════════════════════════
// PARENTAL GUARD — ULTRA-PREMIUM MULTI-THEME COLOR SYSTEM
// ═══════════════════════════════════════════════════════════════

// ── Semantic Accent Colors (shared across all themes) ──
val BrandIndigo = Color(0xFF4F46E5)
val BrandIndigoLight = Color(0xFF818CF8)
val BrandIndigoDark = Color(0xFF3730A3)
val BrandIndigoContainer = Color(0xFFEEF2FF)
val BrandOnIndigoContainer = Color(0xFF312E81)

val BrandCyan = Color(0xFF0EA5E9)
val BrandCyanContainer = Color(0xFFE0F2FE)
val BrandOnCyanContainer = Color(0xFF0369A1)

val BrandEmerald = Color(0xFF10B981)
val BrandEmeraldContainer = Color(0xFFD1FAE5)
val BrandOnEmeraldContainer = Color(0xFF065F46)

val BrandAmber = Color(0xFFF59E0B)
val BrandAmberContainer = Color(0xFFFEF3C7)
val BrandOnAmberContainer = Color(0xFF92400E)

val BrandRose = Color(0xFFF43F5E)
val BrandRoseContainer = Color(0xFFFFE4E6)
val BrandOnRoseContainer = Color(0xFF9F1239)

// ═══════════════════════════════════════════════════════
// THEME 1: MIDNIGHT OBSIDIAN (Default Dark)
// Deep matte black with soft indigo luminance
// ═══════════════════════════════════════════════════════
object MidnightObsidian {
    val background = Color(0xFF08080C)
    val surface = Color(0xFF121218)
    val surfaceElevated = Color(0xFF1C1C24)
    val surfaceContainer = Color(0xFF16161E)
    val surfaceContainerHigh = Color(0xFF20202A)
    val onBackground = Color(0xFFF0F0F5)
    val onSurface = Color(0xFFF0F0F5)
    val onSurfaceVariant = Color(0xFF9898A8)
    val outline = Color(0xFF35354A)
    val outlineVariant = Color(0xFF2A2A3A)
    val primary = Color(0xFF818CF8)
    val onPrimary = Color(0xFF121218)
    val primaryContainer = Color(0xFF3730A3)
    val onPrimaryContainer = Color(0xFFE0E7FF)
    val secondary = Color(0xFF06D6A0)
    val onSecondary = Color(0xFF121218)
    val secondaryContainer = Color(0xFF064E3B)
    val onSecondaryContainer = Color(0xFFD1FAE5)
    val tertiary = Color(0xFFFBBF24)
    val onTertiary = Color(0xFF121218)
    val error = Color(0xFFF87171)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFF121218)
    val onErrorContainer = Color(0xFFFEE2E2)
    // Glass tokens
    val glassTint = Color(0xFF000000)
    val glassTintAlpha = 0.30f
    val glassBorderColor = Color(0xFFFFFFFF)
    val glassBorderAlpha = 0.12f
    val glassBlurRadius = 20 // dp
    // Accent gradient
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF818CF8), Color(0xFF6366F1)))
    val heroGlow = Color(0xFF6366F1)
}

// ═══════════════════════════════════════════════════════
// THEME 2: AURORA FROST (Premium Light)
// Clean frost with deep indigo accents
// ═══════════════════════════════════════════════════════
object AuroraFrost {
    val background = Color(0xFFF0F4F8)
    val surface = Color(0xFFFFFFFF)
    val surfaceElevated = Color(0xFFF8FAFC)
    val surfaceContainer = Color(0xFFF1F5F9)
    val surfaceContainerHigh = Color(0xFFE2E8F0)
    val onBackground = Color(0xFF0F172A)
    val onSurface = Color(0xFF0F172A)
    val onSurfaceVariant = Color(0xFF64748B)
    val outline = Color(0xFFCBD5E1)
    val outlineVariant = Color(0xFFE2E8F0)
    val primary = Color(0xFF4F46E5)
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFFEEF2FF)
    val onPrimaryContainer = Color(0xFF312E81)
    val secondary = Color(0xFF0EA5E9)
    val onSecondary = Color(0xFFFFFFFF)
    val secondaryContainer = Color(0xFFE0F2FE)
    val onSecondaryContainer = Color(0xFF0369A1)
    val tertiary = Color(0xFF10B981)
    val onTertiary = Color(0xFFFFFFFF)
    val error = Color(0xFFEF4444)
    val errorContainer = Color(0xFFFEE2E2)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFF991B1B)
    val glassTint = Color(0xFFFFFFFF)
    val glassTintAlpha = 0.60f
    val glassBorderColor = Color(0xFF000000)
    val glassBorderAlpha = 0.08f
    val glassBlurRadius = 20
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFF4F46E5)))
    val heroGlow = Color(0xFF4F46E5)
}

// ═══════════════════════════════════════════════════════
// THEME 3: COSMIC VIOLET (Deep Purple Dark)
// Nebula-inspired purple depth with lavender glow
// ═══════════════════════════════════════════════════════
object CosmicViolet {
    val background = Color(0xFF0F0A1A)
    val surface = Color(0xFF1E1033)
    val surfaceElevated = Color(0xFF2D1B4E)
    val surfaceContainer = Color(0xFF1A0E2A)
    val surfaceContainerHigh = Color(0xFF261540)
    val onBackground = Color(0xFFF5F0FF)
    val onSurface = Color(0xFFF5F0FF)
    val onSurfaceVariant = Color(0xFFA78BFA)
    val outline = Color(0xFF4C2882)
    val outlineVariant = Color(0xFF3B1F6E)
    val primary = Color(0xFFA78BFA)
    val onPrimary = Color(0xFF1E1033)
    val primaryContainer = Color(0xFF5B21B6)
    val onPrimaryContainer = Color(0xFFEDE9FE)
    val secondary = Color(0xFFF472B6)
    val onSecondary = Color(0xFF1E1033)
    val secondaryContainer = Color(0xFF831843)
    val onSecondaryContainer = Color(0xFFFCE7F3)
    val tertiary = Color(0xFF67E8F9)
    val onTertiary = Color(0xFF1E1033)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF881337)
    val onError = Color(0xFF1E1033)
    val onErrorContainer = Color(0xFFFFE4E6)
    val glassTint = Color(0xFF1E1033)
    val glassTintAlpha = 0.40f
    val glassBorderColor = Color(0xFFA78BFA)
    val glassBorderAlpha = 0.15f
    val glassBlurRadius = 24
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFA78BFA), Color(0xFF7C3AED)))
    val heroGlow = Color(0xFF7C3AED)
}

// ═══════════════════════════════════════════════════════
// THEME 4: EMERALD DEPTH (Forest Dark)
// Deep teal with emerald luminescence
// ═══════════════════════════════════════════════════════
object EmeraldDepth {
    val background = Color(0xFF071210)
    val surface = Color(0xFF0D1F1C)
    val surfaceElevated = Color(0xFF153330)
    val surfaceContainer = Color(0xFF0F1E1A)
    val surfaceContainerHigh = Color(0xFF1A2E2A)
    val onBackground = Color(0xFFECFDF5)
    val onSurface = Color(0xFFECFDF5)
    val onSurfaceVariant = Color(0xFF6EE7B7)
    val outline = Color(0xFF1C4A42)
    val outlineVariant = Color(0xFF15403A)
    val primary = Color(0xFF34D399)
    val onPrimary = Color(0xFF0D1F1C)
    val primaryContainer = Color(0xFF065F46)
    val onPrimaryContainer = Color(0xFFD1FAE5)
    val secondary = Color(0xFF06B6D4)
    val onSecondary = Color(0xFF0D1F1C)
    val secondaryContainer = Color(0xFF164E63)
    val onSecondaryContainer = Color(0xFFCFFAFE)
    val tertiary = Color(0xFFA3E635)
    val onTertiary = Color(0xFF0D1F1C)
    val error = Color(0xFFF87171)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFF0D1F1C)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF0D1F1C)
    val glassTintAlpha = 0.35f
    val glassBorderColor = Color(0xFF34D399)
    val glassBorderAlpha = 0.12f
    val glassBlurRadius = 20
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF34D399), Color(0xFF059669)))
    val heroGlow = Color(0xFF059669)
}

// ═══════════════════════════════════════════════════════
// THEME 5: SUNSET ROSE (Warm Dark)
// Deep burgundy with rose-gold luminescence
// ═══════════════════════════════════════════════════════
object SunsetRose {
    val background = Color(0xFF120B10)
    val surface = Color(0xFF1F1218)
    val surfaceElevated = Color(0xFF331D28)
    val surfaceContainer = Color(0xFF1A1016)
    val surfaceContainerHigh = Color(0xFF2A1A22)
    val onBackground = Color(0xFFFFF1F2)
    val onSurface = Color(0xFFFFF1F2)
    val onSurfaceVariant = Color(0xFFFDA4AF)
    val outline = Color(0xFF5C2135)
    val outlineVariant = Color(0xFF4A1A2C)
    val primary = Color(0xFFFB7185)
    val onPrimary = Color(0xFF1F1218)
    val primaryContainer = Color(0xFF9F1239)
    val onPrimaryContainer = Color(0xFFFFE4E6)
    val secondary = Color(0xFFFBBF24)
    val onSecondary = Color(0xFF1F1218)
    val secondaryContainer = Color(0xFF78350F)
    val onSecondaryContainer = Color(0xFFFEF3C7)
    val tertiary = Color(0xFFFB923C)
    val onTertiary = Color(0xFF1F1218)
    val error = Color(0xFFF87171)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFF1F1218)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF1F1218)
    val glassTintAlpha = 0.35f
    val glassBorderColor = Color(0xFFFB7185)
    val glassBorderAlpha = 0.12f
    val glassBlurRadius = 20
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48)))
    val heroGlow = Color(0xFFE11D48)
}

// ═══════════════════════════════════════════════════════
// LEGACY COMPAT — Preserved for existing references
// ═══════════════════════════════════════════════════════
val SurfaceLight = AuroraFrost.surface
val BackgroundLight = AuroraFrost.background
val SurfaceContainerLight = AuroraFrost.surfaceContainer
val SurfaceContainerHighLight = AuroraFrost.surfaceContainerHigh
val OutlineLight = AuroraFrost.outline
val TextPrimaryLight = AuroraFrost.onBackground
val TextSecondaryLight = AuroraFrost.onSurfaceVariant

val SurfaceDark = MidnightObsidian.surface
val BackgroundDark = MidnightObsidian.background
val SurfaceContainerDark = MidnightObsidian.surfaceContainer
val SurfaceContainerHighDark = MidnightObsidian.surfaceContainerHigh
val OutlineDark = MidnightObsidian.outline
val TextPrimaryDark = MidnightObsidian.onBackground
val TextSecondaryDark = MidnightObsidian.onSurfaceVariant

// Modern Gradients (legacy compatibility)
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF6366F1), Color(0xFF4F46E5))
)

val AccentGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF06B6D4), Color(0xFF3B82F6))
)

val SuccessGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF10B981), Color(0xFF059669))
)

val WarningGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFF59E0B), Color(0xFFD97706))
)

val DangerGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFF43F5E), Color(0xFFE11D48))
)

val CardGlowGradient = Brush.verticalGradient(
    colors = listOf(Color(0x084F46E5), Color(0x00FFFFFF))
)
