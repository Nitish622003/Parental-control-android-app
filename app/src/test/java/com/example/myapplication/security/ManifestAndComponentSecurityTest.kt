package com.example.myapplication.security

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Static security test suite that audits AndroidManifest.xml for:
 * 1. Accidental component exposure (services, receivers, providers)
 * 2. Missing permission gates on administrative / sensitive endpoints
 * 3. Insecure backup configuration
 */
class ManifestAndComponentSecurityTest {

    private lateinit var manifestDoc: Document

    @Before
    fun setUp() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml must exist at ${manifestFile.absolutePath}", manifestFile.exists())

        val factory = DocumentBuilderFactory.newInstance()
        factory.isNamespaceAware = true
        val builder = factory.newDocumentBuilder()
        manifestDoc = builder.parse(manifestFile)
    }

    private fun getElementsByTagName(tagName: String): List<Element> {
        val list = manifestDoc.getElementsByTagName(tagName)
        val result = mutableListOf<Element>()
        for (i in 0 until list.length) {
            val node = list.item(i)
            if (node is Element) result.add(node)
        }
        return result
    }

    private fun getAndroidAttr(element: Element, attrName: String): String? {
        val ns = "http://schemas.android.com/apk/res/android"
        return if (element.hasAttributeNS(ns, attrName)) {
            element.getAttributeNS(ns, attrName)
        } else if (element.hasAttribute("android:$attrName")) {
            element.getAttribute("android:$attrName")
        } else {
            null
        }
    }

    @Test
    fun testSensitiveServices_AreNotExported() {
        val services = getElementsByTagName("service")
        val internalServices = listOf(".LocationService", ".MyFirebaseMessagingService")

        for (service in services) {
            val name = getAndroidAttr(service, "name") ?: ""
            if (internalServices.any { name.endsWith(it) }) {
                val exported = getAndroidAttr(service, "exported")
                assertEquals(
                    "Service '$name' must have android:exported='false' to prevent arbitrary invocation",
                    "false",
                    exported
                )
            }
        }
    }

    @Test
    fun testAccessibilityService_IsProtectedWithSystemPermission() {
        val services = getElementsByTagName("service")
        val accessibilityService = services.find {
            (getAndroidAttr(it, "name") ?: "").endsWith(".AppMonitorService")
        }

        assertNotNull("AppMonitorService must be declared in AndroidManifest.xml", accessibilityService)
        val permission = getAndroidAttr(accessibilityService!!, "permission")
        assertEquals(
            "Accessibility Service must require android.permission.BIND_ACCESSIBILITY_SERVICE",
            "android.permission.BIND_ACCESSIBILITY_SERVICE",
            permission
        )
    }

    @Test
    fun testDeviceAdminReceiver_IsProtectedWithAdminPermission() {
        val receivers = getElementsByTagName("receiver")
        val adminReceiver = receivers.find {
            (getAndroidAttr(it, "name") ?: "").endsWith(".MyDeviceAdminReceiver")
        }

        assertNotNull("MyDeviceAdminReceiver must be declared in AndroidManifest.xml", adminReceiver)
        val permission = getAndroidAttr(adminReceiver!!, "permission")
        assertEquals(
            "DeviceAdmin receiver must require android.permission.BIND_DEVICE_ADMIN",
            "android.permission.BIND_DEVICE_ADMIN",
            permission
        )
    }

    @Test
    fun testSmsReceiver_IsProtectedWithBroadcastSmsPermission() {
        val receivers = getElementsByTagName("receiver")
        val smsReceiver = receivers.find {
            (getAndroidAttr(it, "name") ?: "").endsWith(".SmsReceiver")
        }

        assertNotNull("SmsReceiver must be declared in AndroidManifest.xml", smsReceiver)
        val permission = getAndroidAttr(smsReceiver!!, "permission")
        assertEquals(
            "SmsReceiver must require android.permission.BROADCAST_SMS",
            "android.permission.BROADCAST_SMS",
            permission
        )
    }

    @Test
    fun testFileProvider_IsNotExportedAndGrantsUriPermissions() {
        val providers = getElementsByTagName("provider")
        val fileProvider = providers.find {
            (getAndroidAttr(it, "name") ?: "").endsWith("FileProvider")
        }

        assertNotNull("FileProvider must be configured in AndroidManifest.xml", fileProvider)
        assertEquals(
            "FileProvider must not be exported (android:exported='false')",
            "false",
            getAndroidAttr(fileProvider!!, "exported")
        )
        assertEquals(
            "FileProvider must set grantUriPermissions='true'",
            "true",
            getAndroidAttr(fileProvider, "grantUriPermissions")
        )
    }

    @Test
    fun testGeofenceReceiver_IsNotExported() {
        val receivers = getElementsByTagName("receiver")
        val geofenceReceiver = receivers.find {
            (getAndroidAttr(it, "name") ?: "").endsWith(".GeofenceBroadcastReceiver")
        }

        assertNotNull("GeofenceBroadcastReceiver must be declared", geofenceReceiver)
        assertEquals(
            "GeofenceBroadcastReceiver must have android:exported='false'",
            "false",
            getAndroidAttr(geofenceReceiver!!, "exported")
        )
    }

    @Test
    fun testBackupConfiguration_DisallowsUnrestrictedBackup() {
        val application = getElementsByTagName("application").firstOrNull()
        assertNotNull("Application tag must exist in AndroidManifest.xml", application)
        assertEquals(
            "Application must set android:allowBackup='false'",
            "false",
            getAndroidAttr(application!!, "allowBackup")
        )

        val extractionRulesFile = File("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml must exist", extractionRulesFile.exists())
        assertTrue(
            "data_extraction_rules must explicitly exclude ParentalControlPrefs.xml",
            extractionRulesFile.readText().contains("ParentalControlPrefs.xml")
        )

        val backupRulesFile = File("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml must exist", backupRulesFile.exists())
        assertTrue(
            "backup_rules must explicitly exclude ParentalControlPrefs.xml",
            backupRulesFile.readText().contains("ParentalControlPrefs.xml")
        )
    }

    @Test
    fun testCleartextTraffic_IsNotEnabled() {
        val application = getElementsByTagName("application").firstOrNull()
        assertNotNull(application)
        val cleartext = getAndroidAttr(application!!, "usesCleartextTraffic")
        assertNotEquals("usesCleartextTraffic must never be true", "true", cleartext)
    }

    @Test
    fun testLocationService_HasForegroundLocationTypeAndPermission() {
        val permissions = getElementsByTagName("uses-permission").mapNotNull { getAndroidAttr(it, "name") }
        assertTrue(
            "Manifest must declare FOREGROUND_SERVICE_LOCATION",
            permissions.contains("android.permission.FOREGROUND_SERVICE_LOCATION")
        )

        val locationService = getElementsByTagName("service").find {
            (getAndroidAttr(it, "name") ?: "").endsWith(".LocationService")
        }
        assertNotNull("LocationService must be declared", locationService)
        assertEquals(
            "LocationService must declare foregroundServiceType='location'",
            "location",
            getAndroidAttr(locationService!!, "foregroundServiceType")
        )
    }

    @Test
    fun testAllDeclaredComponents_AreExplicitlyAccountedFor() {
        val allowedExportedReceivers = setOf(
            ".MyDeviceAdminReceiver",
            ".BootReceiver",
            ".AppChangeReceiver",
            ".SmsReceiver"
        )
        val allowedExportedServices = setOf(".AppMonitorService")

        for (service in getElementsByTagName("service")) {
            val name = getAndroidAttr(service, "name") ?: ""
            val exported = getAndroidAttr(service, "exported")
            assertNotNull("Service '$name' must explicitly specify android:exported", exported)
            if (exported == "true") {
                assertTrue("Unexpected exported service '$name'", allowedExportedServices.any { name.endsWith(it) })
            }
        }

        for (receiver in getElementsByTagName("receiver")) {
            val name = getAndroidAttr(receiver, "name") ?: ""
            val exported = getAndroidAttr(receiver, "exported")
            assertNotNull("Receiver '$name' must explicitly specify android:exported", exported)
            if (exported == "true") {
                assertTrue("Unexpected exported receiver '$name'", allowedExportedReceivers.any { name.endsWith(it) })
            }
        }

        for (provider in getElementsByTagName("provider")) {
            val name = getAndroidAttr(provider, "name") ?: ""
            val exported = getAndroidAttr(provider, "exported")
            assertEquals("Provider '$name' must not be exported", "false", exported)
        }
    }

    @Test
    fun testTelephonyPermissions_DeclareOptionalHardwareFeature() {
        val permissions = getElementsByTagName("uses-permission").mapNotNull { getAndroidAttr(it, "name") }
        if (permissions.contains("android.permission.RECEIVE_SMS") || permissions.contains("android.permission.READ_SMS")) {
            val telephonyFeature = getElementsByTagName("uses-feature").find {
                getAndroidAttr(it, "name") == "android.hardware.telephony"
            }
            assertNotNull(
                "Manifest using SMS permissions must declare <uses-feature android:name='android.hardware.telephony' android:required='false' />",
                telephonyFeature
            )
            assertEquals(
                "Telephony hardware feature must not be required so tablets/ChromeOS devices remain supported",
                "false",
                getAndroidAttr(telephonyFeature!!, "required")
            )
        }
    }

    @Test
    fun testFilePaths_DoesNotExposeEntireCacheRoot() {
        val filePathsFile = File("src/main/res/xml/file_paths.xml")
        assertTrue("file_paths.xml must exist", filePathsFile.exists())
        val content = filePathsFile.readText()
        assertFalse(
            "file_paths.xml must not expose entire cache root via path='.'",
            content.contains("path=\".\"")
        )
    }
}
