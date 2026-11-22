package com.example.myapplication

import org.junit.Assert.*
import org.junit.Test

class BatteryOptimizationAndAppAlertsTest {

    @Test
    fun testAppInstallAlertModelDefaults() {
        val alert = FirestoreManager.AppInstallAlert(
            id = "alert-101",
            appName = "Roblox",
            packageName = "com.roblox.client",
            isInstall = true,
            timestamp = System.currentTimeMillis()
        )

        assertEquals("alert-101", alert.id)
        assertEquals("Roblox", alert.appName)
        assertEquals("com.roblox.client", alert.packageName)
        assertTrue(alert.isInstall)
        assertFalse(alert.isReviewed)
        assertEquals("PENDING", alert.actionTaken)
    }

    @Test
    fun testAppInstallAlertActionTransition() {
        val pendingAlert = FirestoreManager.AppInstallAlert(
            id = "alert-102",
            appName = "TikTok",
            packageName = "com.zhiliaoapp.musically",
            actionTaken = "PENDING"
        )
        assertEquals("PENDING", pendingAlert.actionTaken)

        val blockedAlert = pendingAlert.copy(isReviewed = true, actionTaken = "BLOCKED")
        assertTrue(blockedAlert.isReviewed)
        assertEquals("BLOCKED", blockedAlert.actionTaken)

        val allowedAlert = pendingAlert.copy(isReviewed = true, actionTaken = "ALLOWED")
        assertTrue(allowedAlert.isReviewed)
        assertEquals("ALLOWED", allowedAlert.actionTaken)
    }

    @Test
    fun testUninstallAlertFormatting() {
        val alert = FirestoreManager.AppInstallAlert(
            id = "alert-103",
            appName = "Duolingo",
            packageName = "com.duolingo",
            isInstall = false,
            actionTaken = "PENDING"
        )
        assertFalse(alert.isInstall)
    }
}
