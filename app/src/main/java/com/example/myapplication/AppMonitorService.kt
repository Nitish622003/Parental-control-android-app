package com.example.myapplication

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.util.Base64
import android.util.Log
import android.view.Display
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.TextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import android.media.MediaRecorder
import android.Manifest
import android.os.Build
import android.content.Context
import android.content.ComponentName
import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.os.BatteryManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Calendar

class AppMonitorService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var blockView: View? = null

    private val firestoreManager = FirestoreManager()
    private var blockedApps = listOf<String>()
    private var blockedWebsites = listOf<String>()
    private var blockedKeywords = listOf<String>()
    private var dailyLimitMinutes = 120 // Default
    private var appTimeLimits = mapOf<String, Int>()
    private var alwaysAllowedApps = listOf<String>()
    private var bedtimeSchedule: FirestoreManager.BedtimeSchedule? = null
    private var focusSchedule: FirestoreManager.FocusSchedule? = null
    private var isRemoteLocked = false
    private var userSubscription = FirestoreManager.UserSubscription()
    private var parentPin: String? = null
    private var categoryTimeLimits = mapOf<String, Int>()
    private var isForceSafeSearchEnabled = false
    private var isLiveStreamingActive = false
    private var lastQuickScreenshotTrigger = 0L
    private var lastAudioCheckInTrigger = 0L
    private var isScreenOn = true
    private var lastActiveAppName = ""
    private var lastActiveTime = System.currentTimeMillis()
    private var deviceHealthReceiver: BroadcastReceiver? = null
    private var wellbeingStreak = FirestoreManager.WellbeingStreak()
    private var webCategoryPolicy = FirestoreManager.WebCategoryPolicy()
    private var bullyingSensitivity = "BALANCED"
    private var activeQuickFocusPreset = FirestoreManager.QuickFocusPreset()
    private var ringtonePlayer: android.media.MediaPlayer? = null
    private var sirenTimeoutJob: Job? = null
    private var isMonitoringPaused = false

    companion object {
        private val BROWSER_PACKAGES = setOf(
            "com.android.chrome",
            "com.chrome.beta",
            "com.sec.android.app.sbrowser",
            "com.sec.android.app.sbrowser.beta",
            "com.microsoft.emmx",
            "org.mozilla.firefox",
            "org.mozilla.focus",
            "com.brave.browser",
            "com.duckduckgo.mobile.android",
            "com.opera.browser",
            "com.opera.mini.native",
            "com.opera.gx",
            "com.kiwibrowser.browser",
            "com.vivaldi.browser"
        )

        private val BROWSER_URL_BAR_IDS = setOf(
            "com.android.chrome:id/url_bar",
            "com.chrome.beta:id/url_bar",
            "com.sec.android.app.sbrowser:id/location_bar_edit_text",
            "com.microsoft.emmx:id/url_bar",
            "org.mozilla.firefox:id/url_bar_title",
            "org.mozilla.firefox:id/mozac_browser_toolbar_edit_url_view",
            "org.mozilla.focus:id/urlView",
            "com.brave.browser:id/url_bar",
            "com.duckduckgo.mobile.android:id/omnibarTextInput",
            "com.opera.browser:id/url_field",
            "com.opera.gx:id/url_field",
            "com.kiwibrowser.browser:id/url_bar",
            "com.vivaldi.browser:id/url_bar"
        )
    }

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    private var currentlyBlockedPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("AppMonitor", "Accessibility Service Connected")

        val info = AccessibilityServiceInfo()
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
        info.flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        info.notificationTimeout = 100
        serviceInfo = info

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        registerDeviceHealthReceiver()
        
        val familyId = PrefsManager.getFamilyId(this)
        if (familyId != null) {

            // Sync Installed Apps to Dashboard
            syncInstalledApps(familyId)

            // Listen to Firestore for App Blocking
            serviceScope.launch {
                firestoreManager.getBlockedAppsFlow(familyId).collectLatest { apps ->
                    Log.d("AppMonitor", "Received new blocked apps list: $apps")
                    blockedApps = apps
                    
                    currentlyBlockedPackage?.let {
                        if (blockedApps.contains(it)) {
                            showBlockScreen(it)
                        } else {
                            // Check if it's over its time limit before unblocking
                            val stats = getTodayUsageStats()
                            val appTimeMinutes = (stats[it] ?: 0L) / (1000 * 60)
                            val appLimit = appTimeLimits[it]
                            
                            // Check Bedtime and limits
                            val isBedtime = isCurrentlyBedtime()
                            if (!isBedtime && (appLimit == null || appTimeMinutes < appLimit)) {
                                removeBlockScreen()
                            }
                        }
                    }
                }
            }

            // Listen to Firestore for Web Filtering
            serviceScope.launch {
                firestoreManager.getBlockedWebsitesFlow(familyId).collectLatest { sites ->
                    Log.d("AppMonitor", "Received new blocked websites: $sites")
                    blockedWebsites = sites
                }
            }

            // Listen to Firestore for Zero-Cost Web Category Filter Policy
            serviceScope.launch {
                firestoreManager.getWebCategoryPolicyFlow(familyId).collectLatest { policy ->
                    Log.d("AppMonitor", "Received new web category filter policy: $policy")
                    webCategoryPolicy = policy
                }
            }
            
            // Listen to Firestore for YouTube Keywords
            serviceScope.launch {
                firestoreManager.getBlockedKeywordsFlow(familyId).collectLatest { keywords ->
                    Log.d("AppMonitor", "Received new blocked keywords: $keywords")
                    blockedKeywords = keywords
                }
            }
            
            // Listen to Firestore for Screen Time Limit
            serviceScope.launch {
                firestoreManager.getDailyLimitFlow(familyId).collectLatest { limit ->
                    Log.d("AppMonitor", "Received new daily limit: $limit minutes")
                    dailyLimitMinutes = limit
                }
            }
            
            // Listen to Firestore for App-Specific Time Limits
            serviceScope.launch {
                firestoreManager.getAppTimeLimitsFlow(familyId).collectLatest { limits ->
                    Log.d("AppMonitor", "Received new app time limits: $limits")
                    appTimeLimits = limits
                }
            }
            
            // Listen to Firestore for Category Time Limits
            serviceScope.launch {
                firestoreManager.getCategoryTimeLimitsFlow(familyId).collectLatest { limits ->
                    Log.d("AppMonitor", "Received new category time limits: $limits")
                    categoryTimeLimits = limits
                }
            }
            
            // Listen to Firestore for Forced SafeSearch
            serviceScope.launch {
                firestoreManager.getForceSafeSearchFlow(familyId).collectLatest { enabled ->
                    Log.d("AppMonitor", "Received new force SafeSearch status: $enabled")
                    isForceSafeSearchEnabled = enabled
                }
            }
            
            // Listen to Firestore for Live Stream Status
            serviceScope.launch {
                firestoreManager.getLiveStreamStatusFlow(familyId).collectLatest { isActive ->
                    Log.d("AppMonitor", "Received live stream status: $isActive")
                    isLiveStreamingActive = isActive
                    if (isLiveStreamingActive) {
                        startLiveStreamingLoop(familyId)
                    }
                }
            }

            // Listen to Firestore for Quick Screenshot Trigger
            serviceScope.launch {
                firestoreManager.getQuickScreenshotRequestFlow(familyId).collectLatest { trigger ->
                    if (trigger > 0L && trigger != lastQuickScreenshotTrigger) {
                        lastQuickScreenshotTrigger = trigger
                        Log.d("AppMonitor", "Quick screenshot triggered")
                        captureAndUploadFrame(familyId)
                    }
                }
            }

            // Listen to Firestore for Audio Check-In Trigger
            serviceScope.launch {
                firestoreManager.getAudioCheckInRequestFlow(familyId).collectLatest { trigger ->
                    if (trigger > 0L && trigger != lastAudioCheckInTrigger) {
                        lastAudioCheckInTrigger = trigger
                        Log.d("AppMonitor", "Audio check-in triggered")
                        recordAndUploadAudioSnippet(familyId)
                    }
                }
            }
            
            // Listen to Firestore for Always-Allowed Apps
            serviceScope.launch {
                firestoreManager.getAlwaysAllowedAppsFlow(familyId).collectLatest { allowed ->
                    Log.d("AppMonitor", "Received new always-allowed apps: $allowed")
                    alwaysAllowedApps = allowed
                    
                    // If the current app was just marked as always allowed, unblock it (unless explicitly blocked)
                    currentlyBlockedPackage?.let {
                        if (alwaysAllowedApps.contains(it) && !blockedApps.contains(it)) {
                            removeBlockScreen()
                        }
                    }
                }
            }
            
            // Listen to Firestore for Bedtime Schedule
            serviceScope.launch {
                firestoreManager.getBedtimeScheduleFlow(familyId).collectLatest { schedule ->
                    Log.d("AppMonitor", "Received new bedtime schedule: $schedule")
                    bedtimeSchedule = schedule
                    
                    if (isRemoteLocked || isCurrentlyBedtime() || isCurrentlyFocusTime()) {
                        currentlyBlockedPackage?.let {
                            if (!alwaysAllowedApps.contains(it)) {
                                showBlockScreen(it)
                            }
                        }
                    }
                }
            }

            // Listen to Firestore for Focus Schedule
            serviceScope.launch {
                firestoreManager.getFocusScheduleFlow(familyId).collectLatest { schedule ->
                    Log.d("AppMonitor", "Received new focus schedule: $schedule")
                    focusSchedule = schedule
                }
            }

            // Listen to Firestore for Wellbeing Streak
            serviceScope.launch {
                firestoreManager.getWellbeingStreakFlow(familyId).collectLatest { streak ->
                    Log.d("AppMonitor", "Received new wellbeing streak: $streak")
                    wellbeingStreak = streak
                }
            }

            // Listen to Firestore for Bullying Sensitivity
            serviceScope.launch {
                firestoreManager.getBullyingSensitivityFlow(familyId).collectLatest { sensitivity ->
                    Log.d("AppMonitor", "Received new bullying sensitivity: $sensitivity")
                    bullyingSensitivity = sensitivity
                    PrefsManager.saveBullyingSensitivity(this@AppMonitorService, sensitivity)
                }
            }

            // Listen to Firestore for Subscription Status
            serviceScope.launch {
                firestoreManager.getSubscriptionStatusFlow(familyId).collectLatest { sub ->
                    Log.d("AppMonitor", "Received new subscription status: tier=\${sub.tier}, isProActive=\${sub.isProActive()}")
                    userSubscription = sub
                }
            }

            // Listen to Firestore for Parent PIN
            serviceScope.launch {
                firestoreManager.getParentPinFlow(familyId).collectLatest { pin ->
                    Log.d("AppMonitor", "Received Parent PIN update")
                    parentPin = pin
                    pin?.let { PrefsManager.saveParentPin(this@AppMonitorService, it) }
                }
            }

            // Listen to Firestore for Remote Unlink by Parent
            val myDeviceId = PrefsManager.getOrCreateDeviceId(this@AppMonitorService)
            serviceScope.launch {
                kotlinx.coroutines.delay(3000L)
                firestoreManager.isDeviceLinkedFlow(familyId, myDeviceId).collectLatest { isLinked ->
                    if (!isLinked) {
                        Log.w("AppMonitor", "Device $myDeviceId was remotely unlinked by parent. Resetting local pairing.")
                        try {
                            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as? android.app.admin.DevicePolicyManager
                            val comp = android.content.ComponentName(this@AppMonitorService, MyDeviceAdminReceiver::class.java)
                            if (dpm?.isAdminActive(comp) == true) {
                                dpm.removeActiveAdmin(comp)
                                Log.i("AppMonitor", "Device Admin privilege released upon remote unlinking.")
                            }
                        } catch (e: Exception) {
                            Log.w("AppMonitor", "Error removing device admin upon unlinking", e)
                        }
                        PrefsManager.saveFamilyId(this@AppMonitorService, "")
                        removeBlockScreen()
                    }
                }
            }

            // Listen to Firestore for Parent Remote Commands (Revoke Admin, Pause Supervision, etc.)
            serviceScope.launch {
                firestoreManager.getDeviceCommandsFlow(familyId, myDeviceId).collectLatest { commands ->
                    for (cmd in commands) {
                        when (cmd.commandType) {
                            "REVOKE_ADMIN" -> {
                                Log.i("AppMonitor", "Executing parent REVOKE_ADMIN command")
                                try {
                                    val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as? android.app.admin.DevicePolicyManager
                                    val comp = android.content.ComponentName(this@AppMonitorService, MyDeviceAdminReceiver::class.java)
                                    if (dpm?.isAdminActive(comp) == true) {
                                        dpm.removeActiveAdmin(comp)
                                        Log.i("AppMonitor", "Device Admin privilege revoked by parent.")
                                    }
                                    firestoreManager.updateDeviceAdminStatus(familyId, myDeviceId, false)
                                } catch (e: Exception) {
                                    Log.e("AppMonitor", "Error revoking admin", e)
                                }
                                firestoreManager.markCommandExecuted(familyId, cmd.commandId)
                            }
                            "PAUSE_MONITORING" -> {
                                Log.i("AppMonitor", "Parent paused supervision")
                                isMonitoringPaused = true
                                removeBlockScreen()
                                firestoreManager.markCommandExecuted(familyId, cmd.commandId)
                            }
                            "RESUME_MONITORING" -> {
                                Log.i("AppMonitor", "Parent resumed supervision")
                                isMonitoringPaused = false
                                firestoreManager.markCommandExecuted(familyId, cmd.commandId)
                            }
                            "UNLINK_AND_RESET" -> {
                                Log.i("AppMonitor", "Executing parent UNLINK_AND_RESET command")
                                try {
                                    val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as? android.app.admin.DevicePolicyManager
                                    val comp = android.content.ComponentName(this@AppMonitorService, MyDeviceAdminReceiver::class.java)
                                    if (dpm?.isAdminActive(comp) == true) {
                                        dpm.removeActiveAdmin(comp)
                                    }
                                } catch (_: Exception) {}
                                PrefsManager.saveFamilyId(this@AppMonitorService, "")
                                removeBlockScreen()
                                firestoreManager.markCommandExecuted(familyId, cmd.commandId)
                            }
                        }
                    }
                }
            }

            // Listen to Firestore for Remote Lock Status
            serviceScope.launch {
                firestoreManager.getRemoteLockStatusFlow(familyId).collectLatest { locked ->
                    Log.d("AppMonitor", "Received new remote lock status: $locked")
                    isRemoteLocked = locked
                    if (isRemoteLocked) {
                        currentlyBlockedPackage?.let {
                            showBlockScreen(it)
                        } ?: showBlockScreen("REMOTE_LOCK")
                    } else {
                        if (!isCurrentlyBedtime()) {
                            currentlyBlockedPackage?.let {
                                if (!blockedApps.contains(it)) {
                                    removeBlockScreen()
                                }
                            }
                        }
                    }
                }
            }

            // Listen to Firestore for Remote Phone Ring / Siren Trigger
            serviceScope.launch {
                firestoreManager.getRingPhoneTriggerFlow(familyId).collectLatest { (trigger, isActive) ->
                    if (isActive && trigger > 0L) {
                        Log.w("AppMonitor", "Remote phone ring triggered! Sounding siren.")
                        startRingingSiren(familyId)
                    } else if (!isActive) {
                        stopRingingSiren()
                    }
                }
            }

            // Listen to Firestore for Quick Focus Preset
            serviceScope.launch {
                firestoreManager.getQuickFocusPresetFlow(familyId).collectLatest { preset ->
                    Log.d("AppMonitor", "Received quick focus preset update: name=${preset.name}, active=${preset.isActive}")
                    activeQuickFocusPreset = preset
                    if (!preset.isActive && !isCurrentlyBedtime() && !isRemoteLocked) {
                        currentlyBlockedPackage?.let {
                            if (!blockedApps.contains(it)) {
                                removeBlockScreen()
                            }
                        }
                    }
                }
            }
            
            // Loop to send usage stats and enforce daily limits & bedtime
            serviceScope.launch {
                while (true) {
                    val stats = getTodayUsageStats()
                    firestoreManager.updateUsageStats(familyId, stats)
                    evaluateWellbeingBadges(familyId)
                    
                    val totalScreenTimeMs = stats.values.sum()
                    val totalScreenTimeMinutes = totalScreenTimeMs / (1000 * 60)
                    
                    val isBedtime = isCurrentlyBedtime()
                    
                    // Enforce Remote Lock, Global Limit, or Bedtime
                    if (isRemoteLocked || isBedtime || totalScreenTimeMinutes >= dailyLimitMinutes) { 
                        currentlyBlockedPackage?.let {
                            if (!alwaysAllowedApps.contains(it) || isRemoteLocked) {
                                showBlockScreen(it)
                            }
                        }
                    } else {
                        // Enforce App-Specific Limits if global limit isn't reached
                        currentlyBlockedPackage?.let { currentPkg ->
                            val appLimit = appTimeLimits[currentPkg]
                            if (appLimit != null && !alwaysAllowedApps.contains(currentPkg)) {
                                val appTimeMinutes = (stats[currentPkg] ?: 0L) / (1000 * 60)
                                if (appTimeMinutes >= appLimit) {
                                    showBlockScreen(currentPkg)
                                }
                            }
                        }
                    }
                    
                    delay(60_000) // update every minute
                }
            }
        }
    }

    private fun classifyApp(info: ApplicationInfo): String {
        val pkg = info.packageName.lowercase()

        if (pkg.contains("facebook") || pkg.contains("instagram") || pkg.contains("twitter") ||
            pkg.contains("tiktok") || pkg.contains("snapchat") || pkg.contains("whatsapp") || pkg.contains("telegram")) {
            return "Social Media"
        }
        if (pkg.contains("youtube") || pkg.contains("netflix") || pkg.contains("spotify") ||
            pkg.contains("hulu") || pkg.contains("disney") || pkg.contains("primevideo") || pkg.contains("twitch")) {
            return "Entertainment"
        }
        if (pkg.contains("game") || pkg.contains("roblox") || pkg.contains("minecraft") ||
            pkg.contains("pubg") || pkg.contains("candycrush") || pkg.contains("chess") || pkg.contains("ludo")) {
            return "Games"
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            when (info.category) {
                ApplicationInfo.CATEGORY_GAME -> return "Games"
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> return "Entertainment"
                ApplicationInfo.CATEGORY_SOCIAL, ApplicationInfo.CATEGORY_NEWS -> return "Social Media"
                ApplicationInfo.CATEGORY_MAPS, ApplicationInfo.CATEGORY_PRODUCTIVITY -> return "Education"
                else -> return "Other"
            }
        }

        return "Other"
    }

    private fun captureAndUploadFrame(familyId: String) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            try {
                takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
                    override fun onSuccess(screenshotResult: ScreenshotResult) {
                        val buffer = screenshotResult.hardwareBuffer
                        val colorSpace = screenshotResult.colorSpace
                        val bitmap = Bitmap.wrapHardwareBuffer(buffer, colorSpace)
                        val softwareBitmap = bitmap?.copy(Bitmap.Config.ARGB_8888, false)
                        buffer.close()

                        if (softwareBitmap != null) {
                            serviceScope.launch(Dispatchers.IO) {
                                // On-device Vision Neural / Perceptual check before upload (Zero Cloud Cost)
                                val visionResult = OnDeviceVisionClassifier.classifyBitmap(this@AppMonitorService, softwareBitmap)
                                val finalBitmap = if (visionResult.isInappropriate) {
                                    Log.w("AppMonitor", "Inappropriate visual content detected on child screen: ${visionResult.category} (${(visionResult.confidence * 100).toInt()}%)")
                                    firestoreManager.logBullyingAlert(
                                        familyId,
                                        FirestoreManager.BullyingAlert(
                                            sender = "Screen Surveillance",
                                            messageSnippet = "Explicit / Inappropriate content detected on child display (Confidence: ${(visionResult.confidence * 100).toInt()}%)",
                                            category = "Inappropriate Screen Content",
                                            severity = if (visionResult.confidence >= 0.75f) "HIGH" else "MEDIUM"
                                        )
                                    )
                                    // Blur sensitive screenshot before uploading to protect privacy
                                    OnDeviceVisionClassifier.blurSensitiveBitmap(softwareBitmap, radius = 16)
                                } else {
                                    softwareBitmap
                                }

                                val outputStream = ByteArrayOutputStream()
                                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
                                val base64Jpeg = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                                firestoreManager.uploadScreenFrame(familyId, base64Jpeg)

                                if (finalBitmap != softwareBitmap) {
                                    finalBitmap.recycle()
                                }
                                softwareBitmap.recycle()
                            }
                        }
                    }

                    override fun onFailure(errorCode: Int) {
                        Log.e("AppMonitor", "Screen capture failed: $errorCode")
                    }
                })
            } catch (e: Exception) {
                Log.e("AppMonitor", "Error executing takeScreenshot", e)
            }
        }
    }

    private fun startLiveStreamingLoop(familyId: String) {
        serviceScope.launch {
            while (isLiveStreamingActive) {
                captureAndUploadFrame(familyId)
                delay(1500) // 1.5 second interval for continuous live stream
            }
        }
    }

    private fun recordAndUploadAudioSnippet(familyId: String) {
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Log.w("AppMonitor", "RECORD_AUDIO permission missing for audio check-in")
            return
        }

        serviceScope.launch(Dispatchers.IO) {
            val audioFile = File(cacheDir, "audio_checkin.m4a")
            if (audioFile.exists()) audioFile.delete()

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this@AppMonitorService)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            try {
                recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                recorder.setOutputFile(audioFile.absolutePath)
                recorder.prepare()
                recorder.start()

                Log.d("AppMonitor", "Started 10s ambient audio recording...")
                delay(10_000L) // 10 seconds

                recorder.stop()
                recorder.release()

                if (audioFile.exists()) {
                    val bytes = audioFile.readBytes()
                    val base64M4a = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    firestoreManager.uploadAudioSnippet(familyId, base64M4a)
                    audioFile.delete()
                    Log.d("AppMonitor", "Successfully recorded and uploaded 10s audio snippet")
                }
            } catch (e: Exception) {
                Log.e("AppMonitor", "Error during ambient audio recording", e)
                try { recorder.release() } catch (_: Exception) {}
            }
        }
    }

    private fun startRingingSiren(familyId: String) {
        try {
            val audioManager = getSystemService(android.content.Context.AUDIO_SERVICE) as android.media.AudioManager
            val maxVolume = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_ALARM)
            audioManager.setStreamVolume(android.media.AudioManager.STREAM_ALARM, maxVolume, 0)

            val alertUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
                ?: android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_RINGTONE)

            stopRingingSiren()

            ringtonePlayer = android.media.MediaPlayer().apply {
                setDataSource(this@AppMonitorService, alertUri)
                setAudioAttributes(
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
                start()
            }

            android.widget.Toast.makeText(this, "Parent is ringing this device!", android.widget.Toast.LENGTH_LONG).show()

            // Automatically silence after 45 seconds to preserve battery
            sirenTimeoutJob?.cancel()
            sirenTimeoutJob = serviceScope.launch {
                delay(45_000L)
                stopRingingSiren()
                firestoreManager.stopRingChildDevice(familyId)
            }
        } catch (e: Exception) {
            Log.e("AppMonitor", "Error playing remote siren", e)
        }
    }

    private fun stopRingingSiren() {
        try {
            sirenTimeoutJob?.cancel()
            ringtonePlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
            ringtonePlayer = null
        } catch (ignored: Exception) {}
    }

    private fun syncInstalledApps(familyId: String) {
        val pm = packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val appList = packages.mapNotNull {
            if ((it.flags and ApplicationInfo.FLAG_SYSTEM) == 0) { // Only sync user-installed apps
                val appName = pm.getApplicationLabel(it).toString()
                val category = classifyApp(it)
                AppInfo(appName, it.packageName, category)
            } else {
                null
            }
        }.sortedBy { it.name }

        serviceScope.launch {
            firestoreManager.updateInstalledApps(familyId, appList)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (isMonitoringPaused) {
            removeBlockScreen()
            return
        }
        val packageName = event?.packageName?.toString() ?: return

        // Banking & Payment App Safety Shield: complete immunity for financial & UPI apps
        if (SecurityUtils.isFinancialOrBankingApp(packageName)) {
            removeBlockScreen()
            return
        }

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            Log.d("AppMonitor", "Opened App: $packageName")
            currentlyBlockedPackage = packageName // Keep track of foreground app
            lastActiveTime = System.currentTimeMillis()
            lastActiveAppName = packageName
            syncDeviceHealth()
            
            // Anti-Bypass Guard: Block Android System Settings, Package Installers, and OEM Security Centers
            if (SecurityUtils.TAMPER_GUARD_PACKAGES.contains(packageName)) {
                showBlockScreen(packageName)
                return
            }
            
            // Check App Blocking (Free tier gets max 3 blocked apps)
            val effectiveBlockedApps = if (userSubscription.isProActive()) blockedApps else blockedApps.take(3)
            if (effectiveBlockedApps.contains(packageName)) {
                showBlockScreen(packageName)
                return
            }
            
            // Pro Features: Instant Remote Lock
            if (userSubscription.isProActive() && isRemoteLocked) {
                showBlockScreen(packageName)
                return
            }
            
            // If the app is in the always-allowed list, do not block it for time limits/bedtime
            if (alwaysAllowedApps.contains(packageName)) {
                removeBlockScreen()
                return
            }

            // Quick Focus Timer Preset (1-Tap Temporary Sessions e.g. "Dinner Time", "Homework", "Quick Pause")
            if (activeQuickFocusPreset.isActive && !activeQuickFocusPreset.isExpired()) {
                try {
                    val appInfo = packageManager.getApplicationInfo(packageName, 0)
                    val cat = classifyApp(appInfo)
                    if (cat == "Games" || cat == "Social Media" || cat == "Entertainment") {
                        showBlockScreen(packageName)
                        return
                    }
                } catch (_: Exception) {}
            }
            
            // Pro Features: Bedtime Schedule
            if (userSubscription.isProActive() && isCurrentlyBedtime()) {
                showBlockScreen(packageName)
                return
            }

            // Pro Features: Focus Mode Schedule (School/Study Hours)
            if (userSubscription.isProActive() && isCurrentlyFocusTime()) {
                try {
                    val appInfo = packageManager.getApplicationInfo(packageName, 0)
                    val cat = classifyApp(appInfo)
                    if (cat == "Games" || cat == "Social Media" || cat == "Entertainment") {
                        showBlockScreen(packageName)
                        return
                    }
                } catch (_: Exception) {}
            }
            
            // Global Screen Time Limit (Available on both Free and Pro)
            val stats = getTodayUsageStats()
            val totalScreenTimeMs = stats.values.sum()
            val totalScreenTimeMinutes = totalScreenTimeMs / (1000 * 60)
            if (totalScreenTimeMinutes >= dailyLimitMinutes) {
                showBlockScreen(packageName)
                return
            }
            
            // Pro Features: App-Specific Limit
            if (userSubscription.isProActive()) {
                val appLimit = appTimeLimits[packageName]
                if (appLimit != null) {
                    val appTimeMinutes = (stats[packageName] ?: 0L) / (1000 * 60)
                    if (appTimeMinutes >= appLimit) {
                        showBlockScreen(packageName)
                        return
                    }
                }
            }
            
            removeBlockScreen()
        } else if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            val node = event.source ?: return
            
            // Universal Web Filtering across all major browsers
            if (BROWSER_PACKAGES.contains(packageName) || packageName.contains("browser", ignoreCase = true)) {
                findUrlInNode(node, packageName)
            }
            
            // Pro Features: YouTube Content Filtering
            if (userSubscription.isProActive() && packageName == "com.google.android.youtube") {
                findKeywordInNode(node)
            }
        }
    }

    private fun findKeywordInNode(node: AccessibilityNodeInfo) {
        val text = node.text?.toString()?.lowercase() ?: ""
        val contentDesc = node.contentDescription?.toString()?.lowercase() ?: ""

        val fullText = "$text $contentDesc"
        
        for (keyword in blockedKeywords) {
            val lowerKeyword = keyword.lowercase()
            if (fullText.contains(lowerKeyword)) {
                Log.d("AppMonitor", "Blocked YouTube keyword match detected")
                showBlockScreen("com.google.android.youtube")
                return
            }
        }

        // Traverse child nodes
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                findKeywordInNode(child)
                child.recycle()
            }
        }
    }

    private fun findUrlInNode(node: AccessibilityNodeInfo, currentBrowserPackage: String = "com.android.chrome") {
        val viewId = node.viewIdResourceName ?: ""
        val isRecognizedUrlBar = BROWSER_URL_BAR_IDS.contains(viewId) ||
                viewId.contains("url_bar", ignoreCase = true) ||
                viewId.contains("location_bar", ignoreCase = true) ||
                viewId.contains("address", ignoreCase = true) ||
                viewId.contains("omnibar", ignoreCase = true)

        val rawText = node.text?.toString()
        if (isRecognizedUrlBar && !rawText.isNullOrBlank()) {
            val lowerUrl = rawText.trim().lowercase()

            // 1. Check Blocked Websites list
            val effectiveWebsites = if (userSubscription.isProActive()) blockedWebsites else blockedWebsites.take(3)
            for (site in effectiveWebsites) {
                if (lowerUrl.contains(site.lowercase())) {
                    Log.d("AppMonitor", "Blocked website detected in $currentBrowserPackage: $site")
                    showBlockScreen(currentBrowserPackage)
                    return
                }
            }

            // 2. Forced SafeSearch Enforcement
            if (userSubscription.isProActive() && isForceSafeSearchEnabled) {
                if (lowerUrl.contains("google.com/search") || lowerUrl.contains("bing.com/search") || lowerUrl.contains("duckduckgo.com")) {
                    val isSafeSearchActive = lowerUrl.contains("safe=active") || lowerUrl.contains("safe=strict") || lowerUrl.contains("safe=on") || lowerUrl.contains("kp=1")
                    if (!isSafeSearchActive) {
                        Log.d("AppMonitor", "Unfiltered Search Query Detected! Blocking $currentBrowserPackage due to Forced SafeSearch")
                        showBlockScreen(currentBrowserPackage)
                        return
                    }
                }
            }

            // 3. Zero-Cost On-Device Web Category Filter Engine
            val filterResult = WebCategoryFilterEngine.evaluateUrl(
                url = lowerUrl,
                blockAdult = webCategoryPolicy.blockAdult,
                blockGambling = webCategoryPolicy.blockGambling,
                blockSocialMedia = webCategoryPolicy.blockSocialMedia,
                blockGaming = webCategoryPolicy.blockGaming
            )
            if (filterResult.isBlocked) {
                Log.d("AppMonitor", "Blocked Category URL detected (${filterResult.category}): ${filterResult.matchedRule} in $currentBrowserPackage")
                showBlockScreen(currentBrowserPackage)
                return
            }
        }

        // Traverse child nodes to find the URL bar
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                findUrlInNode(child, currentBrowserPackage)
                child.recycle()
            }
        }
    }

    private fun getTodayUsageStats(): Map<String, Long> {
        val usageStatsManager = getSystemService(USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val stats = usageStatsManager.queryUsageStats(android.app.usage.UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
        val map = mutableMapOf<String, Long>()
        for (stat in stats) {
            if (stat.totalTimeInForeground > 0) {
                map[stat.packageName] = stat.totalTimeInForeground
            }
        }
        return map
    }
    
    private fun evaluateWellbeingBadges(familyId: String) {
        val stats = getTodayUsageStats()
        val totalScreenTimeMs = stats.values.sum()
        val totalMins = (totalScreenTimeMs / (1000 * 60)).toInt()

        var currentUnderLimit = wellbeingStreak.underLimitStreakDays
        var currentBedtime = wellbeingStreak.bedtimeStreakDays
        val currentBadges = wellbeingStreak.earnedBadges.toMutableList()

        if (totalMins <= dailyLimitMinutes && totalMins > 0) {
            currentUnderLimit = (currentUnderLimit + 1).coerceAtLeast(1)
        }

        if (isCurrentlyBedtime()) {
            currentBedtime = (currentBedtime + 1).coerceAtLeast(1)
        }

        if (currentUnderLimit >= 3 && !currentBadges.contains("3_DAY_MASTER")) {
            currentBadges.add("3_DAY_MASTER")
        }
        if (currentUnderLimit >= 7 && !currentBadges.contains("7_DAY_CHAMP")) {
            currentBadges.add("7_DAY_CHAMP")
        }
        if (currentBedtime >= 5 && !currentBadges.contains("BEDTIME_HERO")) {
            currentBadges.add("BEDTIME_HERO")
        }

        val updated = FirestoreManager.WellbeingStreak(currentUnderLimit, currentBedtime, currentBadges)
        serviceScope.launch(Dispatchers.IO) {
            firestoreManager.updateWellbeingStreak(familyId, updated)
        }
    }

    private fun isCurrentlyBedtime(): Boolean {
        val schedule = bedtimeSchedule ?: return false
        if (!schedule.isEnabled) return false
        
        val now = Calendar.getInstance()
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(Calendar.MINUTE)
        
        val startMins = schedule.startHour * 60 + schedule.startMinute
        val endMins = schedule.endHour * 60 + schedule.endMinute
        val currentMins = currentHour * 60 + currentMinute
        
        return if (startMins < endMins) {
            // e.g. 9:00 AM to 5:00 PM (same day)
            currentMins in startMins..endMins
        } else {
            // e.g. 9:00 PM to 7:00 AM (overnight)
            currentMins >= startMins || currentMins <= endMins
        }
    }

    private fun isCurrentlyFocusTime(): Boolean {
        val schedule = focusSchedule ?: return false
        if (!schedule.isEnabled) return false

        val now = Calendar.getInstance()
        val currentDay = now.get(Calendar.DAY_OF_WEEK)
        if (!schedule.daysOfWeek.contains(currentDay)) return false

        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(Calendar.MINUTE)

        val startMins = schedule.startHour * 60 + schedule.startMinute
        val endMins = schedule.endHour * 60 + schedule.endMinute
        val currentMins = currentHour * 60 + currentMinute

        return if (startMins < endMins) {
            currentMins in startMins..endMins
        } else {
            currentMins >= startMins || currentMins <= endMins
        }
    }

    private fun showBlockScreen(packageName: String) {
        if (SecurityUtils.isFinancialOrBankingApp(packageName)) return // Banking & UPI Immunity
        if (blockView != null) return // Already showing

        currentlyBlockedPackage = packageName

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.CENTER

        val inflater = LayoutInflater.from(this)
        blockView = inflater.inflate(R.layout.block_screen_overlay, null)

        val titleText = blockView?.findViewById<TextView>(R.id.tvBlockedTitle)
        titleText?.text = "Blocked!"

        val goHomeBtn = blockView?.findViewById<Button>(R.id.btnGoHome)
        goHomeBtn?.setOnClickListener {
            val homeIntent = Intent(Intent.ACTION_MAIN)
            homeIntent.addCategory(Intent.CATEGORY_HOME)
            homeIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(homeIntent)

            removeBlockScreen()
        }

        val parentUnlockBtn = blockView?.findViewById<Button>(R.id.btnParentUnlock)
        parentUnlockBtn?.setOnClickListener {
            showPinDialog()
        }

        val askExtensionBtn = blockView?.findViewById<Button>(R.id.btnAskExtension)
        askExtensionBtn?.setOnClickListener {
            val famId = PrefsManager.getFamilyId(this@AppMonitorService) ?: ""
            val devId = PrefsManager.getOrCreateDeviceId(this@AppMonitorService)
            val devName = PrefsManager.getDeviceNickname(this@AppMonitorService) ?: DeviceInfoHelper.getDefaultDeviceName()
            if (famId.isNotBlank()) {
                serviceScope.launch {
                    firestoreManager.requestTimeExtension(
                        familyId = famId,
                        minutes = 15,
                        reason = "Homework & Essential Use",
                        deviceId = devId,
                        deviceName = devName
                    )
                }
                askExtensionBtn.isEnabled = false
                askExtensionBtn.text = "Extension Request Sent! Waiting for Parent..."
                android.widget.Toast.makeText(this@AppMonitorService, "Request sent to parent's phone!", android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        val overlaySosBtn = blockView?.findViewById<Button>(R.id.btnOverlaySos)
        overlaySosBtn?.setOnClickListener {
            val famId = PrefsManager.getFamilyId(this@AppMonitorService) ?: ""
            if (famId.isNotBlank()) {
                overlaySosBtn.isEnabled = false
                overlaySosBtn.text = "SENDING EMERGENCY SOS..."

                try {
                    val fusedLocationClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(this@AppMonitorService)
                    if (androidx.core.content.ContextCompat.checkSelfPermission(this@AppMonitorService, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                            serviceScope.launch {
                                if (location != null) {
                                    firestoreManager.sendSosAlert(famId, location.latitude, location.longitude)
                                } else {
                                    firestoreManager.sendSosAlert(famId, 0.0, 0.0)
                                }
                                overlaySosBtn.text = "EMERGENCY SOS SENT!"
                                android.widget.Toast.makeText(this@AppMonitorService, "EMERGENCY SOS SENT TO PARENT!", android.widget.Toast.LENGTH_LONG).show()
                            }
                        }.addOnFailureListener {
                            serviceScope.launch {
                                firestoreManager.sendSosAlert(famId, 0.0, 0.0)
                                overlaySosBtn.text = "EMERGENCY SOS SENT!"
                            }
                        }
                    } else {
                        serviceScope.launch {
                            firestoreManager.sendSosAlert(famId, 0.0, 0.0)
                            overlaySosBtn.text = "EMERGENCY SOS SENT!"
                        }
                    }
                } catch (_: Exception) {
                    serviceScope.launch {
                        firestoreManager.sendSosAlert(famId, 0.0, 0.0)
                        overlaySosBtn.text = "EMERGENCY SOS SENT!"
                    }
                }
            }
        }

        windowManager?.addView(blockView, params)
    }

    private fun showPinDialog() {
        val remainingLockout = PrefsManager.getRemainingLockoutSeconds(this)
        if (remainingLockout > 0) {
            android.widget.Toast.makeText(this, "Too many failed attempts. Locked for $remainingLockout seconds.", android.widget.Toast.LENGTH_LONG).show()
            return
        }

        val builder = android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog)
        builder.setTitle("Enter Parent PIN")

        val input = android.widget.EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        input.setPadding(32, 32, 32, 32)
        // Anti-Tapjacking protection: discard touch events if window is obscured by another overlay
        input.filterTouchesWhenObscured = true
        builder.setView(input)

        builder.setPositiveButton("Unlock") { _, _ ->
            val enteredPin = input.text.toString().trim()
            val savedPin = parentPin
            val isCorrect = PrefsManager.verifyParentPin(this, enteredPin) ||
                (savedPin != null && (enteredPin == savedPin || PrefsManager.hashPin(enteredPin) == savedPin))

            if (isCorrect) {
                removeBlockScreen()
                android.widget.Toast.makeText(this, "Device Unlocked for Maintenance", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                val postLockout = PrefsManager.getRemainingLockoutSeconds(this)
                if (postLockout > 0) {
                    android.widget.Toast.makeText(this, "Too many failed attempts! Locked for $postLockout seconds.", android.widget.Toast.LENGTH_LONG).show()
                } else {
                    android.widget.Toast.makeText(this, "Incorrect PIN!", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
        builder.setNegativeButton("Cancel", null)

        val dialog = builder.create()
        dialog.window?.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)
        dialog.show()
    }

    private fun removeBlockScreen() {
        if (blockView != null) {
            windowManager?.removeView(blockView)
            blockView = null
            currentlyBlockedPackage = null
        }
    }

    override fun onInterrupt() {
        removeBlockScreen()
    }

    private fun registerDeviceHealthReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }

        deviceHealthReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: android.content.Context?, intent: Intent?) {
                intent?.let {
                    if (it.action == Intent.ACTION_SCREEN_ON) {
                        isScreenOn = true
                        lastActiveTime = System.currentTimeMillis()
                    } else if (it.action == Intent.ACTION_SCREEN_OFF) {
                        isScreenOn = false
                    }
                    syncDeviceHealth()
                }
            }
        }
        try {
            registerReceiver(deviceHealthReceiver, filter)
            syncDeviceHealth()
        } catch (e: Exception) {
            Log.e("AppMonitor", "Error registering device health receiver", e)
        }
    }

    private fun syncDeviceHealth() {
        val familyId = PrefsManager.getFamilyId(this) ?: return
        val batteryStatus: Intent? = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale.toFloat()).toInt() else 100

        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val connManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connManager.activeNetwork
        val caps = connManager.getNetworkCapabilities(network)
        val connType = when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            else -> "Connected"
        }

        val health = FirestoreManager.DeviceHealth(
            batteryLevel = batteryPct,
            isCharging = isCharging,
            connectionType = connType,
            isScreenOn = isScreenOn,
            activeAppName = lastActiveAppName,
            lastActiveTimestamp = lastActiveTime
        )

        val deviceInfo = DeviceInfoHelper.collectDeviceInfo(this).copy(
            batteryLevel = batteryPct,
            isCharging = isCharging,
            networkType = connType,
            isScreenOn = isScreenOn,
            activeAppName = lastActiveAppName,
            lastSeenTimestamp = lastActiveTime
        )

        serviceScope.launch(Dispatchers.IO) {
            firestoreManager.updateDeviceHealth(familyId, health)
            firestoreManager.registerOrUpdateDevice(familyId, deviceInfo)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeBlockScreen()
        deviceHealthReceiver?.let {
            try { unregisterReceiver(it) } catch (_: Exception) {}
        }
        serviceJob.cancel()
    }
}