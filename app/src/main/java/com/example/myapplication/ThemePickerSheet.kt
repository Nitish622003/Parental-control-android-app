package com.example.myapplication

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*

/**
 * Data structure representing a theme option in the picker.
 */
data class ThemeOption(
    val id: String,
    val name: String,
    val description: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val surfaceColor: Color,
    val isDarkPalette: Boolean,
    val tag: String? = null
)

val availableThemeOptions = listOf(
    // ── High-Concept Creative & Anime Themes ──
    ThemeOption(
        id = AppThemes.GHIBLI_FOREST,
        name = "Studio Ghibli Spirit Forest",
        description = "Deep mossy woodland with falling leaves & firefly amber",
        primaryColor = GhibliSpiritForest.primary,
        secondaryColor = GhibliSpiritForest.secondary,
        surfaceColor = GhibliSpiritForest.surface,
        isDarkPalette = true,
        tag = "Falling Leaves"
    ),
    ThemeOption(
        id = AppThemes.SHINKAI_TWILIGHT,
        name = "Makoto Shinkai Twilight Comet",
        description = "Kataware-doki celestial sky with shooting comets & stardust",
        primaryColor = ShinkaiTwilight.primary,
        secondaryColor = ShinkaiTwilight.secondary,
        surfaceColor = ShinkaiTwilight.surface,
        isDarkPalette = true,
        tag = "Shooting Stars"
    ),
    ThemeOption(
        id = AppThemes.CYBERPUNK_HUD,
        name = "Cyberpunk Neo-Tokyo HUD",
        description = "Tactical HUD black with holographic cyan & hazard yellow",
        primaryColor = CyberpunkHud.primary,
        secondaryColor = CyberpunkHud.secondary,
        surfaceColor = CyberpunkHud.surface,
        isDarkPalette = true,
        tag = "Data Stream"
    ),
    ThemeOption(
        id = AppThemes.ZEN_CLAY,
        name = "Japanese Zen Claymorphism",
        description = "Warm tactile clay cards with matcha green & Kyoto terracotta",
        primaryColor = ZenClaymorphism.primary,
        secondaryColor = ZenClaymorphism.secondary,
        surfaceColor = ZenClaymorphism.surface,
        isDarkPalette = true,
        tag = "Tactile Clay"
    ),
    ThemeOption(
        id = AppThemes.PATEK_HOROLOGY,
        name = "Haute Horlogerie Patek Guilloché",
        description = "Brushed slate dial with 18k rose gold & platinum dust",
        primaryColor = PatekHorology.primary,
        secondaryColor = PatekHorology.secondary,
        surfaceColor = PatekHorology.surface,
        isDarkPalette = true,
        tag = "Luminescent"
    ),

    // ── Curated Luxury & Web Combos ──
    ThemeOption(
        id = AppThemes.STRIPE_LINEAR,
        name = "Stripe & Linear Nocturne",
        description = "Cosmic slate canvas with bioluminescent emerald & electric iris",
        primaryColor = StripeLinearNocturne.primary,
        secondaryColor = StripeLinearNocturne.secondary,
        surfaceColor = StripeLinearNocturne.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.ROLEX_SAGE,
        name = "Rolex & Calm Nordic Sage",
        description = "Deep obsidian forest with frosted sage glass & champagne gold",
        primaryColor = RolexCalmSage.primary,
        secondaryColor = RolexCalmSage.secondary,
        surfaceColor = RolexCalmSage.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.APPLE_PITCH,
        name = "Apple & Pitch Liquid Titanium",
        description = "Smoked glass monolith with sapphire micro-glows & pure white type",
        primaryColor = ApplePitchTitanium.primary,
        secondaryColor = ApplePitchTitanium.secondary,
        surfaceColor = ApplePitchTitanium.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.AWWWARDS_SUNSET,
        name = "Awwwards Sunset Noir",
        description = "Deep mulberry velvet with radiant warm amber & desert rose",
        primaryColor = AwwwardsSunsetNoir.primary,
        secondaryColor = AwwwardsSunsetNoir.secondary,
        surfaceColor = AwwwardsSunsetNoir.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.CALM_HATCH,
        name = "Calm & Hatch Midnight Sanctuary",
        description = "Nocturnal navy with warm nightlight glow & serene seafoam",
        primaryColor = CalmHatchSanctuary.primary,
        secondaryColor = CalmHatchSanctuary.secondary,
        surfaceColor = CalmHatchSanctuary.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.WISE_MONZO,
        name = "Wise & Monzo Neo-Fintech",
        description = "Organic forest charcoal with fast green metrics & soft coral",
        primaryColor = WiseMonzoFintech.primary,
        secondaryColor = WiseMonzoFintech.secondary,
        surfaceColor = WiseMonzoFintech.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.MIDNIGHT_OBSIDIAN,
        name = "Obsidian & Champagne",
        description = "Private client charcoal canvas with brushed champagne gold",
        primaryColor = MidnightObsidian.primary,
        secondaryColor = MidnightObsidian.secondary,
        surfaceColor = MidnightObsidian.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.EDITORIAL_LIGHT,
        name = "Editorial Alabaster Light",
        description = "Warm alabaster Scandinavian daylight mode with cognac bronze",
        primaryColor = AuroraFrost.primary,
        secondaryColor = AuroraFrost.secondary,
        surfaceColor = AuroraFrost.surface,
        isDarkPalette = false
    ),

    // ── Radical Avant-Garde & High-Concept Themes ──
    ThemeOption(
        id = AppThemes.KINTSUGI_URUSHI,
        name = "Japanese Kintsugi & Urushi",
        description = "Glossy black lacquer with 24k maki-e gold seams & cinnabar vermilion",
        primaryColor = KintsugiUrushi.primary,
        secondaryColor = KintsugiUrushi.secondary,
        surfaceColor = KintsugiUrushi.surface,
        isDarkPalette = true,
        tag = "Gold Repair"
    ),
    ThemeOption(
        id = AppThemes.MARIANA_BIOLUMINESCENCE,
        name = "Mariana Trench Bioluminescence",
        description = "Abyssal oceanic void with hyper-neon aqua & translucent jellyfish glass",
        primaryColor = MarianaBioluminescence.primary,
        secondaryColor = MarianaBioluminescence.secondary,
        surfaceColor = MarianaBioluminescence.surface,
        isDarkPalette = true,
        tag = "Abyssal Glow"
    ),
    ThemeOption(
        id = AppThemes.OUTRUN_SYNTHWAVE,
        name = "Retro 1984 Outrun Synthwave",
        description = "Deep violet void with blazing neon sunset horizon & wireframe grid",
        primaryColor = OutrunSynthwave.primary,
        secondaryColor = OutrunSynthwave.secondary,
        surfaceColor = OutrunSynthwave.surface,
        isDarkPalette = true,
        tag = "80s Horizon"
    ),
    ThemeOption(
        id = AppThemes.BAUHAUS_BRUTALISM,
        name = "Bauhaus Neo-Brutalism",
        description = "Raw paper cream with solid black borders & geometric primary color blocks",
        primaryColor = BauhausBrutalism.primary,
        secondaryColor = BauhausBrutalism.secondary,
        surfaceColor = BauhausBrutalism.surface,
        isDarkPalette = false,
        tag = "Raw Physical"
    ),
    ThemeOption(
        id = AppThemes.NASA_TELEMETRY,
        name = "NASA Mission Control Telemetry",
        description = "Apollo MOCR slate with SLS rocket booster orange & CRT phosphor green",
        primaryColor = NasaTelemetry.primary,
        secondaryColor = NasaTelemetry.secondary,
        surfaceColor = NasaTelemetry.surface,
        isDarkPalette = true,
        tag = "Flight HUD"
    ),
    ThemeOption(
        id = AppThemes.DUNE_ARRAKIS,
        name = "Dune Arrakis Desert Sci-Fi",
        description = "Scorched sand basalt monolith with Eyes of Ibad spice blue",
        primaryColor = DuneArrakis.primary,
        secondaryColor = DuneArrakis.secondary,
        surfaceColor = DuneArrakis.surface,
        isDarkPalette = true,
        tag = "Spice Melange"
    ),
    ThemeOption(
        id = AppThemes.DARK_ACADEMIA,
        name = "Dark Academia Alchemical Codex",
        description = "Iron gall leather with hand-stamped oxblood wax seal & antique gilt",
        primaryColor = DarkAcademiaAlchemy.primary,
        secondaryColor = DarkAcademiaAlchemy.secondary,
        surfaceColor = DarkAcademiaAlchemy.surface,
        isDarkPalette = true,
        tag = "Wax Seal"
    ),
    ThemeOption(
        id = AppThemes.Y2K_IRIDESCENT,
        name = "Y2K Liquid Chrome & Holo",
        description = "Liquid obsidian metal with molten chrome bevels & holographic pastel sheen",
        primaryColor = Y2kLiquidHolo.primary,
        secondaryColor = Y2kLiquidHolo.secondary,
        surfaceColor = Y2kLiquidHolo.surface,
        isDarkPalette = true,
        tag = "Liquid Holo"
    ),
    ThemeOption(
        id = AppThemes.ARCHITECTURAL_CONCRETE,
        name = "Architectural Concrete & Verdigris",
        description = "Tadao Ando concrete slabs with weathered chemical copper verdigris patina",
        primaryColor = ArchitecturalConcrete.primary,
        secondaryColor = ArchitecturalConcrete.secondary,
        surfaceColor = ArchitecturalConcrete.surface,
        isDarkPalette = true,
        tag = "Cast Slabs"
    ),
    ThemeOption(
        id = AppThemes.MEMPHIS_MILANO,
        name = "Memphis Milano Postmodern",
        description = "1980s laminate cream canvas with terrazzo confetti, hot pink & turquoise",
        primaryColor = MemphisMilano.primary,
        secondaryColor = MemphisMilano.secondary,
        surfaceColor = MemphisMilano.surface,
        isDarkPalette = false,
        tag = "Terrazzo"
    )
)

