package com.mo3gza.downit.util

import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FileHashTest {
    @Test
    fun hashesOfAbc() = runBlocking {
        val f = File.createTempFile("hash", ".txt").apply { writeText("abc"); deleteOnExit() }
        val h = FileHash.compute(f)
        assertEquals("900150983cd24fb0d6963f7d28e17f72", h.md5)
        assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", h.sha1)
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", h.sha256)
        assertEquals("SHA-1", h.match("  A9993E364706816ABA3E25717850C26C9CD0D89D "))
        assertNull(h.match("deadbeef"))
    }
}
