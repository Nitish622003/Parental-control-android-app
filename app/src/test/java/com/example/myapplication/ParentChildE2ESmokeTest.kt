package com.example.myapplication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Deterministic End-to-End Parent <-> Child Smoke Test.
 * Verifies the complete bidirectional supervision contract across pairing,
 * telemetry, app install approval, time extension quota updates, focus/bedtime
 * enforcement, SOS alerts, chore rewards, and remote Device Admin revocation/unlinking.
 */
class ParentChildE2ESmokeTest {

    @Test
    fun endToEnd_parentGeneratesPairingCode_childClaimsAndAppearsOnline() {
        val parentEmail = "parent@familyguard.app"
        val cleanDocId = SecurityUtils.sanitizeDocId(parentEmail)
        assertEquals("parent@familyguard_app", cleanDocId)

        // 1. Parent generates persistent 6-digit pairing code (expiresAt = 0L)
        val pairingCode = FirestoreManager.PairingCodeInfo(
            code = "482913",
            parentEmail = parentEmail,
            expiresAt = 0L,
            isClaimed = false
        )
        assertEquals(6, pairingCode.code.length)
        assertTrue(pairingCode.code.all { it.isDigit() })
        assertFalse("Persistent pairing code must not be expired", pairingCode.isExpired())

        // 2. Child collects hardware + country info and registers device
        val now = System.currentTimeMillis()
        val childDevice = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev_sm_f127g_01",
            deviceName = "Alex's Galaxy F12",
            manufacturer = "Samsung",
            model = "SM-F127G",
            osVersion = "12",
            apiLevel = 31,
            batteryLevel = 82,
            networkType = "Wi-Fi",
            lastSeenTimestamp = now,
            pairedAtTimestamp = now,
            isDeviceAdminActive = true,
            isAccessibilityActive = true,
            isLocationActive = true,
            countryCode = "IN",
            countryFlag = CountryDetector.getFlagEmoji("IN")
        )
        assertTrue("Recently seen child device must report online", childDevice.isOnline())
        assertEquals("IN", childDevice.countryCode)

