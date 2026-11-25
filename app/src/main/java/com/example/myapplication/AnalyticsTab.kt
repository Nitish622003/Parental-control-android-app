package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.theme.LocalGlassTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun AnalyticsTab(
    isPro: Boolean,
    email: String,
    pinInput: String,
    onPinInputChanged: (String) -> Unit,
    selectedRangeDays: Int,
    onRangeDaysSelected: (Int) -> Unit,
    rangeUsageStats: FirestoreManager.RangeUsageStats,
    choresList: List<FirestoreManager.ChoreTask>,
    newChoreTitle: String,
    onChoreTitleChanged: (String) -> Unit,
    newChoreBonusMins: Int,
    onChoreBonusMinsChanged: (Int) -> Unit,
    wellbeingStreak: FirestoreManager.WellbeingStreak,
    dailyLimitMinutes: Int,
    usageStats: Map<String, Long> = emptyMap(),
    installedApps: List<AppInfo> = emptyList(),
    onRequestPro: (String) -> Unit,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope,
    onSignOut: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalGlassTokens.current

    val rangeOptions = listOf(
        "7D" to 7,
        "15D" to 15,
        "30D" to 30,
        "All" to -1
    )
    val currentLabel = when (selectedRangeDays) {
        7 -> "7 Days"
        15 -> "15 Days"
        30 -> "30 Days"
        else -> "All Time"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
    ) {
        // Daily Digital Wellbeing Digest Card (Microservice)
        item {
            DailyWellbeingDigestCard(
                usageStats = usageStats,
                dailyLimitMinutes = dailyLimitMinutes,
                installedApps = installedApps,
                streakDays = wellbeingStreak.underLimitStreakDays
            )
        }

        // Multi-Day Analytics & Bar Chart Card (Always visible!)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens)
                    .innerHighlight()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Historical Analytics", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Usage patterns and app history", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Evenly spaced pills that fit 720p screens perfectly without horizontal collision!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rangeOptions.forEach { (label, days) ->
                            val isSelected = selectedRangeDays == days
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onRangeDaysSelected(days) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val totalMinsAll = rangeUsageStats.totalMs / (1000 * 60)
                    val totalHrs = totalMinsAll / 60
                    val totalRemMins = totalMinsAll % 60

                    val avgMinsAll = rangeUsageStats.dailyAverageMs / (1000 * 60)
                    val avgHrs = avgMinsAll / 60
                    val avgRemMins = avgMinsAll % 60

                    // Metric Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Total Screen Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${totalHrs}h ${totalRemMins}m", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Daily Average", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${avgHrs}h ${avgRemMins}m", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Daily Screen Time Trend", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    val dailyPoints = rangeUsageStats.dailyTotals.toList().takeLast(10)
                    val maxDailyMs = (dailyPoints.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)

                    if (dailyPoints.isEmpty()) {
                        Text("No historical activity logs recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val barColor = MaterialTheme.colorScheme.primary
                        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                            val width = size.width
                            val height = size.height
                            val barCount = dailyPoints.size
                            val barWidth = (width / (barCount * 1.6f)).coerceAtLeast(14f)
                            val spacing = (width - (barCount * barWidth)) / (barCount + 1)

                            dailyPoints.forEachIndexed { index, (_, ms) ->
                                val barHeight = (ms.toFloat() / maxDailyMs.toFloat()) * (height - 20f)
                                val left = spacing + index * (barWidth + spacing)
                                val top = height - 10f - barHeight

                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(left, top),
                                    size = Size(barWidth, barHeight.coerceAtLeast(4f)),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Export Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (isPro) ActivityReportExporter.exportPdfReport(context, rangeUsageStats, currentLabel, email)
                                else onRequestPro("PDF Activity Reports")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export PDF", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = {
                                if (isPro) ActivityReportExporter.exportCsvReport(context, rangeUsageStats, currentLabel)
                                else onRequestPro("CSV Activity Reports")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export CSV", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Chores for Minutes Gamification Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens)
                    .innerHighlight()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Screen Time Tasks & Chores", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Incentivize real-world responsibilities with bonus screen time", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newChoreTitle,
                            onValueChange = { if (it.length <= 100) onChoreTitleChanged(it) },
                            placeholder = { Text("e.g. Finish Math Homework") },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newChoreTitle.isNotBlank()) {
                                    scope.launch {
                                        firestoreManager.addChoreTask(email, newChoreTitle.trim(), newChoreBonusMins)
                                        onChoreTitleChanged("")
                                    }
                                }
                            },
                            enabled = newChoreTitle.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Add", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Reward Bonus: +${newChoreBonusMins}m", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(15, 30, 45, 60).forEach { mins ->
                                FilterChip(
                                    selected = newChoreBonusMins == mins,
                                    onClick = { onChoreBonusMinsChanged(mins) },
                                    label = {
                                        Text(
                                            text = "+${mins}m",
                                            style = MaterialTheme.typography.labelSmall,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (choresList.isEmpty()) {
                        Text("No active chores currently assigned.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        choresList.forEach { chore ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(chore.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                        Text("+${chore.bonusMinutes} minutes bonus", style = MaterialTheme.typography.labelSmall, color = BrandEmerald, fontWeight = FontWeight.SemiBold)
                                    }

                                    when {
                                        chore.isApprovedByParent -> {
                                            Surface(color = BrandEmeraldContainer, shape = RoundedCornerShape(6.dp)) {
                                                Text("Granted", color = BrandOnEmeraldContainer, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                        chore.isCompletedByChild -> {
                                            Button(
                                                onClick = {
                                                    scope.launch {
                                                        firestoreManager.updateChoreStatus(email, chore.id, isCompleted = true, isApproved = true)
                                                        val newLimit = dailyLimitMinutes + chore.bonusMinutes
                                                        firestoreManager.updateDailyLimit(email, newLimit)
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald)
                                            ) {
                                                Text("Approve +${chore.bonusMinutes}m", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        else -> {
                                            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(6.dp)) {
                                                Text("In Progress", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Digital Wellbeing Streaks & Trophies Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens)
                    .innerHighlight()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Wellbeing Streaks & Badges", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Celebrate healthy screen time habits and consecutive bedtime goals", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BrandAmberContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("${wellbeingStreak.underLimitStreakDays} Days", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = BrandOnAmberContainer)
                                Text("Under Limit Streak", style = MaterialTheme.typography.labelSmall, color = BrandOnAmberContainer)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("${wellbeingStreak.bedtimeStreakDays} Days", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text("Bedtime Streak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
            }
        }

        // Parent Security PIN & Exit Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens)
                    .innerHighlight()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Parent Security PIN", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Used to exit child lock screens and deactivate administrative policies", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) onPinInputChanged(it) },
                            placeholder = { Text("4-Digit PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (pinInput.length == 4) {
                                    scope.launch {
                                        firestoreManager.updateParentPin(email, pinInput)
                                        PrefsManager.saveParentPin(context, pinInput)
                                    }
                                }
                            },
                            enabled = pinInput.length == 4,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("Save PIN", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandRose),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.sign_out), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = onNavigateBack,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Text("Switch Mode", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
