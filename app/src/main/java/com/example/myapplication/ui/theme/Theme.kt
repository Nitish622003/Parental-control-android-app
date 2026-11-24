package com.example.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════════════════
// THEME IDENTIFIERS
// ═══════════════════════════════════════════════════════
object AppThemes {
    const val MIDNIGHT_OBSIDIAN = "MIDNIGHT_OBSIDIAN"
    const val AURORA_FROST = "AURORA_FROST"
    const val COSMIC_VIOLET = "COSMIC_VIOLET"
    const val EMERALD_DEPTH = "EMERALD_DEPTH"
    const val SUNSET_ROSE = "SUNSET_ROSE"
    const val SYSTEM = "SYSTEM"

    val allThemes = listOf(
        MIDNIGHT_OBSIDIAN,
        AURORA_FROST,
        COSMIC_VIOLET,
        EMERALD_DEPTH,
        SUNSET_ROSE
    )

    fun displayName(id: String): String = when (id) {
        MIDNIGHT_OBSIDIAN -> "Obsidian & Champagne"
        AURORA_FROST -> "Cashmere & Bronze"
        COSMIC_VIOLET -> "Cosmic Royal Violet"
        EMERALD_DEPTH -> "Abyssal Pine & Mint"
        SUNSET_ROSE -> "Sunset Rose & Amber"
        SYSTEM -> "System Default"
        else -> id
    }

    fun isDarkTheme(id: String): Boolean = when (id) {
        AURORA_FROST -> false
        else -> true
    }
}

// ═══════════════════════════════════════════════════════
// COLOR SCHEME BUILDERS
// ═══════════════════════════════════════════════════════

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

