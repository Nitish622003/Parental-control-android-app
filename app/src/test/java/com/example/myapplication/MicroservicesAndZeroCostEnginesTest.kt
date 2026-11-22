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
}
