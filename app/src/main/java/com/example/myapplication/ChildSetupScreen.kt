package com.example.myapplication

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import android.content.ComponentName
import android.app.admin.DevicePolicyManager
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.location.LocationServices
import android.annotation.SuppressLint
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildSetupScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasUsageStatsPermission by remember { mutableStateOf(checkUsageStatsPermission(context)) }
    var hasOverlayPermission by remember { mutableStateOf(checkOverlayPermission(context)) }
    var hasDeviceAdmin by remember { mutableStateOf(checkDeviceAdmin(context)) }
    var hasTelephonyPermissions by remember { mutableStateOf(checkTelephonyPermissions(context)) }
    var hasMicrophonePermission by remember { mutableStateOf(checkMicrophonePermission(context)) }
    var hasContactsPermission by remember { mutableStateOf(checkContactsPermission(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasUsageStatsPermission = checkUsageStatsPermission(context)
                hasOverlayPermission = checkOverlayPermission(context)
                hasDeviceAdmin = checkDeviceAdmin(context)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.child_setup_title), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold) },
                actions = {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("🚪 Dev Exit", style = MaterialTheme.typography.labelSmall)
                    }
                    LanguageSelectorDropdown()
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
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
            Text(
                text = stringResource(R.string.required_permissions),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.permissions_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            PermissionItem(
                title = stringResource(R.string.perm_app_usage),
                description = stringResource(R.string.perm_app_usage_desc),
                isGranted = hasUsageStatsPermission,
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            PermissionItem(
                title = "Display Over Other Apps",
                description = "Required to show blocking screens when time limits are reached.",
                isGranted = hasOverlayPermission,
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            PermissionItem(
                title = "Prevent Uninstall",
                description = "Required to prevent the child from deleting this app.",
                isGranted = hasDeviceAdmin,
                onClick = {
                    val componentName = ComponentName(context, MyDeviceAdminReceiver::class.java)
                    val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                        putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName)
                        putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "This is required to protect the app from being uninstalled.")
                    }
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            var hasLocationPermission by remember { mutableStateOf(checkLocationPermission(context)) }
            var hasBackgroundLocationPermission by remember { mutableStateOf(checkBackgroundLocationPermission(context)) }
            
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
            
            PermissionItem(
                title = "Location Tracking",
                description = "Required for parent to track location and set geofences. Must allow 'All the time'.",
                isGranted = hasLocationPermission && hasBackgroundLocationPermission,
                onClick = {
                    locationLauncher.launch(arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            var hasTelephonyPermissions by remember { mutableStateOf(checkTelephonyPermissions(context)) }
            val telephonyLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->
                hasTelephonyPermissions = permissions.getOrDefault(Manifest.permission.READ_CALL_LOG, false) &&
                                           permissions.getOrDefault(Manifest.permission.RECEIVE_SMS, false)
            }

            PermissionItem(
                title = "Call & SMS Access",
                description = "Required to log incoming/outgoing calls and text messages for parent safety monitoring.",
                isGranted = hasTelephonyPermissions,
                onClick = {
                    telephonyLauncher.launch(arrayOf(
                        Manifest.permission.READ_CALL_LOG,
                        Manifest.permission.RECEIVE_SMS,
                        Manifest.permission.READ_SMS
                    ))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            var hasMicrophonePermission by remember { mutableStateOf(checkMicrophonePermission(context)) }
            val microphoneLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                hasMicrophonePermission = isGranted
            }

            PermissionItem(
                title = "Microphone Access",
                description = "Required for remote emergency audio check-in.",
                isGranted = hasMicrophonePermission,
                onClick = {
                    microphoneLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            var hasContactsPermission by remember { mutableStateOf(checkContactsPermission(context)) }
            val contactsLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                hasContactsPermission = isGranted
            }

            PermissionItem(
                title = "Contacts Access",
                description = "Required to sync saved contacts for parent trust management and call blocking.",
                isGranted = hasContactsPermission,
                onClick = {
                    contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            var familyId by remember { mutableStateOf(PrefsManager.getFamilyId(context) ?: "") }
            val isSetupComplete = familyId.isNotBlank() && hasUsageStatsPermission && hasOverlayPermission && hasDeviceAdmin && hasLocationPermission && hasBackgroundLocationPermission && hasTelephonyPermissions

            if (isSetupComplete) {
                // Show SOS Screen
                val firestoreManager = remember { FirestoreManager() }
                val scope = rememberCoroutineScope()
                var isSosSending by remember { mutableStateOf(false) }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFFFF0F0))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Monitoring Active",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD32F2F)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This device is protected and monitored by your parent.",
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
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
                                                // Fallback if location isn't immediately available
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
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD32F2F),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().height(64.dp)
                        ) {
                            if (isSosSending) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("🚨 SEND SOS ALERT", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Chores Checklist
                        var chores by remember { mutableStateOf(listOf<FirestoreManager.ChoreTask>()) }
                        LaunchedEffect(familyId) {
                            firestoreManager.getChoreTasksFlow(familyId).collect { chores = it }
                        }

                        if (chores.isNotEmpty()) {
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("📋 My Chores & Bonus Time", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    chores.forEach { chore ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(chore.title, fontWeight = FontWeight.SemiBold)
                                                Text("Reward: +${chore.bonusMinutes} mins", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                            }

                                            when {
                                                chore.isApprovedByParent -> {
                                                    Surface(color = Color(0xFFE8F5E9), shape = MaterialTheme.shapes.small) {
                                                        Text("✅ Approved (+${chore.bonusMinutes}m)", color = Color(0xFF2E7D32), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(6.dp))
                                                    }
                                                }
                                                chore.isCompletedByChild -> {
                                                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small) {
                                                        Text("⏳ Pending Approval", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(6.dp))
                                                    }
                                                }
                                                else -> {
                                                    Button(
                                                        onClick = {
                                                            scope.launch {
                                                                firestoreManager.updateChoreStatus(familyId, chore.id, isCompleted = true, isApproved = false)
                                                            }
                                                        }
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

                        Spacer(modifier = Modifier.height(16.dp))

                        // Digital Wellbeing Badges
                        var wellbeingStreak by remember { mutableStateOf(FirestoreManager.WellbeingStreak()) }
                        LaunchedEffect(familyId) {
                            firestoreManager.getWellbeingStreakFlow(familyId).collect { wellbeingStreak = it }
                        }

                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("🏆 My Achievements & Badges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("🔥 ${wellbeingStreak.underLimitStreakDays} Days", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("Under Limit Streak", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("🌙 ${wellbeingStreak.bedtimeStreakDays} Days", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("Bedtime Streak", style = MaterialTheme.typography.labelSmall)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Unlocked Badges:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(4.dp))

                                val badgeNames = mapOf(
                                    "3_DAY_MASTER" to "🏆 3-Day Screen Time Master",
                                    "7_DAY_CHAMP" to "🌟 7-Day Digital Wellbeing Champ",
                                    "BEDTIME_HERO" to "🌙 Bedtime Hero Badge"
                                )

                                if (wellbeingStreak.earnedBadges.isEmpty()) {
                                    Text("Keep healthy phone habits to unlock badges!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    wellbeingStreak.earnedBadges.forEach { badgeKey ->
                                        badgeNames[badgeKey]?.let { badgeTitle ->
                                            Surface(
                                                color = Color(0xFFE8F5E9),
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                            ) {
                                                Text(badgeTitle, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), modifier = Modifier.padding(8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Device Admin & Role Reset Action
                        var showDeactivatePinDialog by remember { mutableStateOf(false) }
                        var enteredPin by remember { mutableStateOf("") }

                        OutlinedButton(
                            onClick = { showDeactivatePinDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🔓 Deactivate Admin & Switch Role")
                        }

                        if (showDeactivatePinDialog) {
                            AlertDialog(
                                onDismissRequest = { showDeactivatePinDialog = false },
                                title = { Text("Enter Parent PIN") },
                                text = {
                                    Column {
                                        Text("Enter 4-Digit Parent PIN to deactivate Device Admin and switch roles:")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = enteredPin,
                                            onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) enteredPin = it },
                                            label = { Text("Parent PIN") },
                                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            if (PrefsManager.verifyParentPin(context, enteredPin)) {
                                                showDeactivatePinDialog = false
                                                // Deactivate Device Admin
                                                val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                                                val comp = ComponentName(context, MyDeviceAdminReceiver::class.java)
                                                if (dpm.isAdminActive(comp)) {
                                                    dpm.removeActiveAdmin(comp)
                                                }
                                                // Reset local family ID and navigate back
                                                PrefsManager.saveFamilyId(context, "")
                                                onNavigateBack()
                                            } else {
                                                android.widget.Toast.makeText(context, "Incorrect PIN!", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        enabled = enteredPin.length == 4
                                    ) {
                                        Text("Confirm Deactivate")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDeactivatePinDialog = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = familyId,
                    onValueChange = { familyId = it },
                    label = { Text("Enter Parent's Email") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(32.dp))

                val allGranted = hasUsageStatsPermission && hasOverlayPermission && hasDeviceAdmin && hasLocationPermission && hasBackgroundLocationPermission && hasTelephonyPermissions && familyId.isNotBlank()
                Button(
                    onClick = { 
                        if (allGranted) {
                            PrefsManager.saveFamilyId(context, familyId.trim())
                            // Start Location Service
                            val locationServiceIntent = Intent(context, LocationService::class.java)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                context.startForegroundService(locationServiceIntent)
                            } else {
                                context.startService(locationServiceIntent)
                            }
                            
                            // Ask user to turn on our Accessibility Service
                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            context.startActivity(intent)
                        }
                    },
                    enabled = allGranted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (allGranted) "Complete Setup (Enable Monitor)" else "Grant Permissions & Enter Email")
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onNavigateBack) {
                Text("Cancel Setup")
            }
        }
    }
}

@Composable
fun PermissionItem(
    title: String,
    description: String,
    isGranted: Boolean,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isGranted) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val iconText = if (isGranted) "✅" else "⚠️"
            Text(
                text = iconText,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!isGranted) {
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onClick) {
                    Text("Grant")
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun checkUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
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