private fun auroraFrostScheme() = lightColorScheme(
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

private fun cosmicVioletScheme() = darkColorScheme(
    primary = CosmicViolet.primary,
    onPrimary = CosmicViolet.onPrimary,
    primaryContainer = CosmicViolet.primaryContainer,
    onPrimaryContainer = CosmicViolet.onPrimaryContainer,
    secondary = CosmicViolet.secondary,
    onSecondary = CosmicViolet.onSecondary,
    secondaryContainer = CosmicViolet.secondaryContainer,
    onSecondaryContainer = CosmicViolet.onSecondaryContainer,
    tertiary = CosmicViolet.tertiary,
    onTertiary = CosmicViolet.onTertiary,
    error = CosmicViolet.error,
    onError = CosmicViolet.onError,
    errorContainer = CosmicViolet.errorContainer,
    onErrorContainer = CosmicViolet.onErrorContainer,
    background = CosmicViolet.background,
    onBackground = CosmicViolet.onBackground,
    surface = CosmicViolet.surface,
    onSurface = CosmicViolet.onSurface,
    surfaceVariant = CosmicViolet.surfaceContainer,
    onSurfaceVariant = CosmicViolet.onSurfaceVariant,
    surfaceContainer = CosmicViolet.surfaceContainer,
    surfaceContainerHigh = CosmicViolet.surfaceContainerHigh,
    outline = CosmicViolet.outline,
    outlineVariant = CosmicViolet.outlineVariant,
)

private fun emeraldDepthScheme() = darkColorScheme(
    primary = EmeraldDepth.primary,
    onPrimary = EmeraldDepth.onPrimary,
    primaryContainer = EmeraldDepth.primaryContainer,
    onPrimaryContainer = EmeraldDepth.onPrimaryContainer,
    secondary = EmeraldDepth.secondary,
    onSecondary = EmeraldDepth.onSecondary,
    secondaryContainer = EmeraldDepth.secondaryContainer,
    onSecondaryContainer = EmeraldDepth.onSecondaryContainer,
    tertiary = EmeraldDepth.tertiary,
    onTertiary = EmeraldDepth.onTertiary,
    error = EmeraldDepth.error,
    onError = EmeraldDepth.onError,
    errorContainer = EmeraldDepth.errorContainer,
    onErrorContainer = EmeraldDepth.onErrorContainer,
    background = EmeraldDepth.background,
    onBackground = EmeraldDepth.onBackground,
    surface = EmeraldDepth.surface,
    onSurface = EmeraldDepth.onSurface,
    surfaceVariant = EmeraldDepth.surfaceContainer,
    onSurfaceVariant = EmeraldDepth.onSurfaceVariant,
    surfaceContainer = EmeraldDepth.surfaceContainer,
    surfaceContainerHigh = EmeraldDepth.surfaceContainerHigh,
    outline = EmeraldDepth.outline,
    outlineVariant = EmeraldDepth.outlineVariant,
)

private fun sunsetRoseScheme() = darkColorScheme(
    primary = SunsetRose.primary,
    onPrimary = SunsetRose.onPrimary,
    primaryContainer = SunsetRose.primaryContainer,
    onPrimaryContainer = SunsetRose.onPrimaryContainer,
    secondary = SunsetRose.secondary,
    onSecondary = SunsetRose.onSecondary,
    secondaryContainer = SunsetRose.secondaryContainer,
    onSecondaryContainer = SunsetRose.onSecondaryContainer,
    tertiary = SunsetRose.tertiary,
    onTertiary = SunsetRose.onTertiary,
    error = SunsetRose.error,
    onError = SunsetRose.onError,
    errorContainer = SunsetRose.errorContainer,
    onErrorContainer = SunsetRose.onErrorContainer,
    background = SunsetRose.background,
    onBackground = SunsetRose.onBackground,
    surface = SunsetRose.surface,
    onSurface = SunsetRose.onSurface,
    surfaceVariant = SunsetRose.surfaceContainer,
    onSurfaceVariant = SunsetRose.onSurfaceVariant,
    surfaceContainer = SunsetRose.surfaceContainer,
    surfaceContainerHigh = SunsetRose.surfaceContainerHigh,
    outline = SunsetRose.outline,
    outlineVariant = SunsetRose.outlineVariant,
)

// ═══════════════════════════════════════════════════════
// GLASS TOKEN BUILDERS
// ═══════════════════════════════════════════════════════

private fun glassTokensFor(themeId: String): GlassDesignTokens = when (themeId) {
    AppThemes.MIDNIGHT_OBSIDIAN -> GlassDesignTokens(
        glassTintColor = MidnightObsidian.glassTint,
        glassTintAlpha = MidnightObsidian.glassTintAlpha,
        glassBorderColor = MidnightObsidian.glassBorderColor,
        glassBorderAlpha = MidnightObsidian.glassBorderAlpha,
        blurRadius = MidnightObsidian.glassBlurRadius.coerceAtLeast(1).let { androidx.compose.ui.unit.Dp(it.toFloat()) },
        heroGlowColor = MidnightObsidian.heroGlow,
        accentGradient = MidnightObsidian.accentGradient,
        isDark = true,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                MidnightObsidian.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.06f)
            )
        )
    )
    AppThemes.AURORA_FROST -> GlassDesignTokens(
        glassTintColor = AuroraFrost.glassTint,
        glassTintAlpha = AuroraFrost.glassTintAlpha,
        glassBorderColor = AuroraFrost.glassBorderColor,
        glassBorderAlpha = AuroraFrost.glassBorderAlpha,
        blurRadius = AuroraFrost.glassBlurRadius.coerceAtLeast(1).let { androidx.compose.ui.unit.Dp(it.toFloat()) },
        heroGlowColor = AuroraFrost.heroGlow,
        accentGradient = AuroraFrost.accentGradient,
        isDark = false,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.85f),
                AuroraFrost.glassBorderColor.copy(alpha = 0.30f),
                Color.Black.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.COSMIC_VIOLET -> GlassDesignTokens(
        glassTintColor = CosmicViolet.glassTint,
        glassTintAlpha = CosmicViolet.glassTintAlpha,
        glassBorderColor = CosmicViolet.glassBorderColor,
        glassBorderAlpha = CosmicViolet.glassBorderAlpha,
        blurRadius = CosmicViolet.glassBlurRadius.coerceAtLeast(1).let { androidx.compose.ui.unit.Dp(it.toFloat()) },
        heroGlowColor = CosmicViolet.heroGlow,
        accentGradient = CosmicViolet.accentGradient,
        isDark = true,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.55f),
                CosmicViolet.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.EMERALD_DEPTH -> GlassDesignTokens(
        glassTintColor = EmeraldDepth.glassTint,
        glassTintAlpha = EmeraldDepth.glassTintAlpha,
        glassBorderColor = EmeraldDepth.glassBorderColor,
        glassBorderAlpha = EmeraldDepth.glassBorderAlpha,
        blurRadius = EmeraldDepth.glassBlurRadius.coerceAtLeast(1).let { androidx.compose.ui.unit.Dp(it.toFloat()) },
        heroGlowColor = EmeraldDepth.heroGlow,
        accentGradient = EmeraldDepth.accentGradient,
        isDark = true,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                EmeraldDepth.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    AppThemes.SUNSET_ROSE -> GlassDesignTokens(
        glassTintColor = SunsetRose.glassTint,
        glassTintAlpha = SunsetRose.glassTintAlpha,
        glassBorderColor = SunsetRose.glassBorderColor,
        glassBorderAlpha = SunsetRose.glassBorderAlpha,
        blurRadius = SunsetRose.glassBlurRadius.coerceAtLeast(1).let { androidx.compose.ui.unit.Dp(it.toFloat()) },
        heroGlowColor = SunsetRose.heroGlow,
        accentGradient = SunsetRose.accentGradient,
        isDark = true,
        specularBorderBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.50f),
                SunsetRose.glassBorderColor.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.05f)
            )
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
    content: @Composable () -> Unit
) {
    // Resolve effective theme ID
    val effectiveThemeId = when (themeMode) {
        AppThemes.SYSTEM, "SYSTEM" -> if (isSystemInDarkTheme()) AppThemes.MIDNIGHT_OBSIDIAN else AppThemes.AURORA_FROST
        "LIGHT" -> AppThemes.AURORA_FROST
        "DARK" -> AppThemes.MIDNIGHT_OBSIDIAN
        else -> themeMode // Direct theme ID (COSMIC_VIOLET, EMERALD_DEPTH, SUNSET_ROSE)
    }

    val colorScheme = when (effectiveThemeId) {
        AppThemes.AURORA_FROST -> auroraFrostScheme()
        AppThemes.COSMIC_VIOLET -> cosmicVioletScheme()
        AppThemes.EMERALD_DEPTH -> emeraldDepthScheme()
        AppThemes.SUNSET_ROSE -> sunsetRoseScheme()
        else -> midnightObsidianScheme()
    }

    val glassTokens = glassTokensFor(effectiveThemeId)

    CompositionLocalProvider(
        LocalGlassTokens provides glassTokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
