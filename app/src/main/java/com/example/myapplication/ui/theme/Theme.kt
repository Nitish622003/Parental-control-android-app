package com.example.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ═══════════════════════════════════════════════════════
// THEME IDENTIFIERS (23 Curated Multi-Paradigm Themes)
// ═══════════════════════════════════════════════════════
object AppThemes {
    // ── Curated Modern Luxury & Web Themes ──
    const val STRIPE_LINEAR = "STRIPE_LINEAR"
    const val ROLEX_SAGE = "ROLEX_SAGE"
    const val APPLE_PITCH = "APPLE_PITCH"
    const val AWWWARDS_SUNSET = "AWWWARDS_SUNSET"
    const val CALM_HATCH = "CALM_HATCH"
    const val WISE_MONZO = "WISE_MONZO"
    const val MIDNIGHT_OBSIDIAN = "MIDNIGHT_OBSIDIAN"
    const val EDITORIAL_LIGHT = "EDITORIAL_LIGHT"

    // ── Creative Anime & Tactile Themes ──
    const val GHIBLI_FOREST = "GHIBLI_FOREST"
    const val SHINKAI_TWILIGHT = "SHINKAI_TWILIGHT"
    const val CYBERPUNK_HUD = "CYBERPUNK_HUD"
    const val ZEN_CLAY = "ZEN_CLAY"
    const val PATEK_HOROLOGY = "PATEK_HOROLOGY"

    // ── Brand-New Radical & Unique Creative Themes ──
    const val KINTSUGI_URUSHI = "KINTSUGI_URUSHI"
    const val MARIANA_BIOLUMINESCENCE = "MARIANA_BIOLUMINESCENCE"
    const val OUTRUN_SYNTHWAVE = "OUTRUN_SYNTHWAVE"
    const val BAUHAUS_BRUTALISM = "BAUHAUS_BRUTALISM"
    const val NASA_TELEMETRY = "NASA_TELEMETRY"
    const val DUNE_ARRAKIS = "DUNE_ARRAKIS"
    const val DARK_ACADEMIA = "DARK_ACADEMIA"
    const val Y2K_IRIDESCENT = "Y2K_IRIDESCENT"
    const val ARCHITECTURAL_CONCRETE = "ARCHITECTURAL_CONCRETE"
    const val MEMPHIS_MILANO = "MEMPHIS_MILANO"

    // ── Legacy Compatibility Aliases ──
    const val AURORA_FROST = "AURORA_FROST"
    const val COSMIC_VIOLET = "COSMIC_VIOLET"
    const val EMERALD_DEPTH = "EMERALD_DEPTH"
    const val SUNSET_ROSE = "SUNSET_ROSE"
    const val SYSTEM = "SYSTEM"

    val allThemes = listOf(
        STRIPE_LINEAR,
        ROLEX_SAGE,
        APPLE_PITCH,
        AWWWARDS_SUNSET,
        CALM_HATCH,
        WISE_MONZO,
        MIDNIGHT_OBSIDIAN,
        EDITORIAL_LIGHT,
        GHIBLI_FOREST,
        SHINKAI_TWILIGHT,
        CYBERPUNK_HUD,
        ZEN_CLAY,
        PATEK_HOROLOGY,
        KINTSUGI_URUSHI,
        MARIANA_BIOLUMINESCENCE,
        OUTRUN_SYNTHWAVE,
        BAUHAUS_BRUTALISM,
        NASA_TELEMETRY,
        DUNE_ARRAKIS,
        DARK_ACADEMIA,
        Y2K_IRIDESCENT,
        ARCHITECTURAL_CONCRETE,
        MEMPHIS_MILANO
    )

    fun displayName(id: String): String = when (id) {
        STRIPE_LINEAR -> "Stripe & Linear Nocturne"
        ROLEX_SAGE -> "Rolex & Calm Nordic Sage"
        APPLE_PITCH -> "Apple & Pitch Liquid Titanium"
        AWWWARDS_SUNSET -> "Awwwards Sunset Noir"
        CALM_HATCH -> "Calm & Hatch Midnight Sanctuary"
        WISE_MONZO -> "Wise & Monzo Neo-Fintech"
        MIDNIGHT_OBSIDIAN -> "Obsidian & Champagne"
        EDITORIAL_LIGHT, AURORA_FROST -> "Editorial Alabaster Light"
        GHIBLI_FOREST -> "Studio Ghibli Spirit Forest"
        SHINKAI_TWILIGHT -> "Makoto Shinkai Twilight Comet"
        CYBERPUNK_HUD -> "Cyberpunk Neo-Tokyo HUD"
        ZEN_CLAY -> "Japanese Zen Claymorphism"
        PATEK_HOROLOGY -> "Haute Horlogerie Patek Guilloché"
        KINTSUGI_URUSHI -> "Japanese Kintsugi & Urushi"
        MARIANA_BIOLUMINESCENCE -> "Mariana Trench Bioluminescence"
        OUTRUN_SYNTHWAVE -> "Retro 1984 Outrun Synthwave"
        BAUHAUS_BRUTALISM -> "Bauhaus Neo-Brutalism"
        NASA_TELEMETRY -> "NASA Mission Control Telemetry"
        DUNE_ARRAKIS -> "Dune Arrakis Desert Sci-Fi"
        DARK_ACADEMIA -> "Dark Academia Alchemical Codex"
        Y2K_IRIDESCENT -> "Y2K Liquid Chrome & Holo"
        ARCHITECTURAL_CONCRETE -> "Architectural Concrete & Verdigris"
        MEMPHIS_MILANO -> "Memphis Milano Postmodern"
        COSMIC_VIOLET -> "Cosmic Royal Violet"
        EMERALD_DEPTH -> "Abyssal Pine & Mint"
        SUNSET_ROSE -> "Sunset Rose & Amber"
        SYSTEM -> "System Adaptive"
        else -> id
    }

    fun isDarkTheme(id: String): Boolean = when (id) {
        EDITORIAL_LIGHT, AURORA_FROST, BAUHAUS_BRUTALISM, MEMPHIS_MILANO -> false
        else -> true
    }
}

// ═══════════════════════════════════════════════════════
// COLOR SCHEME BUILDERS
// ═══════════════════════════════════════════════════════

private fun stripeLinearScheme() = darkColorScheme(
    primary = StripeLinearNocturne.primary,
    onPrimary = StripeLinearNocturne.onPrimary,
    primaryContainer = StripeLinearNocturne.primaryContainer,
    onPrimaryContainer = StripeLinearNocturne.onPrimaryContainer,
    secondary = StripeLinearNocturne.secondary,
    onSecondary = StripeLinearNocturne.onSecondary,
    secondaryContainer = StripeLinearNocturne.secondaryContainer,
    onSecondaryContainer = StripeLinearNocturne.onSecondaryContainer,
    tertiary = StripeLinearNocturne.tertiary,
    onTertiary = StripeLinearNocturne.onTertiary,
    error = StripeLinearNocturne.error,
    onError = StripeLinearNocturne.onError,
    errorContainer = StripeLinearNocturne.errorContainer,
    onErrorContainer = StripeLinearNocturne.onErrorContainer,
    background = StripeLinearNocturne.background,
    onBackground = StripeLinearNocturne.onBackground,
    surface = StripeLinearNocturne.surface,
    onSurface = StripeLinearNocturne.onSurface,
    surfaceVariant = StripeLinearNocturne.surfaceContainer,
    onSurfaceVariant = StripeLinearNocturne.onSurfaceVariant,
    surfaceContainer = StripeLinearNocturne.surfaceContainer,
    surfaceContainerHigh = StripeLinearNocturne.surfaceContainerHigh,
    outline = StripeLinearNocturne.outline,
    outlineVariant = StripeLinearNocturne.outlineVariant,
)

