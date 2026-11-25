package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════════════════════════
// PARENTAL GUARD — LUXURY & HIGH-CLASS MULTI-THEME COLOR SYSTEM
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
// THEME 1: STRIPE & LINEAR NOCTURNE
// Deep Cosmic Slate with Bioluminescent Emerald & Electric Iris
// (Inspiration: Stripe Infrastructure + Linear.app + Arc Browser)
// ═══════════════════════════════════════════════════════
object StripeLinearNocturne {
    val background = Color(0xFF080B11)
    val surface = Color(0xFF0E1420)
    val surfaceElevated = Color(0xFF172030)
    val surfaceContainer = Color(0xFF111927)
    val surfaceContainerHigh = Color(0xFF1E293B)
    val onBackground = Color(0xFFF8FAFC)
    val onSurface = Color(0xFFF8FAFC)
    val onSurfaceVariant = Color(0xFF94A3B8)
    val outline = Color(0xFF1E293B)
    val outlineVariant = Color(0xFF172030)
    val primary = Color(0xFF00E5A3) // Bioluminescent Emerald
    val onPrimary = Color(0xFF021B10)
    val primaryContainer = Color(0xFF064E3B)
    val onPrimaryContainer = Color(0xFFA7F3D0)
    val secondary = Color(0xFF6366F1) // Electric Iris
    val onSecondary = Color(0xFFFFFFFF)
    val secondaryContainer = Color(0xFF312E81)
    val onSecondaryContainer = Color(0xFFE0E7FF)
    val tertiary = Color(0xFF38BDF8) // Cyan / Ice
    val onTertiary = Color(0xFF082F49)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF881337)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFE4E6)
    // Glass tokens
    val glassTint = Color(0xFF0E1420)
    val glassTintAlpha = 0.55f
    val glassBorderColor = Color(0xFF00E5A3)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 28 // dp
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFF00E5A3)))
    val heroGlow = Color(0xFF00E5A3)
}

// ═══════════════════════════════════════════════════════
// THEME 2: ROLEX & CALM NORDIC SAGE
// Deep Obsidian Forest with Frosted Sage Glass & Champagne Accents
// (Inspiration: Rolex Horology Showcase + Calm App + Scandinavian)
// ═══════════════════════════════════════════════════════
object RolexCalmSage {
    val background = Color(0xFF0A0D0B)
    val surface = Color(0xFF121A15)
    val surfaceElevated = Color(0xFF1A2620)
    val surfaceContainer = Color(0xFF141F18)
    val surfaceContainerHigh = Color(0xFF203328)
    val onBackground = Color(0xFFF2F5F3)
    val onSurface = Color(0xFFF2F5F3)
    val onSurfaceVariant = Color(0xFF8A9E91)
    val outline = Color(0xFF243B2E)
    val outlineVariant = Color(0xFF1A2B21)
    val primary = Color(0xFF52B788) // Nordic Sage
    val onPrimary = Color(0xFF042111)
    val primaryContainer = Color(0xFF1B4332)
    val onPrimaryContainer = Color(0xFFD8F3DC)
    val secondary = Color(0xFFD4AF37) // Champagne Gold
    val onSecondary = Color(0xFF241C04)
    val secondaryContainer = Color(0xFF4A3C08)
    val onSecondaryContainer = Color(0xFFFBF1D5)
    val tertiary = Color(0xFF74C69D)
    val onTertiary = Color(0xFF062D1B)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF121A15)
    val glassTintAlpha = 0.60f
    val glassBorderColor = Color(0xFF52B788)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF52B788), Color(0xFFD4AF37)))
    val heroGlow = Color(0xFF52B788)
}

// ═══════════════════════════════════════════════════════
// THEME 3: APPLE & PITCH LIQUID TITANIUM
// Smoked Glass Monolith with Sapphire Micro-Glows & Pure White Typography
// (Inspiration: Apple Vision Pro Spatial UI + Pitch.com + Vercel Noir)
// ═══════════════════════════════════════════════════════
object ApplePitchTitanium {
    val background = Color(0xFF0A0A0E)
    val surface = Color(0xFF16161C)
    val surfaceElevated = Color(0xFF202028)
    val surfaceContainer = Color(0xFF181822)
    val surfaceContainerHigh = Color(0xFF262634)
    val onBackground = Color(0xFFFFFFFF)
    val onSurface = Color(0xFFFFFFFF)
    val onSurfaceVariant = Color(0xFFA1A1AA)
    val outline = Color(0xFF2C2C3A)
    val outlineVariant = Color(0xFF20202C)
    val primary = Color(0xFF3B82F6) // Sapphire Blue
    val onPrimary = Color(0xFF021B47)
    val primaryContainer = Color(0xFF1E3A8A)
    val onPrimaryContainer = Color(0xFFDBEAFE)
    val secondary = Color(0xFFA855F7) // Soft Lavender
    val onSecondary = Color(0xFF260547)
    val secondaryContainer = Color(0xFF581C87)
    val onSecondaryContainer = Color(0xFFF3E8FF)
    val tertiary = Color(0xFF60A5FA)
    val onTertiary = Color(0xFF041938)
    val error = Color(0xFFF87171)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF16161C)
    val glassTintAlpha = 0.55f
    val glassBorderColor = Color(0xFF3B82F6)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFFA855F7)))
    val heroGlow = Color(0xFF3B82F6)
}

