package com.mo3gza.downit.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressParserTest {
    @Test
    fun fullLine() {
        val p = ProgressParser.parse("[download]  45.2% of ~ 120.00MiB at  2.10MiB/s ETA 00:30 (frag 12/100)")
        assertEquals(45.2f, p.percent!!, 0.01f)
        assertEquals(125829120L, p.total)
        assertEquals(2202010L, p.speed)
        assertEquals(30L, p.eta)
        assertEquals(12, p.part)
        assertEquals(100, p.partCount)
        assertEquals(125829120.0 * 0.452, p.downloaded.toDouble(), 2.0)
    }

    @Test
    fun plainLineWithHours() {
        val p = ProgressParser.parse("[download]   3.0% of 1.50GiB at 512.00KiB/s ETA 1:02:03")
        assertEquals(3723L, p.eta)
        assertEquals(524288L, p.speed)
        assertEquals(0, p.partCount)
    }

    @Test
    fun unknownStaysUnknown() {
        val p = ProgressParser.parse("[Merger] Merging formats into \"x.mp4\"")
        assertEquals(null, p.percent)
        assertEquals(-1L, p.eta)
        assertEquals(0L, p.speed)
    }

    @Test
    fun formatting() {
        assertEquals("2.1 MB/s", 2_100_000L.toSpeedText())
        assertEquals("1:15", 75L.toEtaText())
        assertEquals("1:01:40", 3700L.toEtaText())
        assertEquals("1.25 GB", 1_250_000_000L.toCompactSize())
    }
}
