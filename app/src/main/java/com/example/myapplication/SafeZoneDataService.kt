package com.example.myapplication

/**
 * Microservice: SafeZoneDataService
 *
 * Models and data structures for Geofence Safe Zones (Home, School, Library)
 * and transition arrival/departure logs.
 */
object SafeZoneDataService {

    data class SafeZone(
        val id: String = "",
        val name: String = "",
        val latitude: Double = 0.0,
        val longitude: Double = 0.0,
        val radiusMeters: Float = 200f,
        val iconType: String = "SCHOOL" // "HOME", "SCHOOL", "LIBRARY", "OTHER"
    )

    data class GeofenceTransitionEvent(
        val id: String = "",
        val zoneName: String = "",
        val transitionType: String = "ARRIVED", // "ARRIVED", "DEPARTED"
        val timestamp: Long = 0L,
        val deviceId: String = ""
    )
}