private fun rolexSageScheme() = darkColorScheme(
    primary = RolexCalmSage.primary,
    onPrimary = RolexCalmSage.onPrimary,
    primaryContainer = RolexCalmSage.primaryContainer,
    onPrimaryContainer = RolexCalmSage.onPrimaryContainer,
    secondary = RolexCalmSage.secondary,
    onSecondary = RolexCalmSage.onSecondary,
    secondaryContainer = RolexCalmSage.secondaryContainer,
    onSecondaryContainer = RolexCalmSage.onSecondaryContainer,
    tertiary = RolexCalmSage.tertiary,
    onTertiary = RolexCalmSage.onTertiary,
    error = RolexCalmSage.error,
    onError = RolexCalmSage.onError,
    errorContainer = RolexCalmSage.errorContainer,
    onErrorContainer = RolexCalmSage.onErrorContainer,
    background = RolexCalmSage.background,
    onBackground = RolexCalmSage.onBackground,
    surface = RolexCalmSage.surface,
    onSurface = RolexCalmSage.onSurface,
    surfaceVariant = RolexCalmSage.surfaceContainer,
    onSurfaceVariant = RolexCalmSage.onSurfaceVariant,
    surfaceContainer = RolexCalmSage.surfaceContainer,
    surfaceContainerHigh = RolexCalmSage.surfaceContainerHigh,
    outline = RolexCalmSage.outline,
    outlineVariant = RolexCalmSage.outlineVariant,
)

private fun applePitchScheme() = darkColorScheme(
    primary = ApplePitchTitanium.primary,
    onPrimary = ApplePitchTitanium.onPrimary,
    primaryContainer = ApplePitchTitanium.primaryContainer,
    onPrimaryContainer = ApplePitchTitanium.onPrimaryContainer,
    secondary = ApplePitchTitanium.secondary,
    onSecondary = ApplePitchTitanium.onSecondary,
    secondaryContainer = ApplePitchTitanium.secondaryContainer,
    onSecondaryContainer = ApplePitchTitanium.onSecondaryContainer,
    tertiary = ApplePitchTitanium.tertiary,
    onTertiary = ApplePitchTitanium.onTertiary,
    error = ApplePitchTitanium.error,
    onError = ApplePitchTitanium.onError,
    errorContainer = ApplePitchTitanium.errorContainer,
    onErrorContainer = ApplePitchTitanium.onErrorContainer,
    background = ApplePitchTitanium.background,
    onBackground = ApplePitchTitanium.onBackground,
    surface = ApplePitchTitanium.surface,
    onSurface = ApplePitchTitanium.onSurface,
    surfaceVariant = ApplePitchTitanium.surfaceContainer,
    onSurfaceVariant = ApplePitchTitanium.onSurfaceVariant,
    surfaceContainer = ApplePitchTitanium.surfaceContainer,
    surfaceContainerHigh = ApplePitchTitanium.surfaceContainerHigh,
    outline = ApplePitchTitanium.outline,
    outlineVariant = ApplePitchTitanium.outlineVariant,
)

private fun awwwardsSunsetScheme() = darkColorScheme(
    primary = AwwwardsSunsetNoir.primary,
    onPrimary = AwwwardsSunsetNoir.onPrimary,
    primaryContainer = AwwwardsSunsetNoir.primaryContainer,
    onPrimaryContainer = AwwwardsSunsetNoir.onPrimaryContainer,
    secondary = AwwwardsSunsetNoir.secondary,
    onSecondary = AwwwardsSunsetNoir.onSecondary,
    secondaryContainer = AwwwardsSunsetNoir.secondaryContainer,
    onSecondaryContainer = AwwwardsSunsetNoir.onSecondaryContainer,
    tertiary = AwwwardsSunsetNoir.tertiary,
    onTertiary = AwwwardsSunsetNoir.onTertiary,
    error = AwwwardsSunsetNoir.error,
    onError = AwwwardsSunsetNoir.onError,
    errorContainer = AwwwardsSunsetNoir.errorContainer,
    onErrorContainer = AwwwardsSunsetNoir.onErrorContainer,
    background = AwwwardsSunsetNoir.background,
    onBackground = AwwwardsSunsetNoir.onBackground,
    surface = AwwwardsSunsetNoir.surface,
    onSurface = AwwwardsSunsetNoir.onSurface,
    surfaceVariant = AwwwardsSunsetNoir.surfaceContainer,
    onSurfaceVariant = AwwwardsSunsetNoir.onSurfaceVariant,
    surfaceContainer = AwwwardsSunsetNoir.surfaceContainer,
    surfaceContainerHigh = AwwwardsSunsetNoir.surfaceContainerHigh,
    outline = AwwwardsSunsetNoir.outline,
    outlineVariant = AwwwardsSunsetNoir.outlineVariant,
)

private fun calmHatchScheme() = darkColorScheme(
    primary = CalmHatchSanctuary.primary,
    onPrimary = CalmHatchSanctuary.onPrimary,
    primaryContainer = CalmHatchSanctuary.primaryContainer,
    onPrimaryContainer = CalmHatchSanctuary.onPrimaryContainer,
    secondary = CalmHatchSanctuary.secondary,
    onSecondary = CalmHatchSanctuary.onSecondary,
    secondaryContainer = CalmHatchSanctuary.secondaryContainer,
    onSecondaryContainer = CalmHatchSanctuary.onSecondaryContainer,
    tertiary = CalmHatchSanctuary.tertiary,
    onTertiary = CalmHatchSanctuary.onTertiary,
    error = CalmHatchSanctuary.error,
    onError = CalmHatchSanctuary.onError,
    errorContainer = CalmHatchSanctuary.errorContainer,
    onErrorContainer = CalmHatchSanctuary.onErrorContainer,
    background = CalmHatchSanctuary.background,
    onBackground = CalmHatchSanctuary.onBackground,
    surface = CalmHatchSanctuary.surface,
    onSurface = CalmHatchSanctuary.onSurface,
    surfaceVariant = CalmHatchSanctuary.surfaceContainer,
    onSurfaceVariant = CalmHatchSanctuary.onSurfaceVariant,
    surfaceContainer = CalmHatchSanctuary.surfaceContainer,
    surfaceContainerHigh = CalmHatchSanctuary.surfaceContainerHigh,
    outline = CalmHatchSanctuary.outline,
    outlineVariant = CalmHatchSanctuary.outlineVariant,
)

private fun wiseMonzoScheme() = darkColorScheme(
    primary = WiseMonzoFintech.primary,
    onPrimary = WiseMonzoFintech.onPrimary,
    primaryContainer = WiseMonzoFintech.primaryContainer,
    onPrimaryContainer = WiseMonzoFintech.onPrimaryContainer,
    secondary = WiseMonzoFintech.secondary,
    onSecondary = WiseMonzoFintech.onSecondary,
    secondaryContainer = WiseMonzoFintech.secondaryContainer,
    onSecondaryContainer = WiseMonzoFintech.onSecondaryContainer,
    tertiary = WiseMonzoFintech.tertiary,
    onTertiary = WiseMonzoFintech.onTertiary,
    error = WiseMonzoFintech.error,
    onError = WiseMonzoFintech.onError,
    errorContainer = WiseMonzoFintech.errorContainer,
    onErrorContainer = WiseMonzoFintech.onErrorContainer,
    background = WiseMonzoFintech.background,
    onBackground = WiseMonzoFintech.onBackground,
    surface = WiseMonzoFintech.surface,
    onSurface = WiseMonzoFintech.onSurface,
    surfaceVariant = WiseMonzoFintech.surfaceContainer,
    onSurfaceVariant = WiseMonzoFintech.onSurfaceVariant,
    surfaceContainer = WiseMonzoFintech.surfaceContainer,
    surfaceContainerHigh = WiseMonzoFintech.surfaceContainerHigh,
    outline = WiseMonzoFintech.outline,
    outlineVariant = WiseMonzoFintech.outlineVariant,
)

