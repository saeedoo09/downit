package com.mo3gza.downit

import com.mo3gza.downit.download.DirectDownloader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DirectRangeTest {
    @Test
    fun readsTheFirstByteOfAContentRange() {
        assertEquals(1048576L, DirectDownloader.rangeStart("bytes 1048576-2097151/8388608"))
        assertEquals(0L, DirectDownloader.rangeStart("bytes 0-99/*"))
    }

    @Test
    fun noHeaderOrUnreadableHeaderIsUnknown() {
        assertNull(DirectDownloader.rangeStart(null))
        assertNull(DirectDownloader.rangeStart("bytes */8388608"))
    }
}
