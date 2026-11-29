package com.example.myapplication

import java.util.Calendar
import java.util.Locale

/**
 * Pure, deterministic policy evaluation engine shared across Child Companion enforcement
 * and UI status displays. Zero Android framework dependencies for strict unit testing.
 */
object PolicyEvaluator {

    enum class BlockReason {
        NONE,
        TAMPER_GUARD,
        BLOCKED_APP,
        REMOTE_LOCK,
        QUICK_FOCUS,
        BEDTIME,
        FOCUS_SCHEDULE,
        DAILY_LIMIT,
        APP_LIMIT,
        CATEGORY_LIMIT
    }

    data class AppEvaluationResult(
        val isBlocked: Boolean,
        val reason: BlockReason = BlockReason.NONE
    )

    enum class PreLimitWarningLevel {
        NONE,
        APPROACHING_15M,
        CRITICAL_5M,
        EXCEEDED
    }

    data class PreLimitWarningResult(
        val level: PreLimitWarningLevel,
        val remainingMinutes: Int,
        val usedPercent: Int
    )

    /**
     * Evaluates whether the child is approaching their daily screen-time limit
     * so we can trigger a proactive pre-alert with a chance to ask for an extension.
     */
    fun evaluatePreLimitWarning(
        usedMinutes: Long,
        dailyLimitMinutes: Int
    ): PreLimitWarningResult {
        if (dailyLimitMinutes <= 0) {
            return PreLimitWarningResult(PreLimitWarningLevel.NONE, 0, 0)
        }
        val safeUsed = usedMinutes.coerceAtLeast(0L).toInt()
        val remaining = (dailyLimitMinutes - safeUsed).coerceAtLeast(0)
        val percent = ((safeUsed.toFloat() / dailyLimitMinutes.toFloat()) * 100f).toInt().coerceIn(0, 100)

        val level = when {
            safeUsed >= dailyLimitMinutes -> PreLimitWarningLevel.EXCEEDED
            remaining <= 5 -> PreLimitWarningLevel.CRITICAL_5M
            remaining <= 15 || percent >= 85 -> PreLimitWarningLevel.APPROACHING_15M
            else -> PreLimitWarningLevel.NONE
        }
        return PreLimitWarningResult(
            level = level,
            remainingMinutes = remaining,
            usedPercent = percent
        )
    }

    private val DISTRACTING_CATEGORIES = setOf("Games", "Social Media", "Entertainment")

    fun isWithinScheduleWindow(
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        currentHour: Int,
        currentMinute: Int
    ): Boolean {
        val startMins = startHour.coerceIn(0, 23) * 60 + startMinute.coerceIn(0, 59)
        val endMins = endHour.coerceIn(0, 23) * 60 + endMinute.coerceIn(0, 59)
        val currentMins = currentHour.coerceIn(0, 23) * 60 + currentMinute.coerceIn(0, 59)

        if (startMins == endMins) return false

        return if (startMins < endMins) {
            currentMins in startMins until endMins
        } else {
            currentMins >= startMins || currentMins < endMins
        }
    }

    fun isBedtimeActive(
        schedule: FirestoreManager.BedtimeSchedule?,
        currentHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        currentMinute: Int = Calendar.getInstance().get(Calendar.MINUTE)
    ): Boolean {
        if (schedule == null || !schedule.isEnabled) return false
        return isWithinScheduleWindow(
            startHour = schedule.startHour,
            startMinute = schedule.startMinute,
            endHour = schedule.endHour,
            endMinute = schedule.endMinute,
            currentHour = currentHour,
            currentMinute = currentMinute
        )
    }

