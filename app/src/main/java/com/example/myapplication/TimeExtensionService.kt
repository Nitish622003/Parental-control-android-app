package com.example.myapplication

/**
 * Microservice: TimeExtensionService
 *
 * Models for child screen time extension requests ("Ask for 15 More Minutes").
 */
object TimeExtensionService {

    data class ExtensionRequest(
        val id: String = "",
        val requestedMinutes: Int = 15,
        val reason: String = "Homework & Study",
        val timestamp: Long = 0L,
        val status: String = "PENDING", // "PENDING", "APPROVED", "DENIED"
        val deviceId: String = "",
        val deviceName: String = ""
    )
}
