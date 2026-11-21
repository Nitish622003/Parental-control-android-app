package com.example.myapplication

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices

class GeofenceManager(private val context: Context) {

    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    fun updateGeofences(rules: List<FirestoreManager.GeofenceRule>) {
        // Remove all old geofences first
        geofencingClient.removeGeofences(geofencePendingIntent).addOnCompleteListener {
            if (rules.isEmpty()) return@addOnCompleteListener

            // Build new Geofences
            val geofences = rules.map { rule ->
                Geofence.Builder()
                    .setRequestId(rule.id)
                    .setCircularRegion(rule.lat, rule.lng, rule.radiusMeters)
                    .setExpirationDuration(Geofence.NEVER_EXPIRE)
                    .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
                    .build()
            }

            val request = GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofences(geofences)
                .build()

            try {
                geofencingClient.addGeofences(request, geofencePendingIntent)
                    .addOnSuccessListener {
                        Log.d("GeofenceManager", "Successfully added \${geofences.size} geofences")
                    }
                    .addOnFailureListener { e ->
                        Log.e("GeofenceManager", "Failed to add geofences", e)
                    }
            } catch (e: SecurityException) {
                Log.e("GeofenceManager", "Missing location permissions for Geofences", e)
            }
        }
    }
}