private fun midnightObsidianScheme() = darkColorScheme(
    primary = MidnightObsidian.primary,
    onPrimary = MidnightObsidian.onPrimary,
    primaryContainer = MidnightObsidian.primaryContainer,
    onPrimaryContainer = MidnightObsidian.onPrimaryContainer,
    secondary = MidnightObsidian.secondary,
    onSecondary = MidnightObsidian.onSecondary,
    secondaryContainer = MidnightObsidian.secondaryContainer,
    onSecondaryContainer = MidnightObsidian.onSecondaryContainer,
    tertiary = MidnightObsidian.tertiary,
    onTertiary = MidnightObsidian.onTertiary,
    error = MidnightObsidian.error,
    onError = MidnightObsidian.onError,
    errorContainer = MidnightObsidian.errorContainer,
    onErrorContainer = MidnightObsidian.onErrorContainer,
    background = MidnightObsidian.background,
    onBackground = MidnightObsidian.onBackground,
    surface = MidnightObsidian.surface,
    onSurface = MidnightObsidian.onSurface,
    surfaceVariant = MidnightObsidian.surfaceContainer,
    onSurfaceVariant = MidnightObsidian.onSurfaceVariant,
    surfaceContainer = MidnightObsidian.surfaceContainer,
    surfaceContainerHigh = MidnightObsidian.surfaceContainerHigh,
    outline = MidnightObsidian.outline,
    outlineVariant = MidnightObsidian.outlineVariant,
)

private fun editorialLightScheme() = lightColorScheme(
    primary = AuroraFrost.primary,
    onPrimary = AuroraFrost.onPrimary,
    primaryContainer = AuroraFrost.primaryContainer,
    onPrimaryContainer = AuroraFrost.onPrimaryContainer,
    secondary = AuroraFrost.secondary,
    onSecondary = AuroraFrost.onSecondary,
    secondaryContainer = AuroraFrost.secondaryContainer,
    onSecondaryContainer = AuroraFrost.onSecondaryContainer,
    tertiary = AuroraFrost.tertiary,
    onTertiary = AuroraFrost.onTertiary,
    error = AuroraFrost.error,
    onError = AuroraFrost.onError,
    errorContainer = AuroraFrost.errorContainer,
    onErrorContainer = AuroraFrost.onErrorContainer,
    background = AuroraFrost.background,
    onBackground = AuroraFrost.onBackground,
    surface = AuroraFrost.surface,
    onSurface = AuroraFrost.onSurface,
    surfaceVariant = AuroraFrost.surfaceContainer,
    onSurfaceVariant = AuroraFrost.onSurfaceVariant,
    surfaceContainer = AuroraFrost.surfaceContainer,
    surfaceContainerHigh = AuroraFrost.surfaceContainerHigh,
    outline = AuroraFrost.outline,
    outlineVariant = AuroraFrost.outlineVariant,
)

private fun ghibliForestScheme() = darkColorScheme(
    primary = GhibliSpiritForest.primary,
    onPrimary = GhibliSpiritForest.onPrimary,
    primaryContainer = GhibliSpiritForest.primaryContainer,
    onPrimaryContainer = GhibliSpiritForest.onPrimaryContainer,
    secondary = GhibliSpiritForest.secondary,
    onSecondary = GhibliSpiritForest.onSecondary,
    secondaryContainer = GhibliSpiritForest.secondaryContainer,
    onSecondaryContainer = GhibliSpiritForest.onSecondaryContainer,
    tertiary = GhibliSpiritForest.tertiary,
    onTertiary = GhibliSpiritForest.onTertiary,
    error = GhibliSpiritForest.error,
    onError = GhibliSpiritForest.onError,
    errorContainer = GhibliSpiritForest.errorContainer,
    onErrorContainer = GhibliSpiritForest.onErrorContainer,
    background = GhibliSpiritForest.background,
    onBackground = GhibliSpiritForest.onBackground,
    surface = GhibliSpiritForest.surface,
    onSurface = GhibliSpiritForest.onSurface,
    surfaceVariant = GhibliSpiritForest.surfaceContainer,
    onSurfaceVariant = GhibliSpiritForest.onSurfaceVariant,
    surfaceContainer = GhibliSpiritForest.surfaceContainer,
    surfaceContainerHigh = GhibliSpiritForest.surfaceContainerHigh,
    outline = GhibliSpiritForest.outline,
    outlineVariant = GhibliSpiritForest.outlineVariant,
)

private fun shinkaiTwilightScheme() = darkColorScheme(
    primary = ShinkaiTwilight.primary,
    onPrimary = ShinkaiTwilight.onPrimary,
    primaryContainer = ShinkaiTwilight.primaryContainer,
    onPrimaryContainer = ShinkaiTwilight.onPrimaryContainer,
    secondary = ShinkaiTwilight.secondary,
    onSecondary = ShinkaiTwilight.onSecondary,
    secondaryContainer = ShinkaiTwilight.secondaryContainer,
    onSecondaryContainer = ShinkaiTwilight.onSecondaryContainer,
    tertiary = ShinkaiTwilight.tertiary,
    onTertiary = ShinkaiTwilight.onTertiary,
    error = ShinkaiTwilight.error,
    onError = ShinkaiTwilight.onError,
    errorContainer = ShinkaiTwilight.errorContainer,
    onErrorContainer = ShinkaiTwilight.onErrorContainer,
    background = ShinkaiTwilight.background,
    onBackground = ShinkaiTwilight.onBackground,
    surface = ShinkaiTwilight.surface,
    onSurface = ShinkaiTwilight.onSurface,
    surfaceVariant = ShinkaiTwilight.surfaceContainer,
    onSurfaceVariant = ShinkaiTwilight.onSurfaceVariant,
    surfaceContainer = ShinkaiTwilight.surfaceContainer,
    surfaceContainerHigh = ShinkaiTwilight.surfaceContainerHigh,
    outline = ShinkaiTwilight.outline,
    outlineVariant = ShinkaiTwilight.outlineVariant,
)

private fun cyberpunkHudScheme() = darkColorScheme(
    primary = CyberpunkHud.primary,
    onPrimary = CyberpunkHud.onPrimary,
    primaryContainer = CyberpunkHud.primaryContainer,
    onPrimaryContainer = CyberpunkHud.onPrimaryContainer,
    secondary = CyberpunkHud.secondary,
    onSecondary = CyberpunkHud.onSecondary,
    secondaryContainer = CyberpunkHud.secondaryContainer,
    onSecondaryContainer = CyberpunkHud.onSecondaryContainer,
    tertiary = CyberpunkHud.tertiary,
    onTertiary = CyberpunkHud.onTertiary,
    error = CyberpunkHud.error,
    onError = CyberpunkHud.onError,
    errorContainer = CyberpunkHud.errorContainer,
    onErrorContainer = CyberpunkHud.onErrorContainer,
    background = CyberpunkHud.background,
    onBackground = CyberpunkHud.onBackground,
    surface = CyberpunkHud.surface,
    onSurface = CyberpunkHud.onSurface,
    surfaceVariant = CyberpunkHud.surfaceContainer,
    onSurfaceVariant = CyberpunkHud.onSurfaceVariant,
    surfaceContainer = CyberpunkHud.surfaceContainer,
    surfaceContainerHigh = CyberpunkHud.surfaceContainerHigh,
    outline = CyberpunkHud.outline,
    outlineVariant = CyberpunkHud.outlineVariant,
)

private fun zenClayScheme() = darkColorScheme(
    primary = ZenClaymorphism.primary,
    onPrimary = ZenClaymorphism.onPrimary,
    primaryContainer = ZenClaymorphism.primaryContainer,
    onPrimaryContainer = ZenClaymorphism.onPrimaryContainer,
    secondary = ZenClaymorphism.secondary,
    onSecondary = ZenClaymorphism.onSecondary,
    secondaryContainer = ZenClaymorphism.secondaryContainer,
    onSecondaryContainer = ZenClaymorphism.onSecondaryContainer,
    tertiary = ZenClaymorphism.tertiary,
    onTertiary = ZenClaymorphism.onTertiary,
    error = ZenClaymorphism.error,
    onError = ZenClaymorphism.onError,
    errorContainer = ZenClaymorphism.errorContainer,
    onErrorContainer = ZenClaymorphism.onErrorContainer,
    background = ZenClaymorphism.background,
    onBackground = ZenClaymorphism.onBackground,
    surface = ZenClaymorphism.surface,
    onSurface = ZenClaymorphism.onSurface,
    surfaceVariant = ZenClaymorphism.surfaceContainer,
    onSurfaceVariant = ZenClaymorphism.onSurfaceVariant,
    surfaceContainer = ZenClaymorphism.surfaceContainer,
    surfaceContainerHigh = ZenClaymorphism.surfaceContainerHigh,
    outline = ZenClaymorphism.outline,
    outlineVariant = ZenClaymorphism.outlineVariant,
)