// ═══════════════════════════════════════════════════════
// THEME 4: AWWWARDS SUNSET NOIR
// Deep Mulberry Velvet with Warm Amber Glow & Desert Rose Highlights
// (Inspiration: Awwwards Site of the Year 2024 + Framer Luxury Templates)
// ═══════════════════════════════════════════════════════
object AwwwardsSunsetNoir {
    val background = Color(0xFF0C0A12)
    val surface = Color(0xFF181222)
    val surfaceElevated = Color(0xFF241B32)
    val surfaceContainer = Color(0xFF1A1426)
    val surfaceContainerHigh = Color(0xFF2B1E3B)
    val onBackground = Color(0xFFFAF7F5)
    val onSurface = Color(0xFFFAF7F5)
    val onSurfaceVariant = Color(0xFFA89EB5)
    val outline = Color(0xFF3B2A50)
    val outlineVariant = Color(0xFF291C38)
    val primary = Color(0xFFF59E0B) // Radiant Warm Amber
    val onPrimary = Color(0xFF261601)
    val primaryContainer = Color(0xFF78350F)
    val onPrimaryContainer = Color(0xFFFEF3C7)
    val secondary = Color(0xFFFB7185) // Desert Rose
    val onSecondary = Color(0xFF380712)
    val secondaryContainer = Color(0xFF881337)
    val onSecondaryContainer = Color(0xFFFFE4E6)
    val tertiary = Color(0xFFF43F5E)
    val onTertiary = Color(0xFF380712)
    val error = Color(0xFFF87171)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF181222)
    val glassTintAlpha = 0.55f
    val glassBorderColor = Color(0xFFF59E0B)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFFB7185)))
    val heroGlow = Color(0xFFF59E0B)
}

// ═══════════════════════════════════════════════════════
// THEME 5: CALM & HATCH MIDNIGHT SANCTUARY
// Nocturnal Navy with Warm Amber Nightlight Glow & Serene Seafoam Accents
// (Inspiration: Calm App + Hatch Sleep Rest + Headspace Night Mode)
// ═══════════════════════════════════════════════════════
object CalmHatchSanctuary {
    val background = Color(0xFF0B0E14)
    val surface = Color(0xFF141A24)
    val surfaceElevated = Color(0xFF1E2636)
    val surfaceContainer = Color(0xFF161E2A)
    val surfaceContainerHigh = Color(0xFF243044)
    val onBackground = Color(0xFFF1F5F9)
    val onSurface = Color(0xFFF1F5F9)
    val onSurfaceVariant = Color(0xFF8E9CAE)
    val outline = Color(0xFF243044)
    val outlineVariant = Color(0xFF1A2230)
    val primary = Color(0xFF4EBAA8) // Serene Seafoam
    val onPrimary = Color(0xFF03211C)
    val primaryContainer = Color(0xFF134E44)
    val onPrimaryContainer = Color(0xFFCCFBF1)
    val secondary = Color(0xFFF4A261) // Mindful Peach / Warm Amber
    val onSecondary = Color(0xFF2B1504)
    val secondaryContainer = Color(0xFF6B390D)
    val onSecondaryContainer = Color(0xFFFFEDD5)
    val tertiary = Color(0xFF9B8EE8) // Muted Lavender
    val onTertiary = Color(0xFF171236)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF881337)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFE4E6)
    val glassTint = Color(0xFF141A24)
    val glassTintAlpha = 0.60f
    val glassBorderColor = Color(0xFF4EBAA8)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF4EBAA8), Color(0xFFF4A261)))
    val heroGlow = Color(0xFF4EBAA8)
}

// ═══════════════════════════════════════════════════════
// THEME 6: WISE & MONZO NEO-FINTECH
// Organic Forest Charcoal with Fast Green Metrics & Soft Coral Accents
// (Inspiration: Wise Rebrand + Monzo Dark Mode + High-Density Banking)
// ═══════════════════════════════════════════════════════
object WiseMonzoFintech {
    val background = Color(0xFF0C120C)
    val surface = Color(0xFF141D14)
    val surfaceElevated = Color(0xFF1D2A1D)
    val surfaceContainer = Color(0xFF172217)
    val surfaceContainerHigh = Color(0xFF253625)
    val onBackground = Color(0xFFF6F8F5)
    val onSurface = Color(0xFFF6F8F5)
    val onSurfaceVariant = Color(0xFF879B87)
    val outline = Color(0xFF273A27)
    val outlineVariant = Color(0xFF1B291B)
    val primary = Color(0xFF9FE870) // Wise Fast Green
    val onPrimary = Color(0xFF112903)
    val primaryContainer = Color(0xFF2B570F)
    val onPrimaryContainer = Color(0xFFE2FBD2)
    val secondary = Color(0xFFFF5449) // Monzo Hot Coral
    val onSecondary = Color(0xFF330805)
    val secondaryContainer = Color(0xFF7A1813)
    val onSecondaryContainer = Color(0xFFFFDAD6)
    val tertiary = Color(0xFF00C2A8) // Growth Teal
    val onTertiary = Color(0xFF002923)
    val error = Color(0xFFFF5449)
    val errorContainer = Color(0xFF7A1813)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFDAD6)
    val glassTint = Color(0xFF141D14)
    val glassTintAlpha = 0.60f
    val glassBorderColor = Color(0xFF9FE870)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF9FE870), Color(0xFF00C2A8)))
    val heroGlow = Color(0xFF9FE870)
}

