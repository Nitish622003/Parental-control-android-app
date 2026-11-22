package com.example.myapplication

import org.junit.Assert.*
import org.junit.Test

class SubscriptionPricingAndPairingTest {

    @Test
    fun testTier1PricingForUnitedStates() {
        val pricing = SubscriptionPricingManager.getPricingForCountry("US")
        assertEquals(1, pricing.tier)
        assertEquals("USD", pricing.currencyCode)
        assertEquals("$4.99/month", pricing.formattedMonthly)
        assertEquals("$39.99/year", pricing.formattedAnnual)
        assertEquals(33, pricing.savingsPercent)
    }

    @Test
    fun testTier2PricingForSpainAndBrazil() {
        val esPricing = SubscriptionPricingManager.getPricingForCountry("ES")
        assertEquals(2, esPricing.tier)
        assertEquals("$2.99/month", esPricing.formattedMonthly)
        assertEquals("$24.99/year", esPricing.formattedAnnual)

        val brPricing = SubscriptionPricingManager.getPricingForCountry("BR")
        assertEquals(2, brPricing.tier)
        assertEquals("$2.99/month", brPricing.formattedMonthly)
        assertEquals("$24.99/year", brPricing.formattedAnnual)
    }

    @Test
    fun testTier3PricingForIndia() {
        val inPricing = SubscriptionPricingManager.getPricingForCountry("IN")
        assertEquals(3, inPricing.tier)
        assertEquals("INR", inPricing.currencyCode)
        assertEquals("₹", inPricing.currencySymbol)
        assertEquals("₹99/month", inPricing.formattedMonthly)
        assertEquals("₹799/year", inPricing.formattedAnnual)
        assertEquals(33, inPricing.savingsPercent)
    }

    @Test
    fun testTier3PricingForEmergingMarkets() {
        val idPricing = SubscriptionPricingManager.getPricingForCountry("ID")
        assertEquals(3, idPricing.tier)
        assertEquals("$1.29/month", idPricing.formattedMonthly)
        assertEquals("$9.99/year", idPricing.formattedAnnual)
    }

    @Test
    fun testCountryFlagEmojiGeneration() {
        val inFlag = CountryDetector.getFlagEmoji("IN")
        assertNotNull(inFlag)
        assertTrue(inFlag.isNotEmpty())

        val usFlag = CountryDetector.getFlagEmoji("US")
        assertNotNull(usFlag)
        assertTrue(usFlag.isNotEmpty())

        val invalidFlag = CountryDetector.getFlagEmoji("UNKNOWN")
        assertEquals("🌐", invalidFlag)
    }

    @Test
    fun testPairingCodeInfoExpirationLogic() {
        val now = System.currentTimeMillis()
        val activeCode = FirestoreManager.PairingCodeInfo(
            code = "849201",
            parentEmail = "parent@example.com",
            expiresAt = now + 60_000L,
            isClaimed = false
        )
        assertFalse(activeCode.isExpired())
        assertTrue(activeCode.remainingSeconds() > 0)

        val expiredCode = FirestoreManager.PairingCodeInfo(
            code = "123456",
            parentEmail = "parent@example.com",
            expiresAt = now - 1000L,
            isClaimed = false
        )
        assertTrue(expiredCode.isExpired())
        assertEquals(0L, expiredCode.remainingSeconds())
    }

    @Test
    fun testChildDeviceInfoWithCountryFields() {
        val device = FirestoreManager.ChildDeviceInfo(
            deviceId = "dev-12345",
            deviceName = "Alex's Tablet",
            countryCode = "IN",
            countryFlag = "🇮🇳",
            lastSeenTimestamp = System.currentTimeMillis()
        )
        assertEquals("IN", device.countryCode)
        assertEquals("🇮🇳", device.countryFlag)
        assertTrue(device.isOnline())
    }
}