private fun patekHorologyScheme() = darkColorScheme(
    primary = PatekHorology.primary,
    onPrimary = PatekHorology.onPrimary,
    primaryContainer = PatekHorology.primaryContainer,
    onPrimaryContainer = PatekHorology.onPrimaryContainer,
    secondary = PatekHorology.secondary,
    onSecondary = PatekHorology.onSecondary,
    secondaryContainer = PatekHorology.secondaryContainer,
    onSecondaryContainer = PatekHorology.onSecondaryContainer,
    tertiary = PatekHorology.tertiary,
    onTertiary = PatekHorology.onTertiary,
    error = PatekHorology.error,
    onError = PatekHorology.onError,
    errorContainer = PatekHorology.errorContainer,
    onErrorContainer = PatekHorology.onErrorContainer,
    background = PatekHorology.background,
    onBackground = PatekHorology.onBackground,
    surface = PatekHorology.surface,
    onSurface = PatekHorology.onSurface,
    surfaceVariant = PatekHorology.surfaceContainer,
    onSurfaceVariant = PatekHorology.onSurfaceVariant,
    surfaceContainer = PatekHorology.surfaceContainer,
    surfaceContainerHigh = PatekHorology.surfaceContainerHigh,
    outline = PatekHorology.outline,
    outlineVariant = PatekHorology.outlineVariant,
)

private fun kintsugiUrushiScheme() = darkColorScheme(
    primary = KintsugiUrushi.primary,
    onPrimary = KintsugiUrushi.onPrimary,
    primaryContainer = KintsugiUrushi.primaryContainer,
    onPrimaryContainer = KintsugiUrushi.onPrimaryContainer,
    secondary = KintsugiUrushi.secondary,
    onSecondary = KintsugiUrushi.onSecondary,
    secondaryContainer = KintsugiUrushi.secondaryContainer,
    onSecondaryContainer = KintsugiUrushi.onSecondaryContainer,
    tertiary = KintsugiUrushi.tertiary,
    onTertiary = KintsugiUrushi.onTertiary,
    error = KintsugiUrushi.error,
    onError = KintsugiUrushi.onError,
    errorContainer = KintsugiUrushi.errorContainer,
    onErrorContainer = KintsugiUrushi.onErrorContainer,
    background = KintsugiUrushi.background,
    onBackground = KintsugiUrushi.onBackground,
    surface = KintsugiUrushi.surface,
    onSurface = KintsugiUrushi.onSurface,
    surfaceVariant = KintsugiUrushi.surfaceContainer,
    onSurfaceVariant = KintsugiUrushi.onSurfaceVariant,
    surfaceContainer = KintsugiUrushi.surfaceContainer,
    surfaceContainerHigh = KintsugiUrushi.surfaceContainerHigh,
    outline = KintsugiUrushi.outline,
    outlineVariant = KintsugiUrushi.outlineVariant,
)

private fun marianaBioluminescenceScheme() = darkColorScheme(
    primary = MarianaBioluminescence.primary,
    onPrimary = MarianaBioluminescence.onPrimary,
    primaryContainer = MarianaBioluminescence.primaryContainer,
    onPrimaryContainer = MarianaBioluminescence.onPrimaryContainer,
    secondary = MarianaBioluminescence.secondary,
    onSecondary = MarianaBioluminescence.onSecondary,
    secondaryContainer = MarianaBioluminescence.secondaryContainer,
    onSecondaryContainer = MarianaBioluminescence.onSecondaryContainer,
    tertiary = MarianaBioluminescence.tertiary,
    onTertiary = MarianaBioluminescence.onTertiary,
    error = MarianaBioluminescence.error,
    onError = MarianaBioluminescence.onError,
    errorContainer = MarianaBioluminescence.errorContainer,
    onErrorContainer = MarianaBioluminescence.onErrorContainer,
    background = MarianaBioluminescence.background,
    onBackground = MarianaBioluminescence.onBackground,
    surface = MarianaBioluminescence.surface,
    onSurface = MarianaBioluminescence.onSurface,
    surfaceVariant = MarianaBioluminescence.surfaceContainer,
    onSurfaceVariant = MarianaBioluminescence.onSurfaceVariant,
    surfaceContainer = MarianaBioluminescence.surfaceContainer,
    surfaceContainerHigh = MarianaBioluminescence.surfaceContainerHigh,
    outline = MarianaBioluminescence.outline,
    outlineVariant = MarianaBioluminescence.outlineVariant,
)

private fun outrunSynthwaveScheme() = darkColorScheme(
    primary = OutrunSynthwave.primary,
    onPrimary = OutrunSynthwave.onPrimary,
    primaryContainer = OutrunSynthwave.primaryContainer,
    onPrimaryContainer = OutrunSynthwave.onPrimaryContainer,
    secondary = OutrunSynthwave.secondary,
    onSecondary = OutrunSynthwave.onSecondary,
    secondaryContainer = OutrunSynthwave.secondaryContainer,
    onSecondaryContainer = OutrunSynthwave.onSecondaryContainer,
    tertiary = OutrunSynthwave.tertiary,
    onTertiary = OutrunSynthwave.onTertiary,
    error = OutrunSynthwave.error,
    onError = OutrunSynthwave.onError,
    errorContainer = OutrunSynthwave.errorContainer,
    onErrorContainer = OutrunSynthwave.onErrorContainer,
    background = OutrunSynthwave.background,
    onBackground = OutrunSynthwave.onBackground,
    surface = OutrunSynthwave.surface,
    onSurface = OutrunSynthwave.onSurface,
    surfaceVariant = OutrunSynthwave.surfaceContainer,
    onSurfaceVariant = OutrunSynthwave.onSurfaceVariant,
    surfaceContainer = OutrunSynthwave.surfaceContainer,
    surfaceContainerHigh = OutrunSynthwave.surfaceContainerHigh,
    outline = OutrunSynthwave.outline,
    outlineVariant = OutrunSynthwave.outlineVariant,
)

private fun bauhausBrutalismScheme() = lightColorScheme(
    primary = BauhausBrutalism.primary,
    onPrimary = BauhausBrutalism.onPrimary,
    primaryContainer = BauhausBrutalism.primaryContainer,
    onPrimaryContainer = BauhausBrutalism.onPrimaryContainer,
    secondary = BauhausBrutalism.secondary,
    onSecondary = BauhausBrutalism.onSecondary,
    secondaryContainer = BauhausBrutalism.secondaryContainer,
    onSecondaryContainer = BauhausBrutalism.onSecondaryContainer,
    tertiary = BauhausBrutalism.tertiary,
    onTertiary = BauhausBrutalism.onTertiary,
    error = BauhausBrutalism.error,
    onError = BauhausBrutalism.onError,
    errorContainer = BauhausBrutalism.errorContainer,
    onErrorContainer = BauhausBrutalism.onErrorContainer,
    background = BauhausBrutalism.background,
    onBackground = BauhausBrutalism.onBackground,
    surface = BauhausBrutalism.surface,
    onSurface = BauhausBrutalism.onSurface,
    surfaceVariant = BauhausBrutalism.surfaceContainer,
    onSurfaceVariant = BauhausBrutalism.onSurfaceVariant,
    surfaceContainer = BauhausBrutalism.surfaceContainer,
    surfaceContainerHigh = BauhausBrutalism.surfaceContainerHigh,
    outline = BauhausBrutalism.outline,
    outlineVariant = BauhausBrutalism.outlineVariant,
)

