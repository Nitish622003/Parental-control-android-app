package com.example.myapplication

import android.content.Intent
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.EmptyStatePanel
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.OptionPillRow
import com.example.myapplication.ui.theme.*
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Micro-component: SafeZoneManagerCard
 *
 * Provides real GPS geofence safe-zone management (Home, School, Library)
 * with live Geocoding address lookup, current location acquisition,
 * adjustable radius (100m - 2km), Google Maps preview, and transition logs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafeZoneManagerCard(
    safeZones: List<SafeZoneDataService.SafeZone>,
    geofenceEvents: List<SafeZoneDataService.GeofenceTransitionEvent>,
    onAddSafeZone: (SafeZoneDataService.SafeZone) -> Unit,
    onDeleteSafeZone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showAddSheet by remember { mutableStateOf(false) }
    var zoneNameInput by remember { mutableStateOf("") }
    var searchAddressInput by remember { mutableStateOf("") }
    var latitudeInput by remember { mutableStateOf("") }
    var longitudeInput by remember { mutableStateOf("") }
    var selectedRadiusMeters by remember { mutableStateOf(200f) }
    var selectedType by remember { mutableStateOf("SCHOOL") }
    var isGeocoding by remember { mutableStateOf(false) }
    var geocodeStatusMessage by remember { mutableStateOf<String?>(null) }
    var geocodeIsSuccess by remember { mutableStateOf(false) }

    GuardianCard(modifier = modifier) {
        GuardianSectionHeader(
            title = "Geofence Safe Zones",
            subtitle = "Real GPS arrival & departure alerts",
            icon = Icons.Rounded.FmdGood,
            iconTint = BrandEmerald,
            iconContainerColor = BrandEmeraldContainer,
            trailing = {
                IconButton(
                    onClick = {
                        zoneNameInput = ""
                        searchAddressInput = ""
                        latitudeInput = ""
                        longitudeInput = ""
                        geocodeStatusMessage = null
                        showAddSheet = true
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Add Safe Zone",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (safeZones.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Rounded.AddLocationAlt,
                title = "No Safe Zones Configured",
                subtitle = "Tap + to create Home, School, or Activity zones with real GPS lookup.",
                accentColor = BrandEmerald
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                safeZones.forEach { zone ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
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
                                    .background(BrandEmeraldContainer)
                            ) {
                                Icon(
                                    imageVector = when (zone.iconType) {
                                        "HOME" -> Icons.Rounded.Home
                                        "SCHOOL" -> Icons.Rounded.School
                                        "LIBRARY" -> Icons.Rounded.LocalLibrary
                                        else -> Icons.Rounded.Place
                                    },
                                    contentDescription = null,
                                    tint = BrandEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = zone.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val latStr = String.format(Locale.US, "%.4f", zone.latitude)
                                val lngStr = String.format(Locale.US, "%.4f", zone.longitude)
                                Text(
                                    text = "$latStr, $lngStr • ${zone.radiusMeters.toInt()}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            if (zone.latitude != 0.0 || zone.longitude != 0.0) {
                                IconButton(
                                    onClick = {
                                        val uri = Uri.parse("geo:${zone.latitude},${zone.longitude}?q=${zone.latitude},${zone.longitude}(${Uri.encode(zone.name)})")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                        context.startActivity(mapIntent)
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Map,
                                        contentDescription = "View on Map",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onDeleteSafeZone(zone.id) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete Safe Zone",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "RECENT TRANSITION LOGS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (geofenceEvents.isEmpty()) {
            Text(
                text = "No arrival or departure events recorded today.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                geofenceEvents.take(4).forEach { event ->
                    val isArrived = event.transitionType == "ARRIVED"
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isArrived) BrandEmerald else BrandAmber)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${if (isArrived) "Arrived at" else "Departed from"} ${event.zoneName}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatRelativeTime(event.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }

    // Spacious Full-Width Bottom Sheet for Creating Safe Zone
    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.AddLocationAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Create Safe Zone",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showAddSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Define a GPS boundary for automated arrival and departure alerts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = zoneNameInput,
                    onValueChange = { zoneNameInput = it },
                    label = { Text("Zone Name (e.g. Lincoln High School)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "PLACE TYPE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OptionPillRow(
                    options = listOf(
                        "SCHOOL" to "School",
                        "HOME" to "Home",
                        "LIBRARY" to "Library",
                        "OTHER" to "Other"
                    ),
                    selectedValue = selectedType,
                    onSelect = { selectedType = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "1. SEARCH SCHOOL, ADDRESS OR PLACE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Type a school, landmark, or street address.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchAddressInput,
                        onValueChange = { searchAddressInput = it },
                        placeholder = { Text("e.g. Lincoln High School") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    CompactActionButton(
                        text = if (isGeocoding) "..." else "Find",
                        icon = Icons.Rounded.Search,
                        enabled = !isGeocoding && searchAddressInput.isNotBlank(),
                        onClick = {
                            if (searchAddressInput.isNotBlank()) {
                                isGeocoding = true
                                geocodeStatusMessage = "Searching map database..."
                                scope.launch {
                                    try {
                                        val results = withContext(Dispatchers.IO) {
                                            val geocoder = Geocoder(context, Locale.getDefault())
                                            val query = searchAddressInput.trim()
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                suspendCancellableCoroutine<List<Address>> { cont ->
                                                    geocoder.getFromLocationName(
                                                        query,
                                                        1,
                                                        object : Geocoder.GeocodeListener {
                                                            override fun onGeocode(addresses: MutableList<Address>) {
                                                                if (cont.isActive) cont.resume(addresses)
                                                            }

                                                            override fun onError(errorMessage: String?) {
                                                                if (cont.isActive) cont.resume(emptyList())
                                                            }
                                                        }
                                                    )
                                                }
                                            } else {
                                                @Suppress("DEPRECATION")
                                                geocoder.getFromLocationName(query, 1)
                                            }
                                        }
                                        if (!results.isNullOrEmpty()) {
                                            val address = results[0]
                                            latitudeInput = String.format(Locale.US, "%.6f", address.latitude)
                                            longitudeInput = String.format(Locale.US, "%.6f", address.longitude)
                                            if (zoneNameInput.isBlank()) {
                                                zoneNameInput = address.featureName ?: address.locality ?: "Safe Zone"
                                            }
                                            geocodeIsSuccess = true
                                            geocodeStatusMessage = "Found: ${address.getAddressLine(0) ?: "${address.latitude}, ${address.longitude}"}"
                                        } else {
                                            geocodeIsSuccess = false
                                            geocodeStatusMessage = "No location found. Refine your query."
                                        }
                                    } catch (e: Exception) {
                                        geocodeIsSuccess = false
                                        geocodeStatusMessage = "Geocoding error: ${e.localizedMessage ?: "Network issue"}"
                                    } finally {
                                        isGeocoding = false
                                    }
                                }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                CompactOutlinedButton(
                    text = "Use Current Location (Home)",
                    icon = Icons.Rounded.MyLocation,
                    onClick = {
                        isGeocoding = true
                        geocodeStatusMessage = "Acquiring current GPS fix..."
                        try {
                            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                            fusedClient.lastLocation.addOnSuccessListener { loc ->
                                isGeocoding = false
                                if (loc != null) {
                                    latitudeInput = String.format(Locale.US, "%.6f", loc.latitude)
                                    longitudeInput = String.format(Locale.US, "%.6f", loc.longitude)
                                    geocodeIsSuccess = true
                                    geocodeStatusMessage = "Acquired GPS: ${loc.latitude}, ${loc.longitude}"
                                    if (zoneNameInput.isBlank()) {
                                        zoneNameInput = "Home"
                                        selectedType = "HOME"
                                    }
                                } else {
                                    geocodeIsSuccess = false
                                    geocodeStatusMessage = "Location unavailable. Check GPS is enabled."
                                }
                            }.addOnFailureListener { err ->
                                isGeocoding = false
                                geocodeIsSuccess = false
                                geocodeStatusMessage = "Failed: ${err.localizedMessage}"
                            }
                        } catch (_: SecurityException) {
                            isGeocoding = false
                            geocodeIsSuccess = false
                            geocodeStatusMessage = "Location permission not granted."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (geocodeStatusMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (geocodeIsSuccess) BrandEmeraldContainer else MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = geocodeStatusMessage!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (geocodeIsSuccess) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "2. GPS COORDINATES",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = latitudeInput,
                        onValueChange = { latitudeInput = it },
                        label = { Text("Latitude") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = longitudeInput,
                        onValueChange = { longitudeInput = it },
                        label = { Text("Longitude") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SAFE ZONE RADIUS: ${selectedRadiusMeters.toInt()}m",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OptionPillRow(
                    options = listOf(
                        100f to "100m",
                        200f to "200m",
                        500f to "500m",
                        1000f to "1 km",
                        2000f to "2 km"
                    ),
                    selectedValue = selectedRadiusMeters,
                    onSelect = { selectedRadiusMeters = it }
                )

                Spacer(modifier = Modifier.height(20.dp))

                val parsedLat = latitudeInput.toDoubleOrNull() ?: 0.0
                val parsedLng = longitudeInput.toDoubleOrNull() ?: 0.0
                val isValid = zoneNameInput.isNotBlank() && (parsedLat != 0.0 || parsedLng != 0.0)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactOutlinedButton(
                        text = "Cancel",
                        onClick = { showAddSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                    CompactActionButton(
                        text = "Save Safe Zone",
                        icon = Icons.Rounded.Check,
                        enabled = isValid,
                        onClick = {
                            if (isValid) {
                                onAddSafeZone(
                                    SafeZoneDataService.SafeZone(
                                        name = zoneNameInput.trim(),
                                        latitude = parsedLat,
                                        longitude = parsedLng,
                                        radiusMeters = selectedRadiusMeters,
                                        iconType = selectedType
                                    )
                                )
                                showAddSheet = false
                            }
                        },
                        modifier = Modifier.weight(1.4f)
                    )
                }
            }
        }
    }
}
