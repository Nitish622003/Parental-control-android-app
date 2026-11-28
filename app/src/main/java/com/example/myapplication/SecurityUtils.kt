package com.example.myapplication

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.spec.KeySpec
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Enterprise-grade security utilities for Parental Guard.
 * Protects against:
 * - NoSQL/Firestore document ID path traversal
 * - CSV formula & DDE injection
 * - PIN rainbow table attacks via salted PBKDF2/SHA-256 key stretching
 * - Side-channel timing attacks via constant-time verification
 * - Brute-force attacks via exponential lockout calculations
 * - PII logging exposure via data masking
 * - Anti-tampering against package installers and OEM settings
 */
object SecurityUtils {

    private val INJECTION_PREFIXES = charArrayOf('=', '+', '-', '@', '\t', '\r')

    /**
     * Set of system settings, package managers, and security centers guarded
     * on child companion devices to prevent unauthorized uninstallation or permission revoking.
     */
    val TAMPER_GUARD_PACKAGES: Set<String> = setOf(
        "com.android.settings",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.samsung.android.packageinstaller",
        "com.samsung.android.settings",
        "com.miui.securitycenter",
        "com.coloros.safecenter",
        "com.huawei.systemmanager"
    )

    /**
     * Financial, Banking, UPI, and Digital Wallet apps.
     * ZERO MONITORING IMMUNITY POLICY:
     * To comply with NPCI, Google Pay, PhonePe, Paytm, and RBI security guidelines,
     * Parental Guard strictly ignores and NEVER monitors, reads, captures, or overlays
     * any payment, banking, or financial applications.
     */
    val FINANCIAL_AND_BANKING_PACKAGES: Set<String> = setOf(
        // Indian UPI & Wallets
        "com.phonepe.app",
        "com.google.android.apps.nbu.paisa.user", // Google Pay
        "net.one97.paytm", // Paytm
        "in.org.npci.upiapp", // BHIM UPI
        "in.amazon.mShop.android.shopping", // Amazon Pay
        "com.whatsapp", // WhatsApp Pay
        "com.cred.android", // CRED
        "com.freecharge.android",
        "com.mobikwik_new",
        "com.sliceit",
        "com.jupiter.money",
        "com.fi.money",
        "money.groww",
        "com.zerodha.kite3",
        "com.angelbroking.speedpro",
        "com.upstox.pro",
        // Indian Major Banks
        "com.sbi.lotusintouch", // SBI YONO
        "com.sbi.SBIFreedomPlus", // Yono Lite
        "com.msf.kbank.mobile", // Kotak 811
        "com.hdfcbank.corebanking", // HDFC Bank Mobile
        "com.csam.icici.bank.imobile", // ICICI iMobile
        "com.axis.mobile", // Axis Mobile
        "com.bankofbaroda.mconnect", // Bob World
        "com.pnb.pnbone", // PNB ONE
        "com.canarabank.mobility", // Canara ai1
        "com.unionbank.ecommerce.mobile.android", // Union Bank
        "com.idbi.mpassbook",
        "com.indusind.indusmobile",
        "com.rblbank.mobank",
        "com.fedmobile",
        "com.yesbank",
        // Global / International Wallets & Banks
        "com.paypal.android.p2pmobile",
        "com.venmo",
        "com.squareup.cash",
        "com.revolut.revolut",
        "com.chase.sig.android",
        "com.infonow.bofa",
        "com.wf.wellsfargomobile",
        "com.citi.citimobile"
    )

    /**
     * Checks if a package belongs to a banking, payment, or financial institution.
     */
    fun isFinancialOrBankingApp(packageName: String): Boolean {
        if (packageName.isBlank()) return false
        val lower = packageName.lowercase()
        if (FINANCIAL_AND_BANKING_PACKAGES.contains(lower)) return true
        return lower.contains(".bank.") ||
               lower.contains(".upi.") ||
               lower.contains(".banking") ||
               lower.contains("netbanking") ||
               lower.endsWith(".paytm") ||
               lower.endsWith(".phonepe") ||
               lower.endsWith(".bhim")
    }

