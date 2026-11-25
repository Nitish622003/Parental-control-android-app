package com.example.myapplication.ui.theme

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ═══════════════════════════════════════════════════════
// PARTICLE EFFECT TYPES & FPS CONTROLLER
// ═══════════════════════════════════════════════════════

enum class ParticleType {
    NONE,
    FALLING_LEAVES,    // Studio Ghibli Spirit Forest (falling leaves & sakura petals)
    TWILIGHT_COMETS,   // Makoto Shinkai Twilight (shooting stars & stardust)
    CYBER_HUD,         // Cyberpunk HUD (digital data packets & grid sparkles)
    ZEN_EMBERS,        // Japanese Zen (drifting matcha specks & warm clay embers)
    HOROLOGY_DUST,     // Haute Horlogerie (rose gold & platinum watchmaker motes)
    AMBIENT_ORBS,      // Soft organic breathing orbs
    KINTSUGI_GOLD,     // Japanese Kintsugi (gold leaf flakes & cinnabar embers)
    BIOLUM_SPORES,     // Mariana Trench (rising bioluminescent bubbles & cyan spores)
    OUTRUN_NEON,       // Retro Outrun (neon star points & horizontal pulse)
    NASA_RETICLES,     // NASA Telemetry (radar reticle dots & trajectory pings)
    DUNE_SPICE,        // Dune Arrakis (drifting sand ochre grains & electric blue spice motes)
    ACADEMIA_GILT,     // Dark Academia (alchemical gold dust & astrolabe sparks)
    Y2K_STARBURSTS,    // Y2K Iridescent (4-point holographic starburst flares & pastel sparkle)
    CONCRETE_MONOLITH, // Architectural Concrete (monolithic shadow lines & subtle light motes)
    MEMPHIS_CONFETTI   // Memphis Milano (floating terrazzo geometric chips & squiggles)
}

/**
 * Global CompositionLocal for particle engine framerate target.
 * Defaults to 30 FPS for battery optimization, with toggles for 60 and 120 FPS.
 */
val LocalParticleFps = staticCompositionLocalOf { 30 }

// ═══════════════════════════════════════════════════════
// GLASS DESIGN TOKENS — Composable-ready Modifiers
// ═══════════════════════════════════════════════════════

