package com.example.myapplication.security

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Automated repository hygiene, policy compliance, and security hardening audit.
 * Prevents regressions on UI emoji rules, escaped string literals, unsafe PendingIntents,
 * anti-tapjacking flags, FLAG_SECURE, and release R8/ProGuard configuration.
 */
class CodeQualityAndPolicyComplianceTest {

    private fun resolveAppRoot(): File {
        return when {
            File("src/main").exists() -> File(".")
            File("app/src/main").exists() -> File("app")
            else -> throw AssertionError("Could not locate app module directory from ${File(".").absolutePath}")
        }
    }

    private fun mainKotlinFiles(appRoot: File): List<File> {
        val javaDir = File(appRoot, "src/main/java")
        assertTrue("src/main/java must exist", javaDir.exists())
        return javaDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
    }

    private fun containsEmojiCodepoint(text: String): Boolean {
        var i = 0
        while (i < text.length) {
            val cp = Character.codePointAt(text, i)
            if (cp in 0x1F300..0x1FAFF || cp in 0x2600..0x27BF) {
                return true
            }
            i += Character.charCount(cp)
        }
        return false
    }

    @Test
    fun testZeroRawUiEmojisInSourceAndLayouts() {
        val appRoot = resolveAppRoot()
        // CountryDetector generates/falls back for country flags; NLP engines match toxic/banter datasets.
        val allowlistedFiles = setOf(
            "CountryDetector.kt",
            "BullyingDetectionEngine.kt",
            "OnDeviceToxicTextClassifier.kt"
        )

        val violations = mutableListOf<String>()
        for (file in mainKotlinFiles(appRoot)) {
            if (allowlistedFiles.contains(file.name)) continue
            file.readLines().forEachIndexed { idx, line ->
                if (containsEmojiCodepoint(line)) {
                    violations.add("${file.name}:${idx + 1}: $line")
                }
            }
        }

        val layoutDir = File(appRoot, "src/main/res/layout")
        if (layoutDir.exists()) {
            layoutDir.walkTopDown().filter { it.isFile && it.extension == "xml" }.forEach { xml ->
                xml.readLines().forEachIndexed { idx, line ->
                    if (containsEmojiCodepoint(line)) {
                        violations.add("${xml.name}:${idx + 1}: $line")
                    }
                }
            }
        }

        assertTrue(
            "UI files must not contain raw emojis (found ${violations.size}):\n${violations.joinToString("\n")}",
            violations.isEmpty()
        )
    }

    @Test
    fun testNoEscapedDollarInterpolationInKotlinStrings() {
        val appRoot = resolveAppRoot()
        val violations = mutableListOf<String>()
        val escapedInterpolationRegex = Regex("""\\\$[A-Za-z_{]""")

        for (file in mainKotlinFiles(appRoot)) {
            file.readLines().forEachIndexed { idx, line ->
                if (escapedInterpolationRegex.containsMatchIn(line)) {
                    violations.add("${file.name}:${idx + 1}: $line")
                }
            }
        }

        assertTrue(
            "Kotlin strings must not contain broken escaped interpolation (\\\$):\n${violations.joinToString("\n")}",
            violations.isEmpty()
        )
    }

    @Test
    fun testNoMutablePendingIntents() {
        val appRoot = resolveAppRoot()
        val violations = mutableListOf<String>()
        for (file in mainKotlinFiles(appRoot)) {
            val content = file.readText()
            if (content.contains("FLAG_MUTABLE")) {
                violations.add(file.name)
            }
        }
        assertTrue(
            "PendingIntent.FLAG_MUTABLE is forbidden for security; found in: $violations",
            violations.isEmpty()
        )
    }

    @Test
    fun testCriticalSecurityFlagsPresentInActivitiesAndOverlays() {
        val appRoot = resolveAppRoot()
        val mainActivity = File(appRoot, "src/main/java/com/example/myapplication/MainActivity.kt")
        assertTrue("MainActivity.kt must exist", mainActivity.exists())
        val mainContent = mainActivity.readText()
        assertTrue(
            "MainActivity must enforce WindowManager.LayoutParams.FLAG_SECURE",
            mainContent.contains("FLAG_SECURE")
        )

        val appMonitor = File(appRoot, "src/main/java/com/example/myapplication/AppMonitorService.kt")
        assertTrue("AppMonitorService.kt must exist", appMonitor.exists())
        val monitorContent = appMonitor.readText()
        assertTrue(
            "PIN dialog input must enforce filterTouchesWhenObscured = true against tapjacking",
            monitorContent.contains("filterTouchesWhenObscured = true")
        )
    }

