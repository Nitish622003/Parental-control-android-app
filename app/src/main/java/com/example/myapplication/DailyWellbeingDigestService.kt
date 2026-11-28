package com.example.myapplication

import android.content.Context
import android.content.Intent

/**
 * Microservice: DailyWellbeingDigestService
 *
 * Formulates structured digital wellbeing summaries and creates system share intents
 * without any external AI API overhead.
 */
object DailyWellbeingDigestService {

    data class WellbeingSummary(
        val totalMinutesUsed: Int,
        val dailyQuotaMinutes: Int,
        val topApp: String,
        val topAppMinutes: Int,
        val bedtimeGoalAchieved: Boolean,
        val streakDays: Int,
        val summaryText: String
    )

    fun generateSummary(
        usageStats: Map<String, Long>,
        dailyLimitMinutes: Int,
        installedApps: List<AppInfo>,
        streakDays: Int
    ): WellbeingSummary {
        val safeQuota = dailyLimitMinutes.coerceAtLeast(0)
        val totalMinutes = (usageStats.values.sumOf { it.coerceAtLeast(0L) } / (1000 * 60)).toInt()

        val topEntry = usageStats.maxByOrNull { it.value.coerceAtLeast(0L) }
        val topAppMinutes = if (topEntry != null) (topEntry.value.coerceAtLeast(0L) / (1000 * 60)).toInt() else 0
        val topAppPkg = topEntry?.key ?: ""
        val topAppName = installedApps.find { it.packageName == topAppPkg }?.name ?: topAppPkg.ifBlank { "None" }

        val underLimit = totalMinutes <= safeQuota
        val difference = kotlin.math.abs(safeQuota - totalMinutes)

        val summaryText = buildString {
            append("FamilyGuard Digital Wellbeing Digest\n\n")
            append("Total Screen Time: ${totalMinutes / 60}h ${totalMinutes % 60}m of ${safeQuota / 60}h ${safeQuota % 60}m quota.\n")
            if (underLimit) {
                append("Great job! Stayed $difference mins under the daily limit.\n")
            } else {
                append("Notice: Exceeded daily quota by $difference mins.\n")
            }
            if (topAppMinutes > 0) {
                append("Most Used App: $topAppName ($topAppMinutes mins).\n")
            }
            append("Wellbeing Consistency Streak: $streakDays Days.\n")
            append("\nSupervised safely with FamilyGuard.")
        }

        return WellbeingSummary(
            totalMinutesUsed = totalMinutes,
            dailyQuotaMinutes = dailyLimitMinutes,
            topApp = topAppName,
            topAppMinutes = topAppMinutes,
            bedtimeGoalAchieved = underLimit,
            streakDays = streakDays,
            summaryText = summaryText
        )
    }

    fun shareSummary(context: Context, summaryText: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "FamilyGuard Wellbeing Summary")
            putExtra(Intent.EXTRA_TEXT, summaryText)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val chooser = Intent.createChooser(intent, "Share Wellbeing Report via")
        chooser.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(chooser)
    }
}