// ═══════════════════════════════════════════════════════
// THEME 7: EDITORIAL ALABASTER / AURORA FROST (Daylight Light Mode)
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
// THEME 8: MIDNIGHT OBSIDIAN & CHAMPAGNE TITANIUM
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
    val glassTint = Color(0xFF131520)
    val glassTintAlpha = 0.40f
    val glassBorderColor = Color(0xFFE5C378)
    val glassBorderAlpha = 0.25f
    val glassBlurRadius = 24
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFE5C378), Color(0xFFD4AF37)))
    val heroGlow = Color(0xFFD4AF37)
}

// ═══════════════════════════════════════════════════════
// THEME 9: STUDIO GHIBLI SPIRIT FOREST
// Deep Sacred Wood with Totoro Moss Greens, Ancient Mint & Firefly Amber
// (Inspiration: Totoro, Mononoke & Spirited Away Nature Palettes)
// ═══════════════════════════════════════════════════════
object GhibliSpiritForest {
    val background = Color(0xFF0B120C)
    val surface = Color(0xFF132016)
    val surfaceElevated = Color(0xFF1B2C1F)
    val surfaceContainer = Color(0xFF16261A)
    val surfaceContainerHigh = Color(0xFF223827)
    val onBackground = Color(0xFFF3F7F4)
    val onSurface = Color(0xFFF3F7F4)
    val onSurfaceVariant = Color(0xFF8BA592)
    val outline = Color(0xFF243C2A)
    val outlineVariant = Color(0xFF1A2E20)
    val primary = Color(0xFF4EBA75) // Ghibli Moss Green
    val onPrimary = Color(0xFF02210E)
    val primaryContainer = Color(0xFF1A4A28)
    val onPrimaryContainer = Color(0xFFD4F5DE)
    val secondary = Color(0xFFF4B942) // Firefly Amber
    val onSecondary = Color(0xFF2C1E03)
    val secondaryContainer = Color(0xFF5E4208)
    val onSecondaryContainer = Color(0xFFFDF0D5)
    val tertiary = Color(0xFF74C69D) // Ancient Forest Mint
    val onTertiary = Color(0xFF032616)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF132016)
    val glassTintAlpha = 0.60f
    val glassBorderColor = Color(0xFF4EBA75)
    val glassBorderAlpha = 0.28f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF4EBA75), Color(0xFFF4B942)))
    val heroGlow = Color(0xFF4EBA75)
}

// ═══════════════════════════════════════════════════════
// THEME 10: MAKOTO SHINKAI TWILIGHT COMET
// Kataware-doki Indigo Horizon with Magic Hour Magenta & Comet Tail Cyan
// (Inspiration: Your Name (Kimi no Na wa) & Suzume Celestial Twilight)
// ═══════════════════════════════════════════════════════
object ShinkaiTwilight {
    val background = Color(0xFF0B0C1E)
    val surface = Color(0xFF151632)
    val surfaceElevated = Color(0xFF1F2148)
    val surfaceContainer = Color(0xFF1C1E40)
    val surfaceContainerHigh = Color(0xFF272A58)
    val onBackground = Color(0xFFF5F6FF)
    val onSurface = Color(0xFFF5F6FF)
    val onSurfaceVariant = Color(0xFFA2A6CD)
    val outline = Color(0xFF333866)
    val outlineVariant = Color(0xFF24274B)
    val primary = Color(0xFF38E1FF) // Tiamat Comet Cyan
    val onPrimary = Color(0xFF002730)
    val primaryContainer = Color(0xFF004D5E)
    val onPrimaryContainer = Color(0xFFCEF6FF)
    val secondary = Color(0xFFFF5B94) // Magic Hour Twilight Pink
    val onSecondary = Color(0xFF380016)
    val secondaryContainer = Color(0xFF6B1238)
    val onSecondaryContainer = Color(0xFFFFD9E6)
    val tertiary = Color(0xFF7E57C2) // Deep Starlight Violet
    val onTertiary = Color(0xFF1C0A38)
    val error = Color(0xFFF87171)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF151632)
    val glassTintAlpha = 0.55f
    val glassBorderColor = Color(0xFF38E1FF)
    val glassBorderAlpha = 0.30f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF38E1FF), Color(0xFFFF5B94)))
    val heroGlow = Color(0xFF38E1FF)
}

