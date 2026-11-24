package com.example.myapplication

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
    val isDarkPalette: Boolean
)

val availableThemeOptions = listOf(
    ThemeOption(
        id = AppThemes.MIDNIGHT_OBSIDIAN,
        name = "Obsidian & Champagne",
        description = "Deep charcoal canvas with brushed champagne gold",
        primaryColor = MidnightObsidian.primary,
        secondaryColor = MidnightObsidian.secondary,
        surfaceColor = MidnightObsidian.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.AURORA_FROST,
        name = "Cashmere & Bronze",
        description = "Warm alabaster editorial light mode with cognac bronze",
        primaryColor = AuroraFrost.primary,
        secondaryColor = AuroraFrost.secondary,
        surfaceColor = AuroraFrost.surface,
        isDarkPalette = false
    ),
    ThemeOption(
        id = AppThemes.COSMIC_VIOLET,
        name = "Cosmic Royal Violet",
        description = "Ultraviolet midnight with radiant amethyst lavender",
        primaryColor = CosmicViolet.primary,
        secondaryColor = CosmicViolet.secondary,
        surfaceColor = CosmicViolet.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.EMERALD_DEPTH,
        name = "Abyssal Pine & Mint",
        description = "Bioluminescent spruce forest with vivid glowing mint",
        primaryColor = EmeraldDepth.primary,
        secondaryColor = EmeraldDepth.secondary,
        surfaceColor = EmeraldDepth.surface,
        isDarkPalette = true
    ),
    ThemeOption(
        id = AppThemes.SUNSET_ROSE,
        name = "Sunset Rose & Amber",
        description = "Deep burgundy with warm rose & amber gold",
        primaryColor = SunsetRose.primary,
        secondaryColor = SunsetRose.secondary,
        surfaceColor = SunsetRose.surface,
        isDarkPalette = true
    )
)

/**
 * Ultra-premium modal bottom sheet allowing live theme switching.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    currentTheme: String,
    onThemeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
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
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp)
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
                        text = "Select a curated glassmorphic palette",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Theme Cards List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = availableThemeOptions,
                    key = { it.id }
                ) { option ->
                    val isSelected = currentTheme == option.id ||
                            (currentTheme == "SYSTEM" && option.id == AppThemes.MIDNIGHT_OBSIDIAN) ||
                            (currentTheme == "DARK" && option.id == AppThemes.MIDNIGHT_OBSIDIAN) ||
                            (currentTheme == "LIGHT" && option.id == AppThemes.AURORA_FROST)

                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) option.primaryColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        label = "border"
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onThemeSelected(option.id)
                            },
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

                                Column {
                                    Text(
                                        text = option.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = option.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }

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
