package com.example.myapplication

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*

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
    connectedDevices: List<FirestoreManager.ChildDeviceInfo> = emptyList(),
    selectedDeviceId: String? = null,
    onSelectDevice: (String) -> Unit = {},
    appInstallAlerts: List<FirestoreManager.AppInstallAlert> = emptyList(),
    onReviewAppInstall: (String, String, Boolean) -> Unit = { _, _, _ -> },
    timeExtensionRequests: List<TimeExtensionService.ExtensionRequest> = emptyList(),
    onReviewTimeExtension: (String, Int, Boolean) -> Unit = { _, _, _ -> },
    activePairingCode: FirestoreManager.PairingCodeInfo? = null,
    isEmailVerified: Boolean = true,
    onGeneratePairingCode: () -> Unit = {},
    onSendVerificationEmail: () -> Unit = {},
    onRefreshVerificationStatus: () -> Unit = {},
    onRenameDevice: (String, String) -> Unit = { _, _ -> },
    onUnlinkDevice: (String) -> Unit = {},
    onRevokeDeviceAdmin: (String) -> Unit = {},
    quickFocusPreset: FirestoreManager.QuickFocusPreset = FirestoreManager.QuickFocusPreset(),
    onStartQuickFocusPreset: (String, Int) -> Unit = { _, _ -> },
    onStopQuickFocusPreset: () -> Unit = {},
    onDailyLimitChanged: (Int) -> Unit,
    onRemoteLockChanged: (Boolean) -> Unit,
    onRequestPro: () -> Unit
) {
    var selectedDeviceForDetails by remember { mutableStateOf<FirestoreManager.ChildDeviceInfo?>(null) }

    val totalMinutes = usageStats.values.sum() / (1000 * 60)
    val progress = (totalMinutes.toFloat() / dailyLimitMinutes.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(800), label = "progress")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
    ) {
        // Telemetry Status Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandEmeraldContainer,
                    border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(BrandEmerald)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Live Protection Active",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandOnEmeraldContainer
                        )
                    }
                }

                if (deviceHealth != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (deviceHealth.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = null,
                                tint = if (deviceHealth.batteryLevel > 20) BrandEmerald else BrandRose,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${deviceHealth.batteryLevel}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Icon(
                                imageVector = when (deviceHealth.connectionType.lowercase()) {
                                    "wi-fi", "wifi" -> Icons.Rounded.Wifi
                                    "cellular" -> Icons.Rounded.SignalCellularAlt
                                    else -> Icons.Rounded.SignalCellularOff
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = deviceHealth.connectionType.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Email Verification Warning Banner
        if (!isEmailVerified) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BrandAmberContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MarkEmailUnread,
                                contentDescription = null,
                                tint = BrandAmber,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Email Verification Required",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandOnAmberContainer
                                )
                                Text(
                                    text = "Please verify your email address to unlock pairing codes and access security controls.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandOnAmberContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onSendVerificationEmail,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandAmber),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Resend Email", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                            OutlinedButton(
                                onClick = onRefreshVerificationStatus,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("I Have Verified", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // ====================================================================
        // 6-DIGIT PAIRING CODE CARD
        // ====================================================================
        item {
            val context = LocalContext.current
            val tokens = LocalGlassTokens.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens, cornerRadius = 24.dp)
                    .innerHighlight(cornerRadius = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhonelinkSetup,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Pair New Child Device",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Connect child companion with a 6-digit code",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val activeCode = activePairingCode
                    if (activeCode != null && !activeCode.isExpired()) {
                        val formattedCode = if (activeCode.code.length == 6) {
                            "${activeCode.code.substring(0, 3)} ${activeCode.code.substring(3, 6)}"
                        } else activeCode.code

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "ENTER THIS CODE ON CHILD DEVICE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = formattedCode,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 4.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = BrandEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Permanent Connection Code • Always active for all child devices",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandEmerald,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onGeneratePairingCode,
                                enabled = true
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset Code", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, "Connect your child device to Family Guardian with Pairing Code: ${activeCode.code}")
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Pairing Code"))
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Share", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                                }

                                Button(
                                    onClick = {
                                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                        val clip = android.content.ClipData.newPlainText("Pairing Code", activeCode.code)
                                        clipboard?.setPrimaryClip(clip)
                                        android.widget.Toast.makeText(context, "Pairing code copied!", android.widget.Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy Code", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = onGeneratePairingCode,
                            enabled = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Generate 6-Digit Pairing Code",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // ====================================================================
        // CONNECTED CHILD DEVICES SECTION
        // ====================================================================
        item {
            val tokens = LocalGlassTokens.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens, cornerRadius = 24.dp)
                    .innerHighlight(cornerRadius = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DevicesOther,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Connected Child Devices",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Manage fleet & hardware info",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (connectedDevices.isNotEmpty()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "${connectedDevices.size} paired",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (connectedDevices.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (connectedDevices.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No Child Devices Connected Yet",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "On your child's phone, open this app, select 'Child Mode', and pair with: $email",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            connectedDevices.forEach { dev ->
                                val isOnline = dev.isOnline()
                                val isSelected = dev.deviceId == (selectedDeviceId ?: connectedDevices.firstOrNull()?.deviceId)
                                val dotColor = if (isOnline) BrandEmerald else MaterialTheme.colorScheme.outline
                                val statusLabel = if (isOnline) "Online" else formatRelativeTime(dev.lastSeenTimestamp)
                                val cardBorder = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer,
                                    border = cardBorder,
                                    modifier = Modifier
                                        .width(220.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onSelectDevice(dev.deviceId)
                                            selectedDeviceForDetails = dev
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = statusLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = dotColor
                                                )
                                            }

                                            if (isSelected) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer
                                                ) {
                                                    Text(
                                                        text = "Active",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Info,
                                                    contentDescription = "Details",
                                                    tint = MaterialTheme.colorScheme.outline,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        val displayNameWithFlag = if (dev.countryFlag.isNotBlank()) {
                                            "${dev.countryFlag} ${dev.deviceName.ifBlank { "Child Device" }}"
                                        } else {
                                            dev.deviceName.ifBlank { "Child Device" }
                                        }
                                        Text(
                                            text = displayNameWithFlag,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${dev.manufacturer} ${dev.model}".trim().ifBlank { "Android Device" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = if (dev.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                                        contentDescription = null,
                                                        tint = if (dev.batteryLevel > 20) BrandEmerald else BrandRose,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = "${dev.batteryLevel}%",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = if (dev.networkType.equals("wi-fi", true)) Icons.Rounded.Wifi else Icons.Rounded.SignalCellularAlt,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = dev.networkType,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold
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
            }
        }

        // ====================================================================
        // NEW APP INSTALL NOTIFICATIONS & INSTANT APPROVAL (Micro-Component)
        // ====================================================================
        val pendingAppAlerts = appInstallAlerts.filter { it.actionTaken == "PENDING" && it.isInstall }
        if (pendingAppAlerts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "APP INSTALL ALERTS (${pendingAppAlerts.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandAmber
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BrandAmberContainer
                        ) {
                            Text(
                                text = "Action Required",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrandOnAmberContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    pendingAppAlerts.forEach { alert ->
                        AppInstallApprovalCard(
                            alert = alert,
                            onAllow = { onReviewAppInstall(alert.id, alert.packageName, false) },
                            onBlock = { onReviewAppInstall(alert.id, alert.packageName, true) }
                        )
                    }
                }
            }
        }

        // ====================================================================
        // SCREEN TIME EXTENSION REQUESTS (Micro-Component)
        // ====================================================================
        val pendingExtensions = timeExtensionRequests.filter { it.status == "PENDING" }
        if (pendingExtensions.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TIME EXTENSION REQUESTS (${pendingExtensions.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Pending Review",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    pendingExtensions.forEach { req ->
                        TimeExtensionApprovalCard(
                            request = req,
                            onApprove = { onReviewTimeExtension(req.id, req.requestedMinutes, true) },
                            onDeny = { onReviewTimeExtension(req.id, req.requestedMinutes, false) }
                        )
                    }
                }
            }
        }

        // Hero Screen Time Illuminated Glass Gauge (Opal / Apple Screen Time inspired)
        item {
            val tokens = LocalGlassTokens.current
            val strokeColor = if (progress >= 1f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            val secondaryAccent = if (progress >= 1f) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondary

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(
                        tokens.copy(
                            glassTintColor = tokens.glassTintColor,
                            glassTintAlpha = if (tokens.isDark) 0.45f else 0.65f,
                            specularBorderBrush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (tokens.isDark) 0.55f else 0.85f),
                                    strokeColor.copy(alpha = 0.40f),
                                    Color.Transparent
                                )
                            )
                        ),
                        cornerRadius = 28.dp,
                        borderWidth = 1.2.dp
                    )
                    .innerHighlight(color = strokeColor, alpha = 0.08f, cornerRadius = 28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Screen Time",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Real-time usage vs allowance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (progress >= 1f) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "${(progress * 100).toInt()}% Used",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (progress >= 1f) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(170.dp)
                            .ambientGlow(
                                color = strokeColor,
                                alpha = 0.14f,
                                radius = 220f
                            )
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 14.dp.toPx()
                            val arcSize = size.width - strokeWidth
                            // Background track arc
                            drawArc(
                                color = trackColor,
                                startAngle = 140f,
                                sweepAngle = 260f,
                                useCenter = false,
                                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                                size = Size(arcSize, arcSize),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            // Foreground active arc with gradient
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(strokeColor, secondaryAccent, strokeColor),
                                    center = Offset(size.width / 2, size.height / 2)
                                ),
                                startAngle = 140f,
                                sweepAngle = 260f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                                size = Size(arcSize, arcSize),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${totalMinutes / 60}h ${totalMinutes % 60}m",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "of ${dailyLimitMinutes / 60}h ${dailyLimitMinutes % 60}m limit",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    PremiumTimeAllowanceControl(
                        minutes = dailyLimitMinutes,
                        onMinutesChanged = onDailyLimitChanged,
                        minMinutes = 15,
                        maxMinutes = 480,
                        presets = listOf(30, 60, 90, 120, 180, 240)
                    )
                }
            }
        }

        // Instant Remote Lock Bento Card
        item {
            PremiumSwitchCard(
                title = stringResource(R.string.instant_remote_lock),
                description = if (isRemoteLocked) "Device is currently locked with guardian shield" else "Device active and child access unlocked",
                icon = if (isRemoteLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                iconTint = if (isRemoteLocked) Color.White else MaterialTheme.colorScheme.primary,
                iconBgColor = if (isRemoteLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer,
                isChecked = isRemoteLocked,
                onCheckedChange = onRemoteLockChanged
            )
        }

        // 1-Tap Quick Focus Timer Presets (Dinner, Study, 30m Pause)
        item {
            QuickFocusPresetCard(
                quickFocusPreset = quickFocusPreset,
                onStartPreset = onStartQuickFocusPreset,
                onStopPreset = onStopQuickFocusPreset
            )
        }

        // Live Device Pulse Bento Card
        item {
            val tokens = LocalGlassTokens.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens, cornerRadius = 24.dp)
                    .innerHighlight(cornerRadius = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Active App & Pulse", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Live foreground application and screen state",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (deviceHealth != null) {
                        val appInfo = installedApps.find { it.packageName == deviceHealth.activeAppName }
                        val activeName = appInfo?.name ?: deviceHealth.activeAppName.ifBlank { "Home Screen" }
                        val relativeTime = formatRelativeTime(deviceHealth.lastActiveTimestamp)

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (deviceHealth.isScreenOn) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (deviceHealth.isScreenOn) BrandEmerald else MaterialTheme.colorScheme.outline)
                                ) {
                                    Icon(
                                        imageVector = if (deviceHealth.isScreenOn) Icons.Rounded.PlayArrow else Icons.Rounded.Nightlight,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (deviceHealth.isScreenOn) "Active: $activeName" else "Idle (Screen Turned Off)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (deviceHealth.isScreenOn) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (deviceHealth.isScreenOn) "Last interaction $relativeTime" else "Last used $relativeTime",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (deviceHealth.isScreenOn) BrandOnEmeraldContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Waiting for heartbeat telemetry from child device...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Top Apps Today Card
        item {
            val tokens = LocalGlassTokens.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens, cornerRadius = 24.dp)
                    .innerHighlight(cornerRadius = 24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Top Used Apps Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Most active child foreground applications", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${usageStats.size} active",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val sortedApps = usageStats.toList().sortedByDescending { it.second }.take(4)
                    if (sortedApps.isEmpty()) {
                        Text(
                            text = "No apps used yet today on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val maxMs = (sortedApps.firstOrNull()?.second ?: 1L).coerceAtLeast(1L)
                        sortedApps.forEach { (pkg, ms) ->
                            val app = installedApps.find { it.packageName == pkg }
                            val appName = app?.name ?: pkg
                            val minutes = ms / (1000 * 60)
                            val appProgress = (ms.toFloat() / maxMs.toFloat()).coerceIn(0f, 1f)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                ) {
                                    Text(
                                        text = appName.take(1).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(appName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${minutes}m", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { appProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(CircleShape),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Account & Membership Tier Card
        item {
            val tokens = LocalGlassTokens.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens, cornerRadius = 24.dp)
                    .innerHighlight(cornerRadius = 24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text("Family Guard Membership", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isPro) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (isPro) BrandEmerald else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPro) "PRO ACTIVE" else "FREE TIER",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPro) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (!isPro) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onRequestPro,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandAmber),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Icon(Icons.Rounded.Stars, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start 14-Day Free Pro Trial", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    // Child Device Detail Modal
    if (selectedDeviceForDetails != null) {
        ChildDeviceDetailModal(
            device = selectedDeviceForDetails!!,
            onDismiss = { selectedDeviceForDetails = null },
            onRenameDevice = { newName ->
                onRenameDevice(selectedDeviceForDetails!!.deviceId, newName)
            },
            onUnlinkDevice = {
                onUnlinkDevice(selectedDeviceForDetails!!.deviceId)
                selectedDeviceForDetails = null
            },
            onRevokeDeviceAdmin = {
                onRevokeDeviceAdmin(selectedDeviceForDetails!!.deviceId)
            }
        )
    }
}
