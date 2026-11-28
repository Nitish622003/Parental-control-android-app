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
        assertFalse(
            "Rules must never allow global unauthenticated read/write across the entire database",
            rulesContent.contains(Regex("""match\s+/\{document=\*\*\}\s*\{\s*allow\s+read,\s*write:\s*if\s+true"""))
        )
    }

    @Test
    fun testFirestoreRules_EnforcesFamilyOwnerOnProtectedSubcollections() {
        assertTrue(
            "safe_zones writes must require isFamilyOwner(familyId)",
            rulesContent.contains(Regex("""match\s+/safe_zones/\{zoneId\}[\s\S]*?allow write:\s*if isFamilyOwner\(familyId\)"""))
        )
        assertTrue(
            "chores create/delete must require isFamilyOwner(familyId)",
            rulesContent.contains(Regex("""match\s+/chores/\{choreId\}[\s\S]*?allow create, delete:\s*if isFamilyOwner\(familyId\)"""))
        )
        assertTrue(
            "device_commands must be explicitly declared and restrict create/delete to isFamilyOwner(familyId)",
            rulesContent.contains(Regex("""match\s+/device_commands/\{commandId\}[\s\S]*?allow create, delete:\s*if isFamilyOwner\(familyId\)"""))
        )
        assertTrue(
            "Wildcard subcollection fallback must require isFamilyOwner(familyId)",
            rulesContent.contains(Regex("""match\s+/\{allSubcollections=\*\*\}\s*\{\s*allow read, write:\s*if isFamilyOwner\(familyId\);"""))
        )
    }
}
