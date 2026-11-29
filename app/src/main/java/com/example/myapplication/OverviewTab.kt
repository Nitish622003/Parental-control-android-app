package com.example.myapplication

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.EmptyStatePanel
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.SegmentedTabBar
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*

@Composable
fun OverviewTab(
    email: String,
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
    latestChildMessage: FirestoreManager.FamilyMessage? = null,
    unreadChildMessagesCount: Int = 0,
    onOpenChat: () -> Unit = {},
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
    onRequestPro: () -> Unit,
    requestedSubTab: Int? = null,
    onSubTabConsumed: () -> Unit = {}
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedDeviceForDetails by remember { mutableStateOf<FirestoreManager.ChildDeviceInfo?>(null) }

    LaunchedEffect(requestedSubTab) {
        if (requestedSubTab != null) {
            subTab = requestedSubTab.coerceIn(0, 1)
            onSubTabConsumed()
        }
    }

    val pendingAppAlerts = appInstallAlerts.filter { it.actionTaken == "PENDING" && it.isInstall }
    val pendingExtensions = timeExtensionRequests.filter { it.status == "PENDING" }
    val pendingInboxCount = pendingAppAlerts.size + pendingExtensions.size

    val totalMinutes = usageStats.values.sum() / (1000 * 60)
    val progress = (totalMinutes.toFloat() / dailyLimitMinutes.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(800), label = "progress")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        SegmentedTabBar(
            tabs = listOf("Overview", "Devices (${connectedDevices.size})"),
            selectedIndex = subTab,
            onTabSelected = { subTab = it },
            badgeCounts = if (pendingInboxCount > 0) mapOf(0 to pendingInboxCount) else emptyMap()
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                // Telemetry Status Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPillBadge(
                            text = "Live Protection Active",
                            containerColor = BrandEmeraldContainer,
                            contentColor = BrandOnEmeraldContainer,
                            leadingDotColor = BrandEmerald
                        )

                        if (deviceHealth != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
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
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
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
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Email Verification Required",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandOnAmberContainer
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Verify your email to unlock pairing codes and security controls.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BrandOnAmberContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CompactActionButton(
                                        text = "Resend Email",
                                        containerColor = BrandAmber,
                                        contentColor = Color.White,
                                        onClick = onSendVerificationEmail,
                                        modifier = Modifier.weight(1f)
                                    )
                                    CompactOutlinedButton(
                                        text = "I Verified",
                                        onClick = onRefreshVerificationStatus,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Pending App Install Alerts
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
                                StatusPillBadge(
                                    text = "Action Required",
                                    containerColor = BrandAmberContainer,
                                    contentColor = BrandOnAmberContainer
                                )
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

                // Pending Time Extension Requests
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
                                StatusPillBadge(
                                    text = "Pending Review",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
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

                // Latest Child Message / Quick Chat Preview
                if (latestChildMessage != null) {
                    item {
                        GuardianCard(
                            cornerRadius = 18.dp,
                            accentTint = if (latestChildMessage.isUrgent) BrandRose else null,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            GuardianSectionHeader(
                                title = if (latestChildMessage.isUrgent) "Urgent Child Message" else "Latest Child Note",
                                subtitle = latestChildMessage.senderName.ifBlank { "Child Companion" },
                                icon = Icons.Rounded.Forum,
                                iconTint = if (latestChildMessage.isUrgent) BrandRose else MaterialTheme.colorScheme.primary,
                                iconContainerColor = if (latestChildMessage.isUrgent) BrandRoseContainer else MaterialTheme.colorScheme.primaryContainer,
                                trailing = {
                                    if (unreadChildMessagesCount > 0) {
                                        StatusPillBadge(
                                            text = "$unreadChildMessagesCount new",
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "\"${latestChildMessage.text}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            CompactActionButton(
                                text = "Open Family Chat & Reply",
                                icon = Icons.AutoMirrored.Rounded.Chat,
                                onClick = onOpenChat,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Hero Screen Time Illuminated Glass Gauge
                item {
                    val tokens = LocalGlassTokens.current
                    val strokeColor = if (progress >= 1f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    val secondaryAccent = if (progress >= 1f) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondary

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(
                                tokens.copy(
                                    glassTintAlpha = if (tokens.isDark) 0.45f else 0.65f,
                                    specularBorderBrush = Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = if (tokens.isDark) 0.55f else 0.85f),
                                            strokeColor.copy(alpha = 0.40f),
                                            Color.Transparent
                                        )
                                    )
                                ),
                                cornerRadius = 26.dp,
                                borderWidth = 1.2.dp
                            )
                            .innerHighlight(color = strokeColor, alpha = 0.08f, cornerRadius = 26.dp)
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Today's Screen Time",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Real-time usage vs daily limit",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                StatusPillBadge(
                                    text = "${(progress * 100).toInt()}% Used",
                                    containerColor = if (progress >= 1f) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                                    contentColor = if (progress >= 1f) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(164.dp)
                                    .ambientGlow(
                                        color = strokeColor,
                                        alpha = 0.14f,
                                        radius = 210f
                                    )
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 14.dp.toPx()
                                    val arcSize = size.width - strokeWidth
                                    drawArc(
                                        color = trackColor,
                                        startAngle = 140f,
                                        sweepAngle = 260f,
                                        useCenter = false,
                                        topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                                        size = Size(arcSize, arcSize),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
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
                                        text = "of ${dailyLimitMinutes / 60}h ${dailyLimitMinutes % 60}m",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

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

                // 1-Tap Quick Focus Timer Presets
                item {
                    QuickFocusPresetCard(
                        quickFocusPreset = quickFocusPreset,
                        onStartPreset = onStartQuickFocusPreset,
                        onStopPreset = onStopQuickFocusPreset
                    )
                }

                // Live Device Pulse Bento Card
                item {
                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Active App & Pulse",
                            subtitle = "Live foreground app and screen state",
                            icon = Icons.Rounded.Smartphone,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            iconContainerColor = MaterialTheme.colorScheme.secondaryContainer
                        )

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

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (deviceHealth.isScreenOn) "Active: $activeName" else "Idle (Screen Off)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (deviceHealth.isScreenOn) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (deviceHealth.isScreenOn) "Last interaction $relativeTime" else "Last used $relativeTime",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (deviceHealth.isScreenOn) BrandOnEmeraldContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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

                // Top Apps Today Card
                item {
                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Top Used Apps Today",
                            subtitle = "Most active child applications",
                            icon = Icons.Rounded.BarChart,
                            trailing = {
                                StatusPillBadge(
                                    text = "${usageStats.size} active",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            }
                        )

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
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                sortedApps.forEach { (pkg, ms) ->
                                    val app = installedApps.find { it.packageName == pkg }
                                    val appName = app?.name ?: pkg
                                    val minutes = ms / (1000 * 60)
                                    val appProgress = (ms.toFloat() / maxMs.toFloat()).coerceIn(0f, 1f)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(36.dp)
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
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = appName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = "${minutes}m",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(5.dp))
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
                    GuardianCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Family Guard Plan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            StatusPillBadge(
                                text = if (isPro) "PRO ACTIVE" else "FREE TIER",
                                containerColor = if (isPro) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (isPro) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurface,
                                icon = Icons.Rounded.Star
                            )
                        }

                        if (!isPro) {
                            Spacer(modifier = Modifier.height(14.dp))
                            CompactActionButton(
                                text = "Start 14-Day Free Pro Trial",
                                icon = Icons.Rounded.Stars,
                                containerColor = BrandAmber,
                                contentColor = Color.White,
                                onClick = onRequestPro,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        } else {
            // ====================================================================
            // SUB-TAB 1: DEVICES & PAIRING
            // ====================================================================
            val context = LocalContext.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                // 6-Digit Pairing Code Card
                item {
                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Pair New Child Device",
                            subtitle = "Connect child companion with a 6-digit code",
                            icon = Icons.Rounded.PhonelinkSetup
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val activeCode = activePairingCode
                        if (activeCode != null && !activeCode.isExpired()) {
                            val formattedCode = if (activeCode.code.length == 6) {
                                "${activeCode.code.substring(0, 3)} ${activeCode.code.substring(3, 6)}"
                            } else activeCode.code

                            Surface(
                                shape = RoundedCornerShape(16.dp),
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
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.VerifiedUser,
                                            contentDescription = null,
                                            tint = BrandEmerald,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Permanent pairing code • Ready to connect",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandEmerald,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CompactActionButton(
                                    text = "Copy Code",
                                    icon = Icons.Rounded.ContentCopy,
                                    onClick = {
                                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                        val clip = android.content.ClipData.newPlainText("Pairing Code", activeCode.code)
                                        clipboard?.setPrimaryClip(clip)
                                        android.widget.Toast.makeText(context, "Pairing code copied!", android.widget.Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1.2f)
                                )
                                CompactOutlinedButton(
                                    text = "Share",
                                    icon = Icons.Rounded.Share,
                                    onClick = {
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, "Connect your child device to Family Guardian with Pairing Code: ${activeCode.code}")
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Pairing Code"))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                CompactOutlinedButton(
                                    text = "Reset",
                                    icon = Icons.Rounded.Refresh,
                                    onClick = onGeneratePairingCode,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            CompactActionButton(
                                text = "Generate 6-Digit Pairing Code",
                                icon = Icons.Rounded.AddLink,
                                onClick = onGeneratePairingCode,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Connected Devices Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CONNECTED CHILD DEVICES",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        StatusPillBadge(
                            text = "${connectedDevices.size} paired",
                            containerColor = if (connectedDevices.isNotEmpty()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (connectedDevices.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (connectedDevices.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.PhoneAndroid,
                            title = "No Child Devices Connected Yet",
                            subtitle = "Open the app on your child's phone, select Child Mode, and enter the pairing code above."
                        )
                    }
                } else {
                    items(connectedDevices, key = { it.deviceId }) { dev ->
                        val isOnline = dev.isOnline()
                        val isSelected = dev.deviceId == (selectedDeviceId ?: connectedDevices.firstOrNull()?.deviceId)
                        val dotColor = if (isOnline) BrandEmerald else MaterialTheme.colorScheme.outline
                        val statusLabel = if (isOnline) "Online" else formatRelativeTime(dev.lastSeenTimestamp)
                        val displayNameWithFlag = if (dev.countryFlag.isNotBlank()) {
                            "${dev.countryFlag} ${dev.deviceName.ifBlank { "Child Device" }}"
                        } else {
                            dev.deviceName.ifBlank { "Child Device" }
                        }

                        GuardianCard(
                            modifier = Modifier.clickable {
                                onSelectDevice(dev.deviceId)
                                selectedDeviceForDetails = dev
                            },
                            accentTint = if (isSelected) MaterialTheme.colorScheme.primary else null,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Smartphone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayNameWithFlag,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${dev.manufacturer} ${dev.model}".trim().ifBlank { "Android Device" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusPillBadge(
                                    text = if (isSelected) "Active" else statusLabel,
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.primary else dotColor,
                                    leadingDotColor = dotColor
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatusPillBadge(
                                        text = "${dev.batteryLevel}%",
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        icon = if (dev.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd
                                    )
                                    StatusPillBadge(
                                        text = dev.networkType.ifBlank { "Unknown" },
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        icon = if (dev.networkType.equals("wi-fi", true)) Icons.Rounded.Wifi else Icons.Rounded.SignalCellularAlt
                                    )
                                }
                                Text(
                                    text = "Inspect",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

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
