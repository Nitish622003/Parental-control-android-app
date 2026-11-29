package com.example.myapplication

import android.Manifest
import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.EqualHeightMetricRow
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.KeyValueInfoRow
import com.example.myapplication.ui.components.MetricStatTile
import com.example.myapplication.ui.components.OptionPillRow
import com.example.myapplication.ui.components.SegmentedTabBar
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildSetupScreen(
    onNavigateBack: () -> Unit,
    currentTheme: String = AppThemes.SYSTEM,
    currentFps: Int = 30,
    onThemeChanged: (String) -> Unit = {},
    onFpsChanged: (Int) -> Unit = {},
    initialActiveTab: Int = 0
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tokens = LocalGlassTokens.current

    var hasUsageStatsPermission by remember { mutableStateOf(checkUsageStatsPermission(context)) }
    var hasOverlayPermission by remember { mutableStateOf(checkOverlayPermission(context)) }
    var hasDeviceAdmin by remember { mutableStateOf(checkDeviceAdmin(context)) }
    var hasLocationPermission by remember { mutableStateOf(checkLocationPermission(context)) }
    var hasBackgroundLocationPermission by remember { mutableStateOf(checkBackgroundLocationPermission(context)) }
    var hasTelephonyPermissions by remember { mutableStateOf(checkTelephonyPermissions(context)) }
    var hasMicrophonePermission by remember { mutableStateOf(checkMicrophonePermission(context)) }
    var hasContactsPermission by remember { mutableStateOf(checkContactsPermission(context)) }
    var isBatteryOptIgnored by remember { mutableStateOf(BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasUsageStatsPermission = checkUsageStatsPermission(context)
                hasOverlayPermission = checkOverlayPermission(context)
                hasDeviceAdmin = checkDeviceAdmin(context)
                hasLocationPermission = checkLocationPermission(context)
                hasBackgroundLocationPermission = checkBackgroundLocationPermission(context)
                hasTelephonyPermissions = checkTelephonyPermissions(context)
                hasMicrophonePermission = checkMicrophonePermission(context)
                hasContactsPermission = checkContactsPermission(context)
                isBatteryOptIgnored = BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val backgroundLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasBackgroundLocationPermission = isGranted
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) ||
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false)
        if (hasLocationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasBackgroundLocationPermission) {
            backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
    }

    val telephonyLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasTelephonyPermissions = permissions.getOrDefault(Manifest.permission.READ_CALL_LOG, false) &&
            permissions.getOrDefault(Manifest.permission.RECEIVE_SMS, false)
    }

    val microphoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicrophonePermission = isGranted
    }

    val contactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasContactsPermission = isGranted
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        PrefsManager.setNotificationPermissionAsked(context, true)
    }

    var familyId by remember { mutableStateOf(PrefsManager.getFamilyId(context) ?: "") }
    val deviceId = remember { PrefsManager.getOrCreateDeviceId(context) }

    LaunchedEffect(familyId) {
        if (familyId.isNotBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!isGranted && !PrefsManager.hasAskedNotificationPermission(context)) {
                PrefsManager.setNotificationPermissionAsked(context, true)
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val countryInfo = remember { CountryDetector.detectCountry(context) }
    var pairingCodeInput by remember { mutableStateOf("") }
    var childNicknameInput by remember { mutableStateOf(DeviceInfoHelper.getDefaultDeviceName()) }
    var isClaimingCode by remember { mutableStateOf(false) }
    var pairingErrorMessage by remember { mutableStateOf<String?>(null) }

    val grantedCount = listOf(
        hasUsageStatsPermission,
        hasOverlayPermission,
        hasDeviceAdmin,
        hasLocationPermission && hasBackgroundLocationPermission,
        hasTelephonyPermissions,
        hasMicrophonePermission,
        hasContactsPermission,
        isBatteryOptIgnored
    ).count { it }

    val firestoreManager = remember { FirestoreManager() }
    val scope = rememberCoroutineScope()
    var isSosSending by remember { mutableStateOf(false) }
    var showExitPinDialog by remember { mutableStateOf(false) }
    var showUnpairedByParentDialog by remember { mutableStateOf(false) }
    var exitPinInput by remember { mutableStateOf("") }
    var exitPinError by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showPreferencesSheet by remember { mutableStateOf(false) }

    var activeChildSubTab by rememberSaveable { mutableIntStateOf(initialActiveTab.coerceIn(0, 3)) }
    var setupSubTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(initialActiveTab) {
        if (initialActiveTab in 0..3) {
            activeChildSubTab = initialActiveTab
        }
    }

    // Listen for remote release/unpair by parent from Parent Dashboard
    LaunchedEffect(familyId) {
        if (familyId.isNotBlank()) {
            firestoreManager.isDeviceLinkedFlow(familyId, deviceId).collect { isLinked ->
                if (!isLinked && familyId.isNotBlank()) {
                    PrefsManager.saveFamilyId(context, "")
                    familyId = ""
                    try {
                        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
                        val comp = ComponentName(context, MyDeviceAdminReceiver::class.java)
                        if (dpm?.isAdminActive(comp) == true) {
                            dpm.removeActiveAdmin(comp)
                        }
                    } catch (e: Exception) {
                        android.util.Log.w("ChildSetupScreen", "Could not remove device admin", e)
                    }
                    showUnpairedByParentDialog = true
                }
            }
        }
    }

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
                                .background(AccentGradient)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChildCare,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (familyId.isNotBlank()) "Child Companion" else "Device Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showPreferencesSheet = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Preferences",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedButton(
                        onClick = {
                            if (familyId.isNotBlank() && PrefsManager.isParentPinSet(context)) {
                                showExitPinDialog = true
                            } else {
                                onNavigateBack()
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .height(34.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exit", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                    }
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
            if (familyId.isNotBlank()) {
                // ==========================================
                // CHILD ACTIVE MODE VIEW (FRAGMENTED 4-TAB HUB)
                // ==========================================
                var dailyLimitMinutes by remember { mutableStateOf(120) }
                var quickFocus by remember { mutableStateOf(FirestoreManager.QuickFocusPreset()) }
                var bedtimeSchedule by remember { mutableStateOf(FirestoreManager.BedtimeSchedule()) }
                var appLimits by remember { mutableStateOf(mapOf<String, Int>()) }
                var categoryLimits by remember { mutableStateOf(mapOf<String, Int>()) }
                var blockedApps by remember { mutableStateOf(listOf<String>()) }
                var installedApps by remember { mutableStateOf(listOf<AppInfo>()) }
                var chores by remember { mutableStateOf(listOf<FirestoreManager.ChoreTask>()) }
                var wellbeingStreak by remember { mutableStateOf(FirestoreManager.WellbeingStreak()) }
                var autoApprovePolicy by remember { mutableStateOf(TimeExtensionService.ExtensionAutoApprovePolicy()) }
                var recentExtensionRequests by remember { mutableStateOf(listOf<TimeExtensionService.ExtensionRequest>()) }
                var familyMessages by remember { mutableStateOf(listOf<FirestoreManager.FamilyMessage>()) }
                var lastSeenParentMsgTime by remember { mutableLongStateOf(0L) }
                var isCheckingInSafe by remember { mutableStateOf(false) }

                LaunchedEffect(familyId) {
                    launch { firestoreManager.getDailyLimitFlow(familyId).collect { dailyLimitMinutes = it } }
                    launch { firestoreManager.getQuickFocusPresetFlow(familyId).collect { quickFocus = it } }
                    launch { firestoreManager.getBedtimeScheduleFlow(familyId).collect { if (it != null) bedtimeSchedule = it } }
                    launch { firestoreManager.getAppTimeLimitsFlow(familyId).collect { appLimits = it } }
                    launch { firestoreManager.getCategoryTimeLimitsFlow(familyId).collect { categoryLimits = it } }
                    launch { firestoreManager.getBlockedAppsFlow(familyId).collect { blockedApps = it } }
                    launch { firestoreManager.getInstalledAppsFlow(familyId).collect { installedApps = it } }
                    launch { firestoreManager.getChoreTasksFlow(familyId).collect { chores = it } }
                    launch { firestoreManager.getWellbeingStreakFlow(familyId).collect { wellbeingStreak = it } }
                    launch { firestoreManager.getExtensionAutoApprovePolicyFlow(familyId).collect { autoApprovePolicy = it } }
                    launch { firestoreManager.getRecentTimeExtensionRequestsFlow(familyId).collect { recentExtensionRequests = it } }
                    launch {
                        var hydrated = false
                        firestoreManager.getFamilyMessagesFlow(familyId).collect { msgs ->
                            familyMessages = msgs
                            if (!hydrated) {
                                lastSeenParentMsgTime = msgs
                                    .filter { it.senderRole.equals("PARENT", ignoreCase = true) }
                                    .maxOfOrNull { it.timestamp } ?: 0L
                                hydrated = true
                            }
                        }
                    }
                }

                LaunchedEffect(activeChildSubTab, familyMessages) {
                    if (activeChildSubTab == 2) {
                        val maxParentTs = familyMessages
                            .filter { it.senderRole.equals("PARENT", ignoreCase = true) }
                            .maxOfOrNull { it.timestamp } ?: 0L
                        if (maxParentTs > lastSeenParentMsgTime) {
                            lastSeenParentMsgTime = maxParentTs
                        }
                    }
                }

                val unreadParentMsgs = remember(familyMessages, lastSeenParentMsgTime) {
                    familyMessages.count {
                        it.senderRole.equals("PARENT", ignoreCase = true) && it.timestamp > lastSeenParentMsgTime
                    }
                }
                val pendingChoresCount = chores.count { !it.isCompletedByChild && !it.isApprovedByParent }
                val startOfDay = remember {
                    java.util.Calendar.getInstance().apply {
                        set(java.util.Calendar.HOUR_OF_DAY, 0)
                        set(java.util.Calendar.MINUTE, 0)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
                val autoApprovedTodayCount = remember(recentExtensionRequests, startOfDay) {
                    recentExtensionRequests.count {
                        it.status == TimeExtensionService.STATUS_AUTO_APPROVED && it.timestamp >= startOfDay
                    }
                }
                val unappliedDailyBonus = remember(recentExtensionRequests, startOfDay) {
                    recentExtensionRequests.filter {
                        it.status == TimeExtensionService.STATUS_AUTO_APPROVED &&
                            !it.appliedToLimit &&
                            it.scope == TimeExtensionService.SCOPE_DAILY_LIMIT &&
                            it.timestamp >= startOfDay
                    }.sumOf { it.requestedMinutes }
                }
                val effectiveDailyLimitMinutes = dailyLimitMinutes + unappliedDailyBonus

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SegmentedTabBar(
                        tabs = listOf("Today", "Ask", "Chat", "Safety"),
                        selectedIndex = activeChildSubTab,
                        onTabSelected = { activeChildSubTab = it },
                        badgeCounts = buildMap {
                            if (pendingChoresCount > 0) put(1, pendingChoresCount)
                            if (unreadParentMsgs > 0) put(2, unreadParentMsgs)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    when (activeChildSubTab) {
                        // ── TAB 0: TODAY ──
                        0 -> {
                            val todayUsedMinutes = remember { DeviceInfoHelper.getTodayScreenTimeMinutes(context) }
                            val remainingMinutes = (effectiveDailyLimitMinutes - todayUsedMinutes).coerceAtLeast(0)
                            val progressFraction = (todayUsedMinutes.toFloat() / effectiveDailyLimitMinutes.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                            val preLimitWarning = remember(todayUsedMinutes, effectiveDailyLimitMinutes) {
                                PolicyEvaluator.evaluatePreLimitWarning(todayUsedMinutes.toLong(), effectiveDailyLimitMinutes)
                            }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                            ) {
                                // Proactive Pre-Alert Banner when nearing or at daily limit
                                if (preLimitWarning.level != PolicyEvaluator.PreLimitWarningLevel.NONE) {
                                    val isCritical = preLimitWarning.level == PolicyEvaluator.PreLimitWarningLevel.CRITICAL_5M ||
                                        preLimitWarning.level == PolicyEvaluator.PreLimitWarningLevel.EXCEEDED
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isCritical) BrandRoseContainer else BrandAmberContainer,
                                            border = BorderStroke(
                                                1.dp,
                                                (if (isCritical) BrandRose else BrandAmber).copy(alpha = 0.45f)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.HourglassTop,
                                                    contentDescription = null,
                                                    tint = if (isCritical) BrandRose else BrandAmber,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = if (preLimitWarning.remainingMinutes == 0) {
                                                            "Daily Screen Limit Reached"
                                                        } else {
                                                            "Only ${preLimitWarning.remainingMinutes}m Left Today"
                                                        },
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (isCritical) BrandOnRoseContainer else BrandOnAmberContainer
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "Need more time? Request an extension with your reason.",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = (if (isCritical) BrandOnRoseContainer else BrandOnAmberContainer).copy(alpha = 0.85f),
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                CompactActionButton(
                                                    text = "Ask Time",
                                                    containerColor = if (isCritical) BrandRose else BrandAmber,
                                                    contentColor = Color.White,
                                                    onClick = { activeChildSubTab = 1 }
                                                )
                                            }
                                        }
                                    }
                                }

                                if (grantedCount < 8) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = BrandAmberContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(22.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${8 - grantedCount} Permissions Pending",
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = BrandOnAmberContainer
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "Grant missing permissions for full protection",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = BrandOnAmberContainer.copy(alpha = 0.85f),
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                CompactActionButton(
                                                    text = "Grant",
                                                    containerColor = BrandAmber,
                                                    contentColor = Color.White,
                                                    onClick = {
                                                        if (!hasUsageStatsPermission) context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                                        else if (!hasOverlayPermission) context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                                                        else if (!hasLocationPermission) locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                                        else if (!hasTelephonyPermissions) telephonyLauncher.launch(arrayOf(Manifest.permission.READ_CALL_LOG, Manifest.permission.RECEIVE_SMS))
                                                        else if (!hasMicrophonePermission) microphoneLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                        else if (!hasContactsPermission) contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                                                        else if (!isBatteryOptIgnored) BatteryOptimizationHelper.requestIgnoreBatteryOptimization(context)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Protected Active Status & SOS Card
                                item {
                                    GuardianCard(cornerRadius = 26.dp, contentPadding = PaddingValues(20.dp)) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(CircleShape)
                                                    .background(SuccessGradient)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.VerifiedUser,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text(
                                                text = "Device Protection Active",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = "Managed by $familyId",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Spacer(modifier = Modifier.height(18.dp))

                                            Button(
                                                onClick = {
                                                    isSosSending = true
                                                    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                                                    try {
                                                        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                                            scope.launch {
                                                                if (location != null) {
                                                                    firestoreManager.sendSosAlert(familyId, location.latitude, location.longitude)
                                                                } else {
                                                                    firestoreManager.sendSosAlert(familyId, 0.0, 0.0)
                                                                }
                                                                isSosSending = false
                                                                android.widget.Toast.makeText(context, "Emergency SOS sent to parent!", android.widget.Toast.LENGTH_LONG).show()
                                                            }
                                                        }.addOnFailureListener {
                                                            scope.launch {
                                                                firestoreManager.sendSosAlert(familyId, 0.0, 0.0)
                                                                isSosSending = false
                                                                android.widget.Toast.makeText(context, "Emergency SOS sent to parent!", android.widget.Toast.LENGTH_LONG).show()
                                                            }
                                                        }
                                                    } catch (_: SecurityException) {
                                                        scope.launch {
                                                            firestoreManager.sendSosAlert(familyId, 0.0, 0.0)
                                                            isSosSending = false
                                                            android.widget.Toast.makeText(context, "Emergency SOS sent to parent!", android.widget.Toast.LENGTH_LONG).show()
                                                        }
                                                    }
                                                },
                                                enabled = !isSosSending,
                                                shape = RoundedCornerShape(16.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = BrandRose,
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(54.dp)
                                            ) {
                                                if (isSosSending) {
                                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                                                } else {
                                                    Icon(Icons.Rounded.Emergency, contentDescription = null, modifier = Modifier.size(22.dp))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("SEND EMERGENCY SOS", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CompactOutlinedButton(
                                                    text = "Call 112",
                                                    icon = Icons.Rounded.Phone,
                                                    contentColor = BrandRose,
                                                    borderColor = BrandRose.copy(alpha = 0.45f),
                                                    onClick = {
                                                        val dialIntent = Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:112"))
                                                        context.startActivity(dialIntent)
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                                CompactOutlinedButton(
                                                    text = if (isCheckingInSafe) "Sending..." else "I'm Safe",
                                                    icon = Icons.Rounded.CheckCircle,
                                                    contentColor = BrandEmerald,
                                                    borderColor = BrandEmerald.copy(alpha = 0.45f),
                                                    enabled = !isCheckingInSafe,
                                                    onClick = {
                                                        isCheckingInSafe = true
                                                        val sender = PrefsManager.getDeviceNickname(context) ?: DeviceInfoHelper.getDefaultDeviceName()
                                                        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                                                        try {
                                                            fusedClient.lastLocation.addOnSuccessListener { loc ->
                                                                scope.launch {
                                                                    val coordSuffix = if (loc != null) {
                                                                        " (GPS: ${String.format(java.util.Locale.US, "%.4f, %.4f", loc.latitude, loc.longitude)})"
                                                                    } else ""
                                                                    firestoreManager.sendFamilyMessage(
                                                                        familyId = familyId,
                                                                        senderRole = "CHILD",
                                                                        senderName = sender,
                                                                        text = "Checked in safe!$coordSuffix",
                                                                        category = "CHECK_IN"
                                                                    )
                                                                    isCheckingInSafe = false
                                                                    android.widget.Toast.makeText(context, "Safe check-in sent to parent!", android.widget.Toast.LENGTH_SHORT).show()
                                                                }
                                                            }.addOnFailureListener {
                                                                scope.launch {
                                                                    firestoreManager.sendFamilyMessage(
                                                                        familyId = familyId,
                                                                        senderRole = "CHILD",
                                                                        senderName = sender,
                                                                        text = "Checked in safe!",
                                                                        category = "CHECK_IN"
                                                                    )
                                                                    isCheckingInSafe = false
                                                                }
                                                            }
                                                        } catch (_: SecurityException) {
                                                            scope.launch {
                                                                firestoreManager.sendFamilyMessage(
                                                                    familyId = familyId,
                                                                    senderRole = "CHILD",
                                                                    senderName = sender,
                                                                    text = "Checked in safe!",
                                                                    category = "CHECK_IN"
                                                                )
                                                                isCheckingInSafe = false
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Screen Time Remaining Card
                                item {
                                    GuardianCard {
                                        GuardianSectionHeader(
                                            title = "My Screen Time Today",
                                            icon = Icons.Rounded.HourglassBottom,
                                            trailing = {
                                                StatusPillBadge(
                                                    text = "${remainingMinutes}m left",
                                                    containerColor = if (remainingMinutes > 30) BrandEmeraldContainer else BrandRoseContainer,
                                                    contentColor = if (remainingMinutes > 30) BrandOnEmeraldContainer else BrandOnRoseContainer
                                                )
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        LinearProgressIndicator(
                                            progress = { progressFraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(CircleShape),
                                            color = if (progressFraction >= 1f) BrandRose else MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Used: ${todayUsedMinutes}m", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Daily Limit: ${effectiveDailyLimitMinutes}m", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                // Quick Focus Banner
                                if (quickFocus.isActive && !quickFocus.isExpired()) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = BrandIndigoContainer,
                                            border = BorderStroke(1.dp, BrandIndigo.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(BrandIndigo)
                                                ) {
                                                    Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = quickFocus.name.ifBlank { "Study Focus Mode" },
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = BrandOnIndigoContainer
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "Distracting apps paused for quiet study time",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = BrandOnIndigoContainer.copy(alpha = 0.85f),
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                StatusPillBadge(
                                                    text = "${quickFocus.remainingMinutes()}m left",
                                                    containerColor = BrandIndigo,
                                                    contentColor = Color.White
                                                )
                                            }
                                        }
                                    }
                                }

                                // Bedtime Card
                                if (bedtimeSchedule.isEnabled) {
                                    item {
                                        val startStr = String.format(java.util.Locale.US, "%02d:%02d", bedtimeSchedule.startHour, bedtimeSchedule.startMinute)
                                        val endStr = String.format(java.util.Locale.US, "%02d:%02d", bedtimeSchedule.endHour, bedtimeSchedule.endMinute)
                                        val isCurrentlyBedtime = PolicyEvaluator.isBedtimeActive(bedtimeSchedule)

                                        GuardianCard {
                                            GuardianSectionHeader(
                                                title = "Bedtime Schedule",
                                                subtitle = "$startStr to $endStr daily",
                                                icon = Icons.Rounded.Bedtime,
                                                iconTint = if (isCurrentlyBedtime) BrandRose else MaterialTheme.colorScheme.primary,
                                                iconContainerColor = if (isCurrentlyBedtime) BrandRoseContainer else MaterialTheme.colorScheme.primaryContainer,
                                                trailing = {
                                                    StatusPillBadge(
                                                        text = if (isCurrentlyBedtime) "Active" else "Scheduled",
                                                        containerColor = if (isCurrentlyBedtime) BrandRoseContainer else BrandEmeraldContainer,
                                                        contentColor = if (isCurrentlyBedtime) BrandOnRoseContainer else BrandOnEmeraldContainer
                                                    )
                                                }
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = if (isCurrentlyBedtime) {
                                                    "Device is in sleep mode. Only emergency calls and essential contacts are available."
                                                } else {
                                                    "Phone locks automatically at $startStr for healthy sleep and unlocks at $endStr."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ── TAB 1: REQUESTS (PHONE / APP / SECTION), CHORES & APP LIMITS ──
                        1 -> {
                            var selectedScope by remember { mutableStateOf(TimeExtensionService.SCOPE_DAILY_LIMIT) }
                            var selectedTargetPkg by remember { mutableStateOf("") }
                            var selectedTargetAppName by remember { mutableStateOf("") }
                            var selectedTargetCategory by remember { mutableStateOf("Education") }
                            var selectedMinutes by remember { mutableStateOf(15) }
                            var selectedReason by remember { mutableStateOf("Finishing homework") }
                            var isSendingRequest by remember { mutableStateOf(false) }
                            var submittedRequestResult by remember { mutableStateOf<TimeExtensionService.ExtensionRequest?>(null) }

                            val selectableApps = remember(installedApps, appLimits) {
                                val merged = installedApps.toMutableList()
                                appLimits.keys.forEach { pkg ->
                                    if (merged.none { it.packageName == pkg }) {
                                        val fallbackName = pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
                                        merged.add(AppInfo(fallbackName, pkg, "Other"))
                                    }
                                }
                                merged.take(15)
                            }

                            LaunchedEffect(selectableApps, selectedScope) {
                                if (selectedScope == TimeExtensionService.SCOPE_APP_LIMIT && selectedTargetPkg.isBlank() && selectableApps.isNotEmpty()) {
                                    selectedTargetPkg = selectableApps.first().packageName
                                    selectedTargetAppName = selectableApps.first().name
                                }
                            }

                            val previewRequest = TimeExtensionService.ExtensionRequest(
                                requestedMinutes = selectedMinutes,
                                reason = selectedReason,
                                scope = selectedScope,
                                targetPackage = selectedTargetPkg,
                                targetAppName = selectedTargetAppName,
                                targetCategory = selectedTargetCategory
                            )
                            val autoApprovalPreview = TimeExtensionService.evaluateAutoApproval(
                                request = previewRequest,
                                policy = autoApprovePolicy,
                                autoApprovedCountToday = autoApprovedTodayCount,
                                isBedtimeActive = PolicyEvaluator.isBedtimeActive(bedtimeSchedule)
                            )

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                            ) {
                                // Ask Parents for Extra Time Card (Daily, Specific App, or Section)
                                item {
                                    GuardianCard {
                                        GuardianSectionHeader(
                                            title = "Ask for Extra Time",
                                            subtitle = "Choose phone, a specific app, or a section",
                                            icon = Icons.Rounded.MoreTime
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        OptionPillRow(
                                            options = listOf(
                                                TimeExtensionService.SCOPE_DAILY_LIMIT to "Phone",
                                                TimeExtensionService.SCOPE_APP_LIMIT to "App",
                                                TimeExtensionService.SCOPE_CATEGORY_LIMIT to "Section"
                                            ),
                                            selectedValue = selectedScope,
                                            onSelect = {
                                                selectedScope = it
                                                submittedRequestResult = null
                                            }
                                        )

                                        if (selectedScope == TimeExtensionService.SCOPE_APP_LIMIT) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "Select Application",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            if (selectableApps.isEmpty()) {
                                                Text(
                                                    text = "App list syncing from device. You can still ask for Phone or Section time.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            } else {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    selectableApps.forEach { app ->
                                                        val isSelected = selectedTargetPkg == app.packageName
                                                        Surface(
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                                            border = BorderStroke(
                                                                1.dp,
                                                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                            ),
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .clickable {
                                                                    selectedTargetPkg = app.packageName
                                                                    selectedTargetAppName = app.name
                                                                    submittedRequestResult = null
                                                                }
                                                        ) {
                                                            Text(
                                                                text = app.name,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        } else if (selectedScope == TimeExtensionService.SCOPE_CATEGORY_LIMIT) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "Select Section",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf("Education", "Games", "Entertainment", "Social Media").forEach { cat ->
                                                    val isSelected = selectedTargetCategory == cat
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                                        border = BorderStroke(
                                                            1.dp,
                                                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                        ),
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .clickable {
                                                                selectedTargetCategory = cat
                                                                submittedRequestResult = null
                                                            }
                                                    ) {
                                                        Text(
                                                            text = cat,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        OptionPillRow(
                                            options = listOf(15 to "+15m", 30 to "+30m", 45 to "+45m", 60 to "+60m"),
                                            selectedValue = selectedMinutes,
                                            onSelect = {
                                                selectedMinutes = it
                                                submittedRequestResult = null
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf("Homework", "Study", "School Project", "Family Call").forEach { quickReason ->
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable {
                                                            selectedReason = quickReason
                                                            submittedRequestResult = null
                                                        }
                                                ) {
                                                    Text(
                                                        text = quickReason,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        OutlinedTextField(
                                            value = selectedReason,
                                            onValueChange = {
                                                selectedReason = it
                                                submittedRequestResult = null
                                            },
                                            label = { Text("Reason for Parent") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        if (autoApprovePolicy.isEnabled) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            StatusPillBadge(
                                                text = if (autoApprovalPreview.shouldAutoApprove) {
                                                    "Instant Auto-Approve Eligible"
                                                } else {
                                                    autoApprovalPreview.explanation
                                                },
                                                containerColor = if (autoApprovalPreview.shouldAutoApprove) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = if (autoApprovalPreview.shouldAutoApprove) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                icon = if (autoApprovalPreview.shouldAutoApprove) Icons.Rounded.AutoAwesome else Icons.Rounded.Schedule
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        val lastResult = submittedRequestResult
                                        if (lastResult != null) {
                                            val isAuto = lastResult.status == TimeExtensionService.STATUS_AUTO_APPROVED
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isAuto) BrandEmeraldContainer else MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = if (isAuto) Icons.Rounded.AutoAwesome else Icons.Rounded.CheckCircle,
                                                            contentDescription = null,
                                                            tint = if (isAuto) BrandEmerald else MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = if (isAuto) {
                                                                "Auto-Approved! +${lastResult.requestedMinutes}m added to ${lastResult.targetDisplayLabel()}."
                                                            } else {
                                                                "Request for +${lastResult.requestedMinutes}m (${lastResult.targetDisplayLabel()}) sent to parent!"
                                                            },
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (isAuto) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    CompactOutlinedButton(
                                                        text = "Make Another Request",
                                                        onClick = { submittedRequestResult = null },
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        } else {
                                            val canSubmit = !isSendingRequest &&
                                                familyId.isNotBlank() &&
                                                selectedReason.isNotBlank() &&
                                                (selectedScope != TimeExtensionService.SCOPE_APP_LIMIT || selectedTargetPkg.isNotBlank())
                                            CompactActionButton(
                                                text = if (isSendingRequest) "Sending..." else "Send Request to Parent",
                                                icon = Icons.AutoMirrored.Rounded.Send,
                                                enabled = canSubmit,
                                                onClick = {
                                                    isSendingRequest = true
                                                    scope.launch {
                                                        val devId = PrefsManager.getOrCreateDeviceId(context)
                                                        val devName = PrefsManager.getDeviceNickname(context) ?: DeviceInfoHelper.getDefaultDeviceName()
                                                        val created = firestoreManager.requestTimeExtension(
                                                            familyId = familyId,
                                                            minutes = selectedMinutes,
                                                            reason = selectedReason,
                                                            deviceId = devId,
                                                            deviceName = devName,
                                                            scope = selectedScope,
                                                            targetPackage = selectedTargetPkg,
                                                            targetAppName = selectedTargetAppName,
                                                            targetCategory = selectedTargetCategory,
                                                            isBedtimeActive = PolicyEvaluator.isBedtimeActive(bedtimeSchedule)
                                                        )
                                                        isSendingRequest = false
                                                        submittedRequestResult = created
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }

                                // Recent Requests & Parent Decisions
                                if (recentExtensionRequests.isNotEmpty()) {
                                    item {
                                        GuardianCard {
                                            GuardianSectionHeader(
                                                title = "Recent Extension Decisions",
                                                subtitle = "Live approval status from parent & rules",
                                                icon = Icons.Rounded.History
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                recentExtensionRequests.take(5).forEach { req ->
                                                    val (badgeBg, badgeFg, badgeLabel) = when (req.status) {
                                                        TimeExtensionService.STATUS_AUTO_APPROVED -> Triple(BrandEmeraldContainer, BrandOnEmeraldContainer, "Auto-Approved")
                                                        TimeExtensionService.STATUS_APPROVED -> Triple(BrandEmeraldContainer, BrandOnEmeraldContainer, "Approved")
                                                        TimeExtensionService.STATUS_DENIED -> Triple(BrandRoseContainer, BrandOnRoseContainer, "Declined")
                                                        else -> Triple(BrandAmberContainer, BrandOnAmberContainer, "Pending")
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = "+${req.requestedMinutes}m • ${req.targetDisplayLabel()}",
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Spacer(modifier = Modifier.height(2.dp))
                                                                Text(
                                                                    text = req.reason,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            StatusPillBadge(
                                                                text = badgeLabel,
                                                                containerColor = badgeBg,
                                                                contentColor = badgeFg
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Chores & Rewards
                                if (chores.isNotEmpty()) {
                                    item {
                                        GuardianCard {
                                            GuardianSectionHeader(
                                                title = "My Chores & Bonus Time",
                                                icon = Icons.Rounded.TaskAlt,
                                                iconTint = BrandEmerald,
                                                iconContainerColor = BrandEmeraldContainer
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                chores.forEach { chore ->
                                                    Surface(
                                                        shape = RoundedCornerShape(14.dp),
                                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(12.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(chore.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                                Spacer(modifier = Modifier.height(2.dp))
                                                                Text("+${chore.bonusMinutes}m bonus", style = MaterialTheme.typography.bodySmall, color = BrandEmerald, fontWeight = FontWeight.SemiBold)
                                                            }
                                                            Spacer(modifier = Modifier.width(10.dp))
                                                            when {
                                                                chore.isApprovedByParent -> {
                                                                    StatusPillBadge(
                                                                        text = "Approved",
                                                                        containerColor = BrandEmeraldContainer,
                                                                        contentColor = BrandOnEmeraldContainer
                                                                    )
                                                                }
                                                                chore.isCompletedByChild -> {
                                                                    StatusPillBadge(
                                                                        text = "Pending",
                                                                        containerColor = BrandAmberContainer,
                                                                        contentColor = BrandOnAmberContainer
                                                                    )
                                                                }
                                                                else -> {
                                                                    CompactActionButton(
                                                                        text = "Mark Done",
                                                                        containerColor = BrandEmerald,
                                                                        contentColor = Color.White,
                                                                        onClick = {
                                                                            scope.launch {
                                                                                firestoreManager.updateChoreStatus(familyId, chore.id, isCompleted = true, isApproved = false)
                                                                            }
                                                                        }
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

                                // App Rules & Daily Limits
                                if (appLimits.isNotEmpty() || blockedApps.isNotEmpty()) {
                                    item {
                                        GuardianCard {
                                            GuardianSectionHeader(
                                                title = "App Rules & Limits",
                                                subtitle = "Daily allowances set by your parent",
                                                icon = Icons.Rounded.AppBlocking
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            if (appLimits.isNotEmpty()) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    appLimits.entries.take(6).forEach { (pkg, limitMins) ->
                                                        val appName = pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
                                                        Surface(
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Icon(Icons.Rounded.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(8.dp))
                                                                Text(
                                                                    text = appName,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                                Spacer(modifier = Modifier.width(8.dp))
                                                                Text(
                                                                    text = "${limitMins}m / day",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            if (blockedApps.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Text(
                                                    text = "${blockedApps.size} apps restricted by parent guardian",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.error,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            if (categoryLimits.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = "Section limits: ${categoryLimits.entries.joinToString(", ") { "${it.key} ${it.value}m" }}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ── TAB 2: FAMILY CHAT ──
                        2 -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                            ) {
                                item {
                                    FamilyChatPanel(
                                        messages = familyMessages,
                                        viewerRole = "CHILD",
                                        quickChips = listOf(
                                            "Reached safely",
                                            "Running 10 mins late",
                                            "Need help with homework",
                                            "Call me when free"
                                        ),
                                        onSendMessage = { text, isUrgent ->
                                            val sender = PrefsManager.getDeviceNickname(context) ?: DeviceInfoHelper.getDefaultDeviceName()
                                            scope.launch {
                                                firestoreManager.sendFamilyMessage(
                                                    familyId = familyId,
                                                    senderRole = "CHILD",
                                                    senderName = sender,
                                                    text = text,
                                                    isUrgent = isUrgent
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // ── TAB 3: SAFETY & STREAKS ──
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                            ) {
                                item {
                                    GuardianCard {
                                        GuardianSectionHeader(
                                            title = "Achievements & Streaks",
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
                                                label = "Bedtime Streak",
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

                                item {
                                    GuardianCard {
                                        GuardianSectionHeader(
                                            title = "Managed Companion Policy",
                                            subtitle = "Governed remotely from Parent Dashboard",
                                            icon = Icons.Rounded.Lock
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            val maskedEmail = if (familyId.contains("@")) {
                                                val parts = familyId.split("@")
                                                val userPart = parts[0]
                                                val maskedUser = if (userPart.length > 2) userPart.first() + "***" + userPart.last() else "***"
                                                "$maskedUser@${parts[1]}"
                                            } else familyId

                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                KeyValueInfoRow(label = "Paired Parent", value = maskedEmail)
                                                KeyValueInfoRow(
                                                    label = "Verified Country",
                                                    value = "${countryInfo.flagEmoji} ${countryInfo.countryName} (${countryInfo.countryCode})"
                                                )
                                                KeyValueInfoRow(
                                                    label = "Unpair Authorization",
                                                    value = "Parent Remote Only",
                                                    valueColor = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Unpairing and deactivation are locked on this companion node and can only be released remotely from the Parent Dashboard.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // ==========================================
                // SETUP WIZARD VIEW (2-STEP SEGMENTED WIZARD)
                // ==========================================
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SegmentedTabBar(
                        tabs = listOf("1. Pair Device", "2. Permissions ($grantedCount/8)"),
                        selectedIndex = setupSubTab,
                        onTabSelected = { setupSubTab = it }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (setupSubTab == 0) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                        ) {
                            item {
                                GuardianCard {
                                    GuardianSectionHeader(
                                        title = "Pair with Parent Account",
                                        subtitle = "Enter the 6-digit code from Parent Dashboard",
                                        icon = Icons.Rounded.PhonelinkSetup
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedTextField(
                                        value = childNicknameInput,
                                        onValueChange = { childNicknameInput = it },
                                        label = { Text("Device Name") },
                                        placeholder = { Text("e.g. Alex's Phone") },
                                        leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                        shape = RoundedCornerShape(14.dp),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = pairingCodeInput,
                                        onValueChange = { input ->
                                            val digitsOnly = input.filter { it.isDigit() }
                                            if (digitsOnly.length <= 6) {
                                                pairingCodeInput = digitsOnly
                                                pairingErrorMessage = null
                                            }
                                        },
                                        label = { Text("6-Digit Pairing Code") },
                                        placeholder = { Text("e.g. 849201") },
                                        leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(14.dp),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (pairingErrorMessage != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = pairingErrorMessage ?: "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    val canPair = pairingCodeInput.length == 6 && !isClaimingCode

                                    Button(
                                        onClick = {
                                            if (canPair) {
                                                scope.launch {
                                                    isClaimingCode = true
                                                    pairingErrorMessage = null
                                                    val baseInfo = DeviceInfoHelper.collectDeviceInfo(context)
                                                    val info = baseInfo.copy(
                                                        deviceName = childNicknameInput.trim().ifBlank { baseInfo.deviceName },
                                                        pairedAtTimestamp = System.currentTimeMillis(),
                                                        isDeviceAdminActive = hasDeviceAdmin,
                                                        isLocationActive = hasLocationPermission
                                                    )

                                                    when (val result = firestoreManager.verifyAndClaimPairingCode(pairingCodeInput, info)) {
                                                        is FirestoreManager.PairingClaimResult.Success -> {
                                                            val parentEmail = result.parentEmail
                                                            PrefsManager.saveFamilyId(context, parentEmail)
                                                            PrefsManager.saveDeviceNickname(context, info.deviceName)
                                                            familyId = parentEmail

                                                            val locationServiceIntent = Intent(context, LocationService::class.java)
                                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                                context.startForegroundService(locationServiceIntent)
                                                            } else {
                                                                context.startService(locationServiceIntent)
                                                            }
                                                            android.widget.Toast.makeText(context, "Device successfully paired!", android.widget.Toast.LENGTH_SHORT).show()
                                                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                                            context.startActivity(intent)
                                                        }
                                                        is FirestoreManager.PairingClaimResult.InvalidCode -> {
                                                            pairingErrorMessage = "Invalid pairing code. Check the Parent Dashboard."
                                                        }
                                                        is FirestoreManager.PairingClaimResult.Expired -> {
                                                            pairingErrorMessage = "This pairing code expired. Generate a new one on Parent Dashboard."
                                                        }
                                                        is FirestoreManager.PairingClaimResult.AlreadyClaimed -> {
                                                            pairingErrorMessage = "This pairing code was already claimed. Generate a fresh code."
                                                        }
                                                        is FirestoreManager.PairingClaimResult.Error -> {
                                                            pairingErrorMessage = result.message
                                                        }
                                                    }
                                                    isClaimingCode = false
                                                }
                                            }
                                        },
                                        enabled = canPair,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                    ) {
                                        if (isClaimingCode) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Verifying...", style = MaterialTheme.typography.labelLarge)
                                        } else {
                                            Text(
                                                text = if (pairingCodeInput.length < 6) "Enter 6-Digit Pairing Code" else "Verify & Connect Device",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Pair first with the 6-digit code, or grant required permissions in Step 2.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            item {
                                GuardianCard(contentPadding = PaddingValues(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Permissions Progress",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "$grantedCount of 8 active",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        CompactOutlinedButton(
                                            text = "Configure",
                                            onClick = { setupSubTab = 1 }
                                        )
                                    }
                                }
                            }

                            item {
                                GuardianCard(contentPadding = PaddingValues(16.dp)) {
                                    GuardianSectionHeader(
                                        title = "Child Companion Features",
                                        subtitle = "Available as soon as pairing completes",
                                        icon = Icons.Rounded.AutoAwesome
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        KeyValueInfoRow(label = "Emergency SOS", value = "GPS alert & 112 dial")
                                        KeyValueInfoRow(label = "Usage Extensions", value = "Phone, App & Section")
                                        KeyValueInfoRow(label = "Family Chat", value = "Instant Parent alerts")
                                        KeyValueInfoRow(label = "Chores & Streaks", value = "Earn bonus screen time")
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    CompactOutlinedButton(
                                        text = "Emergency Call (112)",
                                        icon = Icons.Rounded.Phone,
                                        contentColor = BrandRose,
                                        borderColor = BrandRose.copy(alpha = 0.45f),
                                        onClick = {
                                            val dialIntent = Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:112"))
                                            context.startActivity(dialIntent)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                        ) {
                            item {
                                GuardianCard {
                                    GuardianSectionHeader(
                                        title = "Permissions Checklist",
                                        subtitle = "Grant permissions for guardian enforcement",
                                        trailing = {
                                            StatusPillBadge(
                                                text = "$grantedCount / 8",
                                                containerColor = if (grantedCount == 8) BrandEmeraldContainer else MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = if (grantedCount == 8) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    LinearProgressIndicator(
                                        progress = { grantedCount.toFloat() / 8f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                }
                            }

                            item {
                                PermissionCard(
                                    title = "App Usage Tracking",
                                    description = "Enforces daily time allowances and tracks active screen duration.",
                                    icon = Icons.Rounded.QueryStats,
                                    isGranted = hasUsageStatsPermission,
                                    onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
                                )
                            }

                            item {
                                PermissionCard(
                                    title = "Display Over Other Apps",
                                    description = "Displays the lock shield when screen limits or bedtimes expire.",
                                    icon = Icons.Rounded.Layers,
                                    isGranted = hasOverlayPermission,
                                    onClick = { context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)) }
                                )
                            }

                            item {
                                PermissionCard(
                                    title = "Prevent Uninstall (Device Admin)",
                                    description = "Prevents tampering and uninstallation without the parent PIN.",
                                    icon = Icons.Rounded.AdminPanelSettings,
                                    isGranted = hasDeviceAdmin,
                                    onClick = {
                                        val componentName = ComponentName(context, MyDeviceAdminReceiver::class.java)
                                        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                                            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName)
                                            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "This protects the guardian application from unauthorized uninstall.")
                                        }
                                        context.startActivity(intent)
                                    }
                                )
                            }

                            item {
                                PermissionCard(
                                    title = "GPS Location (All the Time)",
                                    description = "Allows live map tracking, safe zones, and overspeed alerts.",
                                    icon = Icons.Rounded.LocationOn,
                                    isGranted = hasLocationPermission && hasBackgroundLocationPermission,
                                    onClick = {
                                        locationLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                )
                            }

                            item {
                                PermissionCard(
                                    title = "Telephony & SMS Safety",
                                    description = "Monitors logs to detect cyberbullying attacks and spam calls.",
                                    icon = Icons.Rounded.Phone,
                                    isGranted = hasTelephonyPermissions,
                                    onClick = {
                                        telephonyLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.READ_CALL_LOG,
                                                Manifest.permission.RECEIVE_SMS,
                                                Manifest.permission.READ_SMS
                                            )
                                        )
                                    }
                                )
                            }

                            item {
                                PermissionCard(
                                    title = "Emergency Audio Recording",
                                    description = "Used solely for 10-second ambient check-ins upon parent request.",
                                    icon = Icons.Rounded.Mic,
                                    isGranted = hasMicrophonePermission,
                                    onClick = { microphoneLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                                )
                            }

                            item {
                                PermissionCard(
                                    title = "Contacts Synchronization",
                                    description = "Allows parents to inspect contacts and block unwanted callers.",
                                    icon = Icons.Rounded.Contacts,
                                    isGranted = hasContactsPermission,
                                    onClick = { contactsLauncher.launch(Manifest.permission.READ_CONTACTS) }
                                )
                            }

                            item {
                                PermissionCard(
                                    title = "Unrestricted Battery",
                                    description = "Prevents system task-killers from stopping protection in background.",
                                    icon = Icons.Rounded.BatteryChargingFull,
                                    isGranted = isBatteryOptIgnored,
                                    onClick = {
                                        BatteryOptimizationHelper.requestIgnoreBatteryOptimization(context)
                                        isBatteryOptIgnored = BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExitPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showExitPinDialog = false
                exitPinInput = ""
                exitPinError = false
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Parent PIN Required", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        "Enter the Parent PIN to return to mode selection.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = exitPinInput,
                        onValueChange = {
                            val digits = it.filter { ch -> ch.isDigit() }
                            if (digits.length <= 4) {
                                exitPinInput = digits
                                exitPinError = false
                            }
                        },
                        label = { Text("Parent PIN (4 digits)") },
                        singleLine = true,
                        isError = exitPinError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (exitPinError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Incorrect PIN. Please try again.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            confirmButton = {
                CompactActionButton(
                    text = "Confirm",
                    onClick = {
                        if (PrefsManager.verifyParentPin(context, exitPinInput)) {
                            showExitPinDialog = false
                            exitPinInput = ""
                            exitPinError = false
                            onNavigateBack()
                        } else {
                            exitPinError = true
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExitPinDialog = false
                        exitPinInput = ""
                        exitPinError = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showUnpairedByParentDialog) {
        AlertDialog(
            onDismissRequest = { showUnpairedByParentDialog = false },
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Device Released", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    "Your parent has remotely unlinked this phone and released all parental controls.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                CompactActionButton(
                    text = "OK",
                    onClick = { showUnpairedByParentDialog = false }
                )
            }
        )
    }

    if (showPreferencesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPreferencesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Appearance & Region",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { showPreferencesSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f, fill = false)) {
                            ThemeSelectorPill(
                                currentTheme = currentTheme,
                                onClick = {
                                    showPreferencesSheet = false
                                    showThemePicker = true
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

@Composable
fun PermissionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isGranted: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(
                if (isGranted) tokens.copy(glassBorderColor = BrandEmerald, glassBorderAlpha = 0.35f) else tokens,
                cornerRadius = 18.dp
            )
            .innerHighlight(cornerRadius = 18.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isGranted) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Icon(
                    imageVector = if (isGranted) Icons.Rounded.CheckCircle else icon,
                    contentDescription = null,
                    tint = if (isGranted) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!isGranted) {
                Spacer(modifier = Modifier.width(10.dp))
                CompactActionButton(
                    text = "Grant",
                    onClick = onClick
                )
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun checkUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
    } else {
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
    }
    return mode == AppOpsManager.MODE_ALLOWED
}

private fun checkOverlayPermission(context: Context): Boolean {
    return Settings.canDrawOverlays(context)
}

private fun checkDeviceAdmin(context: Context): Boolean {
    val devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val componentName = ComponentName(context, MyDeviceAdminReceiver::class.java)
    return devicePolicyManager.isAdminActive(componentName)
}

private fun checkLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
}

private fun checkBackgroundLocationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
    return true
}

private fun checkTelephonyPermissions(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
}

private fun checkMicrophonePermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
}

private fun checkContactsPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
}