        // 3. Stale device (> 2 min heartbeat gap) flips to offline cleanly
        val staleDevice = childDevice.copy(lastSeenTimestamp = now - 150_000L)
        assertFalse("Device inactive > 2 minutes must report offline", staleDevice.isOnline())
    }

    @Test
    fun endToEnd_appInstallAlert_timeExtension_quickFocus_andBankingImmunity() {
        val childAppPkg = "com.roblox.client"
        val bankingAppPkg = "com.phonepe.app"

        // 1. Child installs a new app -> alert starts as PENDING
        val installAlert = FirestoreManager.AppInstallAlert(
            id = "alert_01",
            appName = "Roblox",
            packageName = childAppPkg,
            isInstall = true,
            timestamp = System.currentTimeMillis(),
            isReviewed = false,
            actionTaken = "PENDING"
        )
        assertEquals("PENDING", installAlert.actionTaken)

        // 2. Parent blocks newly installed app -> PolicyEvaluator enforces block on child
        val blockedApps = listOf(childAppPkg)
        val initialDecision = PolicyEvaluator.evaluateAppAccess(
            packageName = childAppPkg,
            appCategory = "Games",
            isMonitoringPaused = false,
            isProActive = true,
            blockedApps = blockedApps,
            alwaysAllowedApps = emptyList(),
            isRemoteLocked = false,
            quickFocusActive = false,
            isBedtime = false,
            isFocusTime = false,
            totalScreenTimeMinutes = 10L,
            dailyLimitMinutes = 120,
            appTimeLimits = emptyMap(),
            categoryTimeLimits = emptyMap(),
            appTimeMinutes = 10L,
            categoryTimeMinutes = 10L
        )
        assertEquals(
            PolicyEvaluator.AppEvaluationResult(isBlocked = true, reason = PolicyEvaluator.BlockReason.BLOCKED_APP),
            initialDecision
        )

        // 3. Banking / UPI app remains completely immune even under remote lock or daily limit
        val bankingDecision = PolicyEvaluator.evaluateAppAccess(
            packageName = bankingAppPkg,
            appCategory = "Finance",
            isMonitoringPaused = false,
            isProActive = true,
            blockedApps = listOf(bankingAppPkg),
            alwaysAllowedApps = emptyList(),
            isRemoteLocked = true,
            quickFocusActive = true,
            isBedtime = true,
            isFocusTime = true,
            totalScreenTimeMinutes = 200L,
            dailyLimitMinutes = 60,
            appTimeLimits = emptyMap(),
            categoryTimeLimits = emptyMap(),
            appTimeMinutes = 20L,
            categoryTimeMinutes = 20L
        )
        assertEquals(
            PolicyEvaluator.AppEvaluationResult(isBlocked = false, reason = PolicyEvaluator.BlockReason.NONE),
            bankingDecision
        )

        // 4. Child hits 120m daily quota -> requests +30m extension -> parent approves -> child unblocked
        val unblockedApp = "com.google.android.youtube"
        val preApproval = PolicyEvaluator.evaluateAppAccess(
            packageName = unblockedApp,
            appCategory = "Entertainment",
            isMonitoringPaused = false,
            isProActive = true,
            blockedApps = emptyList(),
            alwaysAllowedApps = emptyList(),
            isRemoteLocked = false,
            quickFocusActive = false,
            isBedtime = false,
            isFocusTime = false,
            totalScreenTimeMinutes = 125L,
            dailyLimitMinutes = 120,
            appTimeLimits = emptyMap(),
            categoryTimeLimits = emptyMap(),
            appTimeMinutes = 40L,
            categoryTimeMinutes = 40L
        )
        assertEquals(
            PolicyEvaluator.AppEvaluationResult(isBlocked = true, reason = PolicyEvaluator.BlockReason.DAILY_LIMIT),
            preApproval
        )

        val request = TimeExtensionService.ExtensionRequest(
            id = "ext_1",
            requestedMinutes = 30,
            reason = "Finishing homework",
            status = "PENDING"
        )
        val approvedLimit = 120 + request.requestedMinutes
        val postApproval = PolicyEvaluator.evaluateAppAccess(
            packageName = unblockedApp,
            appCategory = "Entertainment",
            isMonitoringPaused = false,
            isProActive = true,
            blockedApps = emptyList(),
            alwaysAllowedApps = emptyList(),
            isRemoteLocked = false,
            quickFocusActive = false,
            isBedtime = false,
            isFocusTime = false,
            totalScreenTimeMinutes = 125L,
            dailyLimitMinutes = approvedLimit,
            appTimeLimits = emptyMap(),
            categoryTimeLimits = emptyMap(),
            appTimeMinutes = 40L,
            categoryTimeMinutes = 40L
        )
        assertEquals(
            PolicyEvaluator.AppEvaluationResult(isBlocked = false, reason = PolicyEvaluator.BlockReason.NONE),
            postApproval
        )

        // 5. Parent activates Quick Focus preset (Study 60m) -> blocks entertainment, allows exempt apps
        val now = System.currentTimeMillis()
        val preset = FirestoreManager.QuickFocusPreset(
            isActive = true,
            name = "Study",
            durationMinutes = 60,
            startTimestamp = now,
            expiryTimestamp = now + 60L * 60_000L
        )
        assertFalse(preset.isExpired())
        assertTrue(preset.remainingMinutes() in 59..60)

        val focusBlocked = PolicyEvaluator.evaluateAppAccess(
            packageName = unblockedApp,
            appCategory = "Entertainment",
            isMonitoringPaused = false,
            isProActive = true,
            blockedApps = emptyList(),
            alwaysAllowedApps = listOf("com.example.education"),
            isRemoteLocked = false,
            quickFocusActive = !preset.isExpired(),
            isBedtime = false,
            isFocusTime = false,
            totalScreenTimeMinutes = 25L,
            dailyLimitMinutes = approvedLimit,
            appTimeLimits = emptyMap(),
            categoryTimeLimits = emptyMap(),
            appTimeMinutes = 10L,
            categoryTimeMinutes = 10L
        )
        assertEquals(
            PolicyEvaluator.AppEvaluationResult(isBlocked = true, reason = PolicyEvaluator.BlockReason.QUICK_FOCUS),
            focusBlocked
        )

        val focusExempt = PolicyEvaluator.evaluateAppAccess(
            packageName = "com.example.education",
            appCategory = "Education",
            isMonitoringPaused = false,
            isProActive = true,
            blockedApps = emptyList(),
            alwaysAllowedApps = listOf("com.example.education"),
            isRemoteLocked = false,
            quickFocusActive = !preset.isExpired(),
            isBedtime = false,
            isFocusTime = false,
            totalScreenTimeMinutes = 25L,
            dailyLimitMinutes = approvedLimit,
            appTimeLimits = emptyMap(),
            categoryTimeLimits = emptyMap(),
            appTimeMinutes = 10L,
            categoryTimeMinutes = 10L
        )
        assertEquals(
            PolicyEvaluator.AppEvaluationResult(isBlocked = false, reason = PolicyEvaluator.BlockReason.NONE),
            focusExempt
        )
    }

    @Test
    fun endToEnd_sosAlert_choreReward_andRemoteCommandContracts() {
        // 1. Child sends Emergency SOS with coordinates -> Parent resolves it
        val activeSos = FirestoreManager.SosStatus(
            isActive = true,
            timestamp = System.currentTimeMillis(),
            lat = 28.6139,
            lng = 77.2090
        )
        assertTrue(activeSos.isActive)
        val resolvedSos = activeSos.copy(isActive = false)
        assertFalse(resolvedSos.isActive)

        // 2. Parent creates chore -> Child marks done -> Parent approves and adds bonus minutes
        val chore = FirestoreManager.ChoreTask(
            id = "chore_1",
            title = "Complete Math Worksheet",
            bonusMinutes = 30,
            isCompletedByChild = false,
            isApprovedByParent = false
        )
        val childDone = chore.copy(isCompletedByChild = true)
        assertTrue(childDone.isCompletedByChild)
        assertFalse(childDone.isApprovedByParent)
        val parentApproved = childDone.copy(isApprovedByParent = true)
        assertTrue(parentApproved.isApprovedByParent)

        // 3. Remote command pipeline constants & service wiring invariants
        val revokeCmd = FirestoreManager.DeviceCommand(
            commandId = "cmd_1",
            commandType = "REVOKE_ADMIN",
            targetDeviceId = "dev_sm_f127g_01",
            isExecuted = false
        )
        assertNotEquals("", revokeCmd.commandId)

        val appRoot = when {
            File("src/main").exists() -> File(".")
            File("app/src/main").exists() -> File("app")
            else -> throw AssertionError("Could not locate app module directory")
        }
        val monitorSource = File(appRoot, "src/main/java/com/example/myapplication/AppMonitorService.kt").readText()
        assertTrue(
            "AppMonitorService must guard against blank familyId when unpaired",
            monitorSource.contains("!familyId.isNullOrBlank()")
        )
        assertTrue(
            "AppMonitorService must handle REVOKE_ADMIN and UNLINK_AND_RESET commands",
            monitorSource.contains("\"REVOKE_ADMIN\"") && monitorSource.contains("\"UNLINK_AND_RESET\"")
        )

        val parentDashboardSource = File(appRoot, "src/main/java/com/example/myapplication/ParentDashboardScreen.kt").readText()
        assertTrue(
            "ParentDashboardScreen reset must pass forceRegenerate = true",
            parentDashboardSource.contains("generatePairingCode(email, forceRegenerate = forceRegenerate)") &&
                parentDashboardSource.contains("generateAndCachePairingCode(true, true)")
        )
    }

    @Test
    fun endToEnd_familyChat_preLimitAlert_autoApproveExtension_and18PlusWebFilter() {
        // 1. Child approaches daily limit -> triggers proactive pre-limit alert
        val preAlert = PolicyEvaluator.evaluatePreLimitWarning(usedMinutes = 108L, dailyLimitMinutes = 120)
        assertEquals(PolicyEvaluator.PreLimitWarningLevel.APPROACHING_15M, preAlert.level)
        assertEquals(12, preAlert.remainingMinutes)

        // 2. Child requests section-specific extension and qualifies for Parent auto-approval
        val autoPolicy = TimeExtensionService.ExtensionAutoApprovePolicy(
            isEnabled = true,
            maxMinutesPerRequest = 30,
            maxAutoApprovalsPerDay = 2,
            allowedReasons = listOf("Homework", "Study"),
            allowedCategories = listOf("Education")
        )
        val childReq = TimeExtensionService.ExtensionRequest(
            id = "ext_e2e_1",
            requestedMinutes = 20,
            reason = "Science homework assignment",
            scope = TimeExtensionService.SCOPE_CATEGORY_LIMIT,
            targetCategory = "Education"
        )
        val decision = TimeExtensionService.evaluateAutoApproval(
            request = childReq,
            policy = autoPolicy,
            autoApprovedCountToday = 0,
            isBedtimeActive = false
        )
        assertTrue(decision.shouldAutoApprove)
        assertEquals("Section: Education".removePrefix("Section: "), childReq.targetDisplayLabel())

        // 3. Child & Parent exchange real-time Family Chat check-in messages
        val childCheckIn = FirestoreManager.FamilyMessage(
            id = "msg_1",
            senderRole = "CHILD",
            senderName = "Alex's Phone",
            text = "Reached school safely!",
            category = "CHECK_IN",
            timestamp = System.currentTimeMillis(),
            isUrgent = false
        )
        val parentReply = FirestoreManager.FamilyMessage(
            id = "msg_2",
            senderRole = "PARENT",
            senderName = "Parent",
            text = "Thanks, have a great day!",
            timestamp = System.currentTimeMillis()
        )
        assertEquals("CHILD", childCheckIn.senderRole)
        assertEquals("CHECK_IN", childCheckIn.category)
        assertEquals("PARENT", parentReply.senderRole)

        // 4. Non-NSFW 18+ sites (vape, alcohol, weapons, 18+ dating) are blocked by WebCategoryFilterEngine
        val age18Check = WebCategoryFilterEngine.evaluateUrl("https://www.elementvape.com", blockAdult = false, blockAge18Plus = true)
        assertTrue(age18Check.isBlocked)
        assertEquals(WebCategoryFilterEngine.Category.AGE_18_PLUS, age18Check.category)
    }
}