private fun nasaTelemetryScheme() = darkColorScheme(
    primary = NasaTelemetry.primary,
    onPrimary = NasaTelemetry.onPrimary,
    primaryContainer = NasaTelemetry.primaryContainer,
    onPrimaryContainer = NasaTelemetry.onPrimaryContainer,
    secondary = NasaTelemetry.secondary,
    onSecondary = NasaTelemetry.onSecondary,
    secondaryContainer = NasaTelemetry.secondaryContainer,
    onSecondaryContainer = NasaTelemetry.onSecondaryContainer,
    tertiary = NasaTelemetry.tertiary,
    onTertiary = NasaTelemetry.onTertiary,
    error = NasaTelemetry.error,
    onError = NasaTelemetry.onError,
    errorContainer = NasaTelemetry.errorContainer,
    onErrorContainer = NasaTelemetry.onErrorContainer,
    background = NasaTelemetry.background,
    onBackground = NasaTelemetry.onBackground,
    surface = NasaTelemetry.surface,
    onSurface = NasaTelemetry.onSurface,
    surfaceVariant = NasaTelemetry.surfaceContainer,
    onSurfaceVariant = NasaTelemetry.onSurfaceVariant,
    surfaceContainer = NasaTelemetry.surfaceContainer,
    surfaceContainerHigh = NasaTelemetry.surfaceContainerHigh,
    outline = NasaTelemetry.outline,
    outlineVariant = NasaTelemetry.outlineVariant,
)

private fun duneArrakisScheme() = darkColorScheme(
    primary = DuneArrakis.primary,
    onPrimary = DuneArrakis.onPrimary,
    primaryContainer = DuneArrakis.primaryContainer,
    onPrimaryContainer = DuneArrakis.onPrimaryContainer,
    secondary = DuneArrakis.secondary,
    onSecondary = DuneArrakis.onSecondary,
    secondaryContainer = DuneArrakis.secondaryContainer,
    onSecondaryContainer = DuneArrakis.onSecondaryContainer,
    tertiary = DuneArrakis.tertiary,
    onTertiary = DuneArrakis.onTertiary,
    error = DuneArrakis.error,
    onError = DuneArrakis.onError,
    errorContainer = DuneArrakis.errorContainer,
    onErrorContainer = DuneArrakis.onErrorContainer,
    background = DuneArrakis.background,
    onBackground = DuneArrakis.onBackground,
    surface = DuneArrakis.surface,
    onSurface = DuneArrakis.onSurface,
    surfaceVariant = DuneArrakis.surfaceContainer,
    onSurfaceVariant = DuneArrakis.onSurfaceVariant,
    surfaceContainer = DuneArrakis.surfaceContainer,
    surfaceContainerHigh = DuneArrakis.surfaceContainerHigh,
    outline = DuneArrakis.outline,
    outlineVariant = DuneArrakis.outlineVariant,
)

private fun darkAcademiaScheme() = darkColorScheme(
    primary = DarkAcademiaAlchemy.primary,
    onPrimary = DarkAcademiaAlchemy.onPrimary,
    primaryContainer = DarkAcademiaAlchemy.primaryContainer,
    onPrimaryContainer = DarkAcademiaAlchemy.onPrimaryContainer,
    secondary = DarkAcademiaAlchemy.secondary,
    onSecondary = DarkAcademiaAlchemy.onSecondary,
    secondaryContainer = DarkAcademiaAlchemy.secondaryContainer,
    onSecondaryContainer = DarkAcademiaAlchemy.onSecondaryContainer,
    tertiary = DarkAcademiaAlchemy.tertiary,
    onTertiary = DarkAcademiaAlchemy.onTertiary,
    error = DarkAcademiaAlchemy.error,
    onError = DarkAcademiaAlchemy.onError,
    errorContainer = DarkAcademiaAlchemy.errorContainer,
    onErrorContainer = DarkAcademiaAlchemy.onErrorContainer,
    background = DarkAcademiaAlchemy.background,
    onBackground = DarkAcademiaAlchemy.onBackground,
    surface = DarkAcademiaAlchemy.surface,
    onSurface = DarkAcademiaAlchemy.onSurface,
    surfaceVariant = DarkAcademiaAlchemy.surfaceContainer,
    onSurfaceVariant = DarkAcademiaAlchemy.onSurfaceVariant,
    surfaceContainer = DarkAcademiaAlchemy.surfaceContainer,
    surfaceContainerHigh = DarkAcademiaAlchemy.surfaceContainerHigh,
    outline = DarkAcademiaAlchemy.outline,
    outlineVariant = DarkAcademiaAlchemy.outlineVariant,
)

private fun y2kLiquidHoloScheme() = darkColorScheme(
    primary = Y2kLiquidHolo.primary,
    onPrimary = Y2kLiquidHolo.onPrimary,
    primaryContainer = Y2kLiquidHolo.primaryContainer,
    onPrimaryContainer = Y2kLiquidHolo.onPrimaryContainer,
    secondary = Y2kLiquidHolo.secondary,
    onSecondary = Y2kLiquidHolo.onSecondary,
    secondaryContainer = Y2kLiquidHolo.secondaryContainer,
    onSecondaryContainer = Y2kLiquidHolo.onSecondaryContainer,
    tertiary = Y2kLiquidHolo.tertiary,
    onTertiary = Y2kLiquidHolo.onTertiary,
    error = Y2kLiquidHolo.error,
    onError = Y2kLiquidHolo.onError,
    errorContainer = Y2kLiquidHolo.errorContainer,
    onErrorContainer = Y2kLiquidHolo.onErrorContainer,
    background = Y2kLiquidHolo.background,
    onBackground = Y2kLiquidHolo.onBackground,
    surface = Y2kLiquidHolo.surface,
    onSurface = Y2kLiquidHolo.onSurface,
    surfaceVariant = Y2kLiquidHolo.surfaceContainer,
    onSurfaceVariant = Y2kLiquidHolo.onSurfaceVariant,
    surfaceContainer = Y2kLiquidHolo.surfaceContainer,
    surfaceContainerHigh = Y2kLiquidHolo.surfaceContainerHigh,
    outline = Y2kLiquidHolo.outline,
    outlineVariant = Y2kLiquidHolo.outlineVariant,
)

private fun architecturalConcreteScheme() = darkColorScheme(
    primary = ArchitecturalConcrete.primary,
    onPrimary = ArchitecturalConcrete.onPrimary,
    primaryContainer = ArchitecturalConcrete.primaryContainer,
    onPrimaryContainer = ArchitecturalConcrete.onPrimaryContainer,
    secondary = ArchitecturalConcrete.secondary,
    onSecondary = ArchitecturalConcrete.onSecondary,
    secondaryContainer = ArchitecturalConcrete.secondaryContainer,
    onSecondaryContainer = ArchitecturalConcrete.onSecondaryContainer,
    tertiary = ArchitecturalConcrete.tertiary,
    onTertiary = ArchitecturalConcrete.onTertiary,
    error = ArchitecturalConcrete.error,
    onError = ArchitecturalConcrete.onError,
    errorContainer = ArchitecturalConcrete.errorContainer,
    onErrorContainer = ArchitecturalConcrete.onErrorContainer,
    background = ArchitecturalConcrete.background,
    onBackground = ArchitecturalConcrete.onBackground,
    surface = ArchitecturalConcrete.surface,
    onSurface = ArchitecturalConcrete.onSurface,
    surfaceVariant = ArchitecturalConcrete.surfaceContainer,
    onSurfaceVariant = ArchitecturalConcrete.onSurfaceVariant,
    surfaceContainer = ArchitecturalConcrete.surfaceContainer,
    surfaceContainerHigh = ArchitecturalConcrete.surfaceContainerHigh,
    outline = ArchitecturalConcrete.outline,
    outlineVariant = ArchitecturalConcrete.outlineVariant,
)

