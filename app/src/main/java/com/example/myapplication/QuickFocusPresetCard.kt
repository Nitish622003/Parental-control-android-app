package com.example.myapplication

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.LocalGlassTokens
import com.example.myapplication.ui.theme.innerHighlight

/**
 * 1-Tap Quick Focus Timer Presets Micro-Component.
 *
 * Allows parents to activate instant temporary focus sessions
 * ("Dinner Time", "Study Session", "30m Pause") that automatically
 * expire and release without requiring manual unlock.
 */
@Composable
fun QuickFocusPresetCard(
    quickFocusPreset: FirestoreManager.QuickFocusPreset,
    onStartPreset: (name: String, durationMinutes: Int) -> Unit,
    onStopPreset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRunning = quickFocusPreset.isActive && !quickFocusPreset.isExpired()
    val tokens = LocalGlassTokens.current
    val primaryAccent = MaterialTheme.colorScheme.primary
    val amberAccent = Color(0xFFF59E0B)
    val roseAccent = MaterialTheme.colorScheme.error
    val emeraldAccent = Color(0xFF10B981)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .innerHighlight(color = if (isRunning) amberAccent else primaryAccent, alpha = 0.04f, cornerRadius = 22.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    if (isRunning) amberAccent.copy(alpha = 0.35f) else tokens.glassBorderColor.copy(alpha = tokens.glassBorderAlpha),
                    tokens.glassBorderColor.copy(alpha = tokens.glassBorderAlpha * 0.4f)
                )
            )
        ),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isRunning) amberAccent.copy(alpha = 0.15f) else primaryAccent.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (isRunning) amberAccent else primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "1-Tap Quick Focus Presets",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (isRunning) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = amberAccent.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(amberAccent)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "ACTIVE",
                                color = amberAccent,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Instant temporary restriction sessions that automatically unlock when time runs out.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Active Preset Banner
            AnimatedVisibility(
                visible = isRunning,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = amberAccent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, amberAccent.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quickFocusPreset.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${quickFocusPreset.remainingMinutes()} minutes remaining",
                                style = MaterialTheme.typography.bodySmall,
                                color = amberAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = onStopPreset,
                            colors = ButtonDefaults.buttonColors(containerColor = roseAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Rounded.StopCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("End Early", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Preset Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetActionButton(
                    title = "Dinner Time",
                    subtitle = "45 mins",
                    icon = Icons.Rounded.Restaurant,
                    tint = amberAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onStartPreset("Dinner Time", 45) }
                )

                PresetActionButton(
                    title = "Study Mode",
                    subtitle = "60 mins",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    tint = primaryAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onStartPreset("Study Mode", 60) }
                )

                PresetActionButton(
                    title = "Quick Pause",
                    subtitle = "30 mins",
                    icon = Icons.Rounded.PauseCircle,
                    tint = emeraldAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onStartPreset("Quick Pause", 30) }
                )
            }
        }
    }
}

@Composable
private fun PresetActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(68.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = tint.copy(alpha = 0.05f)
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
