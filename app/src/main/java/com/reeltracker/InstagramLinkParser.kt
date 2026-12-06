package com.reeltracker

import java.net.URI

/**
 * Parses only public Instagram post/Reel permalinks shared by the user.
 * This does not fetch media or access an Instagram session.
 */
object InstagramLinkParser {
    private val urlPattern = Regex("https?://[^\\s<>\\\"']+", RegexOption.IGNORE_CASE)
    private val shortcodePattern = Regex("^[A-Za-z0-9_-]{1,64}$")

    fun extractFromText(text: String): String? =
        urlPattern.findAll(text).firstNotNullOfOrNull { normalize(it.value) }

    fun normalize(candidate: String): String? {
        val cleaned = candidate.trim().trimEnd('.', ',', ';', ':', '!', '?', ')', ']', '}')
        val uri = runCatching { URI(cleaned) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "http" && scheme != "https") return null

        val host = uri.host?.lowercase() ?: return null
        if (host != "instagram.com" && host != "www.instagram.com") return null

        val segments = uri.path.orEmpty().split('/').filter { it.isNotBlank() }
        if (segments.size != 2) return null
        val kind = segments[0].lowercase()
        if (kind !in setOf("reel", "reels", "p")) return null
        val shortcode = segments[1]
        if (!shortcodePattern.matches(shortcode)) return null

        return "https://www.instagram.com/$kind/$shortcode/"
    }
}
