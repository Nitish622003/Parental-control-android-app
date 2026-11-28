package com.example.myapplication.security

import com.example.myapplication.SecurityUtils
import org.junit.Assert.*
import org.junit.Test

/**
 * Advanced security test suite verifying:
 * 1. Constant-time PIN verification (side-channel timing attack immunity)
 * 2. Anti-brute-force rate limiting and exponential lockout
 * 3. Sensitive PII masking (telephony numbers, GPS telemetry)
 * 4. Anti-tamper package guards (package installers, OEM settings)
 */
class AdvancedSecurityTest {

    // =========================================================================
    // 1. TIMING ATTACK RESISTANCE (CONSTANT-TIME COMPARISON)
    // =========================================================================

    @Test
    fun testConstantTimeComparison_VerifiesCorrectly() {
        val pin = "7412"
        val salt = "constant_time_salt_123"
        val hash = SecurityUtils.hashPinWithSalt(pin, salt)

        // Must succeed with constant-time equality
        assertTrue(
            "Constant-time verification must validate correct PIN",
            SecurityUtils.verifyPinWithSalt(pin, hash, salt)
        )
        assertFalse(
            "Constant-time verification must reject incorrect PIN",
            SecurityUtils.verifyPinWithSalt("7413", hash, salt)
        )
    }

    // =========================================================================
    // 2. BRUTE-FORCE RATE LIMITING & LOCKOUT
    // =========================================================================

    @Test
    fun testBruteForceLockout_CalculatesLockoutDurationAccurately() {
        assertEquals("Negative attempts should be safe (0s)", 0L, SecurityUtils.calculateLockoutMillis(-3))
        assertEquals("Attempts < 5 should have 0s lockout", 0L, SecurityUtils.calculateLockoutMillis(0))
        assertEquals("Attempts < 5 should have 0s lockout", 0L, SecurityUtils.calculateLockoutMillis(4))
        assertEquals("5 failed attempts should trigger 30s lockout", 30_000L, SecurityUtils.calculateLockoutMillis(5))
        assertEquals("8 failed attempts should trigger 120s lockout", 120_000L, SecurityUtils.calculateLockoutMillis(8))
        assertEquals("10+ failed attempts should trigger 300s (5min) lockout", 300_000L, SecurityUtils.calculateLockoutMillis(10))
        assertEquals("15 failed attempts should remain capped at 300s lockout", 300_000L, SecurityUtils.calculateLockoutMillis(15))
    }

    // =========================================================================
    // 3. SENSITIVE PII MASKING
    // =========================================================================

    @Test
    fun testPiiMasking_MasksPhoneNumbersProperly() {
        val phone = "+19876543210"
        val masked = SecurityUtils.maskPhoneNumber(phone)

        assertFalse("Masked phone must not expose middle digits", masked.contains("6543"))
        assertTrue("Masked phone must preserve prefix and suffix for recognition", masked.startsWith("+198") && masked.endsWith("210"))
        assertTrue("Masked phone must contain asterisks", masked.contains("***"))
    }

    @Test
    fun testPiiMasking_HandlesShortOrMalformedNumbers() {
        val shortPhone = "911"
        val masked = SecurityUtils.maskPhoneNumber(shortPhone)
        assertEquals("***", masked)
    }

    // =========================================================================
    // 4. ANTI-TAMPER PACKAGE GUARD & BANKING IMMUNITY POLICY
    // =========================================================================

    @Test
    fun testGuardedPackages_IncludesKnownPackageInstallersAndSettings() {
        val guarded = SecurityUtils.TAMPER_GUARD_PACKAGES

        assertTrue("Must guard com.android.settings", guarded.contains("com.android.settings"))
        assertTrue("Must guard com.android.packageinstaller", guarded.contains("com.android.packageinstaller"))
        assertTrue("Must guard com.google.android.packageinstaller", guarded.contains("com.google.android.packageinstaller"))
        assertTrue("Must guard Samsung packageinstaller", guarded.contains("com.samsung.android.packageinstaller"))
        assertTrue("Must guard Xiaomi securitycenter", guarded.contains("com.miui.securitycenter"))
    }

    @Test
    fun testBankingAndUpiImmunity_StrictMatching() {
        // Explicit known wallets/banks
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.phonepe.app"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.google.android.apps.nbu.paisa.user"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("net.one97.paytm"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("in.org.npci.upiapp"))

        // Heuristic patterns
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.acme.bank.mobile"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.acme.upi.pay"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.acme.banking"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.acme.netbanking"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.vendor.paytm"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.vendor.phonepe"))
        assertTrue(SecurityUtils.isFinancialOrBankingApp("com.vendor.bhim"))

        // Non-banking apps must NOT be exempted
        assertFalse(SecurityUtils.isFinancialOrBankingApp(""))
        assertFalse(SecurityUtils.isFinancialOrBankingApp("   "))
        assertFalse(SecurityUtils.isFinancialOrBankingApp("com.instagram.android"))
        assertFalse(SecurityUtils.isFinancialOrBankingApp("com.google.android.youtube"))
    }
}
