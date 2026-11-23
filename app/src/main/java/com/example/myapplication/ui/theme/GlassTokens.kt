package com.example.myapplication.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ═══════════════════════════════════════════════════════
// GLASS DESIGN TOKENS — Composable-ready Modifiers
// ═══════════════════════════════════════════════════════

/**
 * Design tokens for glassmorphism effects across the app.
 * Injected via CompositionLocal, themed per palette.
 */
data class GlassDesignTokens(
    val cardCornerRadius: Dp = 22.dp,
    val cardBorderWidth: Dp = 1.dp,
    val glassTintColor: Color = Color.Black,
    val glassTintAlpha: Float = 0.30f,
    val glassBorderColor: Color = Color.White,
    val glassBorderAlpha: Float = 0.12f,
    val blurRadius: Dp = 20.dp,
    val heroGlowColor: Color = Color(0xFF6366F1),
    val heroGlowAlpha: Float = 0.08f,
    val accentGradient: Brush = Brush.horizontalGradient(
        listOf(Color(0xFF818CF8), Color(0xFF6366F1))
    ),
    val specularBorderBrush: Brush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.18f),
            Color.White.copy(alpha = 0.05f)
        )
    ),
    val isDark: Boolean = true
)

val LocalGlassTokens = staticCompositionLocalOf { GlassDesignTokens() }

// ═══════════════════════════════════════════════════════
// GLASS MODIFIER EXTENSIONS
// ═══════════════════════════════════════════════════════

/**
 * Applies a glassmorphic card surface:
 * - Semi-transparent background
 * - Specular gradient border
 * - Rounded corner clipping
 *
 * Use this when you DON'T have Haze blur (static glass look).
 * For real blur, use `Modifier.hazeEffect()` from the Haze library.
 */
fun Modifier.glassCard(
    tokens: GlassDesignTokens,
    cornerRadius: Dp = tokens.cardCornerRadius,
    borderWidth: Dp = tokens.cardBorderWidth,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            tokens.glassTintColor.copy(alpha = tokens.glassTintAlpha),
            shape
        )
        .border(
            width = borderWidth,
            brush = tokens.specularBorderBrush,
            shape = shape
        )
}

/**
 * Draws an ambient radial glow behind a composable.
 * Used for hero elements (emblem, gauge center).
 */
fun Modifier.ambientGlow(
    color: Color,
    alpha: Float = 0.08f,
    radius: Float = 300f,
    offsetY: Float = 0f,
): Modifier = this.drawBehind {
    drawAmbientGlow(color, alpha, radius, offsetY)
}

private fun DrawScope.drawAmbientGlow(
    color: Color,
    alpha: Float,
    radius: Float,
    offsetY: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = alpha),
                color.copy(alpha = alpha * 0.5f),
                Color.Transparent
            ),
            center = Offset(size.width / 2f, size.height / 2f + offsetY),
            radius = radius
        ),
        radius = radius,
        center = Offset(size.width / 2f, size.height / 2f + offsetY)
    )
}

/**
 * Creates a specular (top-to-bottom white gradient) border
 * for glass surfaces, giving the illusion of a reflective edge.
 */
fun Modifier.specularBorder(
    tokens: GlassDesignTokens,
    cornerRadius: Dp = tokens.cardCornerRadius,
    borderWidth: Dp = 1.dp,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this.border(
        width = borderWidth,
        brush = Brush.verticalGradient(
            listOf(
                tokens.glassBorderColor.copy(alpha = tokens.glassBorderAlpha * 1.5f),
                tokens.glassBorderColor.copy(alpha = tokens.glassBorderAlpha * 0.3f)
            )
        ),
        shape = shape
    )
}

/**
 * Draws a subtle inner highlight at the top-left corner,
 * simulating light hitting a glass surface.
 */
fun Modifier.innerHighlight(
    color: Color = Color.White,
    alpha: Float = 0.04f,
    cornerRadius: Dp = 22.dp,
): Modifier = this.drawBehind {
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = alpha),
                Color.Transparent
            ),
            center = Offset(size.width * 0.15f, size.height * 0.15f),
            radius = size.minDimension * 0.6f
        ),
        cornerRadius = CornerRadius(cornerRadius.toPx())
    )
}
