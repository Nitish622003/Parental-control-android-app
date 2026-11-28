package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.theme.LocalGlassTokens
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
    val tokens = LocalGlassTokens.current

    var showAddDialog by remember { mutableStateOf(false) }
    var zoneNameInput by remember { mutableStateOf("") }
    var searchAddressInput by remember { mutableStateOf("") }
    var latitudeInput by remember { mutableStateOf("") }
    var longitudeInput by remember { mutableStateOf("") }
    var selectedRadiusMeters by remember { mutableStateOf(200f) }
    var selectedType by remember { mutableStateOf("SCHOOL") }
    var isGeocoding by remember { mutableStateOf(false) }
    var geocodeStatusMessage by remember { mutableStateOf<String?>(null) }
    var geocodeIsSuccess by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassCard(tokens)
            .innerHighlight()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BrandEmeraldContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FmdGood,
                            contentDescription = null,
                            tint = BrandEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Geofence Safe Zones",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Real GPS arrival & departure alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = {
                        zoneNameInput = ""
                        searchAddressInput = ""
                        latitudeInput = ""
                        longitudeInput = ""
                        geocodeStatusMessage = null
                        showAddDialog = true
                    },
                    modifier = Modifier
                        .size(36.dp)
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

            Spacer(modifier = Modifier.height(14.dp))

            // Safe Zones Cards
            if (safeZones.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No safe zones configured yet. Tap '+' to create Home, School, or Activity zones with real GPS geocoding.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    safeZones.forEach { zone ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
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
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = zone.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val latStr = String.format(Locale.US, "%.4f", zone.latitude)
                                        val lngStr = String.format(Locale.US, "%.4f", zone.longitude)
                                        Text(
                                            text = "$latStr, $lngStr • Radius: ${zone.radiusMeters.toInt()}m",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (zone.latitude != 0.0 || zone.longitude != 0.0) {
                                        IconButton(
                                            onClick = {
                                                val uri = Uri.parse("geo:${zone.latitude},${zone.longitude}?q=${zone.latitude},${zone.longitude}(${Uri.encode(zone.name)})")
                                                val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                                context.startActivity(mapIntent)
                                            },
                                            modifier = Modifier.size(32.dp)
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
                                        modifier = Modifier.size(32.dp)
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
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Recent Geofence Arrival/Departure Activity
            Text(
                text = "RECENT TRANSITION LOGS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (geofenceEvents.isEmpty()) {
                Text(
                    text = "No arrival or departure events recorded today.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    geofenceEvents.take(4).forEach { event ->
                        val isArrived = event.transitionType == "ARRIVED"
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isArrived) BrandEmerald else BrandAmber)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${if (isArrived) "Arrived at" else "Departed from"} ${event.zoneName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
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
    }

    // ==========================================
    // CREATE REAL GPS SAFE ZONE DIALOG
    // ==========================================
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.AddLocationAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Create Safe Zone",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Define a real GPS boundary for automated arrival and departure alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = zoneNameInput,
                        onValueChange = { zoneNameInput = it },
                        label = { Text("Zone Name (e.g. Lincoln High School)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Type selection
                    Text(
                        "Place Type:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("SCHOOL", "HOME", "LIBRARY", "OTHER").forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Method: Search Address / School / Place
                    Text(
                        "1. SEARCH SCHOOL, ADDRESS OR PLACE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Type your child's school name, landmark, or street address. Your phone's GPS is NOT used for this search.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchAddressInput,
                            onValueChange = { searchAddressInput = it },
                            placeholder = { Text("e.g. Lincoln High School, Brooklyn", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                if (searchAddressInput.isNotBlank()) {
                                    isGeocoding = true
                                    geocodeStatusMessage = "Searching worldwide map database..."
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
                                                geocodeStatusMessage = "Resolved GPS: ${address.getAddressLine(0) ?: "${address.latitude}, ${address.longitude}"}"
                                            } else {
                                                geocodeIsSuccess = false
                                                geocodeStatusMessage = "No location found. Please refine the school or address query."
                                            }
                                        } catch (e: Exception) {
                                            geocodeIsSuccess = false
                                            geocodeStatusMessage = "Geocoding error: ${e.localizedMessage ?: "Network issue"}"
                                        } finally {
                                            isGeocoding = false
                                        }
                                    }
                                }
                            },
                            enabled = !isGeocoding && searchAddressInput.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            if (isGeocoding) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Find", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Shortcut divider
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Text("  OR QUICK SHORTCUT  ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }

                    // Use Current Location Button (Home Shortcut)
                    OutlinedButton(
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
                                        geocodeStatusMessage = "Acquired current GPS: ${loc.latitude}, ${loc.longitude}"
                                        if (zoneNameInput.isBlank()) {
                                            zoneNameInput = "Home"
                                            selectedType = "HOME"
                                        }
                                    } else {
                                        geocodeIsSuccess = false
                                        geocodeStatusMessage = "Location unavailable. Please check that GPS is enabled."
                                    }
                                }.addOnFailureListener { err ->
                                    isGeocoding = false
                                    geocodeIsSuccess = false
                                    geocodeStatusMessage = "Failed to acquire location: ${err.localizedMessage}"
                                }
                            } catch (_: SecurityException) {
                                isGeocoding = false
                                geocodeIsSuccess = false
                                geocodeStatusMessage = "Location permission not granted on this device."
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Use My Current Location (Home Shortcut)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "1-tap shortcut if you are currently at home and setting up the Home safe zone.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )

                    if (geocodeStatusMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (geocodeIsSuccess) BrandEmeraldContainer else MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = geocodeStatusMessage!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (geocodeIsSuccess) BrandOnEmeraldContainer else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Explicit Lat / Long fields
                    Text(
                        "2. VERIFIED GPS COORDINATES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = latitudeInput,
                            onValueChange = { latitudeInput = it },
                            label = { Text("Latitude") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = longitudeInput,
                            onValueChange = { longitudeInput = it },
                            label = { Text("Longitude") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Radius selection
                    Text(
                        "Safe Zone Radius: ${selectedRadiusMeters.toInt()} meters",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(100f to "100m", 200f to "200m", 500f to "500m", 1000f to "1 km", 2000f to "2 km").forEach { (meters, label) ->
                            FilterChip(
                                selected = selectedRadiusMeters == meters,
                                onClick = { selectedRadiusMeters = meters },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                val parsedLat = latitudeInput.toDoubleOrNull() ?: 0.0
                val parsedLng = longitudeInput.toDoubleOrNull() ?: 0.0
                val isValid = zoneNameInput.isNotBlank() && (parsedLat != 0.0 || parsedLng != 0.0)

                Button(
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
                            showAddDialog = false
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    enabled = isValid
                ) {
                    Text("Save Safe Zone", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
