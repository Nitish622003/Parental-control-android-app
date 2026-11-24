package com.example.myapplication.ui.theme

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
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
    val cardCornerRadius: Dp = 24.dp,
    val cardBorderWidth: Dp = 1.2.dp,
    val glassTintColor: Color = Color.Black,
    val glassTintAlpha: Float = 0.35f,
    val glassBorderColor: Color = Color.White,
    val glassBorderAlpha: Float = 0.25f,
    val blurRadius: Dp = 24.dp,
    val heroGlowColor: Color = Color(0xFFE5C378),
    val heroGlowAlpha: Float = 0.12f,
    val accentGradient: Brush = Brush.horizontalGradient(
        listOf(Color(0xFFE5C378), Color(0xFFD4AF37))
    ),
    val specularBorderBrush: Brush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.50f),
            Color.White.copy(alpha = 0.15f),
            Color.White.copy(alpha = 0.04f)
        )
    ),
    val isDark: Boolean = true
)

val LocalGlassTokens = staticCompositionLocalOf { GlassDesignTokens() }

// ═══════════════════════════════════════════════════════
// AMBIENT MESH CANVAS — Background Organic Glow Engine
// ═══════════════════════════════════════════════════════

/**
 * Creates a luxury ambient mesh canvas with slowly breathing, organic glow orbs.
 * Place this as the background layer of any screen so that glassmorphic cards
 * above have radiant, colorful light to diffuse and blur through their frosted surface.
 */
@Composable
fun AmbientMeshCanvas(
    modifier: Modifier = Modifier,
    primaryOrbColor: Color = LocalGlassTokens.current.heroGlowColor,
    secondaryOrbColor: Color = LocalGlassTokens.current.glassBorderColor,
    isDark: Boolean = LocalGlassTokens.current.isDark,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "meshGlow")

    val pulse1 by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse1"
    )

    val pulse2 by infiniteTransition.animateFloat(
        initialValue = 1.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse2"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Orb 1: Top-Right luminous jewel
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryOrbColor.copy(alpha = if (isDark) 0.18f else 0.12f),
                        primaryOrbColor.copy(alpha = if (isDark) 0.08f else 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.85f, height * 0.15f),
                    radius = width * 0.70f * pulse1
                ),
                radius = width * 0.70f * pulse1,
                center = Offset(width * 0.85f, height * 0.15f)
            )

            // Orb 2: Center-Left secondary accent
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryOrbColor.copy(alpha = if (isDark) 0.14f else 0.09f),
                        secondaryOrbColor.copy(alpha = if (isDark) 0.05f else 0.03f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.15f, height * 0.45f),
                    radius = width * 0.65f * pulse2
                ),
                radius = width * 0.65f * pulse2,
                center = Offset(width * 0.15f, height * 0.45f)
            )

            // Orb 3: Bottom-Center deep warm glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryOrbColor.copy(alpha = if (isDark) 0.12f else 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.5f, height * 0.85f),
                    radius = width * 0.60f
                ),
                radius = width * 0.60f,
                center = Offset(width * 0.5f, height * 0.85f)
            )
        }

        // Screen Foreground Content
        content()
    }
}

// ═══════════════════════════════════════════════════════
// GLASS MODIFIER EXTENSIONS
// ═══════════════════════════════════════════════════════

/**
 * Applies a true liquid glassmorphic card surface:
 * - Semi-transparent background with temperature tinting
 * - Specular multi-stop gradient border (refractive top-left light catch)
 * - Rounded squircle corner clipping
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
    alpha: Float = 0.12f,
    radius: Float = 350f,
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
 * Creates a directional specular light reflection along the border
 * (bright at top-left, vanishing toward bottom-right).
 */
fun Modifier.specularBorder(
    tokens: GlassDesignTokens,
    cornerRadius: Dp = tokens.cardCornerRadius,
    borderWidth: Dp = 1.2.dp,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this.border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (tokens.isDark) 0.55f else 0.85f),
                tokens.glassBorderColor.copy(alpha = tokens.glassBorderAlpha),
                tokens.glassBorderColor.copy(alpha = 0.05f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        ),
        shape = shape
    )
}

/**
 * Draws an inner caustic highlight at the top-left corner,
 * simulating light entering the front face of glass.
 */
fun Modifier.innerHighlight(
    color: Color = Color.White,
    alpha: Float = 0.06f,
    cornerRadius: Dp = 24.dp,
): Modifier = this.drawBehind {
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = alpha),
                Color.Transparent
            ),
            center = Offset(size.width * 0.12f, size.height * 0.12f),
            radius = size.minDimension * 0.70f
        ),
        cornerRadius = CornerRadius(cornerRadius.toPx())
    )
}
