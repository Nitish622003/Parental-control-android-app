package com.example.myapplication.security

import com.example.myapplication.SecurityUtils
import org.junit.Assert.*
import org.junit.Test

/**
 * Security test suite validating defense against:
 * 1. NoSQL/Firestore document ID path traversal
 * 2. CSV Formula / DDE Injection in export reports
 */
class InjectionSecurityTest {

    // =========================================================================
    // 1. FIRESTORE / NOSQL PATH TRAVERSAL INJECTION TESTS
    // =========================================================================

    @Test
    fun testDocIdSanitization_StripsDirectoryTraversalSequences() {
        val maliciousInputs = listOf(
            "../../etc/passwd",
            "..\\..\\system32",
            "family/subcollection/doc",
            "../other_family_email@gmail.com",
            "/absolute/root/path"
        )

        maliciousInputs.forEach { input ->
            val sanitized = SecurityUtils.sanitizeDocId(input)
            assertFalse("Sanitized ID must not contain forward slashes: $sanitized", sanitized.contains("/"))
            assertFalse("Sanitized ID must not contain backslashes: $sanitized", sanitized.contains("\\"))
            assertFalse("Sanitized ID must not contain directory traversal '..': $sanitized", sanitized.contains(".."))
            assertTrue("Sanitized ID must not be blank", sanitized.isNotBlank())
        }
    }

    @Test
    fun testDocIdSanitization_HandlesValidEmailsCorrectly() {
        val email = "parent.guardian@example.com"
        val sanitized = SecurityUtils.sanitizeDocId(email)

        assertEquals("parent_guardian@example_com", sanitized)
        assertFalse(sanitized.contains("."))
        assertFalse(sanitized.contains("/"))
    }

    @Test
    fun testDocIdSanitization_HandlesBlankOrSpecialCharacterPayloads() {
        assertEquals("default_device", SecurityUtils.sanitizeDocId(""))
        assertEquals("default_device", SecurityUtils.sanitizeDocId("   "))
        assertEquals("default_device", SecurityUtils.sanitizeDocId("!#$%^&*()"))
    }

    // =========================================================================
    // 2. CSV FORMULA & DDE INJECTION DEFENSE TESTS
    // =========================================================================

    @Test
    fun testCsvSanitization_NeutralizesFormulaExecutionPrefixes() {
        val dangerousPayloads = listOf(
            "=cmd|' /C calc'!A0",
            "+1+1",
            "-2+3",
            "@SUM(1,2)",
            "\t=1+1",
            "\r-cmd"
        )

        dangerousPayloads.forEach { payload ->
            val sanitized = SecurityUtils.sanitizeCsvCell(payload)
            // Cell must be wrapped in quotes and prefixed with apostrophe to force text interpretation
            assertTrue(
                "Cell starting with formula symbol must be escaped with single quote: $sanitized",
                sanitized.startsWith("\"'")
            )
            assertTrue(
                "Cell must be enclosed in quotes: $sanitized",
                sanitized.startsWith("\"") && sanitized.endsWith("\"")
            )
        }
    }

    @Test
    fun testCsvSanitization_EscapesEmbeddedDoubleQuotes() {
        val input = "NormalApp \"with dangerous quotes\""
        val sanitized = SecurityUtils.sanitizeCsvCell(input)

        assertEquals("\"NormalApp \"\"with dangerous quotes\"\"\"", sanitized)
    }

    @Test
    fun testCsvSanitization_LeavesSafeStringsUnmodifiedApartFromQuotes() {
        val safeApp = "com.google.android.youtube"
        val sanitized = SecurityUtils.sanitizeCsvCell(safeApp)

        assertEquals("\"com.google.android.youtube\"", sanitized)
    }
}
