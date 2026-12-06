package com.reeltracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InstagramLinkParserTest {
    @Test
    fun normalizesReelAndRemovesTrackingParameters() {
        assertEquals(
            "https://www.instagram.com/reel/ABC_123/",
            InstagramLinkParser.normalize("https://www.instagram.com/reel/ABC_123/?igsh=tracking")
        )
    }

    @Test
    fun acceptsPostAndReelsPathVariants() {
        assertEquals(
            "https://www.instagram.com/p/Abc-9/",
            InstagramLinkParser.normalize("http://instagram.com/p/Abc-9")
        )
        assertEquals(
            "https://www.instagram.com/reels/Abc-9/",
            InstagramLinkParser.normalize("https://www.instagram.com/reels/Abc-9/")
        )
    }

    @Test
    fun extractsInstagramLinkFromShareTextAndStripsPunctuation() {
        assertEquals(
            "https://www.instagram.com/reel/XYZ_1/",
            InstagramLinkParser.extractFromText("Şuna bak: https://www.instagram.com/reel/XYZ_1/?x=1).")
        )
    }

    @Test
    fun rejectsOtherHostsAndUnsupportedPaths() {
        assertNull(InstagramLinkParser.normalize("https://instagram.example/reel/ABC"))
        assertNull(InstagramLinkParser.normalize("https://www.instagram.com/accounts/login/"))
        assertNull(InstagramLinkParser.normalize("https://www.instagram.com/reel/"))
    }

    @Test
    fun rejectsMalformedAndNonHttpLinks() {
        assertNull(InstagramLinkParser.normalize("javascript://instagram.com/reel/ABC"))
        assertNull(InstagramLinkParser.normalize("https://www.instagram.com/reel/a%2Fb/"))
    }
}
