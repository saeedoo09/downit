package com.mo3gza.downit.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FailureKindTest {
    @Test
    fun unsupportedSite() {
        assertEquals(FailureKind.Unsupported, FailureKind.classify("ERROR: Unsupported URL: https://x.test/a"))
    }

    @Test
    fun privateVideoIsNotRetried() {
        val kind = FailureKind.classify("ERROR: [youtube] abc: Private video. Sign in if you've been granted access")
        assertEquals(FailureKind.Unavailable, kind)
        assertFalse(kind.retryable)
    }

    @Test
    fun timeoutIsRetried() {
        val kind = FailureKind.classify("ERROR: Unable to download webpage: The read operation timed out")
        assertEquals(FailureKind.Transient, kind)
        assertTrue(kind.retryable)
    }

    @Test
    fun http403IsTransient() {
        assertEquals(FailureKind.Transient, FailureKind.classify("HTTP Error 403: Forbidden"))
    }

    @Test
    fun dnsFailureIsOffline() {
        assertEquals(FailureKind.Offline, FailureKind.classify("Temporary failure in name resolution"))
    }

    @Test
    fun diskFullIsStorage() {
        assertEquals(FailureKind.Storage, FailureKind.classify("[Errno 28] No space left on device"))
    }

    @Test
    fun unknownIsOther() {
        assertEquals(FailureKind.Other, FailureKind.classify("something odd"))
        assertEquals(FailureKind.Other, FailureKind.classify(null as String?))
    }
}
