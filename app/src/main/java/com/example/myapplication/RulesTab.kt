package com.example.myapplication

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.theme.LocalGlassTokens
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
    onSetLimitClick: (AppInfo) -> Unit,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope
) {
    var appSearchQuery by remember { mutableStateOf("") }
    val tokens = LocalGlassTokens.current

    val filteredApps = remember(installedApps, appSearchQuery) {
        if (appSearchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.name.contains(appSearchQuery, ignoreCase = true) ||
            it.packageName.contains(appSearchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
    ) {
        // Category Quotas Card (Modern Stepper & Progress Design)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens)
                    .innerHighlight()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(Icons.Rounded.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Category Allowances", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Set aggregate daily limits across app genres",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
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
                                    Column {
                                        Text(cat, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${usedMins}m used of ${limit}m",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (usedMins >= limit) BrandRose else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Stepper buttons
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val updated = categoryTimeLimits.toMutableMap()
                                            val newLimit = (limit - 15).coerceAtLeast(15)
                                            updated[cat] = newLimit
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
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            val updated = categoryTimeLimits.toMutableMap()
                                            val newLimit = (limit + 15).coerceAtMost(360)
                                            updated[cat] = newLimit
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
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Bedtime Lock", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "${bedtimeSchedule.startHour.toString().padStart(2, '0')}:${bedtimeSchedule.startMinute.toString().padStart(2, '0')}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Wake-up Unlock", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "${bedtimeSchedule.endHour.toString().padStart(2, '0')}:${bedtimeSchedule.endMinute.toString().padStart(2, '0')}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandEmerald
                                    )
                                }
                            }
                        }
                    }
                } else null
            )
        }

        // Focus & Study Mode Card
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
                            Text("Active Schedule Days:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))

                            val daysMap = listOf("M" to 2, "T" to 3, "W" to 4, "T" to 5, "F" to 6, "S" to 7, "S" to 1)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                daysMap.forEach { (dayLabel, dayConst) ->
                                    val isSelected = focusSchedule.daysOfWeek.contains(dayConst)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            val updatedDays = if (isSelected) focusSchedule.daysOfWeek - dayConst else focusSchedule.daysOfWeek + dayConst
                                            val updated = focusSchedule.copy(daysOfWeek = updatedDays)
                                            scope.launch { firestoreManager.updateFocusSchedule(email, updated) }
                                        },
                                        label = {
                                            Text(
                                                text = dayLabel,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                } else null
            )
        }

        // Web & Search Filtering Card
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

                        Text("Chrome Domain Blacklist", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Block specific URLs and web domains on child browser", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            Button(
                                onClick = {
                                    if (newWebsiteInput.isNotBlank() && !blockedWebsites.contains(newWebsiteInput.lowercase())) {
                                        val newSites = blockedWebsites + newWebsiteInput.lowercase().trim()
                                        scope.launch {
                                            firestoreManager.updateBlockedWebsites(email, newSites)
                                            onNewWebsiteChanged("")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text("Block")
                            }
                        }

                        if (blockedWebsites.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            blockedWebsites.forEach { site ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Block, contentDescription = null, tint = BrandRose, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(site, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                        }
                                        IconButton(
                                            onClick = {
                                                val newSites = blockedWebsites - site
                                                scope.launch { firestoreManager.updateBlockedWebsites(email, newSites) }
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = BrandRose, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }

        // Automated Web Category Filter Engine (Microservice)
        item {
            WebCategoryFilterCard(
                policy = webCategoryPolicy,
                onPolicyChange = onWebCategoryPolicyChange
            )
        }

        // App Manager Search & List Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(tokens)
                    .innerHighlight()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Installed Apps Management", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("${installedApps.size} apps detected on child phone", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BrandRoseContainer
                        ) {
                            Text(
                                text = "${blockedApps.size} Blocked",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrandOnRoseContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = appSearchQuery,
                        onValueChange = { appSearchQuery = it },
                        placeholder = { Text("Search installed apps...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp)) },
                        trailingIcon = {
                            if (appSearchQuery.isNotBlank()) {
                                IconButton(onClick = { appSearchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (installedApps.isEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("No Apps Synced Yet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Complete the companion pairing setup on your child's device to automatically view and configure apps here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // App Items
        items(filteredApps, key = { it.packageName }) { app ->
            val isBlocked = blockedApps.contains(app.packageName)
            val isAlwaysAllowed = alwaysAllowedApps.contains(app.packageName)
            val currentLimit = appTimeLimits[app.packageName]
            val usageMinutes = (usageStats[app.packageName] ?: 0L) / (1000 * 60)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(
                        if (isBlocked) {
                            tokens.copy(glassTintColor = BrandRose, glassTintAlpha = 0.12f, glassBorderColor = BrandRose, glassBorderAlpha = 0.3f)
                        } else tokens,
                        cornerRadius = 16.dp
                    )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isBlocked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Text(
                                text = app.name.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = if (isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = app.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = app.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    isAlwaysAllowed -> "Always Allowed (Exempt)"
                                    currentLimit != null -> "Limit: ${currentLimit}m (Used: ${usageMinutes}m)"
                                    else -> "Used today: ${usageMinutes}m"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isAlwaysAllowed) BrandEmerald else if (currentLimit != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = { onSetLimitClick(app) },
                            enabled = !isAlwaysAllowed,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (currentLimit == null) "Set Allowance" else "Edit Limit (${currentLimit}m)", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
