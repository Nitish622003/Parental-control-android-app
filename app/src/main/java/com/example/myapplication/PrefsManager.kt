package com.example.myapplication

import android.content.Context
import java.security.MessageDigest

object PrefsManager {
    private const val PREFS_NAME = "ParentalControlPrefs"
    private const val KEY_FAMILY_ID = "family_id"
    private const val KEY_PARENT_PIN_HASH = "parent_pin_hash"

    fun saveFamilyId(context: Context, familyId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_FAMILY_ID, familyId).apply()
    }

    fun getFamilyId(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_FAMILY_ID, null)
    }

    fun saveParentPin(context: Context, pin: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hashedPin = hashPin(pin)
        prefs.edit().putString(KEY_PARENT_PIN_HASH, hashedPin).apply()
    }

    fun verifyParentPin(context: Context, enteredPin: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedHash = prefs.getString(KEY_PARENT_PIN_HASH, null) ?: return false
        return storedHash == hashPin(enteredPin)
    }

    fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun saveThemeMode(context: Context, mode: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("theme_mode", mode).apply()
    }

    fun getThemeMode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM"
    }
}