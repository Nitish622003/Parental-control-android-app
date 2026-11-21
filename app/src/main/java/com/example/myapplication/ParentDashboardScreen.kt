package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Base64
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboardScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLocation: () -> Unit = {},
    viewModel: AuthViewModel = viewModel()
) {
    val authState by viewModel.authState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.parent_dashboard_title), fontWeight = FontWeight.Bold) },
                actions = { LanguageSelectorDropdown() },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (authState) {
                is AuthState.Success -> {
                    val email = (authState as AuthState.Success).email
                    DashboardContent(
                        email = email,
                        onSignOut = { viewModel.signOut() },
                        onNavigateBack = onNavigateBack,
                        onNavigateToLocation = onNavigateToLocation
                    )
                }
                is AuthState.Loading -> {
                    CircularProgressIndicator()
                }
                else -> {
                    val errorMessage = (authState as? AuthState.Error)?.message
                    LoginSection(
                        errorMessage = errorMessage,
                        onEmailSignIn = { email, pass -> viewModel.signInWithEmail(email, pass) },
                        onGoogleSignIn = {
                            val webClientId = "YOUR_WEB_CLIENT_ID_HERE.apps.googleusercontent.com"
                            viewModel.signInWithGoogle(context, webClientId)
                        }
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                    Button(onClick = onNavigateBack) {
                        Text("Go Back to Role Selection")
                    }
                }
            }
        }
    }
}

@Composable
fun LoginSection(
    errorMessage: String?,
    onEmailSignIn: (String, String) -> Unit,
    onGoogleSignIn: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Sign In or Register", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onEmailSignIn(email, password) },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Sign In / Register with Email")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("OR")
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onGoogleSignIn,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Continue with Google")
            }
        }
    }
}

