package com.example.myapplication

import android.Manifest
import android.annotation.SuppressLint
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.theme.LocalGlassTokens
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildSetupScreen(
    onNavigateBack: () -> Unit,
    currentTheme: String = AppThemes.SYSTEM,
    currentFps: Int = 30,
    onThemeChanged: (String) -> Unit = {},
    onFpsChanged: (Int) -> Unit = {}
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

    var familyId by remember { mutableStateOf(PrefsManager.getFamilyId(context) ?: "") }
    val isSetupComplete = familyId.isNotBlank() && hasUsageStatsPermission && hasOverlayPermission && hasDeviceAdmin && hasLocationPermission && hasBackgroundLocationPermission && hasTelephonyPermissions
    val deviceId = remember { PrefsManager.getOrCreateDeviceId(context) }

    val countryInfo = remember { CountryDetector.detectCountry(context) }
    var pairingCodeInput by remember { mutableStateOf("") }
    var childNicknameInput by remember { mutableStateOf(DeviceInfoHelper.getDefaultDeviceName()) }
    var isClaimingCode by remember { mutableStateOf(false) }
    var pairingErrorMessage by remember { mutableStateOf<String?>(null) }

    var isBatteryOptIgnored by remember { mutableStateOf(BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)) }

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
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AccentGradient)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChildCare,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (familyId.isNotBlank()) "Child Companion" else "Device Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showThemePicker = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Themes",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    CountryBadge(countryInfo = countryInfo)
                    Spacer(modifier = Modifier.width(6.dp))
                    OutlinedButton(
                        onClick = {
                            if (familyId.isNotBlank() && PrefsManager.isParentPinSet(context)) {
                                showExitPinDialog = true
                            } else {
                                onNavigateBack()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 6.dp).height(36.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exit", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
            if (familyId.isNotBlank()) {
                // ==========================================
                // CHILD ACTIVE MODE VIEW
                // ==========================================

                // Incomplete setup banner if any permissions missing
                if (grantedCount < 8) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BrandAmberContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "${8 - grantedCount} Permissions Pending",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BrandOnAmberContainer,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Grant permissions to enable full guardian protection",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandOnAmberContainer.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = {
                                        if (!hasUsageStatsPermission) context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                        else if (!hasOverlayPermission) context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                                        else if (!hasLocationPermission) locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                        else if (!hasTelephonyPermissions) telephonyLauncher.launch(arrayOf(Manifest.permission.READ_CALL_LOG, Manifest.permission.RECEIVE_SMS))
                                        else if (!hasMicrophonePermission) microphoneLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        else if (!hasContactsPermission) contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                                        else if (!isBatteryOptIgnored) BatteryOptimizationHelper.requestIgnoreBatteryOptimization(context)
                                    }
                                ) {
                                    Text("Grant", fontWeight = FontWeight.Bold, color = BrandOnAmberContainer)
                                }
                            }
                        }
                    }
                }

                // Protected Active Status Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(tokens, cornerRadius = 28.dp)
                            .innerHighlight(cornerRadius = 28.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGradient)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Device Protection Active",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Managed by: $familyId",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // High-Impact Modern SOS Button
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
                                            }
                                        }.addOnFailureListener {
                                            scope.launch {
                                                firestoreManager.sendSosAlert(familyId, 0.0, 0.0)
                                                isSosSending = false
                                            }
                                        }
                                    } catch (e: SecurityException) {
                                        isSosSending = false
                                    }
                                },
                                enabled = !isSosSending,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandRose,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                            ) {
                                if (isSosSending) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Icon(Icons.Rounded.Emergency, contentDescription = null, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("SEND EMERGENCY SOS", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Emergency Call 112
                            OutlinedButton(
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:112"))
                                    context.startActivity(dialIntent)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BrandRose.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Icon(Icons.Rounded.Phone, contentDescription = null, tint = BrandRose, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Emergency Call (112)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = BrandRose)
                            }
                        }
                    }
                }

                // Screen Time Remaining & Allowance Card
                item {
                    var dailyLimitMinutes by remember { mutableStateOf(120) }
                    LaunchedEffect(familyId) {
                        firestoreManager.getDailyLimitFlow(familyId).collect { dailyLimitMinutes = it }
                    }
                    val todayUsedMinutes = remember { DeviceInfoHelper.getTodayScreenTimeMinutes(context) }
                    val remainingMinutes = (dailyLimitMinutes - todayUsedMinutes).coerceAtLeast(0)
                    val progressFraction = (todayUsedMinutes.toFloat() / dailyLimitMinutes.toFloat()).coerceIn(0f, 1f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(tokens, cornerRadius = 24.dp)
                            .innerHighlight(cornerRadius = 24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.HourglassBottom, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("My Screen Time Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (remainingMinutes > 30) BrandEmeraldContainer else BrandRoseContainer
                                ) {
                                    Text(
                                        text = "${remainingMinutes}m left",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (remainingMinutes > 30) BrandOnEmeraldContainer else BrandOnRoseContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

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
                                Text("Daily Limit: ${dailyLimitMinutes}m", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Quick Focus / Study Session Banner (if parent triggered focus preset)
                item {
                    var quickFocus by remember { mutableStateOf(FirestoreManager.QuickFocusPreset()) }
                    LaunchedEffect(familyId) {
                        firestoreManager.getQuickFocusPresetFlow(familyId).collect { quickFocus = it }
                    }

                    if (quickFocus.isActive && !quickFocus.isExpired()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = BrandIndigoContainer,
                            border = BorderStroke(1.dp, BrandIndigo.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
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
                                    Column {
                                        Text(
                                            text = quickFocus.name.ifBlank { "Study Focus Mode" },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandOnIndigoContainer,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Distracting apps locked for quiet study time",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandOnIndigoContainer.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BrandIndigo
                                ) {
                                    Text(
                                        text = "${quickFocus.remainingMinutes()}m left",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bedtime & Sleep Downtime Card
                item {
                    var bedtimeSchedule by remember { mutableStateOf(FirestoreManager.BedtimeSchedule()) }
                    LaunchedEffect(familyId) {
                        firestoreManager.getBedtimeScheduleFlow(familyId).collect { if (it != null) bedtimeSchedule = it }
                    }

                    if (bedtimeSchedule.isEnabled) {
                        val startStr = String.format(java.util.Locale.US, "%02d:%02d", bedtimeSchedule.startHour, bedtimeSchedule.startMinute)
                        val endStr = String.format(java.util.Locale.US, "%02d:%02d", bedtimeSchedule.endHour, bedtimeSchedule.endMinute)

                        val nowCal = java.util.Calendar.getInstance()
                        val currentMinutes = nowCal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + nowCal.get(java.util.Calendar.MINUTE)
                        val startTotal = bedtimeSchedule.startHour * 60 + bedtimeSchedule.startMinute
                        val endTotal = bedtimeSchedule.endHour * 60 + bedtimeSchedule.endMinute
                        val isCurrentlyBedtime = if (startTotal > endTotal) {
                            currentMinutes >= startTotal || currentMinutes < endTotal
                        } else {
                            currentMinutes in startTotal until endTotal
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassCard(tokens, cornerRadius = 24.dp)
                                .innerHighlight(cornerRadius = 24.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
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
                                                .background(if (isCurrentlyBedtime) BrandRoseContainer else MaterialTheme.colorScheme.primaryContainer)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bedtime,
                                                contentDescription = null,
                                                tint = if (isCurrentlyBedtime) BrandRose else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Bedtime & Sleep Schedule",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "$startStr to $endStr daily",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isCurrentlyBedtime) BrandRoseContainer else BrandEmeraldContainer
                                    ) {
                                        Text(
                                            text = if (isCurrentlyBedtime) "Sleep Lock Active" else "Scheduled Tonight",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrentlyBedtime) BrandOnRoseContainer else BrandOnEmeraldContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = if (isCurrentlyBedtime)
                                        "Device is currently in sleep mode. Only emergency calls and essential contacts are available."
                                    else
                                        "Phone automatically locks at $startStr for healthy sleep habits and unlocks at $endStr.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // App Rules & Daily Limits Card
                item {
                    var appLimits by remember { mutableStateOf(mapOf<String, Int>()) }
                    var blockedApps by remember { mutableStateOf(listOf<String>()) }
                    LaunchedEffect(familyId) {
                        launch { firestoreManager.getAppTimeLimitsFlow(familyId).collect { appLimits = it } }
                        launch { firestoreManager.getBlockedAppsFlow(familyId).collect { blockedApps = it } }
                    }

                    if (appLimits.isNotEmpty() || blockedApps.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassCard(tokens, cornerRadius = 24.dp)
                                .innerHighlight(cornerRadius = 24.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AppBlocking, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "App Rules & Limits",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Daily usage allowances set by your parent",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                if (appLimits.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        appLimits.entries.take(5).forEach { (pkg, limitMins) ->
                                            val appName = pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainer,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(appName, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                                    }
                                                    Text("${limitMins}m / day", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
                            }
                        }
                    }
                }

                // Ask Parents for Extra Time Card
                item {
                    var selectedMinutes by remember { mutableStateOf(15) }
                    var selectedReason by remember { mutableStateOf("Finishing homework") }
                    var isSendingRequest by remember { mutableStateOf(false) }
                    var requestSentSuccess by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(tokens, cornerRadius = 24.dp)
                            .innerHighlight(cornerRadius = 24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.MoreTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ask Parents for Extra Time", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Need more time to study or finish an assignment? Send a quick request to your parents.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(15, 30, 60).forEach { mins ->
                                    val isSelected = selectedMinutes == mins
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedMinutes = mins },
                                        label = { Text("+$mins mins", fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = selectedReason,
                                onValueChange = { selectedReason = it },
                                label = { Text("Reason for Parent") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            if (requestSentSuccess) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BrandEmeraldContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Request for +${selectedMinutes}m sent! Waiting for parent approval.", style = MaterialTheme.typography.bodySmall, color = BrandOnEmeraldContainer, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            } else {
                                Button(
                                    onClick = {
                                        isSendingRequest = true
                                        scope.launch {
                                            val devId = PrefsManager.getOrCreateDeviceId(context)
                                            val devName = DeviceInfoHelper.getDefaultDeviceName()
                                            firestoreManager.requestTimeExtension(familyId, selectedMinutes, selectedReason, devId, devName)
                                            isSendingRequest = false
                                            requestSentSuccess = true
                                        }
                                    },
                                    enabled = !isSendingRequest && familyId.isNotBlank(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(46.dp)
                                ) {
                                    if (isSendingRequest) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                    } else {
                                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Send Request to Parent", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Chores & Screen Time Rewards Card
                item {
                    var chores by remember { mutableStateOf(listOf<FirestoreManager.ChoreTask>()) }
                    LaunchedEffect(familyId) {
                        firestoreManager.getChoreTasksFlow(familyId).collect { chores = it }
                    }

                    if (chores.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassCard(tokens, cornerRadius = 24.dp)
                                .innerHighlight(cornerRadius = 24.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("My Chores & Bonus Time", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                chores.forEach { chore ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(chore.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                Text("Reward: +${chore.bonusMinutes} min bonus", style = MaterialTheme.typography.bodySmall, color = BrandEmerald, fontWeight = FontWeight.SemiBold)
                                            }

                                            when {
                                                chore.isApprovedByParent -> {
                                                    Surface(color = BrandEmeraldContainer, shape = RoundedCornerShape(8.dp)) {
                                                        Text("Approved", color = BrandOnEmeraldContainer, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                                    }
                                                }
                                                chore.isCompletedByChild -> {
                                                    Surface(color = BrandAmberContainer, shape = RoundedCornerShape(8.dp)) {
                                                        Text("Pending Approval", color = BrandOnAmberContainer, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                                    }
                                                }
                                                else -> {
                                                    Button(
                                                        onClick = {
                                                            scope.launch {
                                                                firestoreManager.updateChoreStatus(familyId, chore.id, isCompleted = true, isApproved = false)
                                                            }
                                                        },
                                                        shape = RoundedCornerShape(10.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald)
                                                    ) {
                                                        Text("Mark Done")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Streaks & Achievements Card
                item {
                    var wellbeingStreak by remember { mutableStateOf(FirestoreManager.WellbeingStreak()) }
                    LaunchedEffect(familyId) {
                        firestoreManager.getWellbeingStreakFlow(familyId).collect { wellbeingStreak = it }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(tokens, cornerRadius = 24.dp)
                            .innerHighlight(cornerRadius = 24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("My Achievements & Streaks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = BrandAmberContainer,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("${wellbeingStreak.underLimitStreakDays} Days", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = BrandOnAmberContainer)
                                        Text("Under Limit", style = MaterialTheme.typography.labelSmall, color = BrandOnAmberContainer)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("${wellbeingStreak.bedtimeStreakDays} Days", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        Text("Bedtime Streak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                }
                            }
                        }
                    }
                }

                // Tamper-Proof Managed Companion Policy Card (Child Lockout)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(tokens, cornerRadius = 24.dp)
                            .innerHighlight(cornerRadius = 24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Tamper-Proof Managed Companion", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Governed exclusively from Parent Dashboard", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    val maskedEmail = if (familyId.contains("@")) {
                                        val parts = familyId.split("@")
                                        val userPart = parts[0]
                                        val maskedUser = if (userPart.length > 2) userPart.first() + "***" + userPart.last() else "***"
                                        "$maskedUser@${parts[1]}"
                                    } else familyId

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Paired Parent:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(maskedEmail, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Verified Country:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${countryInfo.flagEmoji} ${countryInfo.countryName} (${countryInfo.countryCode})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Unpair Authorization:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Parent Remote Only", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Notice: Unpairing can only be performed remotely from the Parent Dashboard. Manual unpairing and deactivation are locked on this companion node to ensure child safety.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // ==========================================
                // SETUP WIZARD VIEW (BEFORE PAIRING)
                // ==========================================

                // 1. PIN THE 6-DIGIT PAIRING CARD AT THE VERY TOP
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(tokens, cornerRadius = 24.dp)
                            .innerHighlight(cornerRadius = 24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Icon(Icons.Rounded.PhonelinkSetup, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Pair with Parent Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Enter 6-digit code shown on Parent Dashboard", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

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

                            val allPermissionsGranted = hasUsageStatsPermission && hasOverlayPermission && hasDeviceAdmin && hasLocationPermission && hasBackgroundLocationPermission && hasTelephonyPermissions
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
                                                    pairingErrorMessage = "Invalid pairing code. Please verify the code on the Parent Dashboard."
                                                }
                                                is FirestoreManager.PairingClaimResult.Expired -> {
                                                    pairingErrorMessage = "This pairing code has expired. Please generate a new code on the Parent Dashboard."
                                                }
                                                is FirestoreManager.PairingClaimResult.AlreadyClaimed -> {
                                                    pairingErrorMessage = "This pairing code has already been claimed. Please generate a fresh code."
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
                                    Text("Verifying Code...", style = MaterialTheme.typography.labelLarge)
                                } else {
                                    Text(
                                        text = when {
                                            pairingCodeInput.length < 6 -> "Enter 6-Digit Pairing Code"
                                            else -> "Verify Code & Connect Device"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Pair first using the 6-digit code. Permissions can be granted below or anytime after connecting.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 2. ONBOARDING CHECKLIST & PERMISSIONS SECTION
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(tokens, cornerRadius = 24.dp)
                            .innerHighlight(cornerRadius = 24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Device Permissions Checklist",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Grant required permissions for full guardian enforcement",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (grantedCount == 8) BrandEmeraldContainer else MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "$grantedCount of 8 Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (grantedCount == 8) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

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
                        description = "Displays the lock screen shield when screen limits or bedtimes expire.",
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
                        description = "Allows live map tracking, safe zones geofencing, and overspeed alerts.",
                        icon = Icons.Rounded.LocationOn,
                        isGranted = hasLocationPermission && hasBackgroundLocationPermission,
                        onClick = {
                            locationLauncher.launch(arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ))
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
                            telephonyLauncher.launch(arrayOf(
                                Manifest.permission.READ_CALL_LOG,
                                Manifest.permission.RECEIVE_SMS,
                                Manifest.permission.READ_SMS
                            ))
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
                        description = "Allows parents to inspect address book and block unwanted phone callers.",
                        icon = Icons.Rounded.Contacts,
                        isGranted = hasContactsPermission,
                        onClick = { contactsLauncher.launch(Manifest.permission.READ_CONTACTS) }
                    )
                }

                item {
                    PermissionCard(
                        title = "Unrestricted Battery Background",
                        description = "Prevents system task-killers from freezing protection when phone is locked.",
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

    if (showExitPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showExitPinDialog = false
                exitPinInput = ""
                exitPinError = false
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Parent PIN Required", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        "To prevent children from turning off protection, enter the Parent PIN to return to mode selection.",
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
                Button(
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
                ) {
                    Text("Confirm")
                }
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
                    "Your parent has remotely unlinked this phone and released all parental controls. Device administrator and protection policies have been deactivated.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { showUnpairedByParentDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("OK")
                }
            }
        )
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
                cornerRadius = 20.dp
            )
            .innerHighlight(cornerRadius = 20.dp)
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
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isGranted) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Icon(
                    imageVector = if (isGranted) Icons.Rounded.CheckCircle else icon,
                    contentDescription = null,
                    tint = if (isGranted) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!isGranted) {
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Grant", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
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