private fun memphisMilanoScheme() = lightColorScheme(
    primary = MemphisMilano.primary,
    onPrimary = MemphisMilano.onPrimary,
    primaryContainer = MemphisMilano.primaryContainer,
    onPrimaryContainer = MemphisMilano.onPrimaryContainer,
    secondary = MemphisMilano.secondary,
    onSecondary = MemphisMilano.onSecondary,
    secondaryContainer = MemphisMilano.secondaryContainer,
    onSecondaryContainer = MemphisMilano.onSecondaryContainer,
    tertiary = MemphisMilano.tertiary,
    onTertiary = MemphisMilano.onTertiary,
    error = MemphisMilano.error,
    onError = MemphisMilano.onError,
    errorContainer = MemphisMilano.errorContainer,
    onErrorContainer = MemphisMilano.onErrorContainer,
    background = MemphisMilano.background,
    onBackground = MemphisMilano.onBackground,
    surface = MemphisMilano.surface,
    onSurface = MemphisMilano.onSurface,
    surfaceVariant = MemphisMilano.surfaceContainer,
    onSurfaceVariant = MemphisMilano.onSurfaceVariant,
    surfaceContainer = MemphisMilano.surfaceContainer,
    surfaceContainerHigh = MemphisMilano.surfaceContainerHigh,
    outline = MemphisMilano.outline,
    outlineVariant = MemphisMilano.outlineVariant,
)

// ═══════════════════════════════════════════════════════
// GLASS & TACTILE DESIGN TOKEN BUILDERS
// ═══════════════════════════════════════════════════════

