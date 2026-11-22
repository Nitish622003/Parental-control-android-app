package com.example.myapplication

import java.util.Locale

/**
 * Regional Purchasing Power Parity (PPP) Subscription Pricing Engine.
 * Dynamically adapts subscription pricing based on the subscriber's verified country.
 */
object SubscriptionPricingManager {

    data class RegionalPricing(
        val tier: Int,
        val currencyCode: String,
        val currencySymbol: String,
        val monthlyPrice: Double,
        val annualPrice: Double,
        val formattedMonthly: String,
        val formattedAnnual: String,
        val savingsPercent: Int,
        val tierLabel: String
    )

    private val TIER_1_COUNTRIES = setOf(
        "US", "CA", "GB", "AU", "DE", "FR", "JP", "NL", "SE", "CH", "SG", "AE", "QA", "SA", "NZ", "NO", "DK", "FI", "IE", "AT", "BE", "LU", "KR", "IL"
    )

    private val TIER_2_COUNTRIES = setOf(
        "ES", "IT", "PT", "PL", "TR", "MX", "BR", "CO", "CL", "AR", "ZA", "RO", "HU", "CZ", "GR", "MY", "TH", "PE", "CR", "UY"
    )

    private val TIER_3_COUNTRIES = setOf(
        "IN", "ID", "VN", "PH", "PK", "BD", "NG", "KE", "EG", "GH", "LK", "NP", "MA", "DZ", "UA"
    )

    fun getPricingForCountry(countryCode: String): RegionalPricing {
        val iso = countryCode.uppercase(Locale.ROOT)

        return when {
            iso == "IN" -> RegionalPricing(
                tier = 3,
                currencyCode = "INR",
                currencySymbol = "₹",
                monthlyPrice = 99.0,
                annualPrice = 799.0,
                formattedMonthly = "₹99/month",
                formattedAnnual = "₹799/year",
                savingsPercent = 33,
                tierLabel = "Regional Plan (India)"
            )
            TIER_3_COUNTRIES.contains(iso) -> RegionalPricing(
                tier = 3,
                currencyCode = "USD",
                currencySymbol = "$",
                monthlyPrice = 1.29,
                annualPrice = 9.99,
                formattedMonthly = "$1.29/month",
                formattedAnnual = "$9.99/year",
                savingsPercent = 35,
                tierLabel = "Emerging Economy Plan"
            )
            TIER_2_COUNTRIES.contains(iso) -> RegionalPricing(
                tier = 2,
                currencyCode = "USD",
                currencySymbol = "$",
                monthlyPrice = 2.99,
                annualPrice = 24.99,
                formattedMonthly = "$2.99/month",
                formattedAnnual = "$24.99/year",
                savingsPercent = 30,
                tierLabel = "Standard Regional Plan"
            )
            TIER_1_COUNTRIES.contains(iso) -> RegionalPricing(
                tier = 1,
                currencyCode = "USD",
                currencySymbol = "$",
                monthlyPrice = 4.99,
                annualPrice = 39.99,
                formattedMonthly = "$4.99/month",
                formattedAnnual = "$39.99/year",
                savingsPercent = 33,
                tierLabel = "Premium Tier Plan"
            )
            else -> RegionalPricing(
                tier = 2,
                currencyCode = "USD",
                currencySymbol = "$",
                monthlyPrice = 2.99,
                annualPrice = 24.99,
                formattedMonthly = "$2.99/month",
                formattedAnnual = "$24.99/year",
                savingsPercent = 30,
                tierLabel = "Standard Plan"
            )
        }
    }
}
