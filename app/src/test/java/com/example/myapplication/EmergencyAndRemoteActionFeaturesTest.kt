package com.example.myapplication

import org.junit.Assert.*
import org.junit.Test

class EmergencyAndRemoteActionFeaturesTest {

    // --- Emergency SOS Status Unit Tests ---

    @Test
    fun testSosStatusDefaultStateIsInactive() {
        val status = FirestoreManager.SosStatus()
        assertFalse(status.isActive)
        assertEquals(0L, status.timestamp)
        assertEquals(0.0, status.lat, 0.0001)
        assertEquals(0.0, status.lng, 0.0001)
    }

    @Test
    fun testSosStatusActiveWithCoordinates() {
        val now = System.currentTimeMillis()
        val status = FirestoreManager.SosStatus(
            isActive = true,
            timestamp = now,
            lat = 37.7749,
            lng = -122.4194
        )
        assertTrue(status.isActive)
        assertEquals(now, status.timestamp)
        assertEquals(37.7749, status.lat, 0.0001)
        assertEquals(-122.4194, status.lng, 0.0001)
    }

    // --- Quick Focus Timer Preset Unit Tests ---

    @Test
    fun testQuickFocusPresetDefaultIsExpired() {
        val preset = FirestoreManager.QuickFocusPreset()
        assertFalse(preset.isActive)
        assertTrue(preset.isExpired())
        assertEquals(0, preset.remainingMinutes())
    }

    @Test
    fun testQuickFocusPresetActiveCountdown() {
        val now = System.currentTimeMillis()
        val durationMins = 45
        val expiry = now + (durationMins * 60 * 1000L)

        val preset = FirestoreManager.QuickFocusPreset(
            isActive = true,
            name = "Dinner Time",
            durationMinutes = durationMins,
            startTimestamp = now,
            expiryTimestamp = expiry
        )

        assertTrue(preset.isActive)
        assertFalse(preset.isExpired())
        assertEquals("Dinner Time", preset.name)
        assertTrue(preset.remainingMinutes() in 44..45)
    }

    @Test
    fun testQuickFocusPresetAutoExpiresWhenTimePasses() {
        val past = System.currentTimeMillis() - 1000L // 1 second ago
        val preset = FirestoreManager.QuickFocusPreset(
            isActive = true,
            name = "Quick Pause",
            durationMinutes = 30,
            startTimestamp = past - (30 * 60 * 1000L),
            expiryTimestamp = past
        )

        assertTrue(preset.isExpired())
        assertEquals(0, preset.remainingMinutes())
    }

    @Test
    fun testQuickFocusPresetStudySessionCalculations() {
        val now = System.currentTimeMillis()
        val duration = 60
        val expiry = now + (duration * 60 * 1000L)

        val preset = FirestoreManager.QuickFocusPreset(
            isActive = true,
            name = "Study Mode",
            durationMinutes = duration,
            startTimestamp = now,
            expiryTimestamp = expiry
        )

        assertEquals("Study Mode", preset.name)
        assertEquals(60, preset.durationMinutes)
        assertFalse(preset.isExpired())
        assertTrue(preset.remainingMinutes() in 59..60)
    }
}
