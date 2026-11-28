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
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
    viewModel: AuthViewModel = viewModel()
) {
    val authState by viewModel.authState.collectAsState()
    val isEmailVerified by viewModel.isEmailVerified.collectAsState()
    val context = LocalContext.current
    val countryInfo = remember { CountryDetector.detectCountry(context) }
    var showThemePicker by remember { mutableStateOf(false) }
    val tokens = LocalGlassTokens.current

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
                            fontWeight = FontWeight.Bold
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
                    CountryBadge(countryInfo = countryInfo)
                    Spacer(modifier = Modifier.width(4.dp))
                    LanguageSelectorDropdown()
                    Spacer(modifier = Modifier.width(6.dp))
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
            when (authState) {
                is AuthState.Success -> {
                    val email = (authState as AuthState.Success).email
                    DashboardContent(
                        email = email,
                        isEmailVerified = isEmailVerified,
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
                        onNavigateToLocation = onNavigateToLocation
                    )
                }
                is AuthState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                else -> {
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
    onSendVerificationEmail: () -> Unit = {},
    onRefreshVerificationStatus: () -> Unit = {},
    onSignOut: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLocation: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }
    var proModalFeature by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val firestoreManager = remember { FirestoreManager() }
    val scope = rememberCoroutineScope()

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
    var blockedKeywords by remember { mutableStateOf(listOf<String>()) }
    var isRemoteLocked by remember { mutableStateOf(false) }
    var parentPin by remember { mutableStateOf<String?>(null) }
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
    var contactsList by remember { mutableStateOf(listOf<FirestoreManager.ContactItem>()) }
    var blockedNumbersList by remember { mutableStateOf(listOf<String>()) }
    var bullyingSensitivity by remember { mutableStateOf("BALANCED") }
    var bullyingAlertsList by remember { mutableStateOf(listOf<FirestoreManager.BullyingAlert>()) }
    var userSubscription by remember { mutableStateOf(FirestoreManager.UserSubscription()) }
    var connectedDevices by remember { mutableStateOf(listOf<FirestoreManager.ChildDeviceInfo>()) }
    var appInstallAlerts by remember { mutableStateOf(listOf<FirestoreManager.AppInstallAlert>()) }
    var timeExtensionRequests by remember { mutableStateOf(listOf<TimeExtensionService.ExtensionRequest>()) }
    var safeZonesList by remember { mutableStateOf(listOf<SafeZoneDataService.SafeZone>()) }
    var geofenceEventsList by remember { mutableStateOf(listOf<SafeZoneDataService.GeofenceTransitionEvent>()) }
    var webCategoryPolicy by remember { mutableStateOf(FirestoreManager.WebCategoryPolicy()) }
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
        launch { firestoreManager.getBlockedKeywordsFlow(email).collect { blockedKeywords = it } }
        launch { firestoreManager.getSmsLogsFlow(email).collect { smsLogs = it } }
        launch { firestoreManager.getCallLogsFlow(email).collect { callLogs = it } }
        launch { firestoreManager.getContactsFlow(email).collect { contactsList = it } }
        launch { firestoreManager.getBlockedContactsFlow(email).collect { blockedNumbersList = it } }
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
        launch { firestoreManager.getBullyingAlertsFlow(email).collect { bullyingAlertsList = it } }
        launch { firestoreManager.getSubscriptionStatusFlow(email).collect { userSubscription = it } }
        launch { firestoreManager.getConnectedDevicesFlow(email).collect { connectedDevices = it } }
        launch { firestoreManager.getParentPinFlow(email).collect { pin -> parentPin = pin; if (pin != null) pinInput = pin } }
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
        launch { firestoreManager.getAppInstallAlertsFlow(email).collect { appInstallAlerts = it } }
        launch { firestoreManager.getTimeExtensionRequestsFlow(email).collect { timeExtensionRequests = it } }
        launch { firestoreManager.getSafeZonesFlow(email).collect { safeZonesList = it } }
        launch { firestoreManager.getGeofenceEventsFlow(email).collect { geofenceEventsList = it } }
        launch { firestoreManager.getWebCategoryPolicyFlow(email).collect { webCategoryPolicy = it } }
        launch { firestoreManager.getSosStatusFlow(email).collect { sosStatus = it } }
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

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DeviceSelectorDropdown(
                        devices = connectedDevices,
                        selectedDeviceId = activeChildDevice?.deviceId,
                        onSelectDevice = { selectedDeviceId = it },
                        onPairNewDevice = {
                            selectedTab = 0
                            scope.launch {
                                val code = firestoreManager.generatePairingCode(email)
                                if (code != null) {
                                    val info = FirestoreManager.PairingCodeInfo(
                                        code = code,
                                        parentEmail = email,
                                        expiresAt = 0L
                                    )
                                    activePairingCode = info
                                    PrefsManager.saveParentPairingCode(context, email, code)
                                }
                            }
                        }
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (activeChildDevice?.isOnline() == true) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = if (activeChildDevice == null) "No Active Device" else if (activeChildDevice.isOnline()) "Live Synced" else "Offline",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (activeChildDevice?.isOnline() == true) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            val tokens = LocalGlassTokens.current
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
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (tokens.isDark) 0.85f else 0.95f),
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
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val navItems = listOf(
                            Triple(0, Icons.Rounded.Dashboard, "Overview"),
                            Triple(1, Icons.Rounded.Security, "Rules"),
                            Triple(2, Icons.Rounded.LocationOn, "Safety"),
                            Triple(3, Icons.Rounded.Videocam, "Live"),
                            Triple(4, Icons.Rounded.Insights, "Analytics")
                        )

                        navItems.forEach { (index, icon, label) ->
                            val isSelected = selectedTab == index
                            val iconColor by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "iconColor"
                            )
                            val pillBg by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent,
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
                                        .width(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(pillBg)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = iconColor,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // 6th item: Floating Menu / Quick Actions
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showParentMenuSheet = true }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .height(28.dp)
                                    .width(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (showParentMenuSheet) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Menu",
                                    tint = if (showParentMenuSheet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Menu",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (showParentMenuSheet) FontWeight.Bold else FontWeight.Medium,
                                color = if (showParentMenuSheet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Rounded.Emergency,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "EMERGENCY SOS TRIGGERED!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(sosStatus.timestamp))
                                Text(
                                    text = "Child pressed distress button at $timeStr",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (sosStatus.lat != 0.0 || sosStatus.lng != 0.0) {
                                FilledTonalButton(
                                    onClick = {
                                        val uri = android.net.Uri.parse("geo:${sosStatus.lat},${sosStatus.lng}?q=${sosStatus.lat},${sosStatus.lng}(Child+SOS)")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                        context.startActivity(mapIntent)
                                    },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = Color.White,
                                        contentColor = BrandRose
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Map", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = {
                                    scope.launch { firestoreManager.resolveSosAlert(email) }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Black.copy(alpha = 0.35f),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Resolve", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    0 -> OverviewTab(
                        email = email,
                        userSubscription = userSubscription,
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
                            scope.launch {
                                firestoreManager.reviewTimeExtension(email, reqId, mins, isApproved)
                                val statusMsg = if (isApproved) "+$mins minutes granted!" else "Request denied."
                                android.widget.Toast.makeText(context, statusMsg, android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                        activePairingCode = activePairingCode,
                        isEmailVerified = isEmailVerified,
                        onGeneratePairingCode = {
                            scope.launch {
                                val code = firestoreManager.generatePairingCode(email)
                                if (code != null) {
                                    val info = FirestoreManager.PairingCodeInfo(
                                        code = code,
                                        parentEmail = email,
                                        expiresAt = 0L
                                    )
                                    activePairingCode = info
                                    PrefsManager.saveParentPairingCode(context, email, code)
                                    android.widget.Toast.makeText(context, "Pairing code: $code", android.widget.Toast.LENGTH_SHORT).show()
                                } else {
                                    android.widget.Toast.makeText(context, "Failed to generate pairing code.", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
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
                        onRequestPro = { proModalFeature = "Family Guard Pro" }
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
                    Column {
                        Text("Daily Limit: ${app.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Set maximum daily usage time", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            text = {
                Column {
                    PremiumTimeAllowanceControl(
                        minutes = limitSliderValue.toInt(),
                        onMinutesChanged = { limitSliderValue = it.toFloat() },
                        minMinutes = 15,
                        maxMinutes = 240,
                        presets = listOf(15, 30, 45, 60, 90, 120)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updatedLimits = appTimeLimits.toMutableMap()
                        updatedLimits[app.packageName] = limitSliderValue.toInt()
                        scope.launch {
                            firestoreManager.updateAppTimeLimits(email, updatedLimits)
                            appToSetLimitFor = null
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Save Limit")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { appToSetLimitFor = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Floating Menu Parent Command Sheet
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
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(Icons.Rounded.DashboardCustomize, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Parent Command Menu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            Text(email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
                        }
                    }
                    IconButton(onClick = { showParentMenuSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (activeChildDevice.isOnline()) BrandEmerald else MaterialTheme.colorScheme.outline)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        activeChildDevice.deviceName.ifBlank { "Child Device" },
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Text(
                                    if (activeChildDevice.isOnline()) "Online" else "Away",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (activeChildDevice.isOnline()) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        showParentMenuSheet = false
                                        scope.launch {
                                            firestoreManager.unlinkDevice(email, activeChildDevice.deviceId)
                                            android.widget.Toast.makeText(context, "Device released from supervision.", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRose),
                                    border = BorderStroke(1.dp, BrandRose.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f).height(40.dp)
                                ) {
                                    Icon(Icons.Rounded.LinkOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Release Device", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                }

                                Button(
                                    onClick = {
                                        showParentMenuSheet = false
                                        selectedTab = 0
                                        scope.launch {
                                            val code = firestoreManager.generatePairingCode(email)
                                            if (code != null) {
                                                val info = FirestoreManager.PairingCodeInfo(
                                                    code = code,
                                                    parentEmail = email,
                                                    expiresAt = 0L
                                                )
                                                activePairingCode = info
                                                PrefsManager.saveParentPairingCode(context, email, code)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(40.dp)
                                ) {
                                    Icon(Icons.Rounded.AddLink, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pair New", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Quick Remote Controls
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
                                Text("Remotely freeze all child screens immediately", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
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
                                Text("Force SafeSearch & Web Filter", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Enforce strict adult content filtering", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = isForceSafeSearchEnabled,
                                onCheckedChange = { checked ->
                                    scope.launch { firestoreManager.updateForceSafeSearch(email, checked) }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sign Out
                OutlinedButton(
                    onClick = {
                        showParentMenuSheet = false
                        onSignOut()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