private fun glassTokensFor(themeId: String): GlassDesignTokens = when (themeId) {
    AppThemes.STRIPE_LINEAR -> GlassDesignTokens(
        glassTintColor = StripeLinearNocturne.glassTint,
        glassTintAlpha = StripeLinearNocturne.glassTintAlpha,
        glassBorderColor = StripeLinearNocturne.glassBorderColor,
        glassBorderAlpha = StripeLinearNocturne.glassBorderAlpha,
        blurRadius = Dp(StripeLinearNocturne.glassBlurRadius.toFloat()),
        heroGlowColor = StripeLinearNocturne.heroGlow,
        accentGradient = StripeLinearNocturne.accentGradient,
        isDark = true,
        particleType = ParticleType.AMBIENT_ORBS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                StripeLinearNocturne.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.ROLEX_SAGE -> GlassDesignTokens(
        glassTintColor = RolexCalmSage.glassTint,
        glassTintAlpha = RolexCalmSage.glassTintAlpha,
        glassBorderColor = RolexCalmSage.glassBorderColor,
        glassBorderAlpha = RolexCalmSage.glassBorderAlpha,
        blurRadius = Dp(RolexCalmSage.glassBlurRadius.toFloat()),
        heroGlowColor = RolexCalmSage.heroGlow,
        accentGradient = RolexCalmSage.accentGradient,
        isDark = true,
        particleType = ParticleType.AMBIENT_ORBS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                RolexCalmSage.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.APPLE_PITCH -> GlassDesignTokens(
        glassTintColor = ApplePitchTitanium.glassTint,
        glassTintAlpha = ApplePitchTitanium.glassTintAlpha,
        glassBorderColor = ApplePitchTitanium.glassBorderColor,
        glassBorderAlpha = ApplePitchTitanium.glassBorderAlpha,
        blurRadius = Dp(ApplePitchTitanium.glassBlurRadius.toFloat()),
        heroGlowColor = ApplePitchTitanium.heroGlow,
        accentGradient = ApplePitchTitanium.accentGradient,
        isDark = true,
        particleType = ParticleType.AMBIENT_ORBS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.60f),
                ApplePitchTitanium.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.AWWWARDS_SUNSET, AppThemes.COSMIC_VIOLET, AppThemes.SUNSET_ROSE -> GlassDesignTokens(
        glassTintColor = AwwwardsSunsetNoir.glassTint,
        glassTintAlpha = AwwwardsSunsetNoir.glassTintAlpha,
        glassBorderColor = AwwwardsSunsetNoir.glassBorderColor,
        glassBorderAlpha = AwwwardsSunsetNoir.glassBorderAlpha,
        blurRadius = Dp(AwwwardsSunsetNoir.glassBlurRadius.toFloat()),
        heroGlowColor = AwwwardsSunsetNoir.heroGlow,
        accentGradient = AwwwardsSunsetNoir.accentGradient,
        isDark = true,
        particleType = ParticleType.AMBIENT_ORBS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                AwwwardsSunsetNoir.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.CALM_HATCH -> GlassDesignTokens(
        glassTintColor = CalmHatchSanctuary.glassTint,
        glassTintAlpha = CalmHatchSanctuary.glassTintAlpha,
        glassBorderColor = CalmHatchSanctuary.glassBorderColor,
        glassBorderAlpha = CalmHatchSanctuary.glassBorderAlpha,
        blurRadius = Dp(CalmHatchSanctuary.glassBlurRadius.toFloat()),
        heroGlowColor = CalmHatchSanctuary.heroGlow,
        accentGradient = CalmHatchSanctuary.accentGradient,
        isDark = true,
        particleType = ParticleType.AMBIENT_ORBS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                CalmHatchSanctuary.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.WISE_MONZO, AppThemes.EMERALD_DEPTH -> GlassDesignTokens(
        glassTintColor = WiseMonzoFintech.glassTint,
        glassTintAlpha = WiseMonzoFintech.glassTintAlpha,
        glassBorderColor = WiseMonzoFintech.glassBorderColor,
        glassBorderAlpha = WiseMonzoFintech.glassBorderAlpha,
        blurRadius = Dp(WiseMonzoFintech.glassBlurRadius.toFloat()),
        heroGlowColor = WiseMonzoFintech.heroGlow,
        accentGradient = WiseMonzoFintech.accentGradient,
        isDark = true,
        particleType = ParticleType.AMBIENT_ORBS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                WiseMonzoFintech.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.MIDNIGHT_OBSIDIAN -> GlassDesignTokens(
        glassTintColor = MidnightObsidian.glassTint,
        glassTintAlpha = MidnightObsidian.glassTintAlpha,
        glassBorderColor = MidnightObsidian.glassBorderColor,
        glassBorderAlpha = MidnightObsidian.glassBorderAlpha,
        blurRadius = Dp(MidnightObsidian.glassBlurRadius.toFloat()),
        heroGlowColor = MidnightObsidian.heroGlow,
        accentGradient = MidnightObsidian.accentGradient,
        isDark = true,
        particleType = ParticleType.AMBIENT_ORBS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                MidnightObsidian.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.06f)
            )
        )
    )
    AppThemes.EDITORIAL_LIGHT, AppThemes.AURORA_FROST -> GlassDesignTokens(
        glassTintColor = AuroraFrost.glassTint,
        glassTintAlpha = AuroraFrost.glassTintAlpha,
        glassBorderColor = AuroraFrost.glassBorderColor,
        glassBorderAlpha = AuroraFrost.glassBorderAlpha,
        blurRadius = Dp(AuroraFrost.glassBlurRadius.toFloat()),
        heroGlowColor = AuroraFrost.heroGlow,
        accentGradient = AuroraFrost.accentGradient,
        isDark = false,
        particleType = ParticleType.AMBIENT_ORBS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.85f),
                AuroraFrost.glassBorderColor.copy(alpha = 0.30f),
                Color.Black.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.GHIBLI_FOREST -> GlassDesignTokens(
        glassTintColor = GhibliSpiritForest.glassTint,
        glassTintAlpha = GhibliSpiritForest.glassTintAlpha,
        glassBorderColor = GhibliSpiritForest.glassBorderColor,
        glassBorderAlpha = GhibliSpiritForest.glassBorderAlpha,
        blurRadius = Dp(GhibliSpiritForest.glassBlurRadius.toFloat()),
        heroGlowColor = GhibliSpiritForest.heroGlow,
        accentGradient = GhibliSpiritForest.accentGradient,
        isDark = true,
        particleType = ParticleType.FALLING_LEAVES,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.55f),
                GhibliSpiritForest.glassBorderColor.copy(alpha = 0.40f),
                Color.White.copy(alpha = 0.06f)
            )
        )
    )
    AppThemes.SHINKAI_TWILIGHT -> GlassDesignTokens(
        glassTintColor = ShinkaiTwilight.glassTint,
        glassTintAlpha = ShinkaiTwilight.glassTintAlpha,
        glassBorderColor = ShinkaiTwilight.glassBorderColor,
        glassBorderAlpha = ShinkaiTwilight.glassBorderAlpha,
        blurRadius = Dp(ShinkaiTwilight.glassBlurRadius.toFloat()),
        heroGlowColor = ShinkaiTwilight.heroGlow,
        accentGradient = ShinkaiTwilight.accentGradient,
        isDark = true,
        particleType = ParticleType.TWILIGHT_COMETS,
        cardCornerRadius = 24.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.60f),
                ShinkaiTwilight.glassBorderColor.copy(alpha = 0.40f),
                Color.White.copy(alpha = 0.06f)
            )
        )
    )
    AppThemes.CYBERPUNK_HUD -> GlassDesignTokens(
        glassTintColor = CyberpunkHud.glassTint,
        glassTintAlpha = CyberpunkHud.glassTintAlpha,
        glassBorderColor = CyberpunkHud.glassBorderColor,
        glassBorderAlpha = CyberpunkHud.glassBorderAlpha,
        blurRadius = Dp(CyberpunkHud.glassBlurRadius.toFloat()),
        heroGlowColor = CyberpunkHud.heroGlow,
        accentGradient = CyberpunkHud.accentGradient,
        isDark = true,
        particleType = ParticleType.CYBER_HUD,
        cardCornerRadius = 14.dp,
        cardBorderWidth = 1.4.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                CyberpunkHud.primary.copy(alpha = 0.80f),
                CyberpunkHud.secondary.copy(alpha = 0.50f),
                Color.Transparent
            )
        )
    )
    AppThemes.ZEN_CLAY -> GlassDesignTokens(
        glassTintColor = ZenClaymorphism.glassTint,
        glassTintAlpha = ZenClaymorphism.glassTintAlpha,
        glassBorderColor = ZenClaymorphism.glassBorderColor,
        glassBorderAlpha = ZenClaymorphism.glassBorderAlpha,
        blurRadius = Dp(ZenClaymorphism.glassBlurRadius.toFloat()),
        heroGlowColor = ZenClaymorphism.heroGlow,
        accentGradient = ZenClaymorphism.accentGradient,
        isDark = true,
        particleType = ParticleType.ZEN_EMBERS,
        cardCornerRadius = 28.dp,
        cardBorderWidth = 1.0.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.40f),
                ZenClaymorphism.glassBorderColor.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.04f)
            )
        )
    )
    AppThemes.PATEK_HOROLOGY -> GlassDesignTokens(
        glassTintColor = PatekHorology.glassTint,
        glassTintAlpha = PatekHorology.glassTintAlpha,
        glassBorderColor = PatekHorology.glassBorderColor,
        glassBorderAlpha = PatekHorology.glassBorderAlpha,
        blurRadius = Dp(PatekHorology.glassBlurRadius.toFloat()),
        heroGlowColor = PatekHorology.heroGlow,
        accentGradient = PatekHorology.accentGradient,
        isDark = true,
        particleType = ParticleType.HOROLOGY_DUST,
        cardCornerRadius = 22.dp,
        cardBorderWidth = 1.2.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.55f),
                PatekHorology.primary.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.KINTSUGI_URUSHI -> GlassDesignTokens(
        glassTintColor = KintsugiUrushi.glassTint,
        glassTintAlpha = KintsugiUrushi.glassTintAlpha,
        glassBorderColor = KintsugiUrushi.glassBorderColor,
        glassBorderAlpha = KintsugiUrushi.glassBorderAlpha,
        blurRadius = Dp(KintsugiUrushi.glassBlurRadius.toFloat()),
        heroGlowColor = KintsugiUrushi.heroGlow,
        accentGradient = KintsugiUrushi.accentGradient,
        isDark = true,
        particleType = ParticleType.KINTSUGI_GOLD,
        cardCornerRadius = 20.dp,
        cardBorderWidth = 1.2.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                KintsugiUrushi.tertiary.copy(alpha = 0.80f),
                KintsugiUrushi.secondary.copy(alpha = 0.40f),
                Color.Transparent
            )
        )
    )
    AppThemes.MARIANA_BIOLUMINESCENCE -> GlassDesignTokens(
        glassTintColor = MarianaBioluminescence.glassTint,
        glassTintAlpha = MarianaBioluminescence.glassTintAlpha,
        glassBorderColor = MarianaBioluminescence.glassBorderColor,
        glassBorderAlpha = MarianaBioluminescence.glassBorderAlpha,
        blurRadius = Dp(MarianaBioluminescence.glassBlurRadius.toFloat()),
        heroGlowColor = MarianaBioluminescence.heroGlow,
        accentGradient = MarianaBioluminescence.accentGradient,
        isDark = true,
        particleType = ParticleType.BIOLUM_SPORES,
        cardCornerRadius = 24.dp,
        cardBorderWidth = 1.2.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.65f),
                MarianaBioluminescence.secondary.copy(alpha = 0.45f),
                MarianaBioluminescence.tertiary.copy(alpha = 0.20f)
            )
        )
    )
    AppThemes.OUTRUN_SYNTHWAVE -> GlassDesignTokens(
        glassTintColor = OutrunSynthwave.glassTint,
        glassTintAlpha = OutrunSynthwave.glassTintAlpha,
        glassBorderColor = OutrunSynthwave.glassBorderColor,
        glassBorderAlpha = OutrunSynthwave.glassBorderAlpha,
        blurRadius = Dp(OutrunSynthwave.glassBlurRadius.toFloat()),
        heroGlowColor = OutrunSynthwave.heroGlow,
        accentGradient = OutrunSynthwave.accentGradient,
        isDark = true,
        particleType = ParticleType.OUTRUN_NEON,
        cardCornerRadius = 18.dp,
        cardBorderWidth = 1.4.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                OutrunSynthwave.primary.copy(alpha = 0.85f),
                OutrunSynthwave.tertiary.copy(alpha = 0.50f),
                Color.Transparent
            )
        )
    )
    AppThemes.BAUHAUS_BRUTALISM -> GlassDesignTokens(
        glassTintColor = BauhausBrutalism.glassTint,
        glassTintAlpha = BauhausBrutalism.glassTintAlpha,
        glassBorderColor = BauhausBrutalism.glassBorderColor,
        glassBorderAlpha = BauhausBrutalism.glassBorderAlpha,
        blurRadius = 0.dp,
        heroGlowColor = BauhausBrutalism.heroGlow,
        accentGradient = BauhausBrutalism.accentGradient,
        isDark = false,
        particleType = ParticleType.NONE,
        cardCornerRadius = 0.dp,
        cardBorderWidth = 3.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(Color.Black, Color.Black)
        )
    )
    AppThemes.NASA_TELEMETRY -> GlassDesignTokens(
        glassTintColor = NasaTelemetry.glassTint,
        glassTintAlpha = NasaTelemetry.glassTintAlpha,
        glassBorderColor = NasaTelemetry.glassBorderColor,
        glassBorderAlpha = NasaTelemetry.glassBorderAlpha,
        blurRadius = Dp(NasaTelemetry.glassBlurRadius.toFloat()),
        heroGlowColor = NasaTelemetry.heroGlow,
        accentGradient = NasaTelemetry.accentGradient,
        isDark = true,
        particleType = ParticleType.NASA_RETICLES,
        cardCornerRadius = 8.dp,
        cardBorderWidth = 1.0.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                NasaTelemetry.tertiary.copy(alpha = 0.70f),
                NasaTelemetry.secondary.copy(alpha = 0.35f),
                Color.Transparent
            )
        )
    )
    AppThemes.DUNE_ARRAKIS -> GlassDesignTokens(
        glassTintColor = DuneArrakis.glassTint,
        glassTintAlpha = DuneArrakis.glassTintAlpha,
        glassBorderColor = DuneArrakis.glassBorderColor,
        glassBorderAlpha = DuneArrakis.glassBorderAlpha,
        blurRadius = Dp(DuneArrakis.glassBlurRadius.toFloat()),
        heroGlowColor = DuneArrakis.heroGlow,
        accentGradient = DuneArrakis.accentGradient,
        isDark = true,
        particleType = ParticleType.DUNE_SPICE,
        cardCornerRadius = 0.dp,
        cardBorderWidth = 1.0.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                DuneArrakis.primary.copy(alpha = 0.75f),
                DuneArrakis.secondary.copy(alpha = 0.40f),
                Color.Transparent
            )
        )
    )
    AppThemes.DARK_ACADEMIA -> GlassDesignTokens(
        glassTintColor = DarkAcademiaAlchemy.glassTint,
        glassTintAlpha = DarkAcademiaAlchemy.glassTintAlpha,
        glassBorderColor = DarkAcademiaAlchemy.glassBorderColor,
        glassBorderAlpha = DarkAcademiaAlchemy.glassBorderAlpha,
        blurRadius = Dp(DarkAcademiaAlchemy.glassBlurRadius.toFloat()),
        heroGlowColor = DarkAcademiaAlchemy.heroGlow,
        accentGradient = DarkAcademiaAlchemy.accentGradient,
        isDark = true,
        particleType = ParticleType.ACADEMIA_GILT,
        cardCornerRadius = 6.dp,
        cardBorderWidth = 1.2.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                DarkAcademiaAlchemy.secondary.copy(alpha = 0.80f),
                DarkAcademiaAlchemy.outline.copy(alpha = 0.40f),
                Color.Transparent
            )
        )
    )
    AppThemes.Y2K_IRIDESCENT -> GlassDesignTokens(
        glassTintColor = Y2kLiquidHolo.glassTint,
        glassTintAlpha = Y2kLiquidHolo.glassTintAlpha,
        glassBorderColor = Y2kLiquidHolo.glassBorderColor,
        glassBorderAlpha = Y2kLiquidHolo.glassBorderAlpha,
        blurRadius = Dp(Y2kLiquidHolo.glassBlurRadius.toFloat()),
        heroGlowColor = Y2kLiquidHolo.heroGlow,
        accentGradient = Y2kLiquidHolo.accentGradient,
        isDark = true,
        particleType = ParticleType.Y2K_STARBURSTS,
        cardCornerRadius = 24.dp,
        cardBorderWidth = 1.4.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.90f),
                Y2kLiquidHolo.primary.copy(alpha = 0.50f),
                Y2kLiquidHolo.secondary.copy(alpha = 0.30f)
            )
        )
    )
    AppThemes.ARCHITECTURAL_CONCRETE -> GlassDesignTokens(
        glassTintColor = ArchitecturalConcrete.glassTint,
        glassTintAlpha = ArchitecturalConcrete.glassTintAlpha,
        glassBorderColor = ArchitecturalConcrete.glassBorderColor,
        glassBorderAlpha = ArchitecturalConcrete.glassBorderAlpha,
        blurRadius = Dp(ArchitecturalConcrete.glassBlurRadius.toFloat()),
        heroGlowColor = ArchitecturalConcrete.heroGlow,
        accentGradient = ArchitecturalConcrete.accentGradient,
        isDark = true,
        particleType = ParticleType.CONCRETE_MONOLITH,
        cardCornerRadius = 6.dp,
        cardBorderWidth = 1.0.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                ArchitecturalConcrete.primary.copy(alpha = 0.70f),
                ArchitecturalConcrete.secondary.copy(alpha = 0.35f),
                Color.Transparent
            )
        )
    )
    AppThemes.MEMPHIS_MILANO -> GlassDesignTokens(
        glassTintColor = MemphisMilano.glassTint,
        glassTintAlpha = MemphisMilano.glassTintAlpha,
        glassBorderColor = MemphisMilano.glassBorderColor,
        glassBorderAlpha = MemphisMilano.glassBorderAlpha,
        blurRadius = 0.dp,
        heroGlowColor = MemphisMilano.heroGlow,
        accentGradient = MemphisMilano.accentGradient,
        isDark = false,
        particleType = ParticleType.MEMPHIS_CONFETTI,
        cardCornerRadius = 18.dp,
        cardBorderWidth = 2.5.dp,
        specularBorderBrush = Brush.verticalGradient(
            listOf(Color(0xFF121212), Color(0xFF121212))
        )
    )
    else -> GlassDesignTokens()
}

