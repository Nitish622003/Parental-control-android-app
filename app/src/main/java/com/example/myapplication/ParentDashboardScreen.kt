package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.messaging.FirebaseMessaging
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
                title = { Text(stringResource(R.string.parent_dashboard_title)) },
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

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Sign In or Register", style = MaterialTheme.typography.titleLarge)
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sign In / Register with Email")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("OR")
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onGoogleSignIn,
                modifier = Modifier.fillMaxWidth()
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
    var selectedRangeDays by remember { mutableStateOf(7) } // Default 7 days
    var rangeUsageStats by remember { mutableStateOf(FirestoreManager.RangeUsageStats()) }

    var newWebsiteInput by remember { mutableStateOf("") }
    var newKeywordInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }

    var appToSetLimitFor by remember { mutableStateOf<AppInfo?>(null) }
    var limitSliderValue by remember { mutableStateOf(30f) }

    val firestoreManager = remember { FirestoreManager() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Request Notification Permission for Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d("ParentDashboard", "Notification permission granted.")
        }
    }

    LaunchedEffect(email) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                scope.launch {
                    firestoreManager.updateParentFcmToken(email, token)
                }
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Profile & Subscription Banner
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.logged_in_as))
                    Text(email, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    val statusText = when {
                        userSubscription.tier == "PRO" -> stringResource(R.string.pro_active)
                        isPro -> stringResource(R.string.pro_trial_active, userSubscription.remainingTrialDays())
                        else -> stringResource(R.string.free_plan_active)
                    }

                    Surface(
                        color = if (isPro) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(statusText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            if (userSubscription.tier != "PRO") {
                                Button(onClick = { scope.launch { firestoreManager.upgradeToPro(email) } }) {
                                    Text(stringResource(R.string.upgrade_to_pro))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(onClick = onSignOut) { Text(stringResource(R.string.sign_out)) }
                        OutlinedButton(onClick = onNavigateBack) { Text(stringResource(R.string.back)) }
                    }
                }
            }
        }

        // Child Device Health & Live Status
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Device Health & Activity Status", style = MaterialTheme.typography.titleLarge)
                    Text("Live battery, connection, and screen usage checker", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (deviceHealth != null) {
                        val health = deviceHealth!!
                        val secondsAgo = ((System.currentTimeMillis() - health.lastActiveTimestamp) / 1000).coerceAtLeast(0)
                        val minsAgo = secondsAgo / 60

                        // 1. Activity Status Badge
                        Surface(
                            color = if (health.isScreenOn) androidx.compose.ui.graphics.Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val appInfo = installedApps.find { it.packageName == health.activeAppName }
                                val activeName = appInfo?.name ?: health.activeAppName
                                val statusTitle = if (health.isScreenOn) "🟢 Currently Active" else "💤 Idle (Screen OFF)"
                                val statusDesc = if (health.isScreenOn) {
                                    if (activeName.isNotBlank()) "Using $activeName ($secondsAgo s ago)" else "Screen ON ($secondsAgo s ago)"
                                } else {
                                    "Last active $minsAgo mins ago"
                                }

                                Column {
                                    Text(statusTitle, fontWeight = FontWeight.Bold, color = if (health.isScreenOn) androidx.compose.ui.graphics.Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface)
                                    Text(statusDesc, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 2. Battery & Connection Metrics Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Battery Gauge
                            val batteryColor = when {
                                health.batteryLevel > 50 -> androidx.compose.ui.graphics.Color(0xFF4CAF50)
                                health.batteryLevel > 20 -> androidx.compose.ui.graphics.Color(0xFFFF9800)
                                else -> androidx.compose.ui.graphics.Color(0xFFF44336)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (health.isCharging) "⚡ ${health.batteryLevel}%" else "🔋 ${health.batteryLevel}%",
                                    fontWeight = FontWeight.Bold,
                                    color = batteryColor,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (health.isCharging) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("(Charging)", style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            // Connection Type
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📶 ${health.connectionType}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (health.batteryLevel < 15) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("⚠️ Low Battery Warning: Child's battery is at ${health.batteryLevel}%!", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        Text("Waiting for child device status check...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Vehicle Speed & Driving Safety
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Vehicle Speed & Driving Safety", style = MaterialTheme.typography.titleLarge)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text("Monitor child speed & set high-speed warning threshold", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Max Allowed Speed Threshold: $maxSpeedLimitKmH km/h", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = maxSpeedLimitKmH.toFloat(),
                        enabled = isPro,
                        onValueChange = { maxSpeedLimitKmH = it.toInt() },
                        onValueChangeFinished = {
                            scope.launch { firestoreManager.updateMaxSpeedLimit(email, maxSpeedLimitKmH) }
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

        // 2. Instant Remote Lock
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isRemoteLocked) androidx.compose.ui.graphics.Color(0xFFFFF0F0) else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.instant_remote_lock), style = MaterialTheme.typography.titleLarge)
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
                            onCheckedChange = { checked -> scope.launch { firestoreManager.updateRemoteLockStatus(email, checked) } }
                        )
                    }
                    if (!isPro) {
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Remote Screen View & Stream
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Live Screen View & Stream", style = MaterialTheme.typography.titleLarge)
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
                            onClick = {
                                scope.launch { firestoreManager.requestQuickScreenshot(email) }
                            },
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

                    // Display Frame
                    if (liveScreenFrame != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val (base64Frame, timestamp) = liveScreenFrame!!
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
                            shape = MaterialTheme.shapes.medium,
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
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                                    ) {
                                        Text(
                                            text = if (isLiveStreamingActive) "🔴 LIVE STREAM (${secondsAgo}s ago)" else "📸 Snapshot (${secondsAgo}s ago)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = androidx.compose.ui.graphics.Color.White,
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

        // Screen Time Rewards & Chores
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Screen Time Rewards (\"Chores for Minutes\")", style = MaterialTheme.typography.titleLarge)
                    Text("Assign tasks & reward completed chores with bonus screen time", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Add Chore Input Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newChoreTitle,
                            onValueChange = { if (it.length <= 100) newChoreTitle = it },
                            label = { Text("Chore (e.g. Finish Math Homework)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newChoreTitle.isNotBlank()) {
                                    scope.launch {
                                        firestoreManager.addChoreTask(email, newChoreTitle.trim(), newChoreBonusMins)
                                        newChoreTitle = ""
                                    }
                                }
                            },
                            enabled = newChoreTitle.isNotBlank()
                        ) {
                            Text("Add Task")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Reward Selector Row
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
                                    onClick = { newChoreBonusMins = mins },
                                    label = { Text("+${mins}m") },
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Active Chores List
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
                                        Surface(color = androidx.compose.ui.graphics.Color(0xFFE8F5E9), shape = MaterialTheme.shapes.small) {
                                            Text("✅ Granted (+${chore.bonusMinutes}m)", color = androidx.compose.ui.graphics.Color(0xFF2E7D32), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(6.dp))
                                        }
                                    }
                                    chore.isCompletedByChild -> {
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    firestoreManager.updateChoreStatus(email, chore.id, isCompleted = true, isApproved = true)
                                                    // Grant bonus time directly to daily limit!
                                                    val newLimit = dailyLimitMinutes + chore.bonusMinutes
                                                    firestoreManager.updateDailyLimit(email, newLimit)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF2E7D32))
                                        ) {
                                            Text("Approve & Grant +${chore.bonusMinutes}m")
                                        }
                                    }
                                    else -> {
                                        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.small) {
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

        // Digital Wellbeing & Achievement Badges
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Digital Wellbeing & Achievement Badges", style = MaterialTheme.typography.titleLarge)
                    Text("Child's habit streaks & unlocked digital trophies", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🔥 Under Limit Streak", style = MaterialTheme.typography.labelSmall)
                                Text("${wellbeingStreak.underLimitStreakDays} Days", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.weight(1f).padding(start = 4.dp)) {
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
                                    color = androidx.compose.ui.graphics.Color(0xFFE8F5E9),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    Text(badgeTitle, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color(0xFF2E7D32), modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Remote Audio Check-In
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Remote Audio Check-In", style = MaterialTheme.typography.titleLarge)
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

                    if (!isPro) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }

                    if (audioSnippet != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val (base64M4a, timestamp) = audioSnippet!!
                        val minsAgo = ((System.currentTimeMillis() - timestamp) / (1000 * 60)).coerceAtLeast(0)

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.medium,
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
                                            isAudioPlaying = true
                                            player.setOnCompletionListener {
                                                isAudioPlaying = false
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

        // 3. Parent Security PIN
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Parent Security PIN", style = MaterialTheme.typography.titleLarge)
                    Text("Protects System Settings and allows overlay unlock on child device", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pinInput = it },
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
                }
            }
        }

        // 4. Global Screen Time Limit
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.screen_time_limit), style = MaterialTheme.typography.titleLarge)
                    val totalMinutes = usageStats.values.sum() / (1000 * 60)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.used_time, totalMinutes, dailyLimitMinutes), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    if (totalMinutes >= dailyLimitMinutes) {
                        Text(stringResource(R.string.limit_reached), color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(stringResource(R.string.daily_allowance, dailyLimitMinutes))
                    Slider(
                        value = dailyLimitMinutes.toFloat(),
                        onValueChange = { dailyLimitMinutes = it.toInt() },
                        onValueChangeFinished = {
                            scope.launch { firestoreManager.updateDailyLimit(email, dailyLimitMinutes) }
                        },
                        valueRange = 15f..480f,
                        steps = 30
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onNavigateToLocation,
                        enabled = isPro
                    ) {
                        Text(stringResource(R.string.view_live_map) + if (!isPro) " (👑 PRO)" else "")
                    }
                }
            }
        }

        // Category-Based Time Limits
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Category Time Limits", style = MaterialTheme.typography.titleLarge)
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
                        // Calculate total used minutes for this category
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
                                    categoryTimeLimits = updated
                                },
                                onValueChangeFinished = {
                                    scope.launch { firestoreManager.updateCategoryTimeLimits(email, categoryTimeLimits) }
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

        // Multi-Range Historical Analytics & Usage Chart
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

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Historical Analytics", style = MaterialTheme.typography.titleLarge)
                                if (!isPro) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                                }
                            }
                            Text("Usage trends & history across timeframes", style = MaterialTheme.typography.bodySmall)
                        }

                        // Range Selector Dropdown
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
                                            selectedRangeDays = days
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

                        // Summary Statistics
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
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Total Screen Time", style = MaterialTheme.typography.labelSmall)
                                    Text("${totalHrs}h ${totalRemMins}m", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Daily Average", style = MaterialTheme.typography.labelSmall)
                                    Text("${avgHrs}h ${avgRemMins}m", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Custom Canvas Bar Chart for Daily Trends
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

                                dailyPoints.forEachIndexed { index, (dateKey, ms) ->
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

                        // Top Apps in Range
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

                        // Export Reports Controls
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

        // 5. Bedtime / Schedule Mode
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.bedtime_schedule_title), style = MaterialTheme.typography.titleLarge)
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
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("School & Study Focus Mode", style = MaterialTheme.typography.titleLarge)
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
                                        val updatedDays = if (isSelected) {
                                            focusSchedule.daysOfWeek - dayConst
                                        } else {
                                            focusSchedule.daysOfWeek + dayConst
                                        }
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

        // Forced SafeSearch & Restricted Mode
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Forced SafeSearch", style = MaterialTheme.typography.titleLarge)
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

        // 6. Web Filtering (Chrome)
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.web_filtering_title), style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newWebsiteInput,
                            onValueChange = { if (it.length <= 100) newWebsiteInput = it },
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
                                        newWebsiteInput = ""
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

        // 7. YouTube Content Filtering
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.youtube_filtering_title), style = MaterialTheme.typography.titleLarge)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text(stringResource(R.string.youtube_filtering_desc), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newKeywordInput,
                            onValueChange = { if (it.length <= 100) newKeywordInput = it },
                            label = { Text(stringResource(R.string.youtube_hint)) },
                            enabled = isPro,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newKeywordInput.isNotBlank() && !blockedKeywords.contains(newKeywordInput.trim().lowercase())) {
                                    val newKeywords = blockedKeywords + newKeywordInput.trim().lowercase()
                                    scope.launch {
                                        firestoreManager.updateBlockedKeywords(email, newKeywords)
                                        newKeywordInput = ""
                                    }
                                }
                            },
                            enabled = isPro
                        ) {
                            Text(stringResource(R.string.add))
                        }
                    }

                    if (!isPro) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    blockedKeywords.forEach { keyword ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(keyword)
                            TextButton(onClick = {
                                val newKeywords = blockedKeywords - keyword
                                scope.launch { firestoreManager.updateBlockedKeywords(email, newKeywords) }
                            }) {
                                Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Smart Anti-Bullying & Harassment Protection
        item {
            val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Anti-Bullying & Harassment Protection", style = MaterialTheme.typography.titleLarge)
                        if (!isPro) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(onClick = {}, label = { Text(stringResource(R.string.pro_badge)) })
                        }
                    }
                    Text("Filters playful banter & flags targeted attacks or persistent harassment", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Detection Sensitivity Level:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        FilterChip(
                            selected = bullyingSensitivity == "STRICT",
                            enabled = isPro,
                            onClick = {
                                bullyingSensitivity = "STRICT"
                                scope.launch { firestoreManager.updateBullyingSensitivity(email, "STRICT") }
                            },
                            label = { Text("Strict") }
                        )
                        FilterChip(
                            selected = bullyingSensitivity == "BALANCED",
                            enabled = isPro,
                            onClick = {
                                bullyingSensitivity = "BALANCED"
                                scope.launch { firestoreManager.updateBullyingSensitivity(email, "BALANCED") }
                            },
                            label = { Text("Balanced (Default)") }
                        )
                        FilterChip(
                            selected = bullyingSensitivity == "SEVERE_ONLY",
                            enabled = isPro,
                            onClick = {
                                bullyingSensitivity = "SEVERE_ONLY"
                                scope.launch { firestoreManager.updateBullyingSensitivity(email, "SEVERE_ONLY") }
                            },
                            label = { Text("Severe Only") }
                        )
                    }

                    if (!isPro) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stringResource(R.string.pro_feature_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Flagged Harassment & Bullying Incidents (${bullyingAlertsList.size}):", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (bullyingAlertsList.isEmpty()) {
                            Text("No toxic language or harassment incidents detected.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            bullyingAlertsList.take(5).forEach { alert ->
                                Surface(
                                    color = if (alert.severity == "HIGH") androidx.compose.ui.graphics.Color(0xFFFFF0F0) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = MaterialTheme.shapes.small,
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
        }

        // 8. Call & SMS Logs
        item {
            val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.call_sms_logs_title), style = MaterialTheme.typography.titleLarge)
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

        // Trusted Contacts Manager & Call Blocker
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Trusted Contacts & Call Blocker", style = MaterialTheme.typography.titleLarge)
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
                                            val updatedList = if (checked) {
                                                blockedNumbersList + contact.number
                                            } else {
                                                blockedNumbersList - contact.number
                                            }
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

        // 9. App Blocker & Limits Section
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_blocker_title), style = MaterialTheme.typography.titleLarge)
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

            ElevatedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.name, fontWeight = FontWeight.SemiBold)
                            Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                    val newAllowed = if (checked) {
                                        alwaysAllowedApps + app.packageName
                                    } else {
                                        alwaysAllowedApps - app.packageName
                                    }
                                    scope.launch { firestoreManager.updateAlwaysAllowedApps(email, newAllowed) }
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(stringResource(R.string.block), style = MaterialTheme.typography.bodySmall)
                            Switch(
                                checked = isBlocked,
                                onCheckedChange = { checked ->
                                    if (!isPro && !isBlocked && blockedApps.size >= 3) {
                                        // Blocked by free plan limit
                                    } else {
                                        val newApps = if (checked) {
                                            blockedApps + app.packageName
                                        } else {
                                            blockedApps - app.packageName
                                        }
                                        scope.launch { firestoreManager.updateBlockedApps(email, newApps) }
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            limitSliderValue = (currentLimit ?: 30).toFloat()
                            appToSetLimitFor = app
                        },
                        enabled = !isAlwaysAllowed && isPro,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (currentLimit == null) stringResource(R.string.set_time_limit) else stringResource(R.string.edit_time_limit))
                    }
                }
            }
        }
    }

    // Dialog for setting app-specific limits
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