@Composable
fun DashboardContent(
    email: String,
    onSignOut: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLocation: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }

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
    var selectedRangeDays by remember { mutableStateOf(7) }
    var rangeUsageStats by remember { mutableStateOf(FirestoreManager.RangeUsageStats()) }

    var newWebsiteInput by remember { mutableStateOf("") }
    var newKeywordInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }

    var appToSetLimitFor by remember { mutableStateOf<AppInfo?>(null) }
    var limitSliderValue by remember { mutableStateOf(30f) }

    val firestoreManager = remember { FirestoreManager() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) Log.d("ParentDashboard", "Notification permission granted.")
    }

    LaunchedEffect(email) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                scope.launch { firestoreManager.updateParentFcmToken(email, task.result) }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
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
        launch { firestoreManager.getParentPinFlow(email).collect { pin -> parentPin = pin; if (pin != null) pinInput = pin } }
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
        bottomBar = {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 8.dp
            ) {
                NavigationBar(containerColor = Color.Transparent) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Text("🏠") },
                        label = { Text("Overview") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Text("🛡️") },
                        label = { Text("Rules") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Text("📍") },
                        label = { Text("Safety") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Text("📹") },
                        label = { Text("Surveillance") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Text("📊") },
                        label = { Text("Analytics") }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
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
                    onDailyLimitChanged = { newLimit ->
                        dailyLimitMinutes = newLimit
                        scope.launch { firestoreManager.updateDailyLimit(email, newLimit) }
                    },
                    onRemoteLockChanged = { checked ->
                        scope.launch { firestoreManager.updateRemoteLockStatus(email, checked) }
                    },
                    onUpgradePro = { scope.launch { firestoreManager.upgradeToPro(email) } },
                    onSignOut = onSignOut,
                    onNavigateBack = onNavigateBack
                )
                1 -> RulesTab(
                    isPro = isPro,
                    email = email,
                    installedApps = installedApps,
                    blockedApps = blockedApps,
                    categoryTimeLimits = categoryTimeLimits,
                    alwaysAllowedApps = alwaysAllowedApps,
                    blockedWebsites = blockedWebsites,
                    blockedKeywords = blockedKeywords,
                    isForceSafeSearchEnabled = isForceSafeSearchEnabled,
                    bedtimeSchedule = bedtimeSchedule,
                    focusSchedule = focusSchedule,
                    appTimeLimits = appTimeLimits,
                    usageStats = usageStats,
                    newWebsiteInput = newWebsiteInput,
                    onNewWebsiteChanged = { newWebsiteInput = it },
                    newKeywordInput = newKeywordInput,
                    onNewKeywordChanged = { newKeywordInput = it },
                    appToSetLimitFor = appToSetLimitFor,
                    onSetLimitClick = { app ->
                        limitSliderValue = (appTimeLimits[app.packageName] ?: 30).toFloat()
                        appToSetLimitFor = app
                    },
                    firestoreManager = firestoreManager,
                    scope = scope
                )
                2 -> SafetyTab(
                    isPro = isPro,
                    email = email,
                    maxSpeedLimitKmH = maxSpeedLimitKmH,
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
                    contactsList = contactsList,
                    blockedNumbersList = blockedNumbersList,
                    bullyingSensitivity = bullyingSensitivity,
                    bullyingAlertsList = bullyingAlertsList,
                    firestoreManager = firestoreManager,
                    scope = scope
                )
                4 -> AnalyticsTab(
                    isPro = isPro,
                    email = email,
                    parentPin = parentPin,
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
                    installedApps = installedApps,
                    firestoreManager = firestoreManager,
                    scope = scope,
                    onSignOut = onSignOut,
                    onNavigateBack = onNavigateBack
                )
            }
        }
    }

    // App Limit Dialog
    if (appToSetLimitFor != null) {
        val app = appToSetLimitFor!!
        AlertDialog(
            onDismissRequest = { appToSetLimitFor = null },
            title = { Text("Set limit for ${app.name}") },
            text = {
                Column {
                    Text("Daily Allowance: ${limitSliderValue.toInt()} minutes")
                    Slider(
                        value = limitSliderValue,
                        onValueChange = { limitSliderValue = it },
                        valueRange = 5f..240f,
                        steps = 46
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val updatedLimits = appTimeLimits.toMutableMap()
                    updatedLimits[app.packageName] = limitSliderValue.toInt()
                    scope.launch {
                        firestoreManager.updateAppTimeLimits(email, updatedLimits)
                        appToSetLimitFor = null
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    val updatedLimits = appTimeLimits.toMutableMap()
                    updatedLimits.remove(app.packageName)
                    scope.launch {
                        firestoreManager.updateAppTimeLimits(email, updatedLimits)
                        appToSetLimitFor = null
                    }
                }) {
                    Text("Remove Limit", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }
}

// ============================================================================
// TAB 1: OVERVIEW TAB
// ============================================================================
@Composable
fun OverviewTab(
    email: String,
    userSubscription: FirestoreManager.UserSubscription,
    isPro: Boolean,
    isRemoteLocked: Boolean,
    deviceHealth: FirestoreManager.DeviceHealth?,
    usageStats: Map<String, Long>,
    dailyLimitMinutes: Int,
    installedApps: List<AppInfo>,
    onDailyLimitChanged: (Int) -> Unit,
    onRemoteLockChanged: (Boolean) -> Unit,
    onUpgradePro: () -> Unit,
    onSignOut: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val totalMinutes = usageStats.values.sum() / (1000 * 60)
    val progress = (totalMinutes.toFloat() / dailyLimitMinutes.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Status Dashboard
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🟢", style = MaterialTheme.typography.labelSmall)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Live Protection Active", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (deviceHealth != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = if (deviceHealth.isCharging) "⚡ ${deviceHealth.batteryLevel}%" else "🔋 ${deviceHealth.batteryLevel}%",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Circular Ring Meter
                    val ringPrimary = MaterialTheme.colorScheme.primary
                    val ringBackground = MaterialTheme.colorScheme.surfaceContainerHighest

                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 16.dp.toPx()
                            val arcSize = size.width - strokeWidth
                            drawArc(
                                color = ringBackground,
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                                size = Size(arcSize, arcSize),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = ringPrimary,
                                startAngle = 135f,
                                sweepAngle = 270f * progress,
                                useCenter = false,
                                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                                size = Size(arcSize, arcSize),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${totalMinutes}m", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            Text("of ${dailyLimitMinutes}m limit", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(stringResource(R.string.daily_allowance, dailyLimitMinutes), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = dailyLimitMinutes.toFloat(),
                        onValueChange = { onDailyLimitChanged(it.toInt()) },
                        valueRange = 15f..480f,
                        steps = 30
                    )
                }
            }
        }

        // Device Active Status Card
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Device Activity Status", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (deviceHealth != null) {
                        val secondsAgo = ((System.currentTimeMillis() - deviceHealth.lastActiveTimestamp) / 1000).coerceAtLeast(0)
                        val minsAgo = secondsAgo / 60

                        Surface(
                            color = if (deviceHealth.isScreenOn) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val appInfo = installedApps.find { it.packageName == deviceHealth.activeAppName }
                                val activeName = appInfo?.name ?: deviceHealth.activeAppName
                                val statusTitle = if (deviceHealth.isScreenOn) "🟢 Currently Active" else "💤 Idle (Screen OFF)"
                                val statusDesc = if (deviceHealth.isScreenOn) {
                                    if (activeName.isNotBlank()) "Using $activeName ($secondsAgo s ago)" else "Screen ON ($secondsAgo s ago)"
                                } else {
                                    "Last active $minsAgo mins ago"
                                }

                                Column {
                                    Text(statusTitle, fontWeight = FontWeight.Bold, color = if (deviceHealth.isScreenOn) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface)
                                    Text(statusDesc, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    } else {
                        Text("Checking status...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Instant Remote Lock
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isRemoteLocked) Color(0xFFFFF0F0) else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    stringResource(R.string.instant_remote_lock),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (!isPro) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                                }
                            }
                            Text(
                                if (isRemoteLocked) stringResource(R.string.device_locked) else stringResource(R.string.device_unlocked),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isRemoteLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = isRemoteLocked,
                            enabled = isPro,
                            onCheckedChange = onRemoteLockChanged
                        )
                    }
                }
            }
        }

        // Profile & Subscription
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Account Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(email, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))

                    val statusText = when {
                        userSubscription.tier == "PRO" -> stringResource(R.string.pro_active)
                        isPro -> stringResource(R.string.pro_trial_active, userSubscription.remainingTrialDays())
                        else -> stringResource(R.string.free_plan_active)
                    }

                    Surface(
                        color = if (isPro) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(statusText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            if (userSubscription.tier != "PRO") {
                                Button(onClick = onUpgradePro) { Text(stringResource(R.string.upgrade_to_pro)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// TAB 2: PROTECTION RULES TAB
// ============================================================================
@Composable
fun RulesTab(
    isPro: Boolean,
    email: String,
    installedApps: List<AppInfo>,
    blockedApps: List<String>,
    categoryTimeLimits: Map<String, Int>,
    alwaysAllowedApps: List<String>,
    blockedWebsites: List<String>,
    blockedKeywords: List<String>,
    isForceSafeSearchEnabled: Boolean,
    bedtimeSchedule: FirestoreManager.BedtimeSchedule,
    focusSchedule: FirestoreManager.FocusSchedule,
    appTimeLimits: Map<String, Int>,
    usageStats: Map<String, Long>,
    newWebsiteInput: String,
    onNewWebsiteChanged: (String) -> Unit,
    newKeywordInput: String,
    onNewKeywordChanged: (String) -> Unit,
    appToSetLimitFor: AppInfo?,
    onSetLimitClick: (AppInfo) -> Unit,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Category Limits
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Category Time Limits", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text("Set time allowances across all apps in a category", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    val categories = listOf("Games", "Social Media", "Entertainment", "Education")
                    categories.forEach { cat ->
                        val limit = categoryTimeLimits[cat] ?: 60
                        val categoryApps = installedApps.filter { it.category == cat }.map { it.packageName }
                        val usedMs = usageStats.filterKeys { categoryApps.contains(it) }.values.sum()
                        val usedMins = usedMs / (1000 * 60)

                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("$cat: ${limit}m", fontWeight = FontWeight.Bold)
                                Text("Used: ${usedMins}m", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = limit.toFloat(),
                                enabled = isPro,
                                onValueChange = { newVal ->
                                    val updated = categoryTimeLimits.toMutableMap()
                                    updated[cat] = newVal.toInt()
                                    scope.launch { firestoreManager.updateCategoryTimeLimits(email, updated) }
                                },
                                valueRange = 15f..240f,
                                steps = 14
                            )
                        }
                    }
                    if (!isPro) {
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Bedtime Schedule Mode
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.bedtime_schedule_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                if (!isPro) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                                }
                            }
                            Text(stringResource(R.string.bedtime_schedule_desc), style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = bedtimeSchedule.isEnabled,
                            enabled = isPro,
                            onCheckedChange = { checked ->
                                val newSchedule = bedtimeSchedule.copy(isEnabled = checked)
                                scope.launch { firestoreManager.updateBedtimeSchedule(email, newSchedule) }
                            }
                        )
                    }

                    if (bedtimeSchedule.isEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Start Time", fontWeight = FontWeight.SemiBold)
                                Text("${bedtimeSchedule.startHour.toString().padStart(2, '0')}:${bedtimeSchedule.startMinute.toString().padStart(2, '0')}")
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("End Time", fontWeight = FontWeight.SemiBold)
                                Text("${bedtimeSchedule.endHour.toString().padStart(2, '0')}:${bedtimeSchedule.endMinute.toString().padStart(2, '0')}")
                            }
                        }
                    }
                    if (!isPro) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // School & Study Focus Mode
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("School & Study Focus Mode", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                if (!isPro) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                                }
                            }
                            Text("Blocks games & social media during study hours", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = focusSchedule.isEnabled,
                            enabled = isPro,
                            onCheckedChange = { checked ->
                                val updated = focusSchedule.copy(isEnabled = checked)
                                scope.launch { firestoreManager.updateFocusSchedule(email, updated) }
                            }
                        )
                    }

                    if (focusSchedule.isEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("School Hours", fontWeight = FontWeight.SemiBold)
                                Text("${focusSchedule.startHour.toString().padStart(2, '0')}:${focusSchedule.startMinute.toString().padStart(2, '0')} - ${focusSchedule.endHour.toString().padStart(2, '0')}:${focusSchedule.endMinute.toString().padStart(2, '0')}")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Active Days:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))

                        val daysMap = listOf("M" to 2, "T" to 3, "W" to 4, "T" to 5, "F" to 6, "S" to 7, "S" to 1)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            daysMap.forEach { (dayLabel, dayConst) ->
                                val isSelected = focusSchedule.daysOfWeek.contains(dayConst)
                                FilterChip(
                                    selected = isSelected,
                                    enabled = isPro,
                                    onClick = {
                                        val updatedDays = if (isSelected) focusSchedule.daysOfWeek - dayConst else focusSchedule.daysOfWeek + dayConst
                                        val updated = focusSchedule.copy(daysOfWeek = updatedDays)
                                        scope.launch { firestoreManager.updateFocusSchedule(email, updated) }
                                    },
                                    label = { Text(dayLabel) }
                                )
                            }
                        }
                    }

                    if (!isPro) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Forced SafeSearch
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Forced SafeSearch", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                if (!isPro) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                                }
                            }
                            Text("Force safe search on Google/Bing & YouTube", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = isForceSafeSearchEnabled,
                            enabled = isPro,
                            onCheckedChange = { checked ->
                                scope.launch { firestoreManager.updateForceSafeSearch(email, checked) }
                            }
                        )
                    }
                    if (!isPro) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Chrome Web Filtering
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.web_filtering_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newWebsiteInput,
                            onValueChange = onNewWebsiteChanged,
                            label = { Text(stringResource(R.string.web_filtering_hint)) },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            if (newWebsiteInput.isNotBlank() && !blockedWebsites.contains(newWebsiteInput.lowercase())) {
                                if (isPro || blockedWebsites.size < 3) {
                                    val newSites = blockedWebsites + newWebsiteInput.lowercase()
                                    scope.launch {
                                        firestoreManager.updateBlockedWebsites(email, newSites)
                                        onNewWebsiteChanged("")
                                    }
                                }
                            }
                        }) {
                            Text(stringResource(R.string.block))
                        }
                    }

                    if (!isPro && blockedWebsites.size >= 3) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.free_web_limit_reached), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    blockedWebsites.forEach { site ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(site)
                            TextButton(onClick = {
                                val newSites = blockedWebsites - site
                                scope.launch { firestoreManager.updateBlockedWebsites(email, newSites) }
                            }) {
                                Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // App Blocker Header
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_blocker_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.app_blocker_desc), style = MaterialTheme.typography.bodySmall)
                    if (!isPro && blockedApps.size >= 3) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.free_app_limit_reached), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        items(installedApps) { app ->
            val isBlocked = blockedApps.contains(app.packageName)
            val isAlwaysAllowed = alwaysAllowedApps.contains(app.packageName)
            val currentLimit = appTimeLimits[app.packageName]
            val usageMinutes = (usageStats[app.packageName] ?: 0L) / (1000 * 60)

            ElevatedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))

                            if (isAlwaysAllowed) {
                                Text(stringResource(R.string.always_allowed), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            } else if (currentLimit != null) {
                                Text("Limit: ${currentLimit}m (Used: ${usageMinutes}m)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            } else {
                                Text("Used today: ${usageMinutes}m", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.exempt), style = MaterialTheme.typography.bodySmall)
                            Checkbox(
                                checked = isAlwaysAllowed,
                                onCheckedChange = { checked ->
                                    val newAllowed = if (checked) alwaysAllowedApps + app.packageName else alwaysAllowedApps - app.packageName
                                    scope.launch { firestoreManager.updateAlwaysAllowedApps(email, newAllowed) }
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(stringResource(R.string.block), style = MaterialTheme.typography.bodySmall)
                            Switch(
                                checked = isBlocked,
                                onCheckedChange = { checked ->
                                    if (!isPro && !isBlocked && blockedApps.size >= 3) {
                                        // Gated
                                    } else {
                                        val newApps = if (checked) blockedApps + app.packageName else blockedApps - app.packageName
                                        scope.launch { firestoreManager.updateBlockedApps(email, newApps) }
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onSetLimitClick(app) },
                        enabled = !isAlwaysAllowed && isPro,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (currentLimit == null) stringResource(R.string.set_time_limit) else stringResource(R.string.edit_time_limit))
                    }
                }
            }
        }
    }
}