// ═══════════════════════════════════════════════════════
// THEME 11: CYBERPUNK NEO-TOKYO HUD
// Tactical Void Black with Hologram Cyan & Optical Yellow HUD Brackets
// (Inspiration: Cyberpunk 2077 HUD + Blade Runner + Tactical Military FUI)
// ═══════════════════════════════════════════════════════
object CyberpunkHud {
    val background = Color(0xFF06080F)
    val surface = Color(0xFF0C101C)
    val surfaceElevated = Color(0xFF141B2D)
    val surfaceContainer = Color(0xFF101828)
    val surfaceContainerHigh = Color(0xFF1A2640)
    val onBackground = Color(0xFFE2F3FD)
    val onSurface = Color(0xFFE2F3FD)
    val onSurfaceVariant = Color(0xFF7B93AC)
    val outline = Color(0xFF1E2E48)
    val outlineVariant = Color(0xFF141F32)
    val primary = Color(0xFF00F0FF) // Arasaka Hologram Cyan
    val onPrimary = Color(0xFF00292E)
    val primaryContainer = Color(0xFF004D54)
    val onPrimaryContainer = Color(0xFFCCFBFF)
    val secondary = Color(0xFFFFE600) // Hazard Yellow
    val onSecondary = Color(0xFF2E2900)
    val secondaryContainer = Color(0xFF5E5300)
    val onSecondaryContainer = Color(0xFFFFF9C4)
    val tertiary = Color(0xFFFF0055) // Neon Overdrive Rose
    val onTertiary = Color(0xFF3B0014)
    val error = Color(0xFFFF0055)
    val errorContainer = Color(0xFF660022)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFD1DC)
    val glassTint = Color(0xFF0C101C)
    val glassTintAlpha = 0.65f
    val glassBorderColor = Color(0xFF00F0FF)
    val glassBorderAlpha = 0.35f
    val glassBlurRadius = 20
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFFFFE600)))
    val heroGlow = Color(0xFF00F0FF)
}

// ═══════════════════════════════════════════════════════
// THEME 12: JAPANESE ZEN WABI-SABI CLAYMORPHISM
// Soft Tactile Earth Sand with Ceremonial Matcha Green & Kyoto Terracotta
// (Inspiration: Japanese Rock Gardens + Warm Clay + Tactile 3D Soft Surfaces)
// ═══════════════════════════════════════════════════════
object ZenClaymorphism {
    val background = Color(0xFF161514)
    val surface = Color(0xFF201E1B)
    val surfaceElevated = Color(0xFF2B2824)
    val surfaceContainer = Color(0xFF262320)
    val surfaceContainerHigh = Color(0xFF332F2A)
    val onBackground = Color(0xFFF7F5F2)
    val onSurface = Color(0xFFF7F5F2)
    val onSurfaceVariant = Color(0xFFA8A39C)
    val outline = Color(0xFF3D3833)
    val outlineVariant = Color(0xFF2E2A26)
    val primary = Color(0xFF8FA876) // Matcha Ceremony Green
    val onPrimary = Color(0xFF1A2613)
    val primaryContainer = Color(0xFF324424)
    val onPrimaryContainer = Color(0xFFE2EDD9)
    val secondary = Color(0xFFC97D58) // Kyoto Terracotta
    val onSecondary = Color(0xFF2E1306)
    val secondaryContainer = Color(0xFF5E2B14)
    val onSecondaryContainer = Color(0xFFFCE7DE)
    val tertiary = Color(0xFFD4B483) // Bamboo Cane Gold
    val onTertiary = Color(0xFF2B2110)
    val error = Color(0xFFE06C75)
    val errorContainer = Color(0xFF662228)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFD1D5)
    val glassTint = Color(0xFF201E1B)
    val glassTintAlpha = 0.70f
    val glassBorderColor = Color(0xFF8FA876)
    val glassBorderAlpha = 0.22f
    val glassBlurRadius = 32
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF8FA876), Color(0xFFC97D58)))
    val heroGlow = Color(0xFF8FA876)
}

// ═══════════════════════════════════════════════════════
// THEME 13: HAUTE HORLOGERIE PATEK GUILLOCHÉ
// Celestial Obsidian Dial with 18K Rose Gold & Grand Feu Enamel Navy
// (Inspiration: Patek Philippe Grand Complications + Vacheron Constantin)
// ═══════════════════════════════════════════════════════
object PatekHorology {
    val background = Color(0xFF0A0C10)
    val surface = Color(0xFF121622)
    val surfaceElevated = Color(0xFF1A2030)
    val surfaceContainer = Color(0xFF161C2C)
    val surfaceContainerHigh = Color(0xFF222A40)
    val onBackground = Color(0xFFF6F8FA)
    val onSurface = Color(0xFFF6F8FA)
    val onSurfaceVariant = Color(0xFF9AA4B8)
    val outline = Color(0xFF2C364E)
    val outlineVariant = Color(0xFF1E2638)
    val primary = Color(0xFFE0A96D) // 18K Rose Gold
    val onPrimary = Color(0xFF261808)
    val primaryContainer = Color(0xFF4A3014)
    val onPrimaryContainer = Color(0xFFFBEADB)
    val secondary = Color(0xFF4A6B94) // Grand Feu Enamel Navy
    val onSecondary = Color(0xFF061424)
    val secondaryContainer = Color(0xFF162C46)
    val onSecondaryContainer = Color(0xFFD4E2F2)
    val tertiary = Color(0xFFC8D6E5) // Brushed Platinum Steel
    val onTertiary = Color(0xFF101924)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF121622)
    val glassTintAlpha = 0.55f
    val glassBorderColor = Color(0xFFE0A96D)
    val glassBorderAlpha = 0.28f
    val glassBlurRadius = 26
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFE0A96D), Color(0xFFC8D6E5)))
    val heroGlow = Color(0xFFE0A96D)
}

