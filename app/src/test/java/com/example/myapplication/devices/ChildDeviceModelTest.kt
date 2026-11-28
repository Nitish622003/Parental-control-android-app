package com.example.myapplication.devices

import com.example.myapplication.FirestoreManager
import org.junit.Assert.*
import org.junit.Test

class ChildDeviceModelTest {

    @Test
    fun testChildDeviceInfo_isOnline_ReturnsTrueForRecentHeartbeat() {
        val now = System.currentTimeMillis()
        val recentDevice = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev_123456",
            deviceName = "Alex Phone",
            lastSeenTimestamp = now - 30_000L // 30 seconds ago
        )

        assertTrue("Device with heartbeat 30s ago must be reported online", recentDevice.isOnline())
    }

    @Test
    fun testChildDeviceInfo_isOnline_ReturnsFalseForStaleHeartbeat() {
        val now = System.currentTimeMillis()
        val staleDevice = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev_987654",
            deviceName = "Old Tablet",
            lastSeenTimestamp = now - (5 * 60 * 1000L) // 5 minutes ago
        )

        assertFalse("Device with heartbeat > 2 minutes ago must be reported offline", staleDevice.isOnline())
    }

    @Test
    fun testChildDeviceInfo_DefaultValues_AreConsistent() {
        val defaultDevice = FirestoreManager.ChildDeviceInfo()

        assertEquals("", defaultDevice.deviceId)
        assertEquals("", defaultDevice.deviceName)
        assertEquals(100, defaultDevice.batteryLevel)
        assertFalse(defaultDevice.isCharging)
        assertEquals("Wi-Fi", defaultDevice.networkType)
        assertTrue(defaultDevice.isScreenOn)
        assertTrue(defaultDevice.isDeviceAdminActive)
        assertTrue(defaultDevice.isAccessibilityActive)
        assertTrue(defaultDevice.isLocationActive)
        assertFalse("Device with timestamp 0 must be reported offline", defaultDevice.isOnline())
    }

    @Test
    fun testChildDeviceInfo_Copy_PreservesIntegrity() {
        val base = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev_abc",
            deviceName = "Liam Galaxy",
            batteryLevel = 90
        )
        val updated = base.copy(batteryLevel = 75, isCharging = true)

        assertEquals("dev_abc", updated.deviceId)
        assertEquals("Liam Galaxy", updated.deviceName)
        assertEquals(75, updated.batteryLevel)
        assertTrue(updated.isCharging)
    }

    @Test
    fun testChildDeviceInfo_isOnline_TwoMinuteExactBoundary() {
        val now = System.currentTimeMillis()
        val offlineAtTwoMins = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev_boundary",
            lastSeenTimestamp = now - 120_000L
        )
        assertFalse("Device at or past 120s must be offline", offlineAtTwoMins.isOnline())
    }
}