    /**
     * Sanitizes Firestore document IDs to prevent path traversal (e.g. "../../collection").
     * Replaces slashes, backslashes, periods, and path traversal sequences.
     */
    fun sanitizeDocId(rawId: String): String {
        if (rawId.isBlank()) return "default_device"
        var clean = rawId.trim().lowercase(java.util.Locale.ROOT)
            .replace("/", "_")
            .replace("\\", "_")
            .replace("..", "_")
            .replace(".", "_")

        // Retain only alphanumeric, underscore, hyphen, and @ characters
        clean = clean.filter { it.isLetterOrDigit() || it == '_' || it == '-' || it == '@' }
            .take(256)
        if (clean.isBlank()) return "default_device"
        if (clean.startsWith("__") && clean.endsWith("__")) {
            clean = "id_$clean".take(256)
        }
        return clean
    }

    /**
     * Neutralizes CSV Formula Injection (DDE) when generating activity reports.
     * Prevents arbitrary command execution in Excel/Sheets if a package or app name
     * begins with =, +, -, @, or whitespace control characters.
     */
    fun sanitizeCsvCell(raw: String): String {
        if (raw.isEmpty()) return "\"\""
        var text = raw.trim()
            .replace("\r", " ")
            .replace("\n", " ")

        // If the cell begins with dangerous formula invocation characters, prefix with single quote
        if (INJECTION_PREFIXES.any { text.startsWith(it) }) {
            text = "'$text"
        }

        // Escape internal double quotes per RFC 4180
        val escaped = text.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    /**
     * Hashes a 4-digit PIN using PBKDF2WithHmacSHA256 (falling back to Salted SHA-256 if unavailable).
     * Defeats brute-force rainbow table dictionaries of 10,000 PIN combinations.
     */
    fun hashPinWithSalt(pin: String, salt: String): String {
        require(pin.length == 4 && pin.all { it.isDigit() }) {
            "PIN must be exactly 4 numeric digits"
        }
        val saltBytes = salt.toByteArray(Charsets.UTF_8)
        return try {
            val spec: KeySpec = PBEKeySpec(pin.toCharArray(), saltBytes, 65536, 256)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val hash = factory.generateSecret(spec).encoded
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: NoSuchAlgorithmException) {
            // High-security fallback: Salted SHA-256 with 10,000 rounds
            var current = (salt + pin + salt).toByteArray(Charsets.UTF_8)
            val md = MessageDigest.getInstance("SHA-256")
            repeat(10000) {
                current = md.digest(current)
            }
            current.joinToString("") { "%02x".format(it) }
        }
    }

    /**
     * Verifies a candidate PIN against a stored salted hash using constant-time comparison
     * to eliminate side-channel timing attacks.
     */
    fun verifyPinWithSalt(candidatePin: String, storedHash: String, salt: String): Boolean {
        if (candidatePin.length != 4 || !candidatePin.all { it.isDigit() }) return false
        val computedHash = hashPinWithSalt(candidatePin, salt)
        val computedBytes = computedHash.toByteArray(Charsets.UTF_8)
        val storedBytes = storedHash.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(computedBytes, storedBytes)
    }

    /**
     * Calculates exponential rate-limiting lockout duration based on consecutive failed attempts.
     * < 5 attempts: 0s
     * 5 - 7 attempts: 30s
     * 8 - 9 attempts: 120s (2m)
     * >= 10 attempts: 300s (5m)
     */
    fun calculateLockoutMillis(failedAttempts: Int): Long {
        return when {
            failedAttempts < 5 -> 0L
            failedAttempts in 5..7 -> 30_000L
            failedAttempts in 8..9 -> 120_000L
            else -> 300_000L
        }
    }

    /**
     * Masks telephone numbers to protect PII from Logcat scraping.
     * e.g. "+19876543210" -> "+198***210"
     */
    fun maskPhoneNumber(rawNumber: String): String {
        val clean = rawNumber.trim()
        if (clean.length <= 4) return "***"
        val prefixLen = (clean.length / 3).coerceAtLeast(2).coerceAtMost(4)
        val suffixLen = (clean.length / 3).coerceAtLeast(2).coerceAtMost(4)
        if (prefixLen + suffixLen >= clean.length) return "${clean.take(2)}***${clean.takeLast(2)}"
        val prefix = clean.take(prefixLen)
        val suffix = clean.takeLast(suffixLen)
        return "$prefix***$suffix"
    }
}