// ═══════════════════════════════════════════════════════
// THEME 14: JAPANESE KINTSUGI & URUSHI LACQUERWARE
// Glossy Roiro Black Lacquer with Hairline Gold Seams & Cinnabar Vermilion
// ═══════════════════════════════════════════════════════
object KintsugiUrushi {
    val background = Color(0xFF0E0E10)
    val surface = Color(0xFF1A191C)
    val surfaceElevated = Color(0xFF242226)
    val surfaceContainer = Color(0xFF161517)
    val surfaceContainerHigh = Color(0xFF2A282D)
    val onBackground = Color(0xFFF4F1EA)
    val onSurface = Color(0xFFF4F1EA)
    val onSurfaceVariant = Color(0xFF8F8A85)
    val outline = Color(0xFFD4AF37)
    val outlineVariant = Color(0xFF3A3428)
    val primary = Color(0xFFC83E2B) // Cinnabar Vermilion
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFF5E1A11)
    val onPrimaryContainer = Color(0xFFFFDAD4)
    val secondary = Color(0xFFD4AF37) // Maki-e Gold
    val onSecondary = Color(0xFF261C02)
    val secondaryContainer = Color(0xFF4D3A0A)
    val onSecondaryContainer = Color(0xFFFDF1D5)
    val tertiary = Color(0xFFECC86A)
    val onTertiary = Color(0xFF2A1E04)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF1A191C)
    val glassTintAlpha = 0.70f
    val glassBorderColor = Color(0xFFD4AF37)
    val glassBorderAlpha = 0.35f
    val glassBlurRadius = 24
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFD4AF37), Color(0xFFC83E2B)))
    val heroGlow = Color(0xFFD4AF37)
}

// ═══════════════════════════════════════════════════════
// THEME 15: MARIANA TRENCH BIOLUMINESCENCE
// Abyssal Deep Sea Void with Translucent Jellyfish Glass & Hyper-Neon Aqua
// ═══════════════════════════════════════════════════════
object MarianaBioluminescence {
    val background = Color(0xFF02070D)
    val surface = Color(0xFF06121E)
    val surfaceElevated = Color(0xFF0B1E32)
    val surfaceContainer = Color(0xFF091828)
    val surfaceContainerHigh = Color(0xFF10263E)
    val onBackground = Color(0xFFE0F7FA)
    val onSurface = Color(0xFFE0F7FA)
    val onSurfaceVariant = Color(0xFF7DA0B5)
    val outline = Color(0xFF00F2FF)
    val outlineVariant = Color(0xFF0D2E45)
    val primary = Color(0xFF00FFA3) // Hyper-Neon Aqua
    val onPrimary = Color(0xFF002919)
    val primaryContainer = Color(0xFF005234)
    val onPrimaryContainer = Color(0xFFB8FFE1)
    val secondary = Color(0xFF00F2FF) // Phosphor Cyan
    val onSecondary = Color(0xFF00282E)
    val secondaryContainer = Color(0xFF004F5C)
    val onSecondaryContainer = Color(0xFFB8F8FF)
    val tertiary = Color(0xFFFF2A85) // Jellyfish Tentacle Magenta
    val onTertiary = Color(0xFF3D001C)
    val error = Color(0xFFFF2A85)
    val errorContainer = Color(0xFF66002A)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFD1E3)
    val glassTint = Color(0xFF06121E)
    val glassTintAlpha = 0.55f
    val glassBorderColor = Color(0xFF00F2FF)
    val glassBorderAlpha = 0.35f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF00FFA3), Color(0xFF00F2FF)))
    val heroGlow = Color(0xFF00FFA3)
}

// ═══════════════════════════════════════════════════════
// THEME 16: RETRO 1984 OUTRUN SYNTHWAVE
// Deep Void Violet with Blazing Sunset Horizon Neon & Perspective Wireframe Grid
// ═══════════════════════════════════════════════════════
object OutrunSynthwave {
    val background = Color(0xFF08020F)
    val surface = Color(0xFF130826)
    val surfaceElevated = Color(0xFF21103D)
    val surfaceContainer = Color(0xFF1A0B33)
    val surfaceContainerHigh = Color(0xFF2A164C)
    val onBackground = Color(0xFFF4F9FF)
    val onSurface = Color(0xFFF4F9FF)
    val onSurfaceVariant = Color(0xFFB4C3D4)
    val outline = Color(0xFFFF007F)
    val outlineVariant = Color(0xFF3C1B66)
    val primary = Color(0xFFFF007F) // Neon Hot Pink
    val onPrimary = Color(0xFF2E0016)
    val primaryContainer = Color(0xFF610031)
    val onPrimaryContainer = Color(0xFFFFD6E8)
    val secondary = Color(0xFFFFD214) // Electric Sun Gold
    val onSecondary = Color(0xFF2B2300)
    val secondaryContainer = Color(0xFF544600)
    val onSecondaryContainer = Color(0xFFFFF0A8)
    val tertiary = Color(0xFF00F0FF) // Laser Cyan
    val onTertiary = Color(0xFF00292E)
    val error = Color(0xFFFF007F)
    val errorContainer = Color(0xFF610031)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFD6E8)
    val glassTint = Color(0xFF130826)
    val glassTintAlpha = 0.65f
    val glassBorderColor = Color(0xFFFF007F)
    val glassBorderAlpha = 0.35f
    val glassBlurRadius = 22
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFFFD214), Color(0xFFFF6C00), Color(0xFFFF007F)))
    val heroGlow = Color(0xFFFF007F)
}

