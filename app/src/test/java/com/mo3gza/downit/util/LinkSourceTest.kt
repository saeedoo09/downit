package com.mo3gza.downit.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkSourceTest {
    private val url = "https://site.com/v/1"

    @Test
    fun aBrokenReaderIsSkipped() {
        val next = LinkSource().next(url, "ERROR: [some:site] 1: Unable to extract video url; please report this issue on ...")!!
        assertEquals("some:site", next.skipExtractor)
        assertEquals(listOf("--ies" to "default,-some:site"), next.options())
        // Once only, and never for sites that have nothing in the plain page.
        assertNull(next.next(url, "ERROR: [generic] 1: Unable to extract x"))
        assertNull(LinkSource().next(url, "ERROR: [youtube] abc: Unable to extract initial data"))
    }

    @Test
    fun aRefusedPageIsAskedWithItsOwnReferer() {
        val next = LinkSource().next(url, "ERROR: [generic] Unable to download webpage: HTTP Error 403: Forbidden")!!
        assertEquals("https://site.com/", next.referer)
        assertNull(next.next(url, "HTTP Error 403: Forbidden"))
        // The page it was found on is not replaced.
        assertNull(LinkSource(referer = "https://page.com/x").next(url, "HTTP Error 403: Forbidden"))
    }

    @Test
    fun oldServersGetTheOldHandshakeButTheCertificateIsStillChecked() {
        val next = LinkSource().next(url, "[SSL: UNSAFE_LEGACY_RENEGOTIATION_DISABLED] unsafe legacy renegotiation disabled")!!
        assertEquals(listOf("--legacy-server-connect" to null), next.options())
        assertNull(LinkSource().next(url, "certificate verify failed: certificate has expired"))
        assertTrue(LinkSource().options().isEmpty())
    }

    @Test
    fun nothingHelpsAPrivateOrUnsupportedLink() {
        listOf("Unsupported URL: x", "Private video", "HTTP Error 404: Not Found", null).forEach { assertNull(LinkSource().next(url, it)) }
    }
}
