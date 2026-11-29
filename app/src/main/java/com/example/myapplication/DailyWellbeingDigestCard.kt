package com.example.myapplication

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.KeyValueInfoRow
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*

/**
 * Micro-component: DailyWellbeingDigestCard
 *
 * Renders the daily digital wellbeing summary and provides a 1-tap system share sheet trigger.
 */
@Composable
fun DailyWellbeingDigestCard(
    usageStats: Map<String, Long>,
    dailyLimitMinutes: Int,
    installedApps: List<AppInfo>,
    streakDays: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val digest = DailyWellbeingDigestService.generateSummary(
        usageStats = usageStats,
        dailyLimitMinutes = dailyLimitMinutes,
        installedApps = installedApps,
        streakDays = streakDays
    )

    GuardianCard(modifier = modifier) {
        GuardianSectionHeader(
            title = "Daily Wellbeing Summary",
            subtitle = "Automated digest for today",
            icon = Icons.Rounded.Summarize,
            iconTint = BrandEmerald,
            iconContainerColor = BrandEmeraldContainer,
            trailing = {
                StatusPillBadge(
                    text = if (digest.bedtimeGoalAchieved) "Goal Met" else "Over Limit",
                    containerColor = if (digest.bedtimeGoalAchieved) BrandEmeraldContainer else BrandAmberContainer,
                    contentColor = if (digest.bedtimeGoalAchieved) BrandOnEmeraldContainer else BrandOnAmberContainer
                )
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KeyValueInfoRow(
                    label = "Active Screen Time",
                    value = "${digest.totalMinutesUsed / 60}h ${digest.totalMinutesUsed % 60}m / ${digest.dailyQuotaMinutes / 60}h ${digest.dailyQuotaMinutes % 60}m"
                )
                if (digest.topAppMinutes > 0) {
                    KeyValueInfoRow(
                        label = "Most Used App",
                        value = "${digest.topApp} (${digest.topAppMinutes}m)"
                    )
                }
                KeyValueInfoRow(
                    label = "Consistency Streak",
                    value = "${digest.streakDays} Days Under Limit",
                    valueColor = BrandEmerald
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        CompactOutlinedButton(
            text = "Share Daily Summary",
            icon = Icons.Rounded.Share,
            onClick = { DailyWellbeingDigestService.shareSummary(context, digest.summaryText) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
