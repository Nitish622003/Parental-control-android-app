package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.EmptyStatePanel
import com.example.myapplication.ui.components.EqualHeightMetricRow
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.MetricStatTile
import com.example.myapplication.ui.components.SegmentedTabBar
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun RulesTab(
    email: String,
    installedApps: List<AppInfo>,
    blockedApps: List<String>,
    categoryTimeLimits: Map<String, Int>,
    alwaysAllowedApps: List<String>,
    blockedWebsites: List<String>,
    isForceSafeSearchEnabled: Boolean,
    bedtimeSchedule: FirestoreManager.BedtimeSchedule,
    focusSchedule: FirestoreManager.FocusSchedule,
    appTimeLimits: Map<String, Int>,
    usageStats: Map<String, Long>,
    newWebsiteInput: String,
    onNewWebsiteChanged: (String) -> Unit,
    webCategoryPolicy: FirestoreManager.WebCategoryPolicy = FirestoreManager.WebCategoryPolicy(),
    onWebCategoryPolicyChange: (FirestoreManager.WebCategoryPolicy) -> Unit = {},
    extensionAutoApprovePolicy: TimeExtensionService.ExtensionAutoApprovePolicy = TimeExtensionService.ExtensionAutoApprovePolicy(),
    onExtensionAutoApprovePolicyChange: (TimeExtensionService.ExtensionAutoApprovePolicy) -> Unit = {},
    onSetLimitClick: (AppInfo) -> Unit,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    var appSearchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(installedApps, appSearchQuery) {
        if (appSearchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.name.contains(appSearchQuery, ignoreCase = true) ||
                it.packageName.contains(appSearchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        SegmentedTabBar(
            tabs = listOf("Apps", "Schedules", "Web Filter"),
            selectedIndex = subTab,
            onTabSelected = { subTab = it }
        )
        Spacer(modifier = Modifier.height(8.dp))

        when (subTab) {
            // ============================================================
            // SUB-TAB 0: APPS MANAGER
            // ============================================================
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    item {
                        GuardianCard {
                            GuardianSectionHeader(
                                title = "Installed Apps",
                                subtitle = "${installedApps.size} apps detected on child device",
                                icon = Icons.Rounded.Apps,
                                trailing = {
                                    StatusPillBadge(
                                        text = "${blockedApps.size} Blocked",
                                        containerColor = BrandRoseContainer,
                                        contentColor = BrandOnRoseContainer
                                    )
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = appSearchQuery,
                                onValueChange = { appSearchQuery = it },
                                placeholder = { Text("Search installed apps...") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (appSearchQuery.isNotBlank()) {
                                        IconButton(onClick = { appSearchQuery = "" }) {
                                            Icon(
                                                Icons.Rounded.Clear,
                                                contentDescription = "Clear",
                                                tint = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (filteredApps.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.PhoneAndroid,
                                title = if (installedApps.isEmpty()) "No Apps Synced Yet" else "No Matching Apps",
                                subtitle = if (installedApps.isEmpty()) {
                                    "Complete companion pairing on your child's device to configure app rules here."
                                } else {
                                    "Try searching with a different app name or package."
                                }
                            )
                        }
                    } else {
                        items(filteredApps, key = { it.packageName }) { app ->
                            val isBlocked = blockedApps.contains(app.packageName)
                            val isAlwaysAllowed = alwaysAllowedApps.contains(app.packageName)
                            val currentLimit = appTimeLimits[app.packageName]
                            val usageMinutes = (usageStats[app.packageName] ?: 0L) / (1000 * 60)

                            GuardianCard(
                                cornerRadius = 18.dp,
                                accentTint = if (isBlocked) BrandRose else null,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isBlocked) MaterialTheme.colorScheme.errorContainer
                                                else MaterialTheme.colorScheme.primaryContainer
                                            )
                                    ) {
                                        Text(
                                            text = app.name.take(1).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            color = if (isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = app.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    IconButton(
                                        onClick = {
                                            val newAllowed = if (isAlwaysAllowed) alwaysAllowedApps - app.packageName else alwaysAllowedApps + app.packageName
                                            scope.launch { firestoreManager.updateAlwaysAllowedApps(email, newAllowed) }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isAlwaysAllowed) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                            contentDescription = "Always Allowed",
                                            tint = if (isAlwaysAllowed) BrandAmber else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Switch(
                                        checked = isBlocked,
                                        onCheckedChange = { checked ->
                                            val newApps = if (checked) blockedApps + app.packageName else blockedApps - app.packageName
                                            scope.launch { firestoreManager.updateBlockedApps(email, newApps) }
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when {
                                            isAlwaysAllowed -> "Always Allowed (Exempt)"
                                            currentLimit != null -> "Limit: ${currentLimit}m • Used: ${usageMinutes}m"
                                            else -> "Used today: ${usageMinutes}m"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isAlwaysAllowed) BrandEmerald else if (currentLimit != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    CompactOutlinedButton(
                                        text = if (currentLimit == null) "Set Limit" else "Edit (${currentLimit}m)",
                                        icon = Icons.Rounded.Timer,
                                        enabled = !isAlwaysAllowed,
                                        onClick = { onSetLimitClick(app) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ============================================================
            // SUB-TAB 1: SCHEDULES, AUTO-APPROVE & CATEGORY ALLOWANCES
            // ============================================================
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    // Auto-Review & Approve Time Extensions
                    item {
                        ExtensionAutoApproveCard(
                            policy = extensionAutoApprovePolicy,
                            installedApps = installedApps,
                            onPolicyChange = onExtensionAutoApprovePolicyChange
                        )
                    }

                    // Category Allowances
                    item {
                        GuardianCard {
                            GuardianSectionHeader(
                                title = "Category Allowances",
                                subtitle = "Aggregate daily limits across app genres",
                                icon = Icons.Rounded.Category
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            val categories = listOf(
                                Triple("Games", Icons.Rounded.SportsEsports, BrandRose),
                                Triple("Social Media", Icons.Rounded.Forum, BrandCyan),
                                Triple("Entertainment", Icons.Rounded.PlayCircle, MaterialTheme.colorScheme.primary),
                                Triple("Education", Icons.Rounded.School, BrandEmerald)
                            )

                            categories.forEachIndexed { index, (cat, icon, color) ->
                                val limit = categoryTimeLimits[cat] ?: 60
                                val catApps = installedApps.filter { it.category == cat }.map { it.packageName }
                                val usedMins = (usageStats.filterKeys { catApps.contains(it) }.values.sum()) / (1000 * 60)
                                val catProgress = (usedMins.toFloat() / limit.toFloat()).coerceIn(0f, 1f)

                                if (index > 0) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(color.copy(alpha = 0.12f))
                                        ) {
                                            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = cat,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${usedMins}m used of ${limit}m",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (usedMins >= limit) BrandRose else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    val updated = categoryTimeLimits.toMutableMap()
                                                    updated[cat] = (limit - 15).coerceAtLeast(15)
                                                    scope.launch { firestoreManager.updateCategoryTimeLimits(email, updated) }
                                                },
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            ) {
                                                Icon(Icons.Rounded.Remove, contentDescription = "-15m", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = color.copy(alpha = 0.14f),
                                                modifier = Modifier.widthIn(min = 52.dp)
                                            ) {
                                                Text(
                                                    text = if (limit % 60 == 0) "${limit / 60}h" else "${limit / 60}h ${limit % 60}m",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = color,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    val updated = categoryTimeLimits.toMutableMap()
                                                    updated[cat] = (limit + 15).coerceAtMost(360)
                                                    scope.launch { firestoreManager.updateCategoryTimeLimits(email, updated) }
                                                },
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = "+15m", tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    LinearProgressIndicator(
                                        progress = { catProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = if (catProgress >= 1f) BrandRose else color,
                                        trackColor = color.copy(alpha = 0.12f)
                                    )
                                }
                            }
                        }
                    }

                    // Bedtime Schedule Card
                    item {
                        PremiumSwitchCard(
                            title = stringResource(R.string.bedtime_schedule_title),
                            description = stringResource(R.string.bedtime_schedule_desc),
                            icon = Icons.Rounded.Bedtime,
                            iconTint = MaterialTheme.colorScheme.primary,
                            iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                            isChecked = bedtimeSchedule.isEnabled,
                            onCheckedChange = { checked ->
                                val newSchedule = bedtimeSchedule.copy(isEnabled = checked)
                                scope.launch { firestoreManager.updateBedtimeSchedule(email, newSchedule) }
                            },
                            contentBelow = if (bedtimeSchedule.isEnabled) {
                                {
                                    EqualHeightMetricRow(spacing = 10.dp) {
                                        MetricStatTile(
                                            label = "Bedtime Lock",
                                            value = "${bedtimeSchedule.startHour.toString().padStart(2, '0')}:${bedtimeSchedule.startMinute.toString().padStart(2, '0')}",
                                            contentColor = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MetricStatTile(
                                            label = "Wake-up Unlock",
                                            value = "${bedtimeSchedule.endHour.toString().padStart(2, '0')}:${bedtimeSchedule.endMinute.toString().padStart(2, '0')}",
                                            contentColor = BrandEmerald,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            } else null
                        )
                    }

                    // Study Focus Mode Card with Clean Circular Day Pills
                    item {
                        PremiumSwitchCard(
                            title = "Study Focus Mode",
                            description = "Blocks distracting apps during designated study hours",
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            iconBgColor = MaterialTheme.colorScheme.secondaryContainer,
                            isChecked = focusSchedule.isEnabled,
                            onCheckedChange = { checked ->
                                val updated = focusSchedule.copy(isEnabled = checked)
                                scope.launch { firestoreManager.updateFocusSchedule(email, updated) }
                            },
                            contentBelow = if (focusSchedule.isEnabled) {
                                {
                                    Column {
                                        Text(
                                            text = "Active Schedule Days",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        val daysMap = listOf("M" to 2, "T" to 3, "W" to 4, "T" to 5, "F" to 6, "S" to 7, "S" to 1)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            daysMap.forEach { (dayLabel, dayConst) ->
                                                val isSelected = focusSchedule.daysOfWeek.contains(dayConst)
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                                    ),
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .clickable {
                                                            val updatedDays = if (isSelected) focusSchedule.daysOfWeek - dayConst else focusSchedule.daysOfWeek + dayConst
                                                            val updated = focusSchedule.copy(daysOfWeek = updatedDays)
                                                            scope.launch { firestoreManager.updateFocusSchedule(email, updated) }
                                                        }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = dayLabel,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else null
                        )
                    }
                }
            }

            // ============================================================
            // SUB-TAB 2: WEB & SEARCH FILTERING
            // ============================================================
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    item {
                        PremiumSwitchCard(
                            title = "Forced SafeSearch",
                            description = "Enforces strict safe search filtering on Google & YouTube",
                            icon = Icons.Rounded.Search,
                            iconTint = MaterialTheme.colorScheme.primary,
                            iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                            isChecked = isForceSafeSearchEnabled,
                            onCheckedChange = { checked ->
                                scope.launch { firestoreManager.updateForceSafeSearch(email, checked) }
                            },
                            contentBelow = {
                                Column {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text("Browser Domain Blacklist", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Block specific URLs and domains across child browsers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = newWebsiteInput,
                                            onValueChange = onNewWebsiteChanged,
                                            placeholder = { Text("e.g. reddit.com") },
                                            leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp)) },
                                            shape = RoundedCornerShape(12.dp),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        CompactActionButton(
                                            text = "Block",
                                            onClick = {
                                                if (newWebsiteInput.isNotBlank() && !blockedWebsites.contains(newWebsiteInput.lowercase())) {
                                                    val newSites = blockedWebsites + newWebsiteInput.lowercase().trim()
                                                    scope.launch {
                                                        firestoreManager.updateBlockedWebsites(email, newSites)
                                                        onNewWebsiteChanged("")
                                                    }
                                                }
                                            }
                                        )
                                    }

                                    if (blockedWebsites.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            blockedWebsites.forEach { site ->
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Icon(Icons.Rounded.Block, contentDescription = null, tint = BrandRose, modifier = Modifier.size(15.dp))
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                text = site,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                fontWeight = FontWeight.Medium,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        IconButton(
                                                            onClick = {
                                                                val newSites = blockedWebsites - site
                                                                scope.launch { firestoreManager.updateBlockedWebsites(email, newSites) }
                                                            },
                                                            modifier = Modifier.size(26.dp)
                                                        ) {
                                                            Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = BrandRose, modifier = Modifier.size(15.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    }

                    item {
                        WebCategoryFilterCard(
                            policy = webCategoryPolicy,
                            onPolicyChange = onWebCategoryPolicyChange
                        )
                    }
                }
            }
        }
    }
}
