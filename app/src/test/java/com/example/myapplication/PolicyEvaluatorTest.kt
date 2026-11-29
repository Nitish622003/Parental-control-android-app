package com.example.myapplication

import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class PolicyEvaluatorTest {

    // =========================================================================
    // 1. BEDTIME SCHEDULE BOUNDARY TESTS
    // =========================================================================

    @Test
    fun testBedtimeSchedule_DisabledNeverBlocks() {
        val disabled = FirestoreManager.BedtimeSchedule(
            isEnabled = false,
            startHour = 21,
            startMinute = 0,
            endHour = 7,
            endMinute = 0
        )
        assertFalse(PolicyEvaluator.isBedtimeActive(disabled, currentHour = 23, currentMinute = 30))
        assertFalse(PolicyEvaluator.isBedtimeActive(null, currentHour = 23, currentMinute = 30))
    }

    @Test
    fun testBedtimeSchedule_OvernightWindowBoundaries() {
        val overnight = FirestoreManager.BedtimeSchedule(
            isEnabled = true,
            startHour = 21,
            startMinute = 0,
            endHour = 7,
            endMinute = 0
        )
        // Inside overnight window
        assertTrue(PolicyEvaluator.isBedtimeActive(overnight, currentHour = 21, currentMinute = 0))
        assertTrue(PolicyEvaluator.isBedtimeActive(overnight, currentHour = 23, currentMinute = 59))
        assertTrue(PolicyEvaluator.isBedtimeActive(overnight, currentHour = 0, currentMinute = 0))
        assertTrue(PolicyEvaluator.isBedtimeActive(overnight, currentHour = 6, currentMinute = 59))

        // Outside overnight window
        assertFalse(PolicyEvaluator.isBedtimeActive(overnight, currentHour = 7, currentMinute = 0))
        assertFalse(PolicyEvaluator.isBedtimeActive(overnight, currentHour = 12, currentMinute = 0))
        assertFalse(PolicyEvaluator.isBedtimeActive(overnight, currentHour = 20, currentMinute = 59))
    }

    @Test
    fun testBedtimeSchedule_SameDayWindowBoundaries() {
        val daytime = FirestoreManager.BedtimeSchedule(
            isEnabled = true,
            startHour = 9,
            startMinute = 30,
            endHour = 17,
            endMinute = 15
        )
        assertFalse(PolicyEvaluator.isBedtimeActive(daytime, currentHour = 9, currentMinute = 29))
        assertTrue(PolicyEvaluator.isBedtimeActive(daytime, currentHour = 9, currentMinute = 30))
        assertTrue(PolicyEvaluator.isBedtimeActive(daytime, currentHour = 17, currentMinute = 14))
        assertFalse(PolicyEvaluator.isBedtimeActive(daytime, currentHour = 17, currentMinute = 15))
        assertFalse(PolicyEvaluator.isBedtimeActive(daytime, currentHour = 22, currentMinute = 0))
    }

    @Test
    fun testBedtimeSchedule_EqualStartAndEndIsInactive() {
        val degenerate = FirestoreManager.BedtimeSchedule(
            isEnabled = true,
            startHour = 12,
            startMinute = 0,
            endHour = 12,
            endMinute = 0
        )
        assertFalse(PolicyEvaluator.isBedtimeActive(degenerate, currentHour = 12, currentMinute = 0))
        assertFalse(PolicyEvaluator.isBedtimeActive(degenerate, currentHour = 0, currentMinute = 0))
    }

    // =========================================================================
    // 2. FOCUS SCHEDULE DAY-OF-WEEK & TIME TESTS
    // =========================================================================

    @Test
    fun testFocusSchedule_RespectsEnabledAndDaysOfWeek() {
        val focus = FirestoreManager.FocusSchedule(
            isEnabled = true,
            startHour = 8,
            startMinute = 0,
            endHour = 15,
            endMinute = 0,
            daysOfWeek = listOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY)
        )
        assertTrue(PolicyEvaluator.isFocusScheduleActive(focus, Calendar.MONDAY, 10, 0))
        assertFalse(PolicyEvaluator.isFocusScheduleActive(focus, Calendar.SUNDAY, 10, 0))
        assertFalse(PolicyEvaluator.isFocusScheduleActive(focus, Calendar.MONDAY, 15, 0))
        assertFalse(PolicyEvaluator.isFocusScheduleActive(focus.copy(isEnabled = false), Calendar.MONDAY, 10, 0))
    }

    // =========================================================================
    // 3. APP ACCESS PRECEDENCE & SUBSCRIPTION GATING TESTS
    // =========================================================================

    private fun eval(
        packageName: String = "com.example.game",
        appCategory: String = "Games",
        isMonitoringPaused: Boolean = false,
        isProActive: Boolean = true,
        blockedApps: List<String> = emptyList(),
        alwaysAllowedApps: List<String> = emptyList(),
        isRemoteLocked: Boolean = false,
        quickFocusActive: Boolean = false,
        isBedtime: Boolean = false,
        isFocusTime: Boolean = false,
        totalScreenTimeMinutes: Long = 10,
        dailyLimitMinutes: Int = 120,
        appTimeLimits: Map<String, Int> = emptyMap(),
        categoryTimeLimits: Map<String, Int> = emptyMap(),
        appTimeMinutes: Long = 5,
        categoryTimeMinutes: Long = 5
    ) = PolicyEvaluator.evaluateAppAccess(
        packageName = packageName,
        appCategory = appCategory,
        isMonitoringPaused = isMonitoringPaused,
        isProActive = isProActive,
        blockedApps = blockedApps,
        alwaysAllowedApps = alwaysAllowedApps,
        isRemoteLocked = isRemoteLocked,
        quickFocusActive = quickFocusActive,
        isBedtime = isBedtime,
        isFocusTime = isFocusTime,
        totalScreenTimeMinutes = totalScreenTimeMinutes,
        dailyLimitMinutes = dailyLimitMinutes,
        appTimeLimits = appTimeLimits,
        categoryTimeLimits = categoryTimeLimits,
        appTimeMinutes = appTimeMinutes,
        categoryTimeMinutes = categoryTimeMinutes
    )

    @Test
    fun testPausedMonitoring_UnblocksEverything() {
        val result = eval(
            packageName = "com.android.settings",
            isMonitoringPaused = true,
            isRemoteLocked = true,
            blockedApps = listOf("com.android.settings"),
            totalScreenTimeMinutes = 999
        )
        assertFalse(result.isBlocked)
        assertEquals(PolicyEvaluator.BlockReason.NONE, result.reason)
    }

    @Test
    fun testBankingAndUpiImmunity_OverridesAllRestrictions() {
        val bankingApps = listOf(
            "com.phonepe.app",
            "com.google.android.apps.nbu.paisa.user",
            "net.one97.paytm",
            "in.org.npci.upiapp",
            "com.hdfcbank.corebanking",
            "com.example.bank.mobile"
        )
        for (pkg in bankingApps) {
            val result = eval(
                packageName = pkg,
                blockedApps = listOf(pkg),
                isRemoteLocked = true,
                isBedtime = true,
                totalScreenTimeMinutes = 500
            )
            assertFalse("Banking app $pkg must never be blocked", result.isBlocked)
            assertEquals(PolicyEvaluator.BlockReason.NONE, result.reason)
        }
    }

    @Test
    fun testTamperGuard_BlocksSettingsAndInstallers() {
        for (pkg in SecurityUtils.TAMPER_GUARD_PACKAGES) {
            val result = eval(packageName = pkg, appCategory = "Other")
            assertTrue("Tamper-guard package $pkg must be blocked", result.isBlocked)
            assertEquals(PolicyEvaluator.BlockReason.TAMPER_GUARD, result.reason)
        }
    }

    @Test
    fun testFreeTierBlocklist_CapsAtThreeApps() {
        val blocked = listOf("app.one", "app.two", "app.three", "app.four")
        assertTrue(eval(packageName = "app.three", isProActive = false, blockedApps = blocked).isBlocked)
        assertFalse(eval(packageName = "app.four", isProActive = false, blockedApps = blocked).isBlocked)
        assertTrue(eval(packageName = "app.four", isProActive = true, blockedApps = blocked).isBlocked)
    }

    @Test
    fun testRemoteLock_RequiresProAndOverridesAlwaysAllowed() {
        val proLocked = eval(
            packageName = "org.khanacademy.android",
            appCategory = "Education",
            isProActive = true,
            isRemoteLocked = true,
            alwaysAllowedApps = listOf("org.khanacademy.android")
        )
        assertTrue(proLocked.isBlocked)
        assertEquals(PolicyEvaluator.BlockReason.REMOTE_LOCK, proLocked.reason)

        val freeLocked = eval(
            packageName = "org.khanacademy.android",
            appCategory = "Education",
            isProActive = false,
            isRemoteLocked = true
        )
        assertFalse(freeLocked.isBlocked)
    }

    @Test
    fun testAlwaysAllowed_ExemptsFromSchedulesAndLimits_NotExplicitBlocklist() {
        val exemptFromLimits = eval(
            packageName = "org.khanacademy.android",
            appCategory = "Games",
            alwaysAllowedApps = listOf("org.khanacademy.android"),
            quickFocusActive = true,
            isBedtime = true,
            isFocusTime = true,
            totalScreenTimeMinutes = 500,
            appTimeLimits = mapOf("org.khanacademy.android" to 5),
            appTimeMinutes = 100
        )
        assertFalse(exemptFromLimits.isBlocked)

        val explicitlyBlocked = eval(
            packageName = "org.khanacademy.android",
            blockedApps = listOf("org.khanacademy.android"),
            alwaysAllowedApps = listOf("org.khanacademy.android")
        )
        assertTrue(explicitlyBlocked.isBlocked)
        assertEquals(PolicyEvaluator.BlockReason.BLOCKED_APP, explicitlyBlocked.reason)
    }

    @Test
    fun testQuickFocusAndFocusSchedule_BlockDistractingCategoriesOnly() {
        val eduAllowed = eval(appCategory = "Education", quickFocusActive = true, isFocusTime = true)
        assertFalse(eduAllowed.isBlocked)

        val gameQuickFocus = eval(appCategory = "Games", quickFocusActive = true)
        assertTrue(gameQuickFocus.isBlocked)
        assertEquals(PolicyEvaluator.BlockReason.QUICK_FOCUS, gameQuickFocus.reason)

        val socialFocusPro = eval(appCategory = "Social Media", isProActive = true, isFocusTime = true)
        assertTrue(socialFocusPro.isBlocked)
        assertEquals(PolicyEvaluator.BlockReason.FOCUS_SCHEDULE, socialFocusPro.reason)

        val socialFocusFree = eval(appCategory = "Social Media", isProActive = false, isFocusTime = true)
        assertFalse(socialFocusFree.isBlocked)
    }

    @Test
    fun testLimits_DailyAppAndCategoryEnforcement() {
        val dailyHit = eval(isProActive = false, totalScreenTimeMinutes = 120, dailyLimitMinutes = 120)
        assertTrue(dailyHit.isBlocked)
        assertEquals(PolicyEvaluator.BlockReason.DAILY_LIMIT, dailyHit.reason)

        val zeroDailyIgnored = eval(totalScreenTimeMinutes = 0, dailyLimitMinutes = 0)
        assertFalse(zeroDailyIgnored.isBlocked)

        val appHitPro = eval(
            packageName = "com.instagram.android",
            isProActive = true,
            appTimeLimits = mapOf("com.instagram.android" to 30),
            appTimeMinutes = 30
        )
        assertTrue(appHitPro.isBlocked)
        assertEquals(PolicyEvaluator.BlockReason.APP_LIMIT, appHitPro.reason)

        val appHitFreeIgnored = eval(
            packageName = "com.instagram.android",
            isProActive = false,
            appTimeLimits = mapOf("com.instagram.android" to 30),
            appTimeMinutes = 45
        )
        assertFalse(appHitFreeIgnored.isBlocked)

        val catHitPro = eval(
            appCategory = "Games",
            isProActive = true,
            categoryTimeLimits = mapOf("Games" to 45),
            categoryTimeMinutes = 45
        )
        assertTrue(catHitPro.isBlocked)
        assertEquals(PolicyEvaluator.BlockReason.CATEGORY_LIMIT, catHitPro.reason)
    }

    // =========================================================================
    // 4. SAFESEARCH QUERY AUDIT TESTS
    // =========================================================================

    @Test
    fun testSafeSearchQueryDetection() {
        assertTrue(PolicyEvaluator.isUnfilteredSearchQuery("https://www.google.com/search?q=science"))
        assertTrue(PolicyEvaluator.isUnfilteredSearchQuery("https://www.bing.com/search?q=cats"))
        assertTrue(PolicyEvaluator.isUnfilteredSearchQuery("https://duckduckgo.com/?q=news"))

        assertFalse(PolicyEvaluator.isUnfilteredSearchQuery("https://www.google.com/search?q=science&safe=active"))
        assertFalse(PolicyEvaluator.isUnfilteredSearchQuery("https://www.bing.com/search?q=cats&safe=strict"))
        assertFalse(PolicyEvaluator.isUnfilteredSearchQuery("https://duckduckgo.com/?q=news&kp=1"))
        assertFalse(PolicyEvaluator.isUnfilteredSearchQuery("https://en.wikipedia.org/wiki/Kotlin"))
        assertFalse(PolicyEvaluator.isUnfilteredSearchQuery(""))
    }

    @Test
    fun testPreLimitWarningLevels() {
        val plenty = PolicyEvaluator.evaluatePreLimitWarning(usedMinutes = 40, dailyLimitMinutes = 120)
        assertEquals(PolicyEvaluator.PreLimitWarningLevel.NONE, plenty.level)
        assertEquals(80, plenty.remainingMinutes)

        val approaching = PolicyEvaluator.evaluatePreLimitWarning(usedMinutes = 105, dailyLimitMinutes = 120)
        assertEquals(PolicyEvaluator.PreLimitWarningLevel.APPROACHING_15M, approaching.level)
        assertEquals(15, approaching.remainingMinutes)

        val critical = PolicyEvaluator.evaluatePreLimitWarning(usedMinutes = 116, dailyLimitMinutes = 120)
        assertEquals(PolicyEvaluator.PreLimitWarningLevel.CRITICAL_5M, critical.level)
        assertEquals(4, critical.remainingMinutes)

        val exceeded = PolicyEvaluator.evaluatePreLimitWarning(usedMinutes = 125, dailyLimitMinutes = 120)
        assertEquals(PolicyEvaluator.PreLimitWarningLevel.EXCEEDED, exceeded.level)
        assertEquals(0, exceeded.remainingMinutes)
    }
}
