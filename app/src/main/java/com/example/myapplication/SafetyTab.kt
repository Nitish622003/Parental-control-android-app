package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.OptionPillRow
import com.example.myapplication.ui.components.SegmentedTabBar
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun SafetyTab(
    email: String,
    maxSpeedLimitKmH: Int,
    safeZones: List<SafeZoneDataService.SafeZone> = emptyList(),
    geofenceEvents: List<SafeZoneDataService.GeofenceTransitionEvent> = emptyList(),
    onAddSafeZone: (SafeZoneDataService.SafeZone) -> Unit = {},
    onDeleteSafeZone: (String) -> Unit = {},
    onNavigateToLocation: () -> Unit,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        SegmentedTabBar(
            tabs = listOf("Safe Zones", "GPS & Speed"),
            selectedIndex = subTab,
            onTabSelected = { subTab = it }
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                item {
                    SafeZoneManagerCard(
                        safeZones = safeZones,
                        geofenceEvents = geofenceEvents,
                        onAddSafeZone = onAddSafeZone,
                        onDeleteSafeZone = onDeleteSafeZone
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                item {
                    GuardianCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(AccentGradient)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Live GPS Location & Map",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Track real-time coordinates, inspect speed telemetry, and place geofence pins on the map.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            CompactActionButton(
                                text = "Open Live GPS Map",
                                icon = Icons.Rounded.Map,
                                onClick = onNavigateToLocation,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Overspeed & Driving Safety Card
                item {
                    var currentSpeedThreshold by remember(maxSpeedLimitKmH) { mutableStateOf(maxSpeedLimitKmH) }

                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Driving & Speed Safety",
                            subtitle = "Alerts when child exceeds speed threshold",
                            icon = Icons.Rounded.Speed,
                            iconTint = BrandRose,
                            iconContainerColor = BrandRoseContainer
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        val newSpeed = (currentSpeedThreshold - 10).coerceAtLeast(30)
                                        currentSpeedThreshold = newSpeed
                                        scope.launch { firestoreManager.updateMaxSpeedLimit(email, newSpeed) }
                                    },
                                    enabled = currentSpeedThreshold > 30,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "-10 km/h", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$currentSpeedThreshold km/h",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandRose
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Alert threshold speed",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val newSpeed = (currentSpeedThreshold + 10).coerceAtMost(160)
                                        currentSpeedThreshold = newSpeed
                                        scope.launch { firestoreManager.updateMaxSpeedLimit(email, newSpeed) }
                                    },
                                    enabled = currentSpeedThreshold < 160,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(BrandRose)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "+10 km/h", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OptionPillRow(
                            options = listOf(40, 60, 80, 100, 120).map { it to "$it" },
                            selectedValue = currentSpeedThreshold,
                            onSelect = { speedPreset ->
                                currentSpeedThreshold = speedPreset
                                scope.launch { firestoreManager.updateMaxSpeedLimit(email, speedPreset) }
                            },
                            accentColor = BrandRose
                        )
                    }
                }
            }
        }
    }
}
