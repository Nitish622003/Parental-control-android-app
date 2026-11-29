package com.example.myapplication

import java.net.URI
import java.util.Locale

/**
 * Microservice: WebCategoryFilterEngine
 *
 * Zero-cost, high-performance on-device domain and keyword categorization engine.
 * Eliminates the need for expensive external AI/LLM API calls by evaluating domains,
 * subdomains, and search query parameters against curated Bloom-like hash sets and patterns.
 */
object WebCategoryFilterEngine {

    enum class Category {
        ADULT,
        AGE_18_PLUS,
        GAMBLING,
        SOCIAL_MEDIA,
        GAMING,
        SAFE
    }

    data class FilterResult(
        val isBlocked: Boolean,
        val category: Category,
        val matchedRule: String
    )

    // Curated high-risk adult domains & keywords
    private val ADULT_DOMAINS = hashSetOf(
        "pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com", "redtube.com",
        "youporn.com", "chaturbate.com", "onlyfans.com", "stripchat.com", "livejasmin.com",
        "cam4.com", "bonga.cams", "erome.com", "spankbang.com", "beeg.com", "rule34.xxx"
    )

    private val ADULT_KEYWORDS = listOf(
        "porn", "xxx", "nude", "naked", "sex", "erotic", "nsfw", "stripclub", "boobs", "hentai"
    )

    // Non-NSFW 18+ age-restricted domains (alcohol, vaping/tobacco/cannabis, weapons, 18+ dating/chat, gore)
    private val AGE_18_PLUS_DOMAINS = hashSetOf(
        // Alcohol & liquor delivery
        "drizly.com", "totalwine.com", "reservebar.com", "wine.com", "flaviar.com",
        // Vaping, tobacco & cannabis
        "juul.com", "vuse.com", "elementvape.com", "vaporesso.com", "cigarsinternational.com",
        "leafly.com", "weedmaps.com", "eaze.com",
        // Firearms & weapons commerce
        "budsgunshop.com", "palmettostatearmory.com", "brownells.com", "midwayusa.com",
        // 18+ dating & unmoderated stranger chat
        "tinder.com", "bumble.com", "hinge.co", "okcupid.com", "ashleymadison.com",
        "badoo.com", "grindr.com", "omegle.com", "chatroulette.com",
        // Extreme shock / gore
        "kaotic.com", "crazyshit.com", "documentingreality.com"
    )

    private val AGE_18_PLUS_KEYWORDS = listOf(
        "vape", "e-cigarette", "nicotine", "liquor", "whiskey", "vodka",
        "cannabis", "dispensary", "marijuana", "thc", "hookah",
        "firearms", "ammunition", "gunshop", "buy-guns",
        "18+chat", "adult-dating", "must-be-18", "over-18-only", "gore-video"
    )

    // Curated gambling & betting domains
    private val GAMBLING_DOMAINS = hashSetOf(
        "bet365.com", "stake.com", "1xbet.com", "pokerstars.com", "draftkings.com",
        "fanduel.com", "betway.com", "bwin.com", "williamhill.com", "888casino.com",
        "roobet.com", "betfair.com", "betonline.ag", "casumo.com"
    )

    private val GAMBLING_KEYWORDS = listOf(
        "casino", "betting", "gamble", "slotmachine", "roulette", "poker", "jackpot"
    )

    // Curated web social media domains
    private val SOCIAL_MEDIA_DOMAINS = hashSetOf(
        "instagram.com", "tiktok.com", "snapchat.com", "twitter.com", "x.com",
        "facebook.com", "reddit.com", "threads.net", "pinterest.com", "tumblr.com"
    )

    // Curated distracting web gaming domains
    private val GAMING_DOMAINS = hashSetOf(
        "roblox.com", "crazygames.com", "poki.com", "krunker.io", "agar.io",
        "slither.io", "miniclip.com", "armorgames.com", "newgrounds.com", "twitch.tv"
    )

    fun evaluateUrl(
        url: String,
        blockAdult: Boolean = true,
        blockGambling: Boolean = true,
        blockSocialMedia: Boolean = false,
        blockGaming: Boolean = false,
        blockAge18Plus: Boolean = true
    ): FilterResult {
        if (url.isBlank()) return FilterResult(false, Category.SAFE, "")

        val cleanUrl = url.trim().lowercase(Locale.ROOT)
        val host = extractHost(cleanUrl)

        // 1. Check Adult & Explicit Category
        if (blockAdult) {
            if (matchesDomainList(host, ADULT_DOMAINS)) {
                return FilterResult(true, Category.ADULT, host)
            }
            val matchedKw = ADULT_KEYWORDS.find { cleanUrl.contains(it) }
            if (matchedKw != null) {
                return FilterResult(true, Category.ADULT, "Keyword: $matchedKw")
            }
        }

        // 2. Check Non-NSFW 18+ Age-Restricted Category
        if (blockAge18Plus) {
            if (matchesDomainList(host, AGE_18_PLUS_DOMAINS)) {
                return FilterResult(true, Category.AGE_18_PLUS, host)
            }
            val matched18Kw = AGE_18_PLUS_KEYWORDS.find { cleanUrl.contains(it) }
            if (matched18Kw != null) {
                return FilterResult(true, Category.AGE_18_PLUS, "18+ Keyword: $matched18Kw")
            }
        }

        // 3. Check Gambling Category
        if (blockGambling) {
            if (matchesDomainList(host, GAMBLING_DOMAINS)) {
                return FilterResult(true, Category.GAMBLING, host)
            }
            val matchedKw = GAMBLING_KEYWORDS.find { cleanUrl.contains(it) }
            if (matchedKw != null) {
                return FilterResult(true, Category.GAMBLING, "Keyword: $matchedKw")
            }
        }

        // 4. Check Social Media Category
        if (blockSocialMedia && matchesDomainList(host, SOCIAL_MEDIA_DOMAINS)) {
            return FilterResult(true, Category.SOCIAL_MEDIA, host)
        }

        // 5. Check Web Gaming Category
        if (blockGaming && matchesDomainList(host, GAMING_DOMAINS)) {
            return FilterResult(true, Category.GAMING, host)
        }

        return FilterResult(false, Category.SAFE, "")
    }

    private fun extractHost(url: String): String {
        val withoutScheme = url
            .removePrefix("https://")
            .removePrefix("http://")
        return try {
            val formatted = "https://$withoutScheme"
            val uri = URI(formatted)
            val host = uri.host ?: fallbackExtractHost(withoutScheme)
            if (host.startsWith("www.")) host.substring(4) else host
        } catch (_: Exception) {
            fallbackExtractHost(withoutScheme)
        }
    }

    private fun fallbackExtractHost(withoutScheme: String): String {
        val hostPort = withoutScheme
            .substringBefore("/")
            .substringBefore("?")
            .substringBefore("#")
            .substringBefore(":")
            .trim()
        return if (hostPort.startsWith("www.")) hostPort.substring(4) else hostPort
    }

    private fun matchesDomainList(host: String, domainSet: Set<String>): Boolean {
        if (domainSet.contains(host)) return true
        return domainSet.any { host.endsWith(".$it") }
    }
}
