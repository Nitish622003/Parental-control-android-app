package com.example.myapplication

import org.junit.Assert.*
import org.junit.Test

class MicroservicesAndZeroCostEnginesTest {

    @Test
    fun testWebCategoryFilterEngineAdultDomains() {
        val pornRes = WebCategoryFilterEngine.evaluateUrl("https://pornhub.com/video123", blockAdult = true)
        assertTrue(pornRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.ADULT, pornRes.category)

        val xvideosRes = WebCategoryFilterEngine.evaluateUrl("m.xvideos.com", blockAdult = true)
        assertTrue(xvideosRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.ADULT, xvideosRes.category)
    }

    @Test
    fun testWebCategoryFilterEngineGamblingSites() {
        val betRes = WebCategoryFilterEngine.evaluateUrl("https://bet365.com/sports", blockGambling = true)
        assertTrue(betRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.GAMBLING, betRes.category)

        val unblockedWhenDisabled = WebCategoryFilterEngine.evaluateUrl("https://bet365.com", blockGambling = false)
        assertFalse(unblockedWhenDisabled.isBlocked)
    }

    @Test
    fun testWebCategoryFilterEngineSocialMedia() {
        val instaRes = WebCategoryFilterEngine.evaluateUrl("https://www.instagram.com/reels", blockSocialMedia = true)
        assertTrue(instaRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.SOCIAL_MEDIA, instaRes.category)

        val tiktokRes = WebCategoryFilterEngine.evaluateUrl("https://tiktok.com/@user", blockSocialMedia = true)
        assertTrue(tiktokRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.SOCIAL_MEDIA, tiktokRes.category)
    }

    @Test
    fun testWebCategoryFilterEngineSafeWebsites() {
        val wikiRes = WebCategoryFilterEngine.evaluateUrl("https://en.wikipedia.org/wiki/Science", blockAdult = true, blockGambling = true)
        assertFalse(wikiRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.SAFE, wikiRes.category)

        val khanRes = WebCategoryFilterEngine.evaluateUrl("https://www.khanacademy.org/math", blockAdult = true, blockGaming = true)
        assertFalse(khanRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.SAFE, khanRes.category)
    }

    @Test
    fun testDailyWellbeingDigestGeneration() {
        val usageMap = mapOf(
            "org.khanacademy.android" to 45 * 60 * 1000L,
            "com.google.android.youtube" to 20 * 60 * 1000L
        )
        val installedApps = listOf(
            AppInfo("Khan Academy", "org.khanacademy.android", "Education"),
            AppInfo("YouTube", "com.google.android.youtube", "Entertainment")
        )

        val digest = DailyWellbeingDigestService.generateSummary(
            usageStats = usageMap,
            dailyLimitMinutes = 120,
            installedApps = installedApps,
            streakDays = 5
        )

        assertEquals(65, digest.totalMinutesUsed)
        assertEquals("Khan Academy", digest.topApp)
        assertEquals(45, digest.topAppMinutes)
        assertTrue(digest.bedtimeGoalAchieved)
        assertEquals(5, digest.streakDays)
        assertTrue(digest.summaryText.contains("FamilyGuard Digital Wellbeing Digest"))
    }

    @Test
    fun testTimeExtensionServiceDefaults() {
        val request = TimeExtensionService.ExtensionRequest(
            id = "req-1",
            requestedMinutes = 15,
            reason = "Finishing homework",
            deviceId = "dev-10",
            deviceName = "Alex's Tablet"
        )
        assertEquals(15, request.requestedMinutes)
        assertEquals("PENDING", request.status)
        assertEquals("Alex's Tablet", request.deviceName)
    }

    @Test
    fun testSafeZoneDataServiceDefaults() {
        val zone = SafeZoneDataService.SafeZone(
            id = "zone-1",
            name = "Lincoln High School",
            latitude = 37.7749,
            longitude = -122.4194,
            radiusMeters = 250f,
            iconType = "SCHOOL"
        )
        assertEquals("Lincoln High School", zone.name)
        assertEquals(250f, zone.radiusMeters, 0.01f)
        assertEquals("SCHOOL", zone.iconType)

        val event = SafeZoneDataService.GeofenceTransitionEvent(
            id = "evt-1",
            zoneName = "Lincoln High School",
            transitionType = "ARRIVED",
            timestamp = System.currentTimeMillis(),
            deviceId = "dev-10"
        )
        assertEquals("ARRIVED", event.transitionType)
    }

    @Test
    fun testWebCategoryFilterEngineEdgeCases() {
        // Mixed-case URL with port and query parameters
        val portRes = WebCategoryFilterEngine.evaluateUrl("HTTPS://PornHub.COM:8443/watch?v=1", blockAdult = true)
        assertTrue(portRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.ADULT, portRes.category)

        // Subdomain gambling match
        val subGambling = WebCategoryFilterEngine.evaluateUrl("https://sports.stake.com/live", blockGambling = true)
        assertTrue(subGambling.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.GAMBLING, subGambling.category)

        // Blank URL must never block
        val blankRes = WebCategoryFilterEngine.evaluateUrl("   ", blockAdult = true, blockGambling = true, blockSocialMedia = true, blockGaming = true)
        assertFalse(blankRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.SAFE, blankRes.category)
    }