    @Test
    fun testReleaseBuildEnablesShrinkerAndProguardRules() {
        val appRoot = resolveAppRoot()
        val gradleFile = File(appRoot, "build.gradle.kts")
        assertTrue("app/build.gradle.kts must exist", gradleFile.exists())
        val gradleContent = gradleFile.readText()
        assertTrue("Release build must enable isMinifyEnabled = true", gradleContent.contains("isMinifyEnabled = true"))
        assertTrue("Release build must enable isShrinkResources = true", gradleContent.contains("isShrinkResources = true"))
        assertTrue("Kotlin compiler must treat all warnings as errors", gradleContent.contains("allWarningsAsErrors.set(true)"))

        val proguardFile = File(appRoot, "proguard-rules.pro")
        assertTrue("app/proguard-rules.pro must exist", proguardFile.exists())
        val proguardContent = proguardFile.readText()
        assertTrue(
            "proguard-rules.pro must preserve FirestoreManager data models",
            proguardContent.contains("FirestoreManager\$**")
        )
    }

    @Test
    fun testCredentialManagerAndOverlayApiGuardsPresent() {
        val appRoot = resolveAppRoot()
        val authViewModel = File(appRoot, "src/main/java/com/example/myapplication/AuthViewModel.kt").readText()
        assertTrue(
            "AuthViewModel must parse GoogleIdTokenCredential via GoogleIdTokenCredential.createFrom",
            authViewModel.contains("GoogleIdTokenCredential.createFrom")
        )
        assertTrue(
            "AuthViewModel must explicitly handle NoCredentialException",
            authViewModel.contains("NoCredentialException")
        )

        val appMonitor = File(appRoot, "src/main/java/com/example/myapplication/AppMonitorService.kt").readText()
        assertTrue(
            "AppMonitorService must guard TYPE_APPLICATION_OVERLAY with SDK_INT >= Build.VERSION_CODES.O",
            appMonitor.contains("Build.VERSION.SDK_INT >= Build.VERSION_CODES.O") &&
                appMonitor.contains("TYPE_APPLICATION_OVERLAY")
        )
    }

    @Test
    fun testUiArchitectureAvoidsNestedScaffoldsAndCrampedFilterChips() {
        val appRoot = resolveAppRoot()
        val mainActivity = File(appRoot, "src/main/java/com/example/myapplication/MainActivity.kt").readText()
        assertFalse(
            "MainActivity must not wrap screen routes in an outer Scaffold (prevents nested Scaffolds)",
            mainActivity.contains("Scaffold(")
        )

        val sharedComponents = File(appRoot, "src/main/java/com/example/myapplication/ui/components/GuardianUiComponents.kt")
        assertTrue("GuardianUiComponents.kt must exist", sharedComponents.exists())
        val sharedContent = sharedComponents.readText()
        listOf(
            "fun GuardianCard(",
            "fun SegmentedTabBar(",
            "fun <T> OptionPillRow(",
            "fun EqualHeightMetricRow(",
            "fun CompactActionButton(",
            "fun CompactOutlinedButton("
        ).forEach { expectedSymbol ->
            assertTrue("GuardianUiComponents.kt must define $expectedSymbol", sharedContent.contains(expectedSymbol))
        }

        val uiFiles = listOf(
            "OverviewTab.kt",
            "RulesTab.kt",
            "SafetyTab.kt",
            "SurveillanceTab.kt",
            "AnalyticsTab.kt",
            "SafeZoneManagerCard.kt",
            "ChildSetupScreen.kt"
        )
        for (fileName in uiFiles) {
            val content = File(appRoot, "src/main/java/com/example/myapplication/$fileName").readText()
            assertFalse(
                "$fileName should use OptionPillRow / custom pills instead of cramped Material FilterChip",
                content.contains("FilterChip(")
            )
        }
    }
}