// ═══════════════════════════════════════════════════════
// THEME 17: BAUHAUS NEO-BRUTALISM
// Raw Paper Cream with Solid 3px Black Borders & High-Contrast Primary Color Blocking
// ═══════════════════════════════════════════════════════
object BauhausBrutalism {
    val background = Color(0xFFF5F2EB)
    val surface = Color(0xFFFFFFFF)
    val surfaceElevated = Color(0xFFFFFFFF)
    val surfaceContainer = Color(0xFFEBE8DF)
    val surfaceContainerHigh = Color(0xFFDDD9CE)
    val onBackground = Color(0xFF000000)
    val onSurface = Color(0xFF000000)
    val onSurfaceVariant = Color(0xFF555555)
    val outline = Color(0xFF000000)
    val outlineVariant = Color(0xFF000000)
    val primary = Color(0xFFFF3B30) // Bauhaus Vermilion Red
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFFFFE500) // Industrial Canary Yellow
    val onPrimaryContainer = Color(0xFF000000)
    val secondary = Color(0xFF1040E0) // Klein Cobalt Blue
    val onSecondary = Color(0xFFFFFFFF)
    val secondaryContainer = Color(0xFFCCD7FF)
    val onSecondaryContainer = Color(0xFF04144D)
    val tertiary = Color(0xFF00F0A0) // Acid Mint
    val onTertiary = Color(0xFF00291A)
    val error = Color(0xFFFF3B30)
    val errorContainer = Color(0xFFFFD5D2)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFF520804)
    val glassTint = Color(0xFFFFFFFF)
    val glassTintAlpha = 1.0f // Zero blur, solid sticker surface
    val glassBorderColor = Color(0xFF000000)
    val glassBorderAlpha = 1.0f
    val glassBlurRadius = 0
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFFF3B30), Color(0xFFFFE500)))
    val heroGlow = Color(0xFFFF3B30)
}

// ═══════════════════════════════════════════════════════
// THEME 18: NASA MISSION CONTROL TELEMETRY
// Space Void with Apollo MOCR Slate, SLS Booster Orange & Phosphor Green CRT
// ═══════════════════════════════════════════════════════
object NasaTelemetry {
    val background = Color(0xFF070A12)
    val surface = Color(0xFF0E1424)
    val surfaceElevated = Color(0xFF172136)
    val surfaceContainer = Color(0xFF121A2D)
    val surfaceContainerHigh = Color(0xFF1C2942)
    val onBackground = Color(0xFFF8FAFC)
    val onSurface = Color(0xFFF8FAFC)
    val onSurfaceVariant = Color(0xFF8B95A5)
    val outline = Color(0xFF00E5FF)
    val outlineVariant = Color(0xFF22314E)
    val primary = Color(0xFFFC3D21) // SLS Rocket Booster Orange
    val onPrimary = Color(0xFF2E0802)
    val primaryContainer = Color(0xFF611204)
    val onPrimaryContainer = Color(0xFFFFDAD3)
    val secondary = Color(0xFF00E676) // Apollo CRT Phosphor Green
    val onSecondary = Color(0xFF002911)
    val secondaryContainer = Color(0xFF005224)
    val onSecondaryContainer = Color(0xFFA3FFCB)
    val tertiary = Color(0xFF00E5FF) // Artemis Trajectory Cyan
    val onTertiary = Color(0xFF00292E)
    val error = Color(0xFFFF2247)
    val errorContainer = Color(0xFF660014)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFD1D8)
    val glassTint = Color(0xFF0E1424)
    val glassTintAlpha = 0.75f
    val glassBorderColor = Color(0xFF00E5FF)
    val glassBorderAlpha = 0.35f
    val glassBlurRadius = 18
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFF00E5FF), Color(0xFFFC3D21)))
    val heroGlow = Color(0xFF00E5FF)
}