// ═══════════════════════════════════════════════════════
// MAIN THEME COMPOSABLE
// ═══════════════════════════════════════════════════════

@Composable
fun MyApplicationTheme(
    themeMode: String = AppThemes.SYSTEM,
    dynamicColor: Boolean = false,
    particleFps: Int = 30,
    content: @Composable () -> Unit
) {
    val effectiveThemeId = when (themeMode) {
        AppThemes.SYSTEM, "SYSTEM" -> if (isSystemInDarkTheme()) AppThemes.STRIPE_LINEAR else AppThemes.EDITORIAL_LIGHT
        "LIGHT" -> AppThemes.EDITORIAL_LIGHT
        "DARK" -> AppThemes.STRIPE_LINEAR
        else -> themeMode
    }

    val colorScheme = when (effectiveThemeId) {
        AppThemes.STRIPE_LINEAR -> stripeLinearScheme()
        AppThemes.ROLEX_SAGE -> rolexSageScheme()
        AppThemes.APPLE_PITCH -> applePitchScheme()
        AppThemes.AWWWARDS_SUNSET, AppThemes.COSMIC_VIOLET, AppThemes.SUNSET_ROSE -> awwwardsSunsetScheme()
        AppThemes.CALM_HATCH -> calmHatchScheme()
        AppThemes.WISE_MONZO, AppThemes.EMERALD_DEPTH -> wiseMonzoScheme()
        AppThemes.MIDNIGHT_OBSIDIAN -> midnightObsidianScheme()
        AppThemes.EDITORIAL_LIGHT, AppThemes.AURORA_FROST -> editorialLightScheme()
        AppThemes.GHIBLI_FOREST -> ghibliForestScheme()
        AppThemes.SHINKAI_TWILIGHT -> shinkaiTwilightScheme()
        AppThemes.CYBERPUNK_HUD -> cyberpunkHudScheme()
        AppThemes.ZEN_CLAY -> zenClayScheme()
        AppThemes.PATEK_HOROLOGY -> patekHorologyScheme()
        AppThemes.KINTSUGI_URUSHI -> kintsugiUrushiScheme()
        AppThemes.MARIANA_BIOLUMINESCENCE -> marianaBioluminescenceScheme()
        AppThemes.OUTRUN_SYNTHWAVE -> outrunSynthwaveScheme()
        AppThemes.BAUHAUS_BRUTALISM -> bauhausBrutalismScheme()
        AppThemes.NASA_TELEMETRY -> nasaTelemetryScheme()
        AppThemes.DUNE_ARRAKIS -> duneArrakisScheme()
        AppThemes.DARK_ACADEMIA -> darkAcademiaScheme()
        AppThemes.Y2K_IRIDESCENT -> y2kLiquidHoloScheme()
        AppThemes.ARCHITECTURAL_CONCRETE -> architecturalConcreteScheme()
        AppThemes.MEMPHIS_MILANO -> memphisMilanoScheme()
        else -> midnightObsidianScheme()
    }

    val glassTokens = glassTokensFor(effectiveThemeId)

    CompositionLocalProvider(
        LocalGlassTokens provides glassTokens,
        LocalParticleFps provides particleFps
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
