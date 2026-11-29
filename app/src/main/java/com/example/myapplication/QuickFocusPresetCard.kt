package com.example.myapplication

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.EqualHeightMetricRow
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.StatusPillBadge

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
    val primaryAccent = MaterialTheme.colorScheme.primary
    val amberAccent = Color(0xFFF59E0B)
    val roseAccent = MaterialTheme.colorScheme.error
    val emeraldAccent = Color(0xFF10B981)

    GuardianCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        accentTint = if (isRunning) amberAccent else null
    ) {
        GuardianSectionHeader(
            title = "Quick Focus Presets",
            subtitle = "Temporary focus locks that unlock automatically",
            icon = Icons.Rounded.Timer,
            iconTint = if (isRunning) amberAccent else primaryAccent,
            iconContainerColor = if (isRunning) amberAccent.copy(alpha = 0.15f) else primaryAccent.copy(alpha = 0.12f),
            trailing = if (isRunning) {
                {
                    StatusPillBadge(
                        text = "ACTIVE",
                        containerColor = amberAccent.copy(alpha = 0.16f),
                        contentColor = amberAccent,
                        leadingDotColor = amberAccent
                    )
                }
            } else null
        )

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedVisibility(
            visible = isRunning,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = amberAccent.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, amberAccent.copy(alpha = 0.28f)),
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
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${quickFocusPreset.remainingMinutes()} minutes remaining",
                            style = MaterialTheme.typography.bodySmall,
                            color = amberAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    CompactActionButton(
                        text = "End",
                        icon = Icons.Rounded.StopCircle,
                        containerColor = roseAccent,
                        contentColor = Color.White,
                        onClick = onStopPreset
                    )
                }
            }
        }

        EqualHeightMetricRow(spacing = 8.dp) {
            PresetActionTile(
                title = "Dinner",
                subtitle = "45 mins",
                icon = Icons.Rounded.Restaurant,
                tint = amberAccent,
                modifier = Modifier.weight(1f),
                onClick = { onStartPreset("Dinner Time", 45) }
            )

            PresetActionTile(
                title = "Study",
                subtitle = "60 mins",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                tint = primaryAccent,
                modifier = Modifier.weight(1f),
                onClick = { onStartPreset("Study Mode", 60) }
            )

            PresetActionTile(
                title = "Pause",
                subtitle = "30 mins",
                icon = Icons.Rounded.PauseCircle,
                tint = emeraldAccent,
                modifier = Modifier.weight(1f),
                onClick = { onStartPreset("Quick Pause", 30) }
            )
        }
    }
}

@Composable
private fun PresetActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f))
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
