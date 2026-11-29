package com.example.myapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.EqualHeightMetricRow
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.MetricStatTile
import com.example.myapplication.ui.components.OptionPillRow
import com.example.myapplication.ui.components.SegmentedTabBar
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*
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
    var subTab by rememberSaveable { mutableIntStateOf(0) }

    val rangeOptions = listOf(
        7 to "7D",
        15 to "15D",
        30 to "30D",
        -1 to "All"
    )
    val currentLabel = when (selectedRangeDays) {
        7 -> "7 Days"
        15 -> "15 Days"
        30 -> "30 Days"
        else -> "All Time"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        SegmentedTabBar(
            tabs = listOf("Wellbeing", "Chores", "Account"),
            selectedIndex = subTab,
            onTabSelected = { subTab = it },
            badgeCounts = choresList.count { it.isCompletedByChild && !it.isApprovedByParent }
                .let { if (it > 0) mapOf(1 to it) else emptyMap() }
        )
        Spacer(modifier = Modifier.height(8.dp))

        when (subTab) {
            // ============================================================
            // SUB-TAB 0: WELLBEING & TRENDS
            // ============================================================
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    item {
                        DailyWellbeingDigestCard(
                            usageStats = usageStats,
                            dailyLimitMinutes = dailyLimitMinutes,
                            installedApps = installedApps,
                            streakDays = wellbeingStreak.underLimitStreakDays
                        )
                    }

                    item {
                        GuardianCard {
                            GuardianSectionHeader(
                                title = "Historical Analytics",
                                subtitle = "Usage patterns and trend reports",
                                icon = Icons.Rounded.Insights
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OptionPillRow(
                                options = rangeOptions,
                                selectedValue = selectedRangeDays,
                                onSelect = onRangeDaysSelected
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            val totalMinsAll = rangeUsageStats.totalMs / (1000 * 60)
                            val totalHrs = totalMinsAll / 60
                            val totalRemMins = totalMinsAll % 60

                            val avgMinsAll = rangeUsageStats.dailyAverageMs / (1000 * 60)
                            val avgHrs = avgMinsAll / 60
                            val avgRemMins = avgMinsAll % 60

                            EqualHeightMetricRow(spacing = 10.dp) {
                                MetricStatTile(
                                    label = "Total Screen Time",
                                    value = "${totalHrs}h ${totalRemMins}m",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricStatTile(
                                    label = "Daily Average",
                                    value = "${avgHrs}h ${avgRemMins}m",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text("Daily Screen Time Trend", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))

                            val dailyPoints = rangeUsageStats.dailyTotals.toList().takeLast(10)
                            val maxDailyMs = (dailyPoints.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)

                            if (dailyPoints.isEmpty()) {
                                Text("No historical activity logs recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                val barColor = MaterialTheme.colorScheme.primary
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                ) {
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

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CompactOutlinedButton(
                                    text = "Export PDF",
                                    icon = Icons.Rounded.PictureAsPdf,
                                    onClick = {
                                        if (isPro) ActivityReportExporter.exportPdfReport(context, rangeUsageStats, currentLabel, email)
                                        else onRequestPro("PDF Activity Reports")
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                CompactOutlinedButton(
                                    text = "Export CSV",
                                    icon = Icons.Rounded.TableChart,
                                    onClick = {
                                        if (isPro) ActivityReportExporter.exportCsvReport(context, rangeUsageStats, currentLabel)
                                        else onRequestPro("CSV Activity Reports")
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        GuardianCard {
                            GuardianSectionHeader(
                                title = "Wellbeing Streaks & Badges",
                                subtitle = "Healthy screen habits & bedtime goals",
                                icon = Icons.Rounded.EmojiEvents,
                                iconTint = BrandAmber,
                                iconContainerColor = BrandAmberContainer
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            EqualHeightMetricRow(spacing = 10.dp) {
                                MetricStatTile(
                                    label = "Under Limit",
                                    value = "${wellbeingStreak.underLimitStreakDays} Days",
                                    icon = Icons.Rounded.LocalFireDepartment,
                                    accentColor = BrandAmber,
                                    containerColor = BrandAmberContainer,
                                    contentColor = BrandOnAmberContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricStatTile(
                                    label = "Bedtime Goal",
                                    value = "${wellbeingStreak.bedtimeStreakDays} Days",
                                    icon = Icons.Rounded.Bedtime,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // ============================================================
            // SUB-TAB 1: CHORES & REWARDS
            // ============================================================
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    item {
                        GuardianCard {
                            GuardianSectionHeader(
                                title = "Screen Time Chores",
                                subtitle = "Reward real-world tasks with bonus minutes",
                                icon = Icons.Rounded.TaskAlt,
                                iconTint = BrandEmerald,
                                iconContainerColor = BrandEmeraldContainer
                            )

                            Spacer(modifier = Modifier.height(14.dp))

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
                                CompactActionButton(
                                    text = "Add",
                                    icon = Icons.Rounded.Add,
                                    enabled = newChoreTitle.isNotBlank(),
                                    containerColor = BrandEmerald,
                                    contentColor = Color.White,
                                    onClick = {
                                        if (newChoreTitle.isNotBlank()) {
                                            scope.launch {
                                                firestoreManager.addChoreTask(email, newChoreTitle.trim(), newChoreBonusMins)
                                                onChoreTitleChanged("")
                                            }
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Reward Bonus: +${newChoreBonusMins}m",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OptionPillRow(
                                options = listOf(15, 30, 45, 60).map { it to "+${it}m" },
                                selectedValue = newChoreBonusMins,
                                onSelect = onChoreBonusMinsChanged,
                                accentColor = BrandEmerald
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            if (choresList.isEmpty()) {
                                Text("No active chores currently assigned.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    choresList.forEach { chore ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = chore.title,
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "+${chore.bonusMinutes}m bonus",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = BrandEmerald,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                when {
                                                    chore.isApprovedByParent -> {
                                                        StatusPillBadge(
                                                            text = "Granted",
                                                            containerColor = BrandEmeraldContainer,
                                                            contentColor = BrandOnEmeraldContainer
                                                        )
                                                    }
                                                    chore.isCompletedByChild -> {
                                                        CompactActionButton(
                                                            text = "Approve +${chore.bonusMinutes}m",
                                                            containerColor = BrandEmerald,
                                                            contentColor = Color.White,
                                                            onClick = {
                                                                scope.launch {
                                                                    firestoreManager.updateChoreStatus(email, chore.id, isCompleted = true, isApproved = true)
                                                                    val newLimit = dailyLimitMinutes + chore.bonusMinutes
                                                                    firestoreManager.updateDailyLimit(email, newLimit)
                                                                }
                                                            }
                                                        )
                                                    }
                                                    else -> {
                                                        StatusPillBadge(
                                                            text = "In Progress",
                                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                }
            }

            // ============================================================
            // SUB-TAB 2: ACCOUNT & SECURITY PIN
            // ============================================================
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    item {
                        GuardianCard {
                            GuardianSectionHeader(
                                title = "Parent Security PIN",
                                subtitle = "Protects child exit screens & admin settings",
                                icon = Icons.Rounded.Key
                            )

                            Spacer(modifier = Modifier.height(14.dp))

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
                                CompactActionButton(
                                    text = "Save PIN",
                                    enabled = pinInput.length == 4,
                                    onClick = {
                                        if (pinInput.length == 4) {
                                            scope.launch {
                                                firestoreManager.updateParentPin(email, pinInput)
                                                PrefsManager.saveParentPin(context, pinInput)
                                                android.widget.Toast.makeText(context, "Parent PIN saved!", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item {
                        GuardianCard {
                            GuardianSectionHeader(
                                title = "Parent Session",
                                subtitle = email,
                                icon = Icons.Rounded.SupervisorAccount
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CompactActionButton(
                                    text = stringResource(R.string.sign_out),
                                    icon = Icons.AutoMirrored.Rounded.ExitToApp,
                                    containerColor = BrandRose,
                                    contentColor = Color.White,
                                    onClick = onSignOut,
                                    modifier = Modifier.weight(1f)
                                )
                                CompactOutlinedButton(
                                    text = "Switch Mode",
                                    onClick = onNavigateBack,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