/**
 * Design tokens for glassmorphism and tactile card effects across the app.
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
    val isDark: Boolean = true,
    val particleType: ParticleType = ParticleType.AMBIENT_ORBS
)

val LocalGlassTokens = staticCompositionLocalOf { GlassDesignTokens() }

// ═══════════════════════════════════════════════════════
// ZERO-ALLOCATION PARTICLE SIMULATION ENGINE
// ═══════════════════════════════════════════════════════

class Particle(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var size: Float = 12f,
    var alpha: Float = 0.5f,
    var baseAlpha: Float = 0.5f,
    var angle: Float = 0f,
    var angleSpeed: Float = 0.02f,
    var flipAngle: Float = 0f,
    var flipSpeed: Float = 0.03f,
    var color: Color = Color.White,
    var isSpecial: Boolean = false // e.g. comet streak vs star speck
)

@Composable
fun DynamicParticleLayer(
    modifier: Modifier = Modifier,
    particleType: ParticleType = LocalGlassTokens.current.particleType,
    fps: Int = LocalParticleFps.current,
    primaryColor: Color = LocalGlassTokens.current.heroGlowColor,
    secondaryColor: Color = LocalGlassTokens.current.glassBorderColor
) {
    if (particleType == ParticleType.NONE || particleType == ParticleType.AMBIENT_ORBS) return

    val particleCount = when (particleType) {
        ParticleType.FALLING_LEAVES -> 28
        ParticleType.TWILIGHT_COMETS -> 36
        ParticleType.CYBER_HUD -> 32
        ParticleType.ZEN_EMBERS -> 26
        ParticleType.HOROLOGY_DUST -> 30
        ParticleType.KINTSUGI_GOLD -> 28
        ParticleType.BIOLUM_SPORES -> 26
        ParticleType.OUTRUN_NEON -> 34
        ParticleType.NASA_RETICLES -> 30
        ParticleType.DUNE_SPICE -> 32
        ParticleType.ACADEMIA_GILT -> 26
        ParticleType.Y2K_STARBURSTS -> 28
        ParticleType.CONCRETE_MONOLITH -> 20
        ParticleType.MEMPHIS_CONFETTI -> 30
        ParticleType.NONE, ParticleType.AMBIENT_ORBS -> 0
    }

    if (particleCount == 0) return

    // Pre-allocate particles array once
    val particles = remember(particleType) {
        val colors = when (particleType) {
            ParticleType.FALLING_LEAVES -> listOf(
                Color(0xFF4EBA75), // Ghibli Moss
                Color(0xFF74C69D), // Forest Mint
                Color(0xFFF4B942), // Firefly Amber
                Color(0xFFFFB7C5)  // Sakura Petal
            )
            ParticleType.TWILIGHT_COMETS -> listOf(
                Color(0xFF38E1FF), // Comet Cyan
                Color(0xFFFF5B94), // Sunset Pink
                Color(0xFFFFFFFF), // Pure Starlight
                Color(0xFF9E86FF)  // Nebula Violet
            )
            ParticleType.CYBER_HUD -> listOf(
                Color(0xFF00F0FF), // Cyber Cyan
                Color(0xFFFFE600), // Hazard Yellow
                Color(0xFFFF0055)  // Overdrive Rose
            )
            ParticleType.ZEN_EMBERS -> listOf(
                Color(0xFF8FA876), // Matcha Green
                Color(0xFFC97D58), // Kyoto Terracotta
                Color(0xFFD4B483)  // Bamboo Gold
            )
            ParticleType.HOROLOGY_DUST -> listOf(
                Color(0xFFE0A96D), // 18K Rose Gold
                Color(0xFFC8D6E5), // Platinum Steel
                Color(0xFFFBEADB)  // Champagne Pearl
            )
            ParticleType.KINTSUGI_GOLD -> listOf(
                Color(0xFFD4AF37), // Kintsugi Gold
                Color(0xFFECC86A), // Specular Gold
                Color(0xFFC83E2B)  // Cinnabar Vermilion
            )
            ParticleType.BIOLUM_SPORES -> listOf(
                Color(0xFF00FFA3), // Hyper-Neon Aqua
                Color(0xFF00F2FF), // Phosphor Cyan
                Color(0xFFFF2A85)  // Jellyfish Magenta
            )
            ParticleType.OUTRUN_NEON -> listOf(
                Color(0xFFFF007F), // Hot Pink
                Color(0xFFFFD214), // Sun Gold
                Color(0xFF00F0FF)  // Laser Cyan
            )
            ParticleType.NASA_RETICLES -> listOf(
                Color(0xFF00E5FF), // Artemis Cyan
                Color(0xFF00E676), // Apollo CRT Green
                Color(0xFFFC3D21)  // SLS Booster Orange
            )
            ParticleType.DUNE_SPICE -> listOf(
                Color(0xFFC87D32), // Arrakis Ochre
                Color(0xFFD99B56), // Spice Ochre
                Color(0xFF00F0FF)  // Eyes of Ibad Electric Blue
            )
            ParticleType.ACADEMIA_GILT -> listOf(
                Color(0xFFF3CE72), // Alchemical Gold
                Color(0xFFC5A059), // Antique Gilt
                Color(0xFF5C131D)  // Oxblood Wax
            )
            ParticleType.Y2K_STARBURSTS -> listOf(
                Color(0xFFFDCFFA), // Bubble Pink
                Color(0xFFA8FBD3), // Cyber Mint
                Color(0xFFBCE7FD), // Prism Icy Blue
                Color(0xFFFFFFFF)  // Specular Chrome
            )
            ParticleType.CONCRETE_MONOLITH -> listOf(
                Color(0xFF43B3AE), // Verdigris Patina
                Color(0xFFA8DFD5), // Frost Patina
                Color(0xFFC26D45)  // Raw Substrate Copper
            )
            ParticleType.MEMPHIS_CONFETTI -> listOf(
                Color(0xFFFF337A), // Bacterio Hot Pink
                Color(0xFF00C2CB), // Electric Turquoise
                Color(0xFFFFDE59), // Canary Yellow
                Color(0xFF2E41C2)  // Ultramarine Cobalt
            )
            else -> listOf(primaryColor, secondaryColor)
        }

        Array(particleCount) { i ->
            val isSpecial = i % 6 == 0
            val chosenColor = colors[i % colors.size]
            Particle(
                x = Random.nextFloat() * 1200f,
                y = Random.nextFloat() * 2200f,
                vx = when (particleType) {
                    ParticleType.FALLING_LEAVES, ParticleType.KINTSUGI_GOLD, ParticleType.DUNE_SPICE -> (Random.nextFloat() - 0.3f) * 40f
                    ParticleType.TWILIGHT_COMETS -> if (isSpecial) 260f + Random.nextFloat() * 180f else (Random.nextFloat() - 0.5f) * 15f
                    ParticleType.BIOLUM_SPORES, ParticleType.ZEN_EMBERS -> (Random.nextFloat() - 0.5f) * 20f
                    ParticleType.MEMPHIS_CONFETTI -> (Random.nextFloat() - 0.5f) * 35f
                    else -> (Random.nextFloat() - 0.5f) * 18f
                },
                vy = when (particleType) {
                    ParticleType.FALLING_LEAVES, ParticleType.KINTSUGI_GOLD, ParticleType.DUNE_SPICE -> 35f + Random.nextFloat() * 55f
                    ParticleType.BIOLUM_SPORES, ParticleType.ZEN_EMBERS -> -(25f + Random.nextFloat() * 45f)
                    ParticleType.TWILIGHT_COMETS -> if (isSpecial) 220f + Random.nextFloat() * 160f else (Random.nextFloat() - 0.5f) * 10f
                    ParticleType.CYBER_HUD, ParticleType.NASA_RETICLES -> -(20f + Random.nextFloat() * 35f)
                    ParticleType.MEMPHIS_CONFETTI -> 25f + Random.nextFloat() * 45f
                    else -> 10f + Random.nextFloat() * 25f
                },
                size = when (particleType) {
                    ParticleType.FALLING_LEAVES -> if (isSpecial) 18f else 11f + Random.nextFloat() * 6f
                    ParticleType.MEMPHIS_CONFETTI -> 10f + Random.nextFloat() * 8f
                    ParticleType.Y2K_STARBURSTS -> if (isSpecial) 14f else 8f + Random.nextFloat() * 6f
                    ParticleType.BIOLUM_SPORES -> 6f + Random.nextFloat() * 8f
                    ParticleType.KINTSUGI_GOLD -> 4f + Random.nextFloat() * 5f
                    else -> 3f + Random.nextFloat() * 4f
                },
                alpha = 0.3f + Random.nextFloat() * 0.45f,
                baseAlpha = 0.3f + Random.nextFloat() * 0.45f,
                angle = Random.nextFloat() * 6.28f,
                angleSpeed = (Random.nextFloat() - 0.5f) * 0.06f,
                flipAngle = Random.nextFloat() * 6.28f,
                flipSpeed = 0.02f + Random.nextFloat() * 0.04f,
                color = chosenColor,
                isSpecial = isSpecial
            )
        }
    }

    // Tick counter driving canvas draw invalidation without composable tree recomposition
    var frameTick by remember { mutableLongStateOf(0L) }

    // Throttled frame loop honoring target FPS (30, 60, 120)
    LaunchedEffect(particleType, fps) {
        val targetFps = fps.coerceIn(30, 120)
        val frameIntervalNanos = 1_000_000_000L / targetFps
        var lastUpdateNanos = 0L

        while (true) {
            withFrameNanos { nowNanos ->
                if (lastUpdateNanos == 0L) {
                    lastUpdateNanos = nowNanos
                }

                val elapsed = nowNanos - lastUpdateNanos
                if (elapsed >= frameIntervalNanos) {
                    val dt = (elapsed.toFloat() / 1_000_000_000f).coerceAtMost(0.06f)
                    lastUpdateNanos = nowNanos

                    // Update physics
                    for (p in particles) {
                        p.angle += p.angleSpeed
                        p.flipAngle += p.flipSpeed

                        when (particleType) {
                            ParticleType.FALLING_LEAVES, ParticleType.KINTSUGI_GOLD, ParticleType.MEMPHIS_CONFETTI -> {
                                p.x += (p.vx + sin(p.angle) * 30f) * dt
                                p.y += p.vy * dt
                                p.alpha = (p.baseAlpha + sin(p.flipAngle) * 0.15f).coerceIn(0.15f, 0.90f)
                            }
                            ParticleType.BIOLUM_SPORES -> {
                                p.x += (p.vx + cos(p.angle) * 20f) * dt
                                p.y += p.vy * dt
                                p.alpha = (p.baseAlpha + sin(p.angle * 2f) * 0.25f).coerceIn(0.15f, 0.90f)
                            }
                            ParticleType.TWILIGHT_COMETS -> {
                                if (p.isSpecial) {
                                    p.x += p.vx * dt
                                    p.y += p.vy * dt
                                } else {
                                    p.alpha = (p.baseAlpha + sin(p.angle * 2f) * 0.35f).coerceIn(0.10f, 0.95f)
                                }
                            }
                            ParticleType.OUTRUN_NEON, ParticleType.Y2K_STARBURSTS -> {
                                p.alpha = (p.baseAlpha + sin(p.angle * 2.5f) * 0.35f).coerceIn(0.15f, 1.0f)
                            }
                            else -> {
                                p.x += p.vx * dt
                                p.y += p.vy * dt
                                p.alpha = (p.baseAlpha + sin(p.angle * 2f) * 0.20f).coerceIn(0.15f, 0.85f)
                            }
                        }
                    }

                    frameTick++
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick
        val canvasWidth = size.width
        val canvasHeight = size.height

        for (p in particles) {
            // Screen boundaries wrapping
            if (p.x < -40f) p.x = canvasWidth + 20f
            if (p.x > canvasWidth + 40f) p.x = -20f
            if (p.y < -40f) p.y = canvasHeight + 20f
            if (p.y > canvasHeight + 40f) p.y = -20f

            when (particleType) {
                ParticleType.FALLING_LEAVES -> {
                    val scaleX = cos(p.flipAngle).absoluteValue.coerceAtLeast(0.15f)
                    withTransform({
                        rotate(degrees = (p.angle * 57.2958f), pivot = Offset(p.x, p.y))
                    }) {
                        drawOval(
                            color = p.color.copy(alpha = p.alpha),
                            topLeft = Offset(p.x - (p.size * scaleX) / 2f, p.y - p.size / 2f),
                            size = Size(p.size * scaleX, p.size)
                        )
                        drawLine(
                            color = Color.White.copy(alpha = p.alpha * 0.4f),
                            start = Offset(p.x, p.y - p.size * 0.4f),
                            end = Offset(p.x, p.y + p.size * 0.4f),
                            strokeWidth = 1f
                        )
                    }
                }
                ParticleType.KINTSUGI_GOLD -> {
                    // Golden Maki-e leaf flakes
                    val scaleX = cos(p.flipAngle).absoluteValue.coerceAtLeast(0.2f)
                    withTransform({
                        rotate(degrees = (p.angle * 45f), pivot = Offset(p.x, p.y))
                    }) {
                        drawRect(
                            color = p.color.copy(alpha = p.alpha),
                            topLeft = Offset(p.x - (p.size * scaleX) / 2f, p.y - p.size / 2f),
                            size = Size(p.size * scaleX, p.size)
                        )
                    }
                }
                ParticleType.BIOLUM_SPORES -> {
                    // Deep sea floating bubble
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(p.color.copy(alpha = p.alpha), p.color.copy(alpha = p.alpha * 0.2f), Color.Transparent),
                            center = Offset(p.x, p.y),
                            radius = p.size * 1.5f
                        ),
                        radius = p.size * 1.5f,
                        center = Offset(p.x, p.y)
                    )
                }
                ParticleType.Y2K_STARBURSTS -> {
                    // 4-point diamond starburst
                    val half = p.size / 2f
                    drawLine(
                        color = p.color.copy(alpha = p.alpha),
                        start = Offset(p.x - p.size, p.y),
                        end = Offset(p.x + p.size, p.y),
                        strokeWidth = 1.5f
                    )
                    drawLine(
                        color = p.color.copy(alpha = p.alpha),
                        start = Offset(p.x, p.y - p.size),
                        end = Offset(p.x, p.y + p.size),
                        strokeWidth = 1.5f
                    )
                    drawCircle(color = Color.White.copy(alpha = p.alpha), radius = half * 0.5f, center = Offset(p.x, p.y))
                }
                ParticleType.MEMPHIS_CONFETTI -> {
                    // Playful terrazzo geometric chip
                    withTransform({
                        rotate(degrees = (p.angle * 57.2958f), pivot = Offset(p.x, p.y))
                    }) {
                        drawRoundRect(
                            color = p.color.copy(alpha = p.alpha),
                            topLeft = Offset(p.x - p.size / 2f, p.y - (p.size * 0.6f) / 2f),
                            size = Size(p.size, p.size * 0.6f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
                ParticleType.TWILIGHT_COMETS -> {
                    if (p.isSpecial) {
                        val tailX = p.x - p.vx * 0.08f
                        val tailY = p.y - p.vy * 0.08f
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(p.color.copy(alpha = p.alpha), Color.Transparent),
                                start = Offset(p.x, p.y),
                                end = Offset(tailX, tailY)
                            ),
                            start = Offset(p.x, p.y),
                            end = Offset(tailX, tailY),
                            strokeWidth = p.size * 0.6f
                        )
                        drawCircle(color = Color.White.copy(alpha = p.alpha), radius = p.size * 0.5f, center = Offset(p.x, p.y))
                    } else {
                        drawCircle(color = p.color.copy(alpha = p.alpha), radius = p.size * 0.5f, center = Offset(p.x, p.y))
                    }
                }
                ParticleType.CYBER_HUD, ParticleType.NASA_RETICLES -> {
                    drawRect(color = p.color.copy(alpha = p.alpha), topLeft = Offset(p.x - p.size / 2f, p.y - p.size / 2f), size = Size(p.size, p.size))
                }
                else -> {
                    drawCircle(color = p.color.copy(alpha = p.alpha), radius = p.size * 0.5f, center = Offset(p.x, p.y))
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════
// AMBIENT MESH CANVAS — Background Organic Glow Engine
// ═══════════════════════════════════════════════════════

@Composable
fun AmbientMeshCanvas(
    modifier: Modifier = Modifier,
    primaryOrbColor: Color = LocalGlassTokens.current.heroGlowColor,
    secondaryOrbColor: Color = LocalGlassTokens.current.glassBorderColor,
    isDark: Boolean = LocalGlassTokens.current.isDark,
    particleType: ParticleType = LocalGlassTokens.current.particleType,
    fps: Int = LocalParticleFps.current,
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
        // Layer 1: Ambient breathing light orbs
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

        // Layer 2: Dynamic particles underneath the cards
        DynamicParticleLayer(
            particleType = particleType,
            fps = fps,
            primaryColor = primaryOrbColor,
            secondaryColor = secondaryOrbColor
        )

        // Layer 3: Screen Foreground Content
        content()
    }
}

// ═══════════════════════════════════════════════════════
// GLASS MODIFIER EXTENSIONS
// ═══════════════════════════════════════════════════════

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