    @Test
    fun testWebCategoryFilterEngineAge18PlusNonNsfwSites() {
        val vapeRes = WebCategoryFilterEngine.evaluateUrl("https://www.juul.com/shop", blockAge18Plus = true)
        assertTrue(vapeRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.AGE_18_PLUS, vapeRes.category)

        val liquorRes = WebCategoryFilterEngine.evaluateUrl("https://drizly.com/wine", blockAge18Plus = true)
        assertTrue(liquorRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.AGE_18_PLUS, liquorRes.category)

        val firearmsRes = WebCategoryFilterEngine.evaluateUrl("https://www.budsgunshop.com/catalog", blockAge18Plus = true)
        assertTrue(firearmsRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.AGE_18_PLUS, firearmsRes.category)

        val datingRes = WebCategoryFilterEngine.evaluateUrl("https://tinder.com", blockAge18Plus = true)
        assertTrue(datingRes.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.AGE_18_PLUS, datingRes.category)

        val allowedWhenDisabled = WebCategoryFilterEngine.evaluateUrl("https://www.totalwine.com", blockAdult = true, blockAge18Plus = false)
        assertFalse(allowedWhenDisabled.isBlocked)
    }

    @Test
    fun testExtensionAutoApprovalPolicyEvaluation() {
        val policy = TimeExtensionService.ExtensionAutoApprovePolicy(
            isEnabled = true,
            maxMinutesPerRequest = 30,
            maxAutoApprovalsPerDay = 2,
            allowedReasons = listOf("Homework", "Study"),
            allowedAppPackages = listOf("com.duolingo"),
            allowedCategories = listOf("Education"),
            allowDailyLimitExtensions = true,
            allowAppExtensions = true,
            allowCategoryExtensions = true,
            blockDuringBedtime = true
        )

        // 1. Valid Homework request -> Auto-Approved
        val validDaily = TimeExtensionService.ExtensionRequest(
            requestedMinutes = 15,
            reason = "Finishing math homework",
            scope = TimeExtensionService.SCOPE_DAILY_LIMIT
        )
        assertTrue(TimeExtensionService.evaluateAutoApproval(validDaily, policy, autoApprovedCountToday = 0, isBedtimeActive = false).shouldAutoApprove)

        // 2. Valid App-specific extension -> Auto-Approved
        val validApp = TimeExtensionService.ExtensionRequest(
            requestedMinutes = 30,
            reason = "Spanish study lesson",
            scope = TimeExtensionService.SCOPE_APP_LIMIT,
            targetPackage = "com.duolingo",
            targetAppName = "Duolingo"
        )
        assertTrue(TimeExtensionService.evaluateAutoApproval(validApp, policy, autoApprovedCountToday = 1, isBedtimeActive = false).shouldAutoApprove)

        // 3. Disallowed app -> Requires manual review
        val wrongApp = validApp.copy(targetPackage = "com.zhiliaoapp.musically", targetAppName = "TikTok")
        assertFalse(TimeExtensionService.evaluateAutoApproval(wrongApp, policy, autoApprovedCountToday = 0, isBedtimeActive = false).shouldAutoApprove)

        // 4. Disallowed reason -> Requires manual review
        val wrongReason = validDaily.copy(reason = "Want to play games")
        assertFalse(TimeExtensionService.evaluateAutoApproval(wrongReason, policy, autoApprovedCountToday = 0, isBedtimeActive = false).shouldAutoApprove)

        // 5. Duration exceeds cap -> Requires manual review
        val overDuration = validDaily.copy(requestedMinutes = 45)
        assertFalse(TimeExtensionService.evaluateAutoApproval(overDuration, policy, autoApprovedCountToday = 0, isBedtimeActive = false).shouldAutoApprove)

        // 6. Daily count cap reached -> Requires manual review
        assertFalse(TimeExtensionService.evaluateAutoApproval(validDaily, policy, autoApprovedCountToday = 2, isBedtimeActive = false).shouldAutoApprove)

        // 7. Bedtime active -> Requires manual review
        assertFalse(TimeExtensionService.evaluateAutoApproval(validDaily, policy, autoApprovedCountToday = 0, isBedtimeActive = true).shouldAutoApprove)

        // 8. Category/Section scope match
        val validSection = TimeExtensionService.ExtensionRequest(
            requestedMinutes = 15,
            reason = "Study notes",
            scope = TimeExtensionService.SCOPE_CATEGORY_LIMIT,
            targetCategory = "Education"
        )
        assertTrue(TimeExtensionService.evaluateAutoApproval(validSection, policy, autoApprovedCountToday = 0, isBedtimeActive = false).shouldAutoApprove)
    }

    @Test
    fun testDailyWellbeingDigestZeroQuotaAndNegativeValues() {
        val digest = DailyWellbeingDigestService.generateSummary(
            usageStats = mapOf("com.bad.app" to -50_000L),
            dailyLimitMinutes = 0,
            installedApps = emptyList(),
            streakDays = 0
        )
        assertEquals(0, digest.totalMinutesUsed)
        assertEquals(0, digest.topAppMinutes)
        assertTrue(digest.bedtimeGoalAchieved)
    }
}