// ═══════════════════════════════════════════════════════
// THEME 19: DUNE ARRAKIS DESERT SCI-FI
// Basalt Monolith with Scorched Sandstone Ochre & Eyes of Ibad Spice Blue
// ═══════════════════════════════════════════════════════
object DuneArrakis {
    val background = Color(0xFF0D0C0B)
    val surface = Color(0xFF1A1815)
    val surfaceElevated = Color(0xFF24201B)
    val surfaceContainer = Color(0xFF1F1C18)
    val surfaceContainerHigh = Color(0xFF2D2923)
    val onBackground = Color(0xFFF4EFEA)
    val onSurface = Color(0xFFF4EFEA)
    val onSurfaceVariant = Color(0xFFA89882)
    val outline = Color(0xFFC87D32)
    val outlineVariant = Color(0xFF322E29)
    val primary = Color(0xFFC87D32) // Arrakis Sun Ochre
    val onPrimary = Color(0xFF291503)
    val primaryContainer = Color(0xFF522E0B)
    val onPrimaryContainer = Color(0xFFFDE2C7)
    val secondary = Color(0xFF00F0FF) // Eyes of Ibad Spice Blue
    val onSecondary = Color(0xFF00292E)
    val secondaryContainer = Color(0xFF004F57)
    val onSecondaryContainer = Color(0xFFB5F8FF)
    val tertiary = Color(0xFFD99B56)
    val onTertiary = Color(0xFF2E1B05)
    val error = Color(0xFFE05345)
    val errorContainer = Color(0xFF61150E)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFDAD5)
    val glassTint = Color(0xFF1A1815)
    val glassTintAlpha = 0.80f
    val glassBorderColor = Color(0xFFC87D32)
    val glassBorderAlpha = 0.35f
    val glassBlurRadius = 20
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFC87D32), Color(0xFF00F0FF)))
    val heroGlow = Color(0xFF00F0FF)
}

// ═══════════════════════════════════════════════════════
// THEME 20: DARK ACADEMIA ALCHEMICAL CODEX
// Iron Gall Black with Hand-Tooled Leather, Antique Gilt & Oxblood Wax Seal
// ═══════════════════════════════════════════════════════
object DarkAcademiaAlchemy {
    val background = Color(0xFF141210)
    val surface = Color(0xFF2B1D16)
    val surfaceElevated = Color(0xFF38261E)
    val surfaceContainer = Color(0xFF241812)
    val surfaceContainerHigh = Color(0xFF33231A)
    val onBackground = Color(0xFFD4C3A3)
    val onSurface = Color(0xFFD4C3A3)
    val onSurfaceVariant = Color(0xFF9E9282)
    val outline = Color(0xFFC5A059)
    val outlineVariant = Color(0xFF423223)
    val primary = Color(0xFF5C131D) // Stamped Oxblood Wax Seal
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFF7A1A27)
    val onPrimaryContainer = Color(0xFFFFD7DC)
    val secondary = Color(0xFFF3CE72) // Alchemical Bright Gold
    val onSecondary = Color(0xFF2B2004)
    val secondaryContainer = Color(0xFF523F0C)
    val onSecondaryContainer = Color(0xFFFFF0C4)
    val tertiary = Color(0xFF2C423B) // Alidade Verdigris
    val onTertiary = Color(0xFFFFFFFF)
    val error = Color(0xFF7A1A27)
    val errorContainer = Color(0xFF470811)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFD7DC)
    val glassTint = Color(0xFF2B1D16)
    val glassTintAlpha = 0.80f
    val glassBorderColor = Color(0xFFC5A059)
    val glassBorderAlpha = 0.35f
    val glassBlurRadius = 18
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFF3CE72), Color(0xFFC5A059), Color(0xFF5C131D)))
    val heroGlow = Color(0xFFF3CE72)
}

// ═══════════════════════════════════════════════════════
// THEME 21: Y2K LIQUID CHROME & HOLOGRAPHIC FOIL
// Obsidian Liquid Metal with Molten Chrome Bevels & Dreamy Pastel Holo Oil-Slick
// ═══════════════════════════════════════════════════════
object Y2kLiquidHolo {
    val background = Color(0xFF0B0F19)
    val surface = Color(0xFF141A29)
    val surfaceElevated = Color(0xFF1E2538)
    val surfaceContainer = Color(0xFF171E30)
    val surfaceContainerHigh = Color(0xFF222B42)
    val onBackground = Color(0xFFFFFFFF)
    val onSurface = Color(0xFFFFFFFF)
    val onSurfaceVariant = Color(0xFF94A3B8)
    val outline = Color(0xFFFDCFFA)
    val outlineVariant = Color(0xFF2C364D)
    val primary = Color(0xFFFDCFFA) // Iridescent Bubble Pink
    val onPrimary = Color(0xFF260222)
    val primaryContainer = Color(0xFF5E1D56)
    val onPrimaryContainer = Color(0xFFFFE8FC)
    val secondary = Color(0xFFA8FBD3) // Holo Cyber Mint
    val onSecondary = Color(0xFF002919)
    val secondaryContainer = Color(0xFF005234)
    val onSecondaryContainer = Color(0xFFC2FFE0)
    val tertiary = Color(0xFFBCE7FD) // Prism Icy Blue
    val onTertiary = Color(0xFF002936)
    val error = Color(0xFFFB7185)
    val errorContainer = Color(0xFF7F1D1D)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFEE2E2)
    val glassTint = Color(0xFF141A29)
    val glassTintAlpha = 0.50f
    val glassBorderColor = Color(0xFFFDCFFA)
    val glassBorderAlpha = 0.40f
    val glassBlurRadius = 28
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFFFDCFFA), Color(0xFFE5C6FF), Color(0xFFBCE7FD), Color(0xFFA8FBD3)))
    val heroGlow = Color(0xFFFDCFFA)
}

