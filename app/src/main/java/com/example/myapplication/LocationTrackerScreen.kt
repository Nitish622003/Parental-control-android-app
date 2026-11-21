package com.example.myapplication

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import java.util.UUID

import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationTrackerScreen(
    familyId: String,
    onNavigateBack: () -> Unit
) {
    val firestoreManager = remember { FirestoreManager() }

    // State
    val childLocation by firestoreManager.getLocationFlow(familyId).collectAsState(initial = null)
    val geofences by firestoreManager.getGeofencesFlow(familyId).collectAsState(initial = emptyList())

    // Map State
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), 2f)
    }

    // Auto-center map on child when location updates
    LaunchedEffect(childLocation) {
        childLocation?.let { (lat, lng, _) ->
            val latLng = LatLng(lat, lng)
            if (cameraPositionState.position.target.latitude == 0.0 && cameraPositionState.position.target.longitude == 0.0) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, 15f)
            }
        }
    }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Location Tracker") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = { LanguageSelectorDropdown() }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(zoomControlsEnabled = true),
                onMapLongClick = { latLng ->
                    // Add a new 100m geofence on long press
                    val newGeofence = FirestoreManager.GeofenceRule(
                        id = "fence_${UUID.randomUUID().toString().take(8)}",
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
                        snippet = if (speed > 0) "Speed: $speed km/h" else "Last seen recently"
                    )
                }

                // Draw Geofence Circles
                geofences.forEach { fence ->
                    Circle(
                        center = LatLng(fence.lat, fence.lng),
                        radius = fence.radiusMeters.toDouble(),
                        fillColor = androidx.compose.ui.graphics.Color(0x220000FF), // Semi-transparent blue
                        strokeColor = androidx.compose.ui.graphics.Color.Blue,
                        strokeWidth = 2f
                    )
                    Marker(
                        state = MarkerState(position = LatLng(fence.lat, fence.lng)),
                        title = "Geofence: ${fence.id}",
                        snippet = "Radius: ${fence.radiusMeters}m"
                    )
                }
            }
        }
    }
}