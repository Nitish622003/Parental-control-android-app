package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRelativeTime(timestamp: Long): String {
    if (timestamp <= 0L) return "Recently"
    val diffSec = ((System.currentTimeMillis() - timestamp) / 1000).coerceAtLeast(0)
    return when {
        diffSec < 15 -> "Just now"
        diffSec < 60 -> "${diffSec}s ago"
        diffSec < 3600 -> "${diffSec / 60}m ago"
        diffSec < 86400 -> "${diffSec / 3600}h ${(diffSec % 3600) / 60}m ago"
        else -> "${diffSec / 86400}d ago"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboardScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLocation: () -> Unit = {},
    currentTheme: String = AppThemes.SYSTEM,
    currentFps: Int = 30,
    onThemeChanged: (String) -> Unit = {},
    onFpsChanged: (Int) -> Unit = {},
    openChatSignal: Int = 0,
    viewModel: AuthViewModel = viewModel()
) {
    val authState by viewModel.authState.collectAsState()
    val isEmailVerified by viewModel.isEmailVerified.collectAsState()
    val context = LocalContext.current
    var showThemePicker by remember { mutableStateOf(false) }
    val tokens = LocalGlassTokens.current

    when (authState) {
        is AuthState.Success -> {
            val email = (authState as AuthState.Success).email
            DashboardContent(
                email = email,
                isEmailVerified = isEmailVerified,
                currentTheme = currentTheme,
                onOpenThemePicker = { showThemePicker = true },
                onSendVerificationEmail = {
                    viewModel.sendEmailVerification { success, err ->
                        val msg = if (success) "Verification email sent! Check your inbox." else (err ?: "Failed to send email.")
                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                    }
                },
                onRefreshVerificationStatus = {
                    viewModel.reloadVerificationStatus { verified ->
                        val msg = if (verified) "Email verified successfully!" else "Email not verified yet. Check your inbox."
                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                onSignOut = {
                    viewModel.signOut()
                    onNavigateBack()
                },
                onNavigateBack = onNavigateBack,
                onNavigateToLocation = onNavigateToLocation,
                openChatSignal = openChatSignal
            )
        }

        is AuthState.Loading -> {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                AmbientMeshCanvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        else -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(tokens.accentGradient)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Security,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.parent_dashboard_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { showThemePicker = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Theme",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            LanguageSelectorDropdown()
                            Spacer(modifier = Modifier.width(8.dp))
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = tokens.glassTintColor.copy(alpha = tokens.glassTintAlpha),
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                AmbientMeshCanvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val errorMessage = (authState as? AuthState.Error)?.message
                    LoginSection(
                        errorMessage = errorMessage,
                        onEmailSignIn = { email, pass -> viewModel.signInWithEmail(email, pass) },
                        onGoogleSignIn = {
                            val webClientId = "YOUR_WEB_CLIENT_ID_HERE.apps.googleusercontent.com"
                            viewModel.signInWithGoogle(context, webClientId)
                        },
                        onNavigateBack = onNavigateBack
                    )
                }
            }
        }
    }

    if (showThemePicker) {
        ThemePickerSheet(
            currentTheme = currentTheme,
            currentFps = currentFps,
            onThemeSelected = { newTheme ->
                onThemeChanged(newTheme)
                PrefsManager.saveThemeMode(context, newTheme)
            },
            onFpsSelected = { newFps ->
                onFpsChanged(newFps)
                PrefsManager.saveParticleFps(context, newFps)
            },
            onDismiss = { showThemePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    email: String,
    isEmailVerified: Boolean = true,
    currentTheme: String = AppThemes.SYSTEM,
    onOpenThemePicker: () -> Unit = {},
    onSendVerificationEmail: () -> Unit = {},
    onRefreshVerificationStatus: () -> Unit = {},
    onSignOut: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLocation: () -> Unit = {},
    openChatSignal: Int = 0
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var overviewRequestedSubTab by remember { mutableStateOf<Int?>(null) }
    var proModalFeature by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val countryInfo = remember { CountryDetector.detectCountry(context) }
    val firestoreManager = remember { FirestoreManager() }
    val scope = rememberCoroutineScope()
    val tokens = LocalGlassTokens.current

    val billingManager = remember(email) {
        BillingManager(context, scope, firestoreManager).apply {
            initialize(email)
        }
    }
    val billingStatusMessage by billingManager.purchaseStatusMessage.collectAsState()
    DisposableEffect(billingManager) {
        onDispose {
            billingManager.endConnection()
        }
    }

    val cachedCode = remember(email) { PrefsManager.getParentPairingCode(context, email) }
    var activePairingCode by remember(email) {
        mutableStateOf(
            if (!cachedCode.isNullOrBlank()) FirestoreManager.PairingCodeInfo(code = cachedCode, parentEmail = email, expiresAt = 0L) else null
        )
    }

    var blockedApps by remember { mutableStateOf(listOf<String>()) }
    var installedApps by remember { mutableStateOf(listOf<AppInfo>()) }
    var blockedWebsites by remember { mutableStateOf(listOf<String>()) }
    var usageStats by remember { mutableStateOf(mapOf<String, Long>()) }
    var dailyLimitMinutes by remember { mutableStateOf(120) }
    var appTimeLimits by remember { mutableStateOf(mapOf<String, Int>()) }
    var categoryTimeLimits by remember { mutableStateOf(mapOf<String, Int>()) }
    var alwaysAllowedApps by remember { mutableStateOf(listOf<String>()) }
    var bedtimeSchedule by remember { mutableStateOf(FirestoreManager.BedtimeSchedule()) }
    var focusSchedule by remember { mutableStateOf(FirestoreManager.FocusSchedule()) }
    var isRemoteLocked by remember { mutableStateOf(false) }
    var isForceSafeSearchEnabled by remember { mutableStateOf(false) }
    var isLiveStreamingActive by remember { mutableStateOf(false) }
    var liveScreenFrame by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var audioSnippet by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var isAudioPlaying by remember { mutableStateOf(false) }
    var deviceHealth by remember { mutableStateOf<FirestoreManager.DeviceHealth?>(null) }
    var maxSpeedLimitKmH by remember { mutableStateOf(80) }
    var choresList by remember { mutableStateOf(listOf<FirestoreManager.ChoreTask>()) }
    var newChoreTitle by remember { mutableStateOf("") }
    var newChoreBonusMins by remember { mutableStateOf(15) }
    var wellbeingStreak by remember { mutableStateOf(FirestoreManager.WellbeingStreak()) }
    var smsLogs by remember { mutableStateOf(listOf<FirestoreManager.SmsLogEntry>()) }
    var callLogs by remember { mutableStateOf(listOf<FirestoreManager.CallLogEntry>()) }
    var bullyingSensitivity by remember { mutableStateOf("BALANCED") }
    var bullyingAlertsList by remember { mutableStateOf(listOf<FirestoreManager.BullyingAlert>()) }
    var userSubscription by remember { mutableStateOf(FirestoreManager.UserSubscription()) }
    var connectedDevices by remember { mutableStateOf(listOf<FirestoreManager.ChildDeviceInfo>()) }
    var appInstallAlerts by remember { mutableStateOf(listOf<FirestoreManager.AppInstallAlert>()) }
    var timeExtensionRequests by remember { mutableStateOf(listOf<TimeExtensionService.ExtensionRequest>()) }
    var safeZonesList by remember { mutableStateOf(listOf<SafeZoneDataService.SafeZone>()) }
    var geofenceEventsList by remember { mutableStateOf(listOf<SafeZoneDataService.GeofenceTransitionEvent>()) }
    var webCategoryPolicy by remember { mutableStateOf(FirestoreManager.WebCategoryPolicy()) }
    var extensionAutoApprovePolicy by remember { mutableStateOf(TimeExtensionService.ExtensionAutoApprovePolicy()) }
    var familyMessages by remember { mutableStateOf(listOf<FirestoreManager.FamilyMessage>()) }
    var showChatSheet by remember { mutableStateOf(false) }
    var lastSeenChildMsgTime by remember { mutableLongStateOf(0L) }
    var sosStatus by remember { mutableStateOf(FirestoreManager.SosStatus()) }
    var quickFocusPreset by remember { mutableStateOf(FirestoreManager.QuickFocusPreset()) }
    var selectedDeviceId by remember { mutableStateOf<String?>(null) }
    val activeChildDevice = remember(connectedDevices, selectedDeviceId) {
        connectedDevices.find { it.deviceId == selectedDeviceId } ?: connectedDevices.firstOrNull()
    }
    var selectedRangeDays by remember { mutableStateOf(7) }
    var rangeUsageStats by remember { mutableStateOf(FirestoreManager.RangeUsageStats()) }

    var newWebsiteInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }

    var appToSetLimitFor by remember { mutableStateOf<AppInfo?>(null) }
    var limitSliderValue by remember { mutableStateOf(30f) }
    var showParentMenuSheet by remember { mutableStateOf(false) }

    LaunchedEffect(openChatSignal) {
        if (openChatSignal > 0) {
            showChatSheet = true
        }
    }

    val unreadChildMessagesCount = remember(familyMessages, lastSeenChildMsgTime) {
        familyMessages.count {
            it.senderRole.equals("CHILD", ignoreCase = true) && it.timestamp > lastSeenChildMsgTime
        }
    }

    LaunchedEffect(showChatSheet, familyMessages) {
        if (showChatSheet) {
            val maxChildTs = familyMessages
                .filter { it.senderRole.equals("CHILD", ignoreCase = true) }
                .maxOfOrNull { it.timestamp } ?: 0L
            if (maxChildTs > lastSeenChildMsgTime) {
                lastSeenChildMsgTime = maxChildTs
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        PrefsManager.setNotificationPermissionAsked(context, true)
        if (isGranted) Log.d("ParentDashboard", "Notification permission granted.")
    }

    LaunchedEffect(email) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                scope.launch { firestoreManager.updateParentFcmToken(email, task.result) }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!isGranted && !PrefsManager.hasAskedNotificationPermission(context)) {
                PrefsManager.setNotificationPermissionAsked(context, true)
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        launch { firestoreManager.getBlockedAppsFlow(email).collect { blockedApps = it } }
        launch { firestoreManager.getInstalledAppsFlow(email).collect { installedApps = it } }
        launch { firestoreManager.getUsageStatsFlow(email).collect { usageStats = it } }
        launch { firestoreManager.getBlockedWebsitesFlow(email).collect { blockedWebsites = it } }
        launch { firestoreManager.getDailyLimitFlow(email).collect { dailyLimitMinutes = it } }
        launch { firestoreManager.getAppTimeLimitsFlow(email).collect { appTimeLimits = it } }
        launch { firestoreManager.getCategoryTimeLimitsFlow(email).collect { categoryTimeLimits = it } }
        launch { firestoreManager.getAlwaysAllowedAppsFlow(email).collect { alwaysAllowedApps = it } }
        launch { firestoreManager.getBedtimeScheduleFlow(email).collect { if (it != null) bedtimeSchedule = it } }
        launch { firestoreManager.getFocusScheduleFlow(email).collect { if (it != null) focusSchedule = it } }
        launch { firestoreManager.getSmsLogsFlow(email).collect { smsLogs = it } }
        launch { firestoreManager.getCallLogsFlow(email).collect { callLogs = it } }
        launch { firestoreManager.getRemoteLockStatusFlow(email).collect { isRemoteLocked = it } }
        launch { firestoreManager.getForceSafeSearchFlow(email).collect { isForceSafeSearchEnabled = it } }
        launch { firestoreManager.getLiveStreamStatusFlow(email).collect { isLiveStreamingActive = it } }
        launch { firestoreManager.getLiveStreamFrameFlow(email).collect { liveScreenFrame = it } }
        launch { firestoreManager.getAudioSnippetFlow(email).collect { audioSnippet = it } }
        launch { firestoreManager.getDeviceHealthFlow(email).collect { deviceHealth = it } }
        launch { firestoreManager.getMaxSpeedLimitFlow(email).collect { maxSpeedLimitKmH = it } }
        launch { firestoreManager.getChoreTasksFlow(email).collect { choresList = it } }
        launch { firestoreManager.getWellbeingStreakFlow(email).collect { wellbeingStreak = it } }
        launch { firestoreManager.getBullyingSensitivityFlow(email).collect { bullyingSensitivity = it } }
        launch {
            var hydratedBullying = false
            val seenAlertKeys = mutableSetOf<String>()
            firestoreManager.getBullyingAlertsFlow(email).collect { alerts ->
                bullyingAlertsList = alerts
                if (!hydratedBullying) {
                    alerts.forEach { seenAlertKeys.add("${it.timestamp}_${it.sender}_${it.category}") }
                    hydratedBullying = true
                } else {
                    alerts.forEach { alert ->
                        val key = "${alert.timestamp}_${alert.sender}_${alert.category}"
                        if (seenAlertKeys.add(key)) {
                            GuardianNotificationHelper.showCriticalAlertNotification(
                                context = context,
                                notificationId = ("bully_$key").hashCode(),
                                title = "Safety Alert: ${alert.category}",
                                body = "${alert.sender}: ${alert.messageSnippet}",
                                targetScreen = "parent_dashboard"
                            )
                        }
                    }
                }
            }
        }
        launch { firestoreManager.getSubscriptionStatusFlow(email).collect { userSubscription = it } }
        launch { firestoreManager.getConnectedDevicesFlow(email).collect { connectedDevices = it } }
        launch { firestoreManager.getParentPinFlow(email).collect { pin -> if (pin != null) pinInput = pin } }
        launch {
            firestoreManager.getActivePairingCodeFlow(email).collect { codeInfo ->
                if (codeInfo != null) {
                    activePairingCode = codeInfo
                    PrefsManager.saveParentPairingCode(context, email, codeInfo.code)
                } else {
                    val local = PrefsManager.getParentPairingCode(context, email)
                    if (!local.isNullOrBlank()) {
                        activePairingCode = FirestoreManager.PairingCodeInfo(code = local, parentEmail = email, expiresAt = 0L)
                    }
                }
            }
        }
        launch {
            var hydratedAppAlerts = false
            val seenAppAlertIds = mutableSetOf<String>()
            firestoreManager.getAppInstallAlertsFlow(email).collect { alerts ->
                appInstallAlerts = alerts
                if (!hydratedAppAlerts) {
                    alerts.forEach { seenAppAlertIds.add(it.id) }
                    hydratedAppAlerts = true
                } else {
                    alerts.filter {
                        it.actionTaken == "PENDING" && it.isInstall && !seenAppAlertIds.contains(it.id)
                    }.forEach { alert ->
                        seenAppAlertIds.add(alert.id)
                        GuardianNotificationHelper.showFamilyUpdateNotification(
                            context = context,
                            notificationId = ("app_${alert.id}").hashCode(),
                            title = "New App Installed: ${alert.appName}",
                            body = "Tap to allow or block ${alert.appName} on your child's device.",
                            targetScreen = "parent_dashboard"
                        )
                    }
                }
            }
        }
        launch { firestoreManager.getTimeExtensionRequestsFlow(email).collect { timeExtensionRequests = it } }
        launch { firestoreManager.getSafeZonesFlow(email).collect { safeZonesList = it } }
        launch {
            var hydratedGeo = false
            val seenGeoIds = mutableSetOf<String>()
            firestoreManager.getGeofenceEventsFlow(email).collect { events ->
                geofenceEventsList = events
                if (!hydratedGeo) {
                    events.forEach { seenGeoIds.add(it.id) }
                    hydratedGeo = true
                } else {
                    events.filter { !seenGeoIds.contains(it.id) }.forEach { evt ->
                        seenGeoIds.add(evt.id)
                        GuardianNotificationHelper.showFamilyUpdateNotification(
                            context = context,
                            notificationId = ("geo_${evt.id}").hashCode(),
                            title = "Safe Zone Update: ${evt.zoneName}",
                            body = "Child ${evt.transitionType.lowercase()} ${evt.zoneName}.",
                            targetScreen = "parent_dashboard"
                        )
                    }
                }
            }
        }
        launch { firestoreManager.getWebCategoryPolicyFlow(email).collect { webCategoryPolicy = it } }
        launch { firestoreManager.getExtensionAutoApprovePolicyFlow(email).collect { extensionAutoApprovePolicy = it } }
        launch {
            var hydratedMessages = false
            val seenMsgIds = mutableSetOf<String>()
            firestoreManager.getFamilyMessagesFlow(email).collect { messages ->
                familyMessages = messages
                if (!hydratedMessages) {
                    messages.forEach { seenMsgIds.add(it.id) }
                    lastSeenChildMsgTime = messages
                        .filter { it.senderRole.equals("CHILD", ignoreCase = true) }
                        .maxOfOrNull { it.timestamp } ?: 0L
                    hydratedMessages = true
                } else {
                    messages.filter {
                        it.senderRole.equals("CHILD", ignoreCase = true) && !seenMsgIds.contains(it.id)
                    }.forEach { msg ->
                        seenMsgIds.add(msg.id)
                        val title = if (msg.isUrgent) "Urgent Child Alert" else "Message from ${msg.senderName.ifBlank { "Child" }}"
                        if (msg.isUrgent) {
                            GuardianNotificationHelper.showCriticalAlertNotification(
                                context = context,
                                notificationId = ("pmsg_${msg.id}").hashCode(),
                                title = title,
                                body = msg.text,
                                targetScreen = "parent_dashboard"
                            )
                        } else {
                            GuardianNotificationHelper.showFamilyUpdateNotification(
                                context = context,
                                notificationId = ("pmsg_${msg.id}").hashCode(),
                                title = title,
                                body = msg.text,
                                targetScreen = "parent_dashboard",
                                openChat = true
                            )
                        }
                    }
                }
            }
        }
        launch {
            var hydratedExtensions = false
            val seenExtIds = mutableSetOf<String>()
            firestoreManager.getRecentTimeExtensionRequestsFlow(email).collect { requests ->
                // Reconcile any child-side AUTO_APPROVED requests that still need limit update persisted
                requests.filter {
                    it.status == TimeExtensionService.STATUS_AUTO_APPROVED && !it.appliedToLimit
                }.forEach { req ->
                    firestoreManager.applyExtensionLimitIncrease(email, req)
                }

                if (!hydratedExtensions) {
                    requests.forEach { seenExtIds.add("${it.id}:${it.status}") }
                    hydratedExtensions = true
                } else {
                    requests.forEach { req ->
                        val key = "${req.id}:${req.status}"
                        if (!seenExtIds.contains(key)) {
                            seenExtIds.add(key)
                            when (req.status) {
                                TimeExtensionService.STATUS_PENDING -> {
                                    GuardianNotificationHelper.showFamilyUpdateNotification(
                                        context = context,
                                        notificationId = ("pext_${req.id}").hashCode(),
                                        title = "Time Extension Requested (+${req.requestedMinutes}m)",
                                        body = "${req.targetDisplayLabel()}: \"${req.reason}\"",
                                        targetScreen = "parent_dashboard"
                                    )
                                }
                                TimeExtensionService.STATUS_AUTO_APPROVED -> {
                                    GuardianNotificationHelper.showFamilyUpdateNotification(
                                        context = context,
                                        notificationId = ("pext_${req.id}").hashCode(),
                                        title = "Auto-Approved +${req.requestedMinutes}m",
                                        body = "${req.targetDisplayLabel()} • Reason: \"${req.reason}\"",
                                        targetScreen = "parent_dashboard"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        launch {
            var lastSosTs = 0L
            var hydratedSos = false
            firestoreManager.getSosStatusFlow(email).collect { status ->
                sosStatus = status
                if (!hydratedSos) {
                    lastSosTs = status.timestamp
                    hydratedSos = true
                } else if (status.isActive && status.timestamp > lastSosTs) {
                    lastSosTs = status.timestamp
                    GuardianNotificationHelper.showCriticalAlertNotification(
                        context = context,
                        notificationId = 91100,
                        title = "EMERGENCY SOS TRIGGERED",
                        body = "Your child sent an emergency SOS alert. Tap to inspect location.",
                        targetScreen = "parent_dashboard"
                    )
                }
            }
        }
        launch { firestoreManager.getQuickFocusPresetFlow(email).collect { quickFocusPreset = it } }
    }

    LaunchedEffect(email, selectedRangeDays) {
        launch {
            firestoreManager.getUsageStatsForRangeFlow(email, selectedRangeDays).collect { rangeStats ->
                rangeUsageStats = rangeStats
            }
        }
    }

    val isPro = userSubscription.isProActive()
    val generateAndCachePairingCode: (Boolean, Boolean) -> Unit = { showToast, forceRegenerate ->
        scope.launch {
            val code = firestoreManager.generatePairingCode(email, forceRegenerate = forceRegenerate)
            if (code != null) {
                activePairingCode = FirestoreManager.PairingCodeInfo(
                    code = code,
                    parentEmail = email,
                    expiresAt = 0L
                )
                PrefsManager.saveParentPairingCode(context, email, code)
                if (showToast) {
                    android.widget.Toast.makeText(context, "Pairing code: $code", android.widget.Toast.LENGTH_SHORT).show()
                }
            } else if (showToast) {
                android.widget.Toast.makeText(context, "Failed to generate pairing code.", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = tokens.glassTintColor.copy(alpha = tokens.glassTintAlpha),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(tokens.accentGradient)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(modifier = Modifier.weight(1f)) {
                        DeviceSelectorDropdown(
                            devices = connectedDevices,
                            selectedDeviceId = activeChildDevice?.deviceId,
                            onSelectDevice = { selectedDeviceId = it },
                            onPairNewDevice = {
                                selectedTab = 0
                                overviewRequestedSubTab = 1
                                generateAndCachePairingCode(false, false)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    if (activeChildDevice != null) {
                        StatusPillBadge(
                            text = if (activeChildDevice.isOnline()) "Live" else "Away",
                            containerColor = if (activeChildDevice.isOnline()) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (activeChildDevice.isOnline()) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            leadingDotColor = if (activeChildDevice.isOnline()) BrandEmerald else MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    IconButton(
                        onClick = { showChatSheet = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadChildMessagesCount > 0) {
                                    Badge {
                                        Text("$unreadChildMessagesCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = "Family Chat",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenThemePicker,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Theme",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { showParentMenuSheet = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Preferences",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(32.dp),
                            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        ),
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (tokens.isDark) 0.88f else 0.96f),
                    border = BorderStroke(
                        1.2.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (tokens.isDark) 0.60f else 0.90f),
                                tokens.glassBorderColor.copy(alpha = 0.35f),
                                Color.Transparent
                            )
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val navItems = listOf(
                            Triple(0, Icons.Rounded.Dashboard, "Home"),
                            Triple(1, Icons.Rounded.Security, "Rules"),
                            Triple(2, Icons.Rounded.LocationOn, "Safety"),
                            Triple(3, Icons.Rounded.Videocam, "Monitor"),
                            Triple(4, Icons.Rounded.Insights, "Insights")
                        )

                        navItems.forEach { (index, icon, label) ->
                            val isSelected = selectedTab == index
                            val iconColor by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "iconColor"
                            )
                            val pillBg by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent,
                                label = "pillBg"
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedTab = index }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .height(28.dp)
                                        .width(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(pillBg)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = iconColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.5.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        AmbientMeshCanvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // High-Visibility Persistent Red Emergency SOS Banner across all tabs
                AnimatedVisibility(
                    visible = sosStatus.isActive,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Surface(
                        color = BrandRose,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Emergency,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "EMERGENCY SOS TRIGGERED",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(sosStatus.timestamp))
                                    Text(
                                        text = "Distress signal sent at $timeStr",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (sosStatus.lat != 0.0 || sosStatus.lng != 0.0) {
                                    CompactActionButton(
                                        text = "View Map",
                                        icon = Icons.Rounded.Map,
                                        containerColor = Color.White,
                                        contentColor = BrandRose,
                                        onClick = {
                                            val uri = android.net.Uri.parse("geo:${sosStatus.lat},${sosStatus.lng}?q=${sosStatus.lat},${sosStatus.lng}(Child+SOS)")
                                            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                            context.startActivity(mapIntent)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                CompactActionButton(
                                    text = "Resolve SOS",
                                    containerColor = Color.Black.copy(alpha = 0.35f),
                                    contentColor = Color.White,
                                    onClick = { scope.launch { firestoreManager.resolveSosAlert(email) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (selectedTab) {
                        0 -> OverviewTab(
                            email = email,
                            isPro = isPro,
                            isRemoteLocked = isRemoteLocked,
                            deviceHealth = deviceHealth,
                            usageStats = usageStats,
                            dailyLimitMinutes = dailyLimitMinutes,
                            installedApps = installedApps,
                            connectedDevices = connectedDevices,
                            selectedDeviceId = activeChildDevice?.deviceId,
                            onSelectDevice = { selectedDeviceId = it },
                            appInstallAlerts = appInstallAlerts,
                            onReviewAppInstall = { alertId, pkg, shouldBlock ->
                                scope.launch {
                                    firestoreManager.reviewAppInstall(email, alertId, pkg, shouldBlock)
                                    val statusMsg = if (shouldBlock) "App blocked on child device!" else "App allowed."
                                    android.widget.Toast.makeText(context, statusMsg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            timeExtensionRequests = timeExtensionRequests,
                            onReviewTimeExtension = { reqId, mins, isApproved ->
                                val matchedReq = timeExtensionRequests.find { it.id == reqId }
                                scope.launch {
                                    firestoreManager.reviewTimeExtension(email, reqId, mins, isApproved, matchedReq)
                                    val statusMsg = if (isApproved) "+$mins minutes granted!" else "Request denied."
                                    android.widget.Toast.makeText(context, statusMsg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            latestChildMessage = familyMessages.lastOrNull { it.senderRole.equals("CHILD", ignoreCase = true) },
                            unreadChildMessagesCount = unreadChildMessagesCount,
                            onOpenChat = { showChatSheet = true },
                            activePairingCode = activePairingCode,
                            isEmailVerified = isEmailVerified,
                            onGeneratePairingCode = { generateAndCachePairingCode(true, true) },
                            onSendVerificationEmail = onSendVerificationEmail,
                            onRefreshVerificationStatus = onRefreshVerificationStatus,
                            onRenameDevice = { devId, newName ->
                                scope.launch { firestoreManager.updateDeviceNickname(email, devId, newName) }
                            },
                            onUnlinkDevice = { devId ->
                                scope.launch { firestoreManager.unlinkDevice(email, devId) }
                            },
                            onRevokeDeviceAdmin = { devId ->
                                scope.launch {
                                    firestoreManager.sendDeviceCommand(email, devId, "REVOKE_ADMIN")
                                    android.widget.Toast.makeText(context, "Command sent to revoke Device Admin on child phone", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            quickFocusPreset = quickFocusPreset,
                            onStartQuickFocusPreset = { name, mins ->
                                scope.launch { firestoreManager.startQuickFocusPreset(email, name, mins) }
                            },
                            onStopQuickFocusPreset = {
                                scope.launch { firestoreManager.stopQuickFocusPreset(email) }
                            },
                            onDailyLimitChanged = { newLimit ->
                                dailyLimitMinutes = newLimit
                                scope.launch { firestoreManager.updateDailyLimit(email, newLimit) }
                            },
                            onRemoteLockChanged = { checked ->
                                if (isPro) {
                                    scope.launch { firestoreManager.updateRemoteLockStatus(email, checked) }
                                } else {
                                    proModalFeature = "Instant Remote Lock"
                                }
                            },
                            onRequestPro = { proModalFeature = "Family Guard Pro" },
                            requestedSubTab = overviewRequestedSubTab,
                            onSubTabConsumed = { overviewRequestedSubTab = null }
                        )
                        1 -> RulesTab(
                            email = email,
                            installedApps = installedApps,
                            blockedApps = blockedApps,
                            categoryTimeLimits = categoryTimeLimits,
                            alwaysAllowedApps = alwaysAllowedApps,
                            blockedWebsites = blockedWebsites,
                            isForceSafeSearchEnabled = isForceSafeSearchEnabled,
                            bedtimeSchedule = bedtimeSchedule,
                            focusSchedule = focusSchedule,
                            appTimeLimits = appTimeLimits,
                            usageStats = usageStats,
                            newWebsiteInput = newWebsiteInput,
                            onNewWebsiteChanged = { newWebsiteInput = it },
                            webCategoryPolicy = webCategoryPolicy,
                            onWebCategoryPolicyChange = { updated ->
                                webCategoryPolicy = updated
                                scope.launch { firestoreManager.updateWebCategoryPolicy(email, updated) }
                            },
                            extensionAutoApprovePolicy = extensionAutoApprovePolicy,
                            onExtensionAutoApprovePolicyChange = { updated ->
                                extensionAutoApprovePolicy = updated
                                scope.launch { firestoreManager.updateExtensionAutoApprovePolicy(email, updated) }
                            },
                            onSetLimitClick = { app ->
                                limitSliderValue = (appTimeLimits[app.packageName] ?: 30).toFloat()
                                appToSetLimitFor = app
                            },
                            firestoreManager = firestoreManager,
                            scope = scope
                        )
                        2 -> SafetyTab(
                            email = email,
                            maxSpeedLimitKmH = maxSpeedLimitKmH,
                            safeZones = safeZonesList,
                            geofenceEvents = geofenceEventsList,
                            onAddSafeZone = { zone ->
                                scope.launch { firestoreManager.saveSafeZone(email, zone) }
                            },
                            onDeleteSafeZone = { zoneId ->
                                scope.launch { firestoreManager.deleteSafeZone(email, zoneId) }
                            },
                            onNavigateToLocation = onNavigateToLocation,
                            firestoreManager = firestoreManager,
                            scope = scope
                        )
                        3 -> SurveillanceTab(
                            isPro = isPro,
                            email = email,
                            isLiveStreamingActive = isLiveStreamingActive,
                            liveScreenFrame = liveScreenFrame,
                            audioSnippet = audioSnippet,
                            isAudioPlaying = isAudioPlaying,
                            onAudioPlayChanged = { isAudioPlaying = it },
                            smsLogs = smsLogs,
                            callLogs = callLogs,
                            bullyingSensitivity = bullyingSensitivity,
                            bullyingAlertsList = bullyingAlertsList,
                            onRequestPro = { feature -> proModalFeature = feature },
                            firestoreManager = firestoreManager,
                            scope = scope
                        )
                        4 -> AnalyticsTab(
                            isPro = isPro,
                            email = email,
                            pinInput = pinInput,
                            onPinInputChanged = { pinInput = it },
                            selectedRangeDays = selectedRangeDays,
                            onRangeDaysSelected = { selectedRangeDays = it },
                            rangeUsageStats = rangeUsageStats,
                            choresList = choresList,
                            newChoreTitle = newChoreTitle,
                            onChoreTitleChanged = { newChoreTitle = it },
                            newChoreBonusMins = newChoreBonusMins,
                            onChoreBonusMinsChanged = { newChoreBonusMins = it },
                            wellbeingStreak = wellbeingStreak,
                            dailyLimitMinutes = dailyLimitMinutes,
                            usageStats = usageStats,
                            installedApps = installedApps,
                            onRequestPro = { feature -> proModalFeature = feature },
                            firestoreManager = firestoreManager,
                            scope = scope,
                            onSignOut = onSignOut,
                            onNavigateBack = onNavigateBack
                        )
                    }
                }
            }
        }
    }

    // Pro Upgrade Modal
    if (proModalFeature != null) {
        val activity = context as? android.app.Activity
        ProUpgradeModal(
            featureTitle = proModalFeature!!,
            statusNotice = billingStatusMessage,
            onDismiss = { proModalFeature = null },
            onUpgradeMonthly = {
                if (activity != null) {
                    val launched = billingManager.launchPurchaseFlow(activity, BillingManager.PRODUCT_PRO_MONTHLY)
                    if (!launched) {
                        scope.launch {
                            firestoreManager.upgradeToPro(email)
                            proModalFeature = null
                        }
                    }
                } else {
                    scope.launch {
                        firestoreManager.upgradeToPro(email)
                        proModalFeature = null
                    }
                }
            },
            onUpgradeAnnual = {
                if (activity != null) {
                    val launched = billingManager.launchPurchaseFlow(activity, BillingManager.PRODUCT_PRO_ANNUAL)
                    if (!launched) {
                        scope.launch {
                            firestoreManager.upgradeToPro(email)
                            proModalFeature = null
                        }
                    }
                } else {
                    scope.launch {
                        firestoreManager.upgradeToPro(email)
                        proModalFeature = null
                    }
                }
            }
        )
    }

    // App Limit Dialog
    if (appToSetLimitFor != null) {
        val app = appToSetLimitFor!!
        AlertDialog(
            onDismissRequest = { appToSetLimitFor = null },
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Limit: ${app.name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Set maximum daily usage time",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            text = {
                PremiumTimeAllowanceControl(
                    minutes = limitSliderValue.toInt(),
                    onMinutesChanged = { limitSliderValue = it.toFloat() },
                    minMinutes = 15,
                    maxMinutes = 240,
                    presets = listOf(15, 30, 45, 60, 90, 120)
                )
            },
            confirmButton = {
                CompactActionButton(
                    text = "Save Limit",
                    onClick = {
                        val updatedLimits = appTimeLimits.toMutableMap()
                        updatedLimits[app.packageName] = limitSliderValue.toInt()
                        scope.launch {
                            firestoreManager.updateAppTimeLimits(email, updatedLimits)
                            appToSetLimitFor = null
                        }
                    }
                )
            },
            dismissButton = {
                CompactOutlinedButton(
                    text = "Cancel",
                    onClick = { appToSetLimitFor = null }
                )
            }
        )
    }

    // Unified Parent Preferences & Command Sheet
    if (showParentMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showParentMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(Icons.Rounded.DashboardCustomize, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Parent Preferences",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { showParentMenuSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Appearance, Language & Region row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f, fill = false)) {
                            ThemeSelectorPill(
                                currentTheme = currentTheme,
                                onClick = {
                                    showParentMenuSheet = false
                                    onOpenThemePicker()
                                }
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CountryBadge(countryInfo = countryInfo)
                            Spacer(modifier = Modifier.width(6.dp))
                            LanguageSelectorDropdown()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Device Management Card
                if (activeChildDevice != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (activeChildDevice.isOnline()) BrandEmerald else MaterialTheme.colorScheme.outline)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = activeChildDevice.deviceName.ifBlank { "Child Device" },
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusPillBadge(
                                    text = if (activeChildDevice.isOnline()) "Online" else "Away",
                                    containerColor = if (activeChildDevice.isOnline()) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (activeChildDevice.isOnline()) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CompactOutlinedButton(
                                    text = "Release",
                                    icon = Icons.Rounded.LinkOff,
                                    contentColor = BrandRose,
                                    borderColor = BrandRose.copy(alpha = 0.5f),
                                    onClick = {
                                        showParentMenuSheet = false
                                        scope.launch {
                                            firestoreManager.unlinkDevice(email, activeChildDevice.deviceId)
                                            android.widget.Toast.makeText(context, "Device released from supervision.", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                CompactActionButton(
                                    text = "Pair New",
                                    icon = Icons.Rounded.AddLink,
                                    onClick = {
                                        showParentMenuSheet = false
                                        selectedTab = 0
                                        overviewRequestedSubTab = 1
                                        generateAndCachePairingCode(false, false)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Text("QUICK CONTROLS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Instant Device Lock", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Remotely freeze child screens immediately", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Switch(
                                checked = isRemoteLocked,
                                onCheckedChange = { checked ->
                                    scope.launch { firestoreManager.updateRemoteLockStatus(email, checked) }
                                }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Force SafeSearch", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Enforce strict adult content filtering", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Switch(
                                checked = isForceSafeSearchEnabled,
                                onCheckedChange = { checked ->
                                    scope.launch { firestoreManager.updateForceSafeSearch(email, checked) }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                CompactOutlinedButton(
                    text = "Sign Out",
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    contentColor = MaterialTheme.colorScheme.error,
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
                    onClick = {
                        showParentMenuSheet = false
                        onSignOut()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showChatSheet) {
        ModalBottomSheet(
            onDismissRequest = { showChatSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Parent & Child Chat",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { showChatSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                FamilyChatPanel(
                    messages = familyMessages,
                    viewerRole = "PARENT",
                    quickChips = listOf(
                        "On my way",
                        "Finish homework first",
                        "Granted extra time",
                        "Call me when free"
                    ),
                    onSendMessage = { text, isUrgent ->
                        scope.launch {
                            firestoreManager.sendFamilyMessage(
                                familyId = email,
                                senderRole = "PARENT",
                                senderName = "Parent",
                                text = text,
                                isUrgent = isUrgent
                            )
                        }
                    }
                )
            }
        }
    }
}