// ═══════════════════════════════════════════════════════
// THEME 22: ARCHITECTURAL BRUTALISM: CONCRETE & VERDIGRIS
// Tadao Ando Board-Formed Concrete Slabs with Weathered Mineral Verdigris Patina
// ═══════════════════════════════════════════════════════
object ArchitecturalConcrete {
    val background = Color(0xFF17191A)
    val surface = Color(0xFF2C2F31)
    val surfaceElevated = Color(0xFF3B3E41)
    val surfaceContainer = Color(0xFF242728)
    val surfaceContainerHigh = Color(0xFF35383B)
    val onBackground = Color(0xFFF4F6F5)
    val onSurface = Color(0xFFF4F6F5)
    val onSurfaceVariant = Color(0xFF8E9698)
    val outline = Color(0xFF43B3AE)
    val outlineVariant = Color(0xFF3E4345)
    val primary = Color(0xFF43B3AE) // Chemical Copper Verdigris
    val onPrimary = Color(0xFF002927)
    val primaryContainer = Color(0xFF0A4F4C)
    val onPrimaryContainer = Color(0xFFC2FAF6)
    val secondary = Color(0xFFC26D45) // Raw Substrate Copper
    val onSecondary = Color(0xFF291105)
    val secondaryContainer = Color(0xFF542914)
    val onSecondaryContainer = Color(0xFFFFDCCC)
    val tertiary = Color(0xFFA8DFD5) // Frost Patina
    val onTertiary = Color(0xFF022923)
    val error = Color(0xFFC26D45)
    val errorContainer = Color(0xFF542914)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFFFFDCCC)
    val glassTint = Color(0xFF2C2F31)
    val glassTintAlpha = 0.85f
    val glassBorderColor = Color(0xFF43B3AE)
    val glassBorderAlpha = 0.35f
    val glassBlurRadius = 16
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF43B3AE), Color(0xFFA8DFD5), Color(0xFFC26D45)))
    val heroGlow = Color(0xFF43B3AE)
}

// ═══════════════════════════════════════════════════════
// THEME 23: MEMPHIS MILANO 1980S POSTMODERN
// Laminate Cream Canvas with Terrazzo Confetti, Bacterio Hot Pink & Canary Yellow
// ═══════════════════════════════════════════════════════
object MemphisMilano {
    val background = Color(0xFFFDFBF7)
    val surface = Color(0xFFFFFFFF)
    val surfaceElevated = Color(0xFFFFFFFF)
    val surfaceContainer = Color(0xFFF5F0E6)
    val surfaceContainerHigh = Color(0xFFEBE4D5)
    val onBackground = Color(0xFF121212)
    val onSurface = Color(0xFF121212)
    val onSurfaceVariant = Color(0xFF555555)
    val outline = Color(0xFF121212)
    val outlineVariant = Color(0xFF121212)
    val primary = Color(0xFFFF337A) // Bacterio Hot Pink
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFFFFDE59) // Canary Yellow
    val onPrimaryContainer = Color(0xFF121212)
    val secondary = Color(0xFF00C2CB) // Electric Turquoise
    val onSecondary = Color(0xFF00292B)
    val secondaryContainer = Color(0xFFB5F8FC)
    val onSecondaryContainer = Color(0xFF003B3E)
    val tertiary = Color(0xFF2E41C2) // Ultramarine Cobalt
    val onTertiary = Color(0xFFFFFFFF)
    val error = Color(0xFFFF337A)
    val errorContainer = Color(0xFFFFD6E3)
    val onError = Color(0xFFFFFFFF)
    val onErrorContainer = Color(0xFF520020)
    val glassTint = Color(0xFFFFFFFF)
    val glassTintAlpha = 1.0f // Solid laminate card, zero blur
    val glassBorderColor = Color(0xFF121212)
    val glassBorderAlpha = 1.0f
    val glassBlurRadius = 0
    val accentGradient = Brush.horizontalGradient(listOf(Color(0xFF00C2CB), Color(0xFFFFDE59), Color(0xFFFF337A)))
    val heroGlow = Color(0xFFFF337A)
}

// ═══════════════════════════════════════════════════════
// LEGACY COMPATIBILITY ALIASES
// ═══════════════════════════════════════════════════════
typealias CosmicViolet = AwwwardsSunsetNoir
typealias EmeraldDepth = RolexCalmSage
typealias SunsetRose = AwwwardsSunsetNoir

val SurfaceLight = AuroraFrost.surface
val BackgroundLight = AuroraFrost.background
val SurfaceContainerLight = AuroraFrost.surfaceContainer
val SurfaceContainerHighLight = AuroraFrost.surfaceContainerHigh
val OutlineLight = AuroraFrost.outline
val TextPrimaryLight = AuroraFrost.onBackground
val TextSecondaryLight = AuroraFrost.onSurfaceVariant

val SurfaceDark = StripeLinearNocturne.surface
val BackgroundDark = StripeLinearNocturne.background
val SurfaceContainerDark = StripeLinearNocturne.surfaceContainer
val SurfaceContainerHighDark = StripeLinearNocturne.surfaceContainerHigh
val OutlineDark = StripeLinearNocturne.outline
val TextPrimaryDark = StripeLinearNocturne.onBackground
val TextSecondaryDark = StripeLinearNocturne.onSurfaceVariant

// Modern Gradients
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF6366F1), Color(0xFF00E5A3))
)

val AccentGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF00E5A3), Color(0xFF38BDF8))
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
