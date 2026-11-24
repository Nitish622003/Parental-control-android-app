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
// THEME 1: MIDNIGHT OBSIDIAN & CHAMPAGNE TITANIUM
// Ultra-luxury private client aesthetic (Revolut Ultra / Amex Centurion)
// ═══════════════════════════════════════════════════════
object MidnightObsidian {
    val background = Color(0xFF090A10)
    val surface = Color(0xFF131520)
    val surfaceElevated = Color(0xFF1B1E2E)
    val surfaceContainer = Color(0xFF171A28)
    val surfaceContainerHigh = Color(0xFF22263A)
    val onBackground = Color(0xFFF5F5F7)
    val onSurface = Color(0xFFF5F5F7)
    val onSurfaceVariant = Color(0xFFA0A5B5)
    val outline = Color(0xFF3B4055)
    val outlineVariant = Color(0xFF282C3D)
    val primary = Color(0xFFE5C378) // Champagne Gold
    val onPrimary = Color(0xFF1A1505)
    val primaryContainer = Color(0xFF423714)
    val onPrimaryContainer = Color(0xFFFDF4DC)
    val secondary = Color(0xFF818CF8) // Electric Indigo
    val onSecondary = Color(0xFF0D102A)
    val secondaryContainer = Color(0xFF2A316E)
    val onSecondaryContainer = Color(0xFFE0E7FF)
    val tertiary = Color(0xFF50C878) // Emerald Private Banking Status
    val onTertiary = Color(0xFF051C0E)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFF121218)
    val onErrorContainer = Color(0xFFFEE2E2)
    // Glass tokens
    val glassTint = Color(0xFF131520)
    val glassTintAlpha = 0.40f
    val glassBorderColor = Color(0xFFE5C378)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 24 // dp
    // Accent gradient
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFE5C378), Color(0xFFD4AF37)))
    val heroGlow = Color(0xFFD4AF37)
}

// ═══════════════════════════════════════════════════════
// THEME 2: AURORA FROST / CASHMERE & BRONZE (Editorial Light)
// Scandinavian luxury advisory aesthetic (Warm alabaster & pure glass)
// ═══════════════════════════════════════════════════════
object AuroraFrost {
    val background = Color(0xFFF7F6F2) // Warm Alabaster Canvas
    val surface = Color(0xFFFFFFFF)
    val surfaceElevated = Color(0xFFFFFFFF)
    val surfaceContainer = Color(0xFFEFECE6) // Cashmere Putty
    val surfaceContainerHigh = Color(0xFFE4DFD5)
    val onBackground = Color(0xFF141312) // Espresso Umber
    val onSurface = Color(0xFF141312)
    val onSurfaceVariant = Color(0xFF6B655B) // Muted Bronze Gray
    val outline = Color(0xFFD6CFC4)
    val outlineVariant = Color(0xFFE5E0D8)
    val primary = Color(0xFF967850) // Cognac Bronze Accent
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFFF4ECE1)
    val onPrimaryContainer = Color(0xFF4A381F)
    val secondary = Color(0xFF2A5A44) // Deep Racing Green
    val onSecondary = Color(0xFFFFFFFF)
    val secondaryContainer = Color(0xFFD9EBDD)
    val onSecondaryContainer = Color(0xFF0F2E1E)
    val tertiary = Color(0xFFC27D38) // Warm Amber
    val onTertiary = Color(0xFFFFFFFF)
    val error = Color(0xFFDC2626)
    val errorContainer = Color(0xFFFEE2E2)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFF991B1B)
    val glassTint = Color(0xFFFFFFFF)
    val glassTintAlpha = 0.70f
    val glassBorderColor = Color(0xFF967850)
    val glassBorderAlpha = 0.20f
    val glassBlurRadius = 24
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF967850), Color(0xFFB89B6C)))
    val heroGlow = Color(0xFF967850)
}

// ═══════════════════════════════════════════════════════
// THEME 3: COSMIC VIOLET (VisionOS Cyber-Luxury)
// Deep ultraviolet midnight with royal amethyst glow
// ═══════════════════════════════════════════════════════
object CosmicViolet {
    val background = Color(0xFF080412) // Ultraviolet Midnight Canvas
    val surface = Color(0xFF160B28) // Deep Amethyst Glass Surface
    val surfaceElevated = Color(0xFF24123E)
    val surfaceContainer = Color(0xFF140A24)
    val surfaceContainerHigh = Color(0xFF22113D)
    val onBackground = Color(0xFFFAF5FF)
    val onSurface = Color(0xFFFAF5FF)
    val onSurfaceVariant = Color(0xFFBCA5E6)
    val outline = Color(0xFF4A257A)
    val outlineVariant = Color(0xFF331859)
    val primary = Color(0xFFA78BFA) // Electric Lavender
    val onPrimary = Color(0xFF120524)
    val primaryContainer = Color(0xFF5B21B6)
    val onPrimaryContainer = Color(0xFFEDE9FE)
    val secondary = Color(0xFFF472B6) // Hot Pink Rose
    val onSecondary = Color(0xFF1E1033)
    val secondaryContainer = Color(0xFF831843)
    val onSecondaryContainer = Color(0xFFFCE7F3)
    val tertiary = Color(0xFF38BDF8) // Ice Blue
    val onTertiary = Color(0xFF041926)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF881337)
    val onError = Color(0xFF1E1033)
    val onErrorContainer = Color(0xFFFFE4E6)
    val glassTint = Color(0xFF160B28)
    val glassTintAlpha = 0.40f
    val glassBorderColor = Color(0xFFA78BFA)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 24
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFA78BFA), Color(0xFF7C3AED)))
    val heroGlow = Color(0xFF7C3AED)
}

// ═══════════════════════════════════════════════════════
// ═══════════════════════════════════════════════════════
// THEME 4: EMERALD DEPTH / ABYSSAL PINE (Private Forest)
// Bioluminescent spruce & mint luxury
// ═══════════════════════════════════════════════════════
object EmeraldDepth {
    val background = Color(0xFF050E0B) // Abyssal Pine Canvas
    val surface = Color(0xFF0C1C16) // Deep Spruce Container
    val surfaceElevated = Color(0xFF142B23)
    val surfaceContainer = Color(0xFF0E221B)
    val surfaceContainerHigh = Color(0xFF18362B)
    val onBackground = Color(0xFFF0FDF4)
    val onSurface = Color(0xFFF0FDF4)
    val onSurfaceVariant = Color(0xFF86A896) // Desaturated Sage
    val outline = Color(0xFF234B3C)
    val outlineVariant = Color(0xFF18362B)
    val primary = Color(0xFF2EE69B) // Bioluminescent Mint
    val onPrimary = Color(0xFF021B10)
    val primaryContainer = Color(0xFF07452A)
    val onPrimaryContainer = Color(0xFFD1FAE5)
    val secondary = Color(0xFF06D6A0) // Seafoam
    val onSecondary = Color(0xFF021B10)
    val secondaryContainer = Color(0xFF0B4E38)
    val onSecondaryContainer = Color(0xFFCFFAFE)
    val tertiary = Color(0xFFE5C378) // Gold Accent
    val onTertiary = Color(0xFF1A1505)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFF0C1C16)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF0C1C16)
    val glassTintAlpha = 0.40f
    val glassBorderColor = Color(0xFF2EE69B)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 24
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF2EE69B), Color(0xFF06D6A0)))
    val heroGlow = Color(0xFF2EE69B)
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