    fun isFocusScheduleActive(
        schedule: FirestoreManager.FocusSchedule?,
        dayOfWeek: Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK),
        currentHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        currentMinute: Int = Calendar.getInstance().get(Calendar.MINUTE)
    ): Boolean {
        if (schedule == null || !schedule.isEnabled) return false
        if (!schedule.daysOfWeek.contains(dayOfWeek)) return false
        return isWithinScheduleWindow(
            startHour = schedule.startHour,
            startMinute = schedule.startMinute,
            endHour = schedule.endHour,
            endMinute = schedule.endMinute,
            currentHour = currentHour,
            currentMinute = currentMinute
        )
    }

    fun evaluateAppAccess(
        packageName: String,
        appCategory: String,
        isMonitoringPaused: Boolean,
        isProActive: Boolean,
        blockedApps: List<String>,
        alwaysAllowedApps: List<String>,
        isRemoteLocked: Boolean,
        quickFocusActive: Boolean,
        isBedtime: Boolean,
        isFocusTime: Boolean,
        totalScreenTimeMinutes: Long,
        dailyLimitMinutes: Int,
        appTimeLimits: Map<String, Int>,
        categoryTimeLimits: Map<String, Int>,
        appTimeMinutes: Long,
        categoryTimeMinutes: Long
    ): AppEvaluationResult {
        if (isMonitoringPaused) {
            return AppEvaluationResult(isBlocked = false, reason = BlockReason.NONE)
        }

        // Strict Banking & UPI Safety Shield: financial apps are always immune
        if (SecurityUtils.isFinancialOrBankingApp(packageName)) {
            return AppEvaluationResult(isBlocked = false, reason = BlockReason.NONE)
        }

        // Anti-Bypass Tamper Guard
        if (SecurityUtils.TAMPER_GUARD_PACKAGES.contains(packageName)) {
            return AppEvaluationResult(isBlocked = true, reason = BlockReason.TAMPER_GUARD)
        }

        // Explicit Blocklist (Free tier capped at 3 apps)
        val effectiveBlockedApps = if (isProActive) blockedApps else blockedApps.take(3)
        if (effectiveBlockedApps.contains(packageName)) {
            return AppEvaluationResult(isBlocked = true, reason = BlockReason.BLOCKED_APP)
        }

        // Pro Instant Remote Lock
        if (isProActive && isRemoteLocked) {
            return AppEvaluationResult(isBlocked = true, reason = BlockReason.REMOTE_LOCK)
        }

        // Always-Allowed Exemption (exempts from schedules & screen-time limits)
        if (alwaysAllowedApps.contains(packageName)) {
            return AppEvaluationResult(isBlocked = false, reason = BlockReason.NONE)
        }

        // 1-Tap Quick Focus Timer Preset
        if (quickFocusActive && DISTRACTING_CATEGORIES.contains(appCategory)) {
            return AppEvaluationResult(isBlocked = true, reason = BlockReason.QUICK_FOCUS)
        }

        // Pro Bedtime Schedule
        if (isProActive && isBedtime) {
            return AppEvaluationResult(isBlocked = true, reason = BlockReason.BEDTIME)
        }

        // Pro Focus / Study Schedule
        if (isProActive && isFocusTime && DISTRACTING_CATEGORIES.contains(appCategory)) {
            return AppEvaluationResult(isBlocked = true, reason = BlockReason.FOCUS_SCHEDULE)
        }

        // Global Daily Screen Time Limit (Free & Pro)
        if (dailyLimitMinutes > 0 && totalScreenTimeMinutes >= dailyLimitMinutes) {
            return AppEvaluationResult(isBlocked = true, reason = BlockReason.DAILY_LIMIT)
        }

        // Pro App-Specific Time Limit
        if (isProActive) {
            val appLimit = appTimeLimits[packageName]
            if (appLimit != null && appLimit > 0 && appTimeMinutes >= appLimit) {
                return AppEvaluationResult(isBlocked = true, reason = BlockReason.APP_LIMIT)
            }

            // Pro Category-Specific Time Limit
            val categoryLimit = categoryTimeLimits[appCategory]
            if (categoryLimit != null && categoryLimit > 0 && categoryTimeMinutes >= categoryLimit) {
                return AppEvaluationResult(isBlocked = true, reason = BlockReason.CATEGORY_LIMIT)
            }
        }

        return AppEvaluationResult(isBlocked = false, reason = BlockReason.NONE)
    }

    /**
     * Evaluates whether a search engine URL bypasses Forced SafeSearch parameters.
     */
    fun isUnfilteredSearchQuery(rawUrl: String): Boolean {
        if (rawUrl.isBlank()) return false
        val lowerUrl = rawUrl.trim().lowercase(Locale.ROOT)
        val isSearchEngineQuery =
            lowerUrl.contains("google.com/search") ||
                lowerUrl.contains("bing.com/search") ||
                lowerUrl.contains("duckduckgo.com/?q=") ||
                (lowerUrl.contains("duckduckgo.com") && lowerUrl.contains("q="))

        if (!isSearchEngineQuery) return false

        val hasSafeSearchParam =
            lowerUrl.contains("safe=active") ||
                lowerUrl.contains("safe=strict") ||
                lowerUrl.contains("safe=on") ||
                lowerUrl.contains("kp=1")

        return !hasSafeSearchParam
    }
}
