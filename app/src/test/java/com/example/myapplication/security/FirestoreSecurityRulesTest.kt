package com.example.myapplication.security

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

/**
 * Validates the presence and integrity of firestore.rules to ensure
 * multi-tenant database isolation and prevent cross-account data leaks.
 */
class FirestoreSecurityRulesTest {

    private lateinit var rulesContent: String

    @Before
    fun setUp() {
        val rulesFile = File("../firestore.rules").takeIf { it.exists() }
            ?: File("firestore.rules").takeIf { it.exists() }
            ?: File("../../firestore.rules").takeIf { it.exists() }

        assertNotNull("firestore.rules must exist in project directory", rulesFile)
        rulesContent = rulesFile!!.readText()
    }

    @Test
    fun testFirestoreRules_UsesModernVersion2() {
        assertTrue("Rules must declare rules_version = '2'", rulesContent.contains("rules_version = '2'"))
    }

    @Test
    fun testFirestoreRules_EnforcesAuthentication() {
        assertTrue(
            "Rules must verify request.auth != null",
            rulesContent.contains("request.auth != null")
        )
    }

    @Test
    fun testFirestoreRules_RestrictsFamilyRulesToOwner() {
        assertTrue(
            "Rules must scope access to family_rules",
            rulesContent.contains("match /family_rules/{familyId}")
        )
        assertTrue(
            "Rules must check owner email match",
            rulesContent.contains("request.auth.token.email")
        )
    }

    @Test
    fun testFirestoreRules_HasDefaultDenyAll() {
        assertTrue(
            "Rules must have a catch-all deny rule",
            rulesContent.contains("allow read, write: if false;")
        )
    }
}
