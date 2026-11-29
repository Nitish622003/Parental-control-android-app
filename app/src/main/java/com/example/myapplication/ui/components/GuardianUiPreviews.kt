package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.AppInfo
import com.example.myapplication.AppInstallApprovalCard
import com.example.myapplication.DailyWellbeingDigestCard
import com.example.myapplication.DeviceSelectorDropdown
import com.example.myapplication.FirestoreManager
import com.example.myapplication.LoginSection
import com.example.myapplication.PremiumTimeAllowanceControl
import com.example.myapplication.QuickFocusPresetCard
import com.example.myapplication.RoleSelectionScreen
import com.example.myapplication.TimeExtensionApprovalCard
import com.example.myapplication.TimeExtensionService
import com.example.myapplication.WebCategoryFilterCard
import com.example.myapplication.ui.theme.AppThemes
import com.example.myapplication.ui.theme.BrandAmber
import com.example.myapplication.ui.theme.BrandAmberContainer
import com.example.myapplication.ui.theme.BrandEmerald
import com.example.myapplication.ui.theme.BrandEmeraldContainer
import com.example.myapplication.ui.theme.BrandOnAmberContainer
import com.example.myapplication.ui.theme.BrandOnEmeraldContainer
import com.example.myapplication.ui.theme.MyApplicationTheme

@Preview(name = "Role Selection 360dp Dark", widthDp = 360, heightDp = 730, showBackground = true)
@Composable
fun RoleSelectionDarkPreview360() {
    MyApplicationTheme(themeMode = AppThemes.MIDNIGHT_OBSIDIAN, particleFps = 0) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            RoleSelectionScreen(
                currentTheme = AppThemes.MIDNIGHT_OBSIDIAN,
                onRoleSelected = {}
            )
        }
    }
}

@Preview(name = "Role Selection 360dp Light", widthDp = 360, heightDp = 730, showBackground = true)
@Composable
fun RoleSelectionLightPreview360() {
    MyApplicationTheme(themeMode = AppThemes.AURORA_FROST, particleFps = 0) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            RoleSelectionScreen(
                currentTheme = AppThemes.AURORA_FROST,
                onRoleSelected = {}
            )
        }
    }
}

@Preview(name = "Login Screen 360dp", widthDp = 360, heightDp = 730, showBackground = true)
@Composable
fun LoginSectionPreview360() {
    MyApplicationTheme(themeMode = AppThemes.MIDNIGHT_OBSIDIAN, particleFps = 0) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            LoginSection(
                errorMessage = null,
                onEmailSignIn = { _, _ -> },
                onGoogleSignIn = {},
                onNavigateBack = {}
            )
        }
    }
}

@Preview(name = "UI Components 360dp", widthDp = 360, heightDp = 730, showBackground = true)
@Composable
fun GuardianUiComponentsPreview360() {
    MyApplicationTheme(themeMode = AppThemes.COSMIC_VIOLET, particleFps = 0) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            var selectedSubTab by remember { mutableIntStateOf(0) }
            var selectedRange by remember { mutableIntStateOf(7) }
            var allowanceMins by remember { mutableIntStateOf(120) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DeviceSelectorDropdown(
                    devices = listOf(
                        FirestoreManager.ChildDeviceInfo(
                            deviceId = "dev_preview_1",
                            deviceName = "Alex's Galaxy F12",
                            batteryLevel = 84,
                            networkType = "Wi-Fi",
                            lastSeenTimestamp = System.currentTimeMillis(),
                            countryCode = "IN",
                            countryFlag = CountryFlagHelper.PREVIEW_FLAG
                        )
                    ),
                    selectedDeviceId = "dev_preview_1",
                    onSelectDevice = {},
                    onPairNewDevice = {}
                )

                SegmentedTabBar(
                    tabs = listOf("Overview", "Devices (2)"),
                    selectedIndex = selectedSubTab,
                    onTabSelected = { selectedSubTab = it },
                    badgeCounts = mapOf(0 to 3)
                )

                GuardianCard {
                    GuardianSectionHeader(
                        title = "Paired Metrics & Controls",
                        subtitle = "Equal-height tiles & single-line pills",
                        icon = Icons.Rounded.Security,
                        trailing = {
                            StatusPillBadge(
                                text = "Active",
                                containerColor = BrandEmeraldContainer,
                                contentColor = BrandOnEmeraldContainer,
                                leadingDotColor = BrandEmerald
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    EqualHeightMetricRow {
                        MetricStatTile(
                            label = "Under Limit",
                            value = "12 Days",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accentColor = BrandAmber,
                            containerColor = BrandAmberContainer,
                            contentColor = BrandOnAmberContainer,
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatTile(
                            label = "Bedtime Streak",
                            value = "8 Nights\nOn Time",
                            icon = Icons.Rounded.Bedtime,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OptionPillRow(
                        options = listOf(7 to "7D", 15 to "15D", 30 to "30D", -1 to "All"),
                        selectedValue = selectedRange,
                        onSelect = { selectedRange = it }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    KeyValueInfoRow(label = "Device Policy", value = "Parent Remote Only")
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactOutlinedButton(
                            text = "Edit (60m)",
                            icon = Icons.Rounded.Timer,
                            onClick = {},
                            modifier = Modifier.weight(1f)
                        )
                        CompactActionButton(
                            text = "Approve +15m",
                            icon = Icons.Rounded.CheckCircle,
                            onClick = {},
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                PremiumTimeAllowanceControl(
                    minutes = allowanceMins,
                    onMinutesChanged = { allowanceMins = it }
                )

                QuickFocusPresetCard(
                    quickFocusPreset = FirestoreManager.QuickFocusPreset(),
                    onStartPreset = { _, _ -> },
                    onStopPreset = {}
                )

                AppInstallApprovalCard(
                    alert = FirestoreManager.AppInstallAlert(
                        id = "a1",
                        appName = "Roblox Studio Companion",
                        packageName = "com.roblox.client",
                        isInstall = true,
                        timestamp = System.currentTimeMillis()
                    ),
                    onAllow = {},
                    onBlock = {}
                )

                TimeExtensionApprovalCard(
                    request = TimeExtensionService.ExtensionRequest(
                        id = "r1",
                        requestedMinutes = 30,
                        reason = "Finishing science project slides",
                        deviceName = "Alex's Phone"
                    ),
                    onApprove = {},
                    onDeny = {}
                )

                WebCategoryFilterCard(
                    policy = FirestoreManager.WebCategoryPolicy(),
                    onPolicyChange = {}
                )

                DailyWellbeingDigestCard(
                    usageStats = mapOf("com.google.android.youtube" to 45L * 60_000L),
                    dailyLimitMinutes = 120,
                    installedApps = listOf(AppInfo("YouTube", "com.google.android.youtube", "Entertainment")),
                    streakDays = 5
                )

                EmptyStatePanel(
                    icon = Icons.Rounded.PhoneAndroid,
                    title = "No Pending Alerts",
                    subtitle = "All child apps and schedules are running cleanly."
                )
            }
        }
    }
}

private object CountryFlagHelper {
    const val PREVIEW_FLAG = "IN"
}
