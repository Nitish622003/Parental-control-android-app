package com.example.myapplication

import android.content.Context
import androidx.core.content.edit
import java.security.MessageDigest
import java.util.UUID

object PrefsManager {
    private const val PREFS_NAME = "ParentalControlPrefs"
    private const val KEY_FAMILY_ID = "family_id"
    private const val KEY_PARENT_PIN_HASH = "parent_pin_hash"
    private const val KEY_DEVICE_SALT = "device_security_salt"
    private const val KEY_FAILED_ATTEMPTS = "pin_failed_attempts"
    private const val KEY_LOCKOUT_UNTIL = "pin_lockout_until"
    private const val KEY_DEVICE_ID = "companion_device_id"
    private const val KEY_DEVICE_NICKNAME = "companion_device_nickname"
    private const val KEY_NOTIFICATION_ASKED = "notification_permission_asked"

    fun saveFamilyId(context: Context, familyId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_FAMILY_ID, familyId) }
    }

    fun getFamilyId(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_FAMILY_ID, null)
    }

    private fun getOrCreateDeviceSalt(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var salt = prefs.getString(KEY_DEVICE_SALT, null)
        if (salt == null) {
            salt = UUID.randomUUID().toString()
            prefs.edit { putString(KEY_DEVICE_SALT, salt) }
        }
        return salt
    }

    fun saveParentPin(context: Context, pin: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val salt = getOrCreateDeviceSalt(context)
        val hashedPin = SecurityUtils.hashPinWithSalt(pin, salt)
        prefs.edit {
            putString(KEY_PARENT_PIN_HASH, hashedPin)
            putInt(KEY_FAILED_ATTEMPTS, 0)
            putLong(KEY_LOCKOUT_UNTIL, 0L)
        }
    }

    fun isParentPinSet(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_PARENT_PIN_HASH, null)?.isNotBlank() == true
    }

    /**
     * Returns remaining lockout seconds if the user is currently locked out due to
     * excessive failed PIN attempts, or 0 if active attempts are permitted.
     */
    fun getRemainingLockoutSeconds(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lockoutUntil = prefs.getLong(KEY_LOCKOUT_UNTIL, 0L)
        val now = System.currentTimeMillis()
        return if (lockoutUntil > now) (lockoutUntil - now) / 1000L else 0L
    }

    fun verifyParentPin(context: Context, enteredPin: String): Boolean {
        if (getRemainingLockoutSeconds(context) > 0L) {
            return false // Locked out due to brute-force throttling
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedHash = prefs.getString(KEY_PARENT_PIN_HASH, null) ?: return false
        val salt = getOrCreateDeviceSalt(context)

        // 1. Primary check: Constant-time PBKDF2/Salted verification
        val isVerified = SecurityUtils.verifyPinWithSalt(enteredPin, storedHash, salt)
        if (isVerified) {
            resetFailedAttempts(prefs)
            return true
        }

        // 2. Backward compatibility: Legacy unsalted SHA-256 fallback with auto-migration
        val legacyHash = legacyHashPin(enteredPin)
        if (storedHash == legacyHash) {
            // Seamlessly migrate to salted hash
            saveParentPin(context, enteredPin)
            resetFailedAttempts(prefs)
            return true
        }

        // Verification failed: Record failed attempt and apply exponential lockout if threshold reached
        recordFailedAttempt(prefs)
        return false
    }

    private fun resetFailedAttempts(prefs: android.content.SharedPreferences) {
        prefs.edit {
            putInt(KEY_FAILED_ATTEMPTS, 0)
            putLong(KEY_LOCKOUT_UNTIL, 0L)
        }
    }

    private fun recordFailedAttempt(prefs: android.content.SharedPreferences) {
        val currentFailed = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
        val lockoutMillis = SecurityUtils.calculateLockoutMillis(currentFailed)
        val lockoutUntil = if (lockoutMillis > 0L) System.currentTimeMillis() + lockoutMillis else 0L

        prefs.edit {
            putInt(KEY_FAILED_ATTEMPTS, currentFailed)
            putLong(KEY_LOCKOUT_UNTIL, lockoutUntil)
        }
    }

    fun hashPin(pin: String): String {
        return legacyHashPin(pin)
    }

    private fun legacyHashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun saveThemeMode(context: Context, mode: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString("theme_mode", mode) }
    }

    fun getThemeMode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM"
    }

    fun saveParticleFps(context: Context, fps: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putInt("particle_fps", fps) }
    }

    fun getParticleFps(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt("particle_fps", 30)
    }

    fun getOrCreateDeviceId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var id = prefs.getString(KEY_DEVICE_ID, null)
        if (id == null) {
            id = "dev_" + UUID.randomUUID().toString().replace("-", "").take(16)
            prefs.edit { putString(KEY_DEVICE_ID, id) }
        }
        return id
    }

    fun saveDeviceNickname(context: Context, name: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_DEVICE_NICKNAME, name) }
    }

    fun getDeviceNickname(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_DEVICE_NICKNAME, null)
    }

    fun hasAskedNotificationPermission(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_NOTIFICATION_ASKED, false)
    }

    fun setNotificationPermissionAsked(context: Context, asked: Boolean = true) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(KEY_NOTIFICATION_ASKED, asked) }
    }

    fun saveBullyingSensitivity(context: Context, sensitivity: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString("bullying_sensitivity", sensitivity) }
    }

    fun getBullyingSensitivity(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("bullying_sensitivity", "BALANCED") ?: "BALANCED"
    }

    fun saveParentPairingCode(context: Context, email: String, code: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString("parent_pairing_code_${email.trim().lowercase()}", code) }
    }

    fun getParentPairingCode(context: Context, email: String): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("parent_pairing_code_${email.trim().lowercase()}", null)
    }

    fun hasSentPreAlertToday(context: Context, tierKey: String, dateKey: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("pre_alert_$tierKey", null) == dateKey
    }

    fun markPreAlertSentToday(context: Context, tierKey: String, dateKey: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString("pre_alert_$tierKey", dateKey) }
    }
}
