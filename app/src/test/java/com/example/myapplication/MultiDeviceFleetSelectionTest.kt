package com.example.myapplication

import org.junit.Assert.*
import org.junit.Test

class MultiDeviceFleetSelectionTest {

    @Test
    fun testEmptyFleetFallback() {
        val fleet = emptyList<FirestoreManager.ChildDeviceInfo>()
        val selectedId: String? = null
        val activeDevice = fleet.find { it.deviceId == selectedId } ?: fleet.firstOrNull()
        assertNull(activeDevice)
    }

    @Test
    fun testFleetAutoSelectsFirstDeviceWhenNoExplicitSelection() {
        val dev1 = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev-1",
            deviceName = "Alex Phone",
            countryCode = "IN",
            countryFlag = "🇮🇳"
        )
        val dev2 = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev-2",
            deviceName = "Maya Tablet",
            countryCode = "US",
            countryFlag = "🇺🇸"
        )
        val fleet = listOf(dev1, dev2)
        val selectedId: String? = null

        val activeDevice = fleet.find { it.deviceId == selectedId } ?: fleet.firstOrNull()
        assertNotNull(activeDevice)
        assertEquals("dev-1", activeDevice?.deviceId)
        assertEquals("Alex Phone", activeDevice?.deviceName)
    }

    @Test
    fun testFleetSwitchesToExplicitlySelectedDevice() {
        val dev1 = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev-1",
            deviceName = "Alex Phone"
        )
        val dev2 = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev-2",
            deviceName = "Maya Tablet"
        )
        val dev3 = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev-3",
            deviceName = "Liam Chromebook"
        )
        val fleet = listOf(dev1, dev2, dev3)

        var selectedId: String? = "dev-2"
        var activeDevice = fleet.find { it.deviceId == selectedId } ?: fleet.firstOrNull()
        assertEquals("dev-2", activeDevice?.deviceId)
        assertEquals("Maya Tablet", activeDevice?.deviceName)

        selectedId = "dev-3"
        activeDevice = fleet.find { it.deviceId == selectedId } ?: fleet.firstOrNull()
        assertEquals("dev-3", activeDevice?.deviceId)
        assertEquals("Liam Chromebook", activeDevice?.deviceName)
    }

    @Test
    fun testActiveDeviceDisplayFormattingWithCountryFlag() {
        val dev = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev-100",
            deviceName = "Alex's S21",
            countryCode = "ES",
            countryFlag = "🇪🇸"
        )
        val formattedTitle = if (dev.countryFlag.isNotBlank()) {
            "${dev.countryFlag} ${dev.deviceName.ifBlank { "Child Device" }}"
        } else {
            dev.deviceName.ifBlank { "Child Device" }
        }
        assertEquals("🇪🇸 Alex's S21", formattedTitle)
    }
}
