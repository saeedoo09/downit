package com.mo3gza.downit.util

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SitesTest {
    private val names = File("src/main/res/raw/sites.txt").readLines().filter { it.isNotBlank() }

    @Test
    fun everyKnownSiteHasAReader() {
        val have = names.map { it.lowercase() }.toSet()
        val missing = Sites.groups.flatMap { it.sites }.filter { it.reader !in have }.map { it.name }
        assertEquals(emptyList<String>(), missing)
        assertTrue(names.size > 900)
        assertEquals(names.size, have.size)
    }

    @Test
    fun searchIgnoresCaseSpacesAndDots() {
        assertEquals("archive.org", Sites.search(names, "Archive ORG").first())
        assertTrue(Sites.search(names, "zzzz").isEmpty())
        assertTrue(Sites.matches(Site("Al Jazeera", "aljazeera.net", "aljazeera"), "aljaz"))
    }
}
