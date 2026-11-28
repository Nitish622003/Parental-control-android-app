package com.example.myapplication.security

import com.example.myapplication.SecurityUtils
import org.junit.Assert.*
import org.junit.Test

/**
 * Security test suite validating:
 * 1. PIN salted key stretching (PBKDF2/Salt)
 * 2. Resistance to rainbow tables
 * 3. Exact 4-digit PIN validation
 */
class CryptoAndStorageSecurityTest {

    @Test
    fun testPinHashing_DifferentSaltsProduceDifferentHashes() {
        val pin = "1234"
        val salt1 = "device_alpha_uuid_1"
        val salt2 = "device_beta_uuid_2"

        val hash1 = SecurityUtils.hashPinWithSalt(pin, salt1)
        val hash2 = SecurityUtils.hashPinWithSalt(pin, salt2)

        assertNotEquals("Different salts must produce distinct hashes to prevent rainbow table attacks", hash1, hash2)
        assertTrue("Hash must not be empty", hash1.isNotEmpty())
    }

    @Test
    fun testPinVerification_SucceedsForCorrectPin() {
        val pin = "5829"
        val salt = "test_salt_secure_99"

        val storedHash = SecurityUtils.hashPinWithSalt(pin, salt)
        val isVerified = SecurityUtils.verifyPinWithSalt(pin, storedHash, salt)

        assertTrue("Verification must succeed for correct PIN and salt", isVerified)
    }

    @Test
    fun testPinVerification_FailsForIncorrectPin() {
        val correctPin = "5829"
        val wrongPin = "5820"
        val salt = "test_salt_secure_99"

        val storedHash = SecurityUtils.hashPinWithSalt(correctPin, salt)
        val isVerified = SecurityUtils.verifyPinWithSalt(wrongPin, storedHash, salt)

        assertFalse("Verification must fail for wrong PIN", isVerified)
    }

    @Test
    fun testPinValidation_RejectsNonFourDigitPin() {
        val salt = "test_salt"
        val invalidPins = listOf("", "123", "12345", "abcd", "12a4", " 123")

        invalidPins.forEach { invalid ->
            try {
                SecurityUtils.hashPinWithSalt(invalid, salt)
                fail("Expected IllegalArgumentException for invalid PIN: '$invalid'")
            } catch (e: IllegalArgumentException) {
                // Expected behavior
            }
            assertFalse(
                "verifyPinWithSalt must safely return false for invalid PIN '$invalid'",
                SecurityUtils.verifyPinWithSalt(invalid, "0".repeat(64), salt)
            )
        }
    }

    @Test
    fun testPinHashing_Produces64CharLowercaseHex() {
        val hash = SecurityUtils.hashPinWithSalt("4920", "salt-hex-check")
        assertEquals(64, hash.length)
        assertTrue(hash.all { it in '0'..'9' || it in 'a'..'f' })
    }
}
