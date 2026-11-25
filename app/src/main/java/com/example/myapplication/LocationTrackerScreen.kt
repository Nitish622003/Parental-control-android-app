package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.theme.LocalGlassTokens
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationTrackerScreen(
    familyId: String,
    onNavigateBack: () -> Unit
) {
    val firestoreManager = remember { FirestoreManager() }
    val tokens = LocalGlassTokens.current

    // State
    val childLocation by firestoreManager.getLocationFlow(familyId).collectAsState(initial = null)
    val geofences by firestoreManager.getGeofencesFlow(familyId).collectAsState(initial = emptyList())

    // Map State
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), 2f)
    }

    val scope = rememberCoroutineScope()

    // Auto-center map on child when location updates
    LaunchedEffect(childLocation) {
        childLocation?.let { (lat, lng, _) ->
            val latLng = LatLng(lat, lng)
            if (cameraPositionState.position.target.latitude == 0.0 && cameraPositionState.position.target.longitude == 0.0) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, 15f)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Live GPS & Geofencing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (childLocation != null) "Signal Active • ${childLocation!!.third} km/h" else "Connecting to satellite...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    LanguageSelectorDropdown()
                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = tokens.glassTintColor.copy(alpha = tokens.glassTintAlpha),
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(zoomControlsEnabled = false, compassEnabled = true),
                onMapLongClick = { latLng ->
                    val newGeofence = FirestoreManager.GeofenceRule(
                        id = "zone_${UUID.randomUUID().toString().take(6)}",
                        lat = latLng.latitude,
                        lng = latLng.longitude,
                        radiusMeters = 100f
                    )
                    val updatedList = geofences + newGeofence
                    scope.launch {
                        firestoreManager.updateGeofences(familyId, updatedList)
                    }
                }
            ) {
                // Draw Child Location Marker
                childLocation?.let { (lat, lng, speed) ->
                    Marker(
                        state = MarkerState(position = LatLng(lat, lng)),
                        title = "Child's Location",
                        snippet = if (speed > 0) "Current Speed: $speed km/h" else "Device Located"
                    )
                }

                // Draw Geofence Circles
                val primaryColor = MaterialTheme.colorScheme.primary
                geofences.forEach { fence ->
                    Circle(
                        center = LatLng(fence.lat, fence.lng),
                        radius = fence.radiusMeters.toDouble(),
                        fillColor = primaryColor.copy(alpha = 0.20f),
                        strokeColor = primaryColor,
                        strokeWidth = 3f
                    )
                    Marker(
                        state = MarkerState(position = LatLng(fence.lat, fence.lng)),
                        title = "Safe Zone: ${fence.id}",
                        snippet = "Radius: ${fence.radiusMeters.toInt()}m"
                    )
                }
            }

            // Recenter Floating Action Button
            FloatingActionButton(
                onClick = {
                    childLocation?.let { (lat, lng, _) ->
                        cameraPositionState.position = CameraPosition.fromLatLngZoom(LatLng(lat, lng), 16f)
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = "Recenter")
            }

            // Floating Tip Card at Bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .fillMaxWidth()
                    .glassCard(tokens, cornerRadius = 20.dp)
                    .innerHighlight(cornerRadius = 20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Geofence Safety Zones",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Long-press anywhere on the map to place a 100m safe zone perimeter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