/**
 * Ultra-premium modal bottom sheet allowing live theme switching and particle framerate control.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    currentTheme: String,
    currentFps: Int = 30,
    onThemeSelected: (String) -> Unit,
    onFpsSelected: (Int) -> Unit = {},
    onDismiss: () -> Unit
) {
    val resolvedCurrentTheme = when (currentTheme) {
        AppThemes.SYSTEM, "DARK" -> if (isSystemInDarkTheme()) AppThemes.STRIPE_LINEAR else AppThemes.EDITORIAL_LIGHT
        "LIGHT", AppThemes.AURORA_FROST -> AppThemes.EDITORIAL_LIGHT
        AppThemes.COSMIC_VIOLET, AppThemes.SUNSET_ROSE -> AppThemes.AWWWARDS_SUNSET
        AppThemes.EMERALD_DEPTH -> AppThemes.ROLEX_SAGE
        else -> currentTheme
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 16.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            // Header with Title & Explicit Done Action
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                    )
                                )
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "Visual Appearance",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "23 curated multi-paradigm themes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ── Framerate Switcher (Battery vs Smoothness) ──
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Particle Framerate",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = when (currentFps) {
                                120 -> "Ultra (120 FPS)"
                                60 -> "Smooth (60 FPS)"
                                else -> "Battery Saver (30 FPS)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3-way segment buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(30 to "30 FPS", 60 to "60 FPS", 120 to "120 FPS").forEach { (fpsValue, label) ->
                            val isActive = currentFps == fpsValue
                            Surface(
                                onClick = { onFpsSelected(fpsValue) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (isActive) 1.5.dp else 1.dp,
                                    if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Theme Cards List with Bounded Weight & Touch Slop Handling
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(top = 4.dp, bottom = 48.dp)
            ) {
                items(
                    items = availableThemeOptions,
                    key = { it.id }
                ) { option ->
                    val isSelected = resolvedCurrentTheme == option.id

                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) option.primaryColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        label = "border"
                    )

                    Surface(
                        onClick = {
                            onThemeSelected(option.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Color preview swatches (trio dots)
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(option.surfaceColor)
                                        .border(
                                            1.dp,
                                            if (option.isDarkPalette) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f),
                                            RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(option.primaryColor)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(option.secondaryColor)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = option.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (option.tag != null) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(option.primaryColor.copy(alpha = 0.15f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = option.tag,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = option.primaryColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = option.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            if (isSelected) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(option.primaryColor)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Active",
                                        tint = if (option.isDarkPalette) Color.Black else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
