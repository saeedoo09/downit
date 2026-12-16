package com.mo3gza.downit.ui.page.downloadv2

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class NormalizeUrlTest {
    @Test
    fun trackingAndHostNoiseIgnored() {
        assertEquals(
            HomeDownload.normalizeUrl("https://www.youtube.com/watch?v=abc&utm_source=x&si=123"),
            HomeDownload.normalizeUrl("https://m.youtube.com/watch?v=abc"),
        )
        assertEquals(
            HomeDownload.normalizeUrl("https://example.com/file.zip/"),
            HomeDownload.normalizeUrl("https://example.com/file.zip"),
        )
    }

    @Test
    fun differentVideosDiffer() {
        assertNotEquals(
            HomeDownload.normalizeUrl("https://youtube.com/watch?v=abc"),
            HomeDownload.normalizeUrl("https://youtube.com/watch?v=xyz"),
        )
    }
}
