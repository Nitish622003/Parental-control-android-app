package com.example.myapplication

import android.content.Context
import android.os.Build
import android.telephony.TelephonyManager
import java.util.Locale
import java.util.TimeZone

/**
 * Robust Anti-Fraud Country Detection Engine.
 *
 * Anti-VPN Strategy:
 * 1. Primary: TelephonyManager.simCountryIso (Hardware SIM card ISO - unaffected by VPN tunnels).
 * 2. Secondary: TelephonyManager.networkCountryIso (Cellular network tower registration).
 * 3. Fallback: Device Locale Country (configuration locales).
 * 4. Fallback: System Default Timezone mapping.
 */
object CountryDetector {

    data class CountryInfo(
        val countryCode: String,
        val countryName: String,
        val flagEmoji: String,
        val detectionSource: String
    )

    fun detectCountry(context: Context): CountryInfo {
        var iso = ""
        var source = "DEFAULT"

        // 1. Hardware SIM ISO (Strongest anti-VPN anchor)
        try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val simIso = telephonyManager?.simCountryIso
            if (!simIso.isNullOrBlank()) {
                iso = simIso.trim().uppercase(Locale.ROOT)
                source = "SIM_HARDWARE"
            }
        } catch (_: Exception) { }

        // 2. Cellular Network Tower ISO
        if (iso.isBlank()) {
            try {
                val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
                val netIso = telephonyManager?.networkCountryIso
                if (!netIso.isNullOrBlank()) {
                    iso = netIso.trim().uppercase(Locale.ROOT)
                    source = "NETWORK_CELLULAR"
                }
            } catch (_: Exception) { }
        }

        // 3. System Configuration Locale
        if (iso.isBlank()) {
            try {
                val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    context.resources.configuration.locales.get(0)
                } else {
                    @Suppress("DEPRECATION")
                    context.resources.configuration.locale
                }
                val localeIso = locale?.country
                if (!localeIso.isNullOrBlank()) {
                    iso = localeIso.trim().uppercase(Locale.ROOT)
                    source = "SYSTEM_LOCALE"
                }
            } catch (_: Exception) { }
        }

        // 4. Default TimeZone mapping fallback
        if (iso.isBlank()) {
            val tzId = TimeZone.getDefault().id
            iso = mapTimezoneToCountry(tzId)
            source = "TIMEZONE_FALLBACK"
        }

        if (iso.isBlank() || iso.length != 2) {
            iso = "US"
            source = "DEFAULT"
        }

        val flag = getFlagEmoji(iso)
        val displayName = getCountryDisplayName(iso)

        return CountryInfo(
            countryCode = iso,
            countryName = displayName,
            flagEmoji = flag,
            detectionSource = source
        )
    }

    fun getFlagEmoji(countryCode: String): String {
        if (countryCode.length != 2) return "🌐"
        val upper = countryCode.uppercase(Locale.ROOT)
        val firstChar = Character.codePointAt(upper, 0) - 0x41 + 0x1F1E6
        val secondChar = Character.codePointAt(upper, 1) - 0x41 + 0x1F1E6
        return if (Character.isValidCodePoint(firstChar) && Character.isValidCodePoint(secondChar)) {
            String(Character.toChars(firstChar)) + String(Character.toChars(secondChar))
        } else {
            "🌐"
        }
    }

    fun getCountryDisplayName(countryCode: String): String {
        return try {
            val loc = Locale("", countryCode)
            val name = loc.getDisplayCountry(Locale.getDefault())
            if (name.isNotBlank()) name else countryCode
        } catch (_: Exception) {
            countryCode
        }
    }

    private fun mapTimezoneToCountry(timezoneId: String): String {
        return when {
            timezoneId.startsWith("Asia/Kolkata") || timezoneId.startsWith("Asia/Calcutta") -> "IN"
            timezoneId.startsWith("America/New_York") || timezoneId.startsWith("America/Chicago") ||
            timezoneId.startsWith("America/Los_Angeles") || timezoneId.startsWith("America/Denver") -> "US"
            timezoneId.startsWith("Europe/London") -> "GB"
            timezoneId.startsWith("Europe/Paris") -> "FR"
            timezoneId.startsWith("Europe/Berlin") -> "DE"
            timezoneId.startsWith("Europe/Madrid") -> "ES"
            timezoneId.startsWith("Europe/Rome") -> "IT"
            timezoneId.startsWith("Europe/Moscow") -> "RU"
            timezoneId.startsWith("Europe/Istanbul") || timezoneId.startsWith("Asia/Istanbul") -> "TR"
            timezoneId.startsWith("America/Sao_Paulo") -> "BR"
            timezoneId.startsWith("Asia/Jakarta") -> "ID"
            timezoneId.startsWith("Asia/Tokyo") -> "JP"
            timezoneId.startsWith("Australia/") -> "AU"
            timezoneId.startsWith("America/Toronto") || timezoneId.startsWith("America/Vancouver") -> "CA"
            else -> "US"
        }
    }
}
