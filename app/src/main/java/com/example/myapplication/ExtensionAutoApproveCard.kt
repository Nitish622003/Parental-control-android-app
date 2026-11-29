package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.OptionPillRow
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*

/**
 * Parent-side configuration card for Auto-Review & Approval of child time extension requests.
 * Parents specify duration cap, daily approval cap, pre-approved reason keywords,
 * allowed scopes (Daily Limit / Specific Apps / Sections), and bedtime override protection.
 */
@Composable
fun ExtensionAutoApproveCard(
    policy: TimeExtensionService.ExtensionAutoApprovePolicy,
    installedApps: List<AppInfo>,
    onPolicyChange: (TimeExtensionService.ExtensionAutoApprovePolicy) -> Unit,
    modifier: Modifier = Modifier
) {
    var customKeyword by remember { mutableStateOf("") }

    GuardianCard(modifier = modifier) {
        GuardianSectionHeader(
            title = "Auto-Review & Approve",
            subtitle = "Automatically approve matching child extension requests",
            icon = Icons.Rounded.AutoAwesome,
            trailing = {
                StatusPillBadge(
                    text = if (policy.isEnabled) "Active" else "Manual",
                    containerColor = if (policy.isEnabled) BrandEmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (policy.isEnabled) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Enable Hands-Free Auto-Approval",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Grants time instantly when reason, duration & app rules match",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = policy.isEnabled,
                onCheckedChange = { checked ->
                    onPolicyChange(policy.copy(isEnabled = checked))
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        if (policy.isEnabled) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )

            Text(
                text = "Max Minutes Per Auto-Approved Request",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            OptionPillRow(
                options = listOf(15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m"),
                selectedValue = policy.maxMinutesPerRequest,
                onSelect = { onPolicyChange(policy.copy(maxMinutesPerRequest = it)) }
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Daily Auto-Approval Limit",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            OptionPillRow(
                options = listOf(1 to "1/day", 2 to "2/day", 3 to "3/day", 5 to "5/day"),
                selectedValue = policy.maxAutoApprovalsPerDay,
                onSelect = { onPolicyChange(policy.copy(maxAutoApprovalsPerDay = it)) }
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Eligible Request Scopes",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToggleRulePill(
                    label = "Daily Time",
                    selected = policy.allowDailyLimitExtensions,
                    onClick = { onPolicyChange(policy.copy(allowDailyLimitExtensions = !policy.allowDailyLimitExtensions)) },
                    modifier = Modifier.weight(1f)
                )
                ToggleRulePill(
                    label = "Apps",
                    selected = policy.allowAppExtensions,
                    onClick = { onPolicyChange(policy.copy(allowAppExtensions = !policy.allowAppExtensions)) },
                    modifier = Modifier.weight(1f)
                )
                ToggleRulePill(
                    label = "Sections",
                    selected = policy.allowCategoryExtensions,
                    onClick = { onPolicyChange(policy.copy(allowCategoryExtensions = !policy.allowCategoryExtensions)) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (policy.allowCategoryExtensions) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Pre-Approved Sections",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Education", "Entertainment", "Games", "Social Media").forEach { cat ->
                        val isSelected = policy.allowedCategories.any { it.equals(cat, ignoreCase = true) }
                        ToggleRulePill(
                            label = cat,
                            selected = isSelected,
                            onClick = {
                                val updated = if (isSelected) {
                                    policy.allowedCategories.filterNot { it.equals(cat, ignoreCase = true) }
                                } else {
                                    policy.allowedCategories + cat
                                }
                                onPolicyChange(policy.copy(allowedCategories = updated))
                            }
                        )
                    }
                }
            }

            if (policy.allowAppExtensions && installedApps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (policy.allowedAppPackages.isEmpty()) {
                        "Allowed Apps (All apps eligible — tap to restrict)"
                    } else {
                        "Allowed Apps (${policy.allowedAppPackages.size} selected)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    installedApps.take(12).forEach { app ->
                        val isSelected = policy.allowedAppPackages.contains(app.packageName)
                        ToggleRulePill(
                            label = app.name,
                            selected = isSelected,
                            onClick = {
                                val updated = if (isSelected) {
                                    policy.allowedAppPackages - app.packageName
                                } else {
                                    policy.allowedAppPackages + app.packageName
                                }
                                onPolicyChange(policy.copy(allowedAppPackages = updated))
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Pre-Approved Reason Keywords",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            val defaultSuggestions = (listOf("Homework", "Study", "School", "Family Call", "Emergency") + policy.allowedReasons).distinct()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                defaultSuggestions.forEach { reasonKw ->
                    val isSelected = policy.allowedReasons.any { it.equals(reasonKw, ignoreCase = true) }
                    ToggleRulePill(
                        label = reasonKw,
                        selected = isSelected,
                        onClick = {
                            val updated = if (isSelected) {
                                policy.allowedReasons.filterNot { it.equals(reasonKw, ignoreCase = true) }
                            } else {
                                policy.allowedReasons + reasonKw
                            }
                            onPolicyChange(policy.copy(allowedReasons = updated))
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customKeyword,
                    onValueChange = { customKeyword = it },
                    placeholder = { Text("Add reason keyword (e.g. Project)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                CompactActionButton(
                    text = "Add",
                    enabled = customKeyword.isNotBlank(),
                    onClick = {
                        val trimmed = customKeyword.trim()
                        if (trimmed.isNotBlank() && policy.allowedReasons.none { it.equals(trimmed, ignoreCase = true) }) {
                            onPolicyChange(policy.copy(allowedReasons = policy.allowedReasons + trimmed))
                        }
                        customKeyword = ""
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Require manual review during Bedtime",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = policy.blockDuringBedtime,
                    onCheckedChange = { onPolicyChange(policy.copy(blockDuringBedtime = it)) }
                )
            }
        }
    }
}

@Composable
private fun ToggleRulePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