// ============================================================================
// TAB 3: LOCATION & SAFETY TAB
// ============================================================================
@Composable
fun SafetyTab(
    isPro: Boolean,
    email: String,
    maxSpeedLimitKmH: Int,
    onNavigateToLocation: () -> Unit,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Interactive GPS Location & Geofencing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("View real-time coordinates and manage safe zones", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onNavigateToLocation,
                        enabled = isPro,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("🗺️ Open Live GPS Map & Geofences" + if (!isPro) " (👑 PRO)" else "")
                    }
                }
            }
        }

        item {
            var currentSpeedThreshold by remember(maxSpeedLimitKmH) { mutableStateOf(maxSpeedLimitKmH) }
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Vehicle Speed & Driving Safety", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text("Monitor child speed & set high-speed warning threshold", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Max Allowed Speed Threshold: $currentSpeedThreshold km/h", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = currentSpeedThreshold.toFloat(),
                        enabled = isPro,
                        onValueChange = { currentSpeedThreshold = it.toInt() },
                        onValueChangeFinished = {
                            scope.launch { firestoreManager.updateMaxSpeedLimit(email, currentSpeedThreshold) }
                        },
                        valueRange = 30f..140f,
                        steps = 21
                    )

                    if (!isPro) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

// ============================================================================
// TAB 4: LIVE SURVEILLANCE TAB
// ============================================================================
@Composable
fun SurveillanceTab(
    isPro: Boolean,
    email: String,
    isLiveStreamingActive: Boolean,
    liveScreenFrame: Pair<String, Long>?,
    audioSnippet: Pair<String, Long>?,
    isAudioPlaying: Boolean,
    onAudioPlayChanged: (Boolean) -> Unit,
    smsLogs: List<FirestoreManager.SmsLogEntry>,
    callLogs: List<FirestoreManager.CallLogEntry>,
    contactsList: List<FirestoreManager.ContactItem>,
    blockedNumbersList: List<String>,
    bullyingSensitivity: String,
    bullyingAlertsList: List<FirestoreManager.BullyingAlert>,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Live Screen View & Stream", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text("View your child's screen in real-time or take a quick snapshot", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = { scope.launch { firestoreManager.requestQuickScreenshot(email) } },
                            enabled = isPro,
                            modifier = Modifier.weight(1f).padding(end = 4.dp)
                        ) {
                            Text("📸 Quick Snapshot")
                        }

                        Button(
                            onClick = {
                                val nextState = !isLiveStreamingActive
                                scope.launch { firestoreManager.setLiveStreamActive(email, nextState) }
                            },
                            enabled = isPro,
                            colors = if (isLiveStreamingActive) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error) else ButtonDefaults.buttonColors(),
                            modifier = Modifier.weight(1f).padding(start = 4.dp)
                        ) {
                            Text(if (isLiveStreamingActive) "⏹️ Stop Stream" else "🔴 Start Live Stream")
                        }
                    }

                    if (!isPro) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }

                    if (liveScreenFrame != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val (base64Frame, timestamp) = liveScreenFrame
                        val secondsAgo = ((System.currentTimeMillis() - timestamp) / 1000).coerceAtLeast(0)

                        val decodedBitmap = remember(base64Frame) {
                            try {
                                val bytes = Base64.decode(base64Frame, Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            } catch (e: Exception) {
                                null
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth().height(280.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (decodedBitmap != null) {
                                    androidx.compose.foundation.Image(
                                        bitmap = decodedBitmap.asImageBitmap(),
                                        contentDescription = "Child Screen Stream",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        color = if (isLiveStreamingActive) MaterialTheme.colorScheme.error.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                                    ) {
                                        Text(
                                            text = if (isLiveStreamingActive) "🔴 LIVE STREAM (${secondsAgo}s ago)" else "📸 Snapshot (${secondsAgo}s ago)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                } else {
                                    Text("Waiting for screen frame...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Remote Audio Check-In", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text("Request a 10-second ambient audio recording from child's mic", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    var isAudioRequesting by remember { mutableStateOf(false) }

                    Button(
                        onClick = {
                            isAudioRequesting = true
                            scope.launch {
                                firestoreManager.requestAudioCheckIn(email)
                                isAudioRequesting = false
                            }
                        },
                        enabled = isPro && !isAudioRequesting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isAudioRequesting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text("🎙️ Request 10s Ambient Audio")
                        }
                    }

                    if (audioSnippet != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val (base64M4a, timestamp) = audioSnippet
                        val minsAgo = ((System.currentTimeMillis() - timestamp) / (1000 * 60)).coerceAtLeast(0)

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Audio Snippet Received", fontWeight = FontWeight.Bold)
                                    Text("Recorded $minsAgo mins ago", style = MaterialTheme.typography.bodySmall)
                                }

                                Button(
                                    onClick = {
                                        try {
                                            val bytes = Base64.decode(base64M4a, Base64.DEFAULT)
                                            val tempFile = java.io.File(context.cacheDir, "play_checkin.m4a")
                                            tempFile.writeBytes(bytes)

                                            val player = android.media.MediaPlayer()
                                            player.setDataSource(tempFile.absolutePath)
                                            player.prepare()
                                            player.start()
                                            onAudioPlayChanged(true)
                                            player.setOnCompletionListener {
                                                onAudioPlayChanged(false)
                                                player.release()
                                            }
                                        } catch (e: Exception) {
                                            Log.e("ParentDashboard", "Error playing audio", e)
                                        }
                                    }
                                ) {
                                    Text(if (isAudioPlaying) "🔊 Playing..." else "▶️ Play Audio")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Anti-Bullying & Harassment Protection", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text("Filters playful banter & flags targeted attacks or persistent harassment", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    var currentSensitivity by remember(bullyingSensitivity) { mutableStateOf(bullyingSensitivity) }
                    Text("Detection Sensitivity Level:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        FilterChip(
                            selected = currentSensitivity == "STRICT",
                            enabled = isPro,
                            onClick = {
                                currentSensitivity = "STRICT"
                                scope.launch { firestoreManager.updateBullyingSensitivity(email, "STRICT") }
                            },
                            label = { Text("Strict") }
                        )
                        FilterChip(
                            selected = currentSensitivity == "BALANCED",
                            enabled = isPro,
                            onClick = {
                                currentSensitivity = "BALANCED"
                                scope.launch { firestoreManager.updateBullyingSensitivity(email, "BALANCED") }
                            },
                            label = { Text("Balanced") }
                        )
                        FilterChip(
                            selected = currentSensitivity == "SEVERE_ONLY",
                            enabled = isPro,
                            onClick = {
                                currentSensitivity = "SEVERE_ONLY"
                                scope.launch { firestoreManager.updateBullyingSensitivity(email, "SEVERE_ONLY") }
                            },
                            label = { Text("Severe Only") }
                        )
                    }

                    if (isPro && bullyingAlertsList.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Flagged Incidents (${bullyingAlertsList.size}):", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        bullyingAlertsList.take(5).forEach { alert ->
                            Surface(
                                color = if (alert.severity == "HIGH") Color(0xFFFFF0F0) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("From: ${alert.sender}", fontWeight = FontWeight.Bold, color = if (alert.severity == "HIGH") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                                        Text(dateFormat.format(Date(alert.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("\"${alert.messageSnippet}\"", style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Category: ${alert.category}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.call_sms_logs_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text(stringResource(R.string.call_sms_logs_desc), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isPro) {
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    } else {
                        Text(stringResource(R.string.recent_calls, callLogs.size), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        if (callLogs.isEmpty()) {
                            Text(stringResource(R.string.no_call_logs), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            callLogs.take(5).forEach { call ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("${call.type}: ${call.number}", fontWeight = FontWeight.SemiBold)
                                        Text("Duration: ${call.durationSec}s", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(dateFormat.format(Date(call.timestamp)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(stringResource(R.string.recent_sms, smsLogs.size), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        if (smsLogs.isEmpty()) {
                            Text(stringResource(R.string.no_sms_logs), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            smsLogs.take(5).forEach { sms ->
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("From: ${sms.sender}", fontWeight = FontWeight.SemiBold)
                                        Text(dateFormat.format(Date(sms.timestamp)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(sms.body, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Trusted Contacts & Call Blocker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text("Manage saved contacts & block unwanted phone numbers", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isPro) {
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    } else if (contactsList.isEmpty()) {
                        Text("No contacts synced yet from child device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        contactsList.forEach { contact ->
                            val isBlocked = blockedNumbersList.contains(contact.number)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (contact.name.isNotBlank()) contact.name else "Unknown Contact", fontWeight = FontWeight.SemiBold)
                                    Text(contact.number, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Block", style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Switch(
                                        checked = isBlocked,
                                        enabled = isPro,
                                        onCheckedChange = { checked ->
                                            val updatedList = if (checked) blockedNumbersList + contact.number else blockedNumbersList - contact.number
                                            scope.launch { firestoreManager.updateBlockedContacts(email, updatedList) }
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

// ============================================================================
// TAB 5: ANALYTICS & CHORES TAB
// ============================================================================
@Composable
fun AnalyticsTab(
    isPro: Boolean,
    email: String,
    parentPin: String?,
    pinInput: String,
    onPinInputChanged: (String) -> Unit,
    selectedRangeDays: Int,
    onRangeDaysSelected: (Int) -> Unit,
    rangeUsageStats: FirestoreManager.RangeUsageStats,
    choresList: List<FirestoreManager.ChoreTask>,
    newChoreTitle: String,
    onChoreTitleChanged: (String) -> Unit,
    newChoreBonusMins: Int,
    onChoreBonusMinsChanged: (Int) -> Unit,
    wellbeingStreak: FirestoreManager.WellbeingStreak,
    dailyLimitMinutes: Int,
    installedApps: List<AppInfo>,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope,
    onSignOut: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val rangeOptions = listOf(
                "5 Days" to 5,
                "7 Days" to 7,
                "15 Days" to 15,
                "1 Month (30d)" to 30,
                "6 Months" to 180,
                "12 Months (1 yr)" to 365,
                "24 Months (2 yrs)" to 730,
                "36 Months (3 yrs)" to 1095,
                "48 Months (4 yrs)" to 1460,
                "60 Months (5 yrs)" to 1825,
                "All Time" to -1
            )
            val currentLabel = rangeOptions.find { it.second == selectedRangeDays }?.first ?: "7 Days"

            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Historical Analytics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                if (!isPro) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                                }
                            }
                            Text("Usage trends & history across timeframes", style = MaterialTheme.typography.bodySmall)
                        }

                        var dropdownExpanded by remember { mutableStateOf(false) }

                        Box {
                            OutlinedButton(
                                onClick = { if (isPro) dropdownExpanded = true },
                                enabled = isPro
                            ) {
                                Text("📅 $currentLabel")
                            }
                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                rangeOptions.forEach { (label, days) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            onRangeDaysSelected(days)
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (!isPro) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))

                        val totalMinsAll = rangeUsageStats.totalMs / (1000 * 60)
                        val totalHrs = totalMinsAll / 60
                        val totalRemMins = totalMinsAll % 60

                        val avgMinsAll = rangeUsageStats.dailyAverageMs / (1000 * 60)
                        val avgHrs = avgMinsAll / 60
                        val avgRemMins = avgMinsAll % 60

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Total Screen Time", style = MaterialTheme.typography.labelSmall)
                                    Text("${totalHrs}h ${totalRemMins}m", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Daily Average", style = MaterialTheme.typography.labelSmall)
                                    Text("${avgHrs}h ${avgRemMins}m", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text("Daily Usage Trend", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))

                        val dailyPoints = rangeUsageStats.dailyTotals.toList().takeLast(14)
                        val maxDailyMs = (dailyPoints.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)
                        val primaryColor = MaterialTheme.colorScheme.primary

                        if (dailyPoints.isEmpty()) {
                            Text("No historical activity logs recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                                val width = size.width
                                val height = size.height
                                val barCount = dailyPoints.size
                                val barWidth = (width / (barCount * 1.8f)).coerceAtLeast(12f)
                                val spacing = (width - (barCount * barWidth)) / (barCount + 1)

                                dailyPoints.forEachIndexed { index, (_, ms) ->
                                    val barHeight = (ms.toFloat() / maxDailyMs.toFloat()) * (height - 30f)
                                    val left = spacing + index * (barWidth + spacing)
                                    val top = height - 20f - barHeight

                                    drawRoundRect(
                                        color = primaryColor,
                                        topLeft = Offset(left, top),
                                        size = Size(barWidth, barHeight.coerceAtLeast(4f)),
                                        cornerRadius = CornerRadius(6f, 6f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text("Top Apps Used in Selected Range", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))

                        val sortedAppTotals = rangeUsageStats.appTotals.toList().sortedByDescending { it.second }.take(5)
                        if (sortedAppTotals.isEmpty()) {
                            Text("No app activity logged.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            val topMaxMs = (sortedAppTotals.firstOrNull()?.second ?: 1L).coerceAtLeast(1L)
                            sortedAppTotals.forEach { (pkg, ms) ->
                                val appInfo = installedApps.find { it.packageName == pkg }
                                val displayName = appInfo?.name ?: pkg
                                val appMins = ms / (1000 * 60)
                                val appHrs = appMins / 60
                                val remMins = appMins % 60
                                val progress = (ms.toFloat() / topMaxMs.toFloat()).coerceIn(0f, 1f)

                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(displayName, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                                        Text(if (appHrs > 0) "${appHrs}h ${remMins}m" else "${remMins}m", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(6.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text("Export Activity Reports", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ActivityReportExporter.exportPdfReport(context, rangeUsageStats, currentLabel, email)
                                },
                                enabled = isPro,
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            ) {
                                Text("📄 Export PDF")
                            }

                            OutlinedButton(
                                onClick = {
                                    ActivityReportExporter.exportCsvReport(context, rangeUsageStats, currentLabel)
                                },
                                enabled = isPro,
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            ) {
                                Text("📊 Export CSV")
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Screen Time Rewards (\"Chores for Minutes\")", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Assign tasks & reward completed chores with bonus screen time", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newChoreTitle,
                            onValueChange = { if (it.length <= 100) onChoreTitleChanged(it) },
                            label = { Text("Chore (e.g. Finish Math Homework)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newChoreTitle.isNotBlank()) {
                                    scope.launch {
                                        firestoreManager.addChoreTask(email, newChoreTitle.trim(), newChoreBonusMins)
                                        onChoreTitleChanged("")
                                    }
                                }
                            },
                            enabled = newChoreTitle.isNotBlank()
                        ) {
                            Text("Add Task")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Reward Minutes: +${newChoreBonusMins}m", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        Row {
                            listOf(15, 30, 45, 60).forEach { mins ->
                                FilterChip(
                                    selected = newChoreBonusMins == mins,
                                    onClick = { onChoreBonusMinsChanged(mins) },
                                    label = { Text("+${mins}m") },
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (choresList.isEmpty()) {
                        Text("No active chores assigned.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        choresList.forEach { chore ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(chore.title, fontWeight = FontWeight.SemiBold)
                                    Text("Reward: +${chore.bonusMinutes} mins", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }

                                when {
                                    chore.isApprovedByParent -> {
                                        Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp)) {
                                            Text("✅ Granted (+${chore.bonusMinutes}m)", color = Color(0xFF2E7D32), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(6.dp))
                                        }
                                    }
                                    chore.isCompletedByChild -> {
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    firestoreManager.updateChoreStatus(email, chore.id, isCompleted = true, isApproved = true)
                                                    val newLimit = dailyLimitMinutes + chore.bonusMinutes
                                                    firestoreManager.updateDailyLimit(email, newLimit)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                        ) {
                                            Text("Approve & Grant +${chore.bonusMinutes}m")
                                        }
                                    }
                                    else -> {
                                        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(8.dp)) {
                                            Text("In Progress by Child", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Digital Wellbeing & Achievement Badges", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Child's habit streaks & unlocked digital trophies", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🔥 Under Limit Streak", style = MaterialTheme.typography.labelSmall)
                                Text("${wellbeingStreak.underLimitStreakDays} Days", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🌙 Bedtime Streak", style = MaterialTheme.typography.labelSmall)
                                Text("${wellbeingStreak.bedtimeStreakDays} Days", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Unlocked Achievement Badges:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    val badgeNames = mapOf(
                        "3_DAY_MASTER" to "🏆 3-Day Screen Time Master",
                        "7_DAY_CHAMP" to "🌟 7-Day Digital Wellbeing Champ",
                        "BEDTIME_HERO" to "🌙 Bedtime Hero Badge"
                    )

                    if (wellbeingStreak.earnedBadges.isEmpty()) {
                        Text("No achievement badges unlocked yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        wellbeingStreak.earnedBadges.forEach { badgeKey ->
                            badgeNames[badgeKey]?.let { badgeTitle ->
                                Surface(
                                    color = Color(0xFFE8F5E9),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    Text(badgeTitle, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Parent Security PIN & Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Protects System Settings and allows overlay unlock on child device", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) onPinInputChanged(it) },
                            label = { Text("4-Digit PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (pinInput.length == 4) {
                                    scope.launch {
                                        firestoreManager.updateParentPin(email, pinInput)
                                        PrefsManager.saveParentPin(context, pinInput)
                                    }
                                }
                            },
                            enabled = pinInput.length == 4
                        ) {
                            Text("Save PIN")
                        }
                    }
                    if (parentPin != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("✅ Parent PIN Active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(onClick = onSignOut) { Text(stringResource(R.string.sign_out)) }
                        OutlinedButton(onClick = onNavigateBack) { Text("Switch Role") }
                    }
                }
            }
        }
    }
}