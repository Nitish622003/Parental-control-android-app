package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.EqualHeightMetricRow
import com.example.myapplication.ui.components.KeyValueInfoRow
import com.example.myapplication.ui.components.MetricStatTile
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildDeviceDetailModal(
    device: FirestoreManager.ChildDeviceInfo,
    onDismiss: () -> Unit,
    onRenameDevice: (String) -> Unit,
    onUnlinkDevice: () -> Unit,
    onRevokeDeviceAdmin: () -> Unit = {}
) {
    var isEditingName by remember { mutableStateOf(false) }
    var editedName by remember(device.deviceName) { mutableStateOf(device.deviceName) }
    var showUnlinkConfirm by remember { mutableStateOf(false) }
    var showAdminRevokedBanner by remember { mutableStateOf(false) }

    val isOnline = device.isOnline()
    val statusColor = if (isOnline) BrandEmerald else MaterialTheme.colorScheme.outline
    val statusText = if (isOnline) "Active Now" else "Last seen ${formatRelativeTime(device.lastSeenTimestamp)}"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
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
                        text = device.deviceName.ifBlank { "Child Device" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(onClick = { isEditingName = !isEditingName }) {
                    Icon(
                        imageVector = if (isEditingName) Icons.Rounded.Close else Icons.Rounded.Edit,
                        contentDescription = "Rename",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close"
                    )
                }
            }

            // Inline Edit Device Name
            if (isEditingName) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = editedName,
                            onValueChange = { if (it.length <= 40) editedName = it },
                            placeholder = { Text("Device Nickname") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        CompactActionButton(
                            text = "Save",
                            enabled = editedName.isNotBlank(),
                            onClick = {
                                if (editedName.isNotBlank()) {
                                    onRenameDevice(editedName.trim())
                                    isEditingName = false
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hardware & Platform Specifications Section
            Text(
                text = "HARDWARE & SYSTEM",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    KeyValueInfoRow(
                        label = "Model",
                        value = "${device.manufacturer} ${device.model}".trim().ifBlank { "Android Device" }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    KeyValueInfoRow(
                        label = "OS Version",
                        value = "${device.osVersion} (API ${device.apiLevel})"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    KeyValueInfoRow(
                        label = "Guardian App",
                        value = "v${device.appVersion.ifBlank { "1.0.0" }}"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    KeyValueInfoRow(
                        label = "Hardware Country",
                        value = if (device.countryCode.isNotBlank()) "${device.countryFlag} ${device.countryCode} (Verified)" else "Verified"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    KeyValueInfoRow(
                        label = "Device ID",
                        value = device.deviceId.take(16)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live Telemetry Section (Equal Height Tiles!)
            Text(
                text = "LIVE TELEMETRY",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            EqualHeightMetricRow(spacing = 10.dp) {
                MetricStatTile(
                    label = "Battery",
                    value = "${device.batteryLevel}%" + if (device.isCharging) " • Charging" else "",
                    icon = if (device.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    accentColor = if (device.batteryLevel > 20) BrandEmerald else BrandRose,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.weight(1f)
                )
                MetricStatTile(
                    label = "Network",
                    value = device.networkType.ifBlank { "Unknown" },
                    icon = if (device.networkType.equals("wi-fi", true)) Icons.Rounded.Wifi else Icons.Rounded.SignalCellularAlt,
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Active App", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = device.activeAppName.ifBlank { if (device.isScreenOn) "Home Screen" else "Screen Off" },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Security & Protection Health Checks
            Text(
                text = "PROTECTION MODULES",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Device Administrator", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Prevents child from uninstalling companion",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        if (device.isDeviceAdminActive) {
                            CompactOutlinedButton(
                                text = "Revoke",
                                enabled = !showAdminRevokedBanner,
                                contentColor = BrandRose,
                                borderColor = BrandRose.copy(alpha = 0.5f),
                                onClick = {
                                    onRevokeDeviceAdmin()
                                    showAdminRevokedBanner = true
                                }
                            )
                        } else {
                            StatusPillBadge(
                                text = "Deactivated",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    if (showAdminRevokedBanner) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Admin privilege revocation command sent to child device.",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandRose,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ProtectionHealthRow("Accessibility Filter Engine", device.isAccessibilityActive)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ProtectionHealthRow("GPS Location Service", device.isLocationActive)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Unlink Device Danger Zone
            if (showUnlinkConfirm) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandRoseContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Release & Unpair Child Device?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandOnRoseContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "This remotely releases this device from supervision, deactivates Device Admin, lifts all limits, and allows clean uninstallation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandOnRoseContainer
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompactOutlinedButton(
                                text = "Cancel",
                                onClick = { showUnlinkConfirm = false },
                                modifier = Modifier.weight(1f)
                            )
                            CompactActionButton(
                                text = "Release & Unlink",
                                icon = Icons.Rounded.LinkOff,
                                containerColor = BrandRose,
                                contentColor = Color.White,
                                onClick = {
                                    onUnlinkDevice()
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    }
                }
            } else {
                CompactOutlinedButton(
                    text = "Release & Unpair Device",
                    icon = Icons.Rounded.LinkOff,
                    contentColor = BrandRose,
                    borderColor = BrandRose.copy(alpha = 0.5f),
                    onClick = { showUnlinkConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ProtectionHealthRow(title: String, isActive: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        StatusPillBadge(
            text = if (isActive) "Active" else "Action Needed",
            containerColor = if (isActive) BrandEmeraldContainer else BrandRoseContainer,
            contentColor = if (isActive) BrandOnEmeraldContainer else BrandOnRoseContainer
        )
    }
}
