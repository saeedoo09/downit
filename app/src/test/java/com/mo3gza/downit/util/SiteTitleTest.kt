package com.mo3gza.downit.util

import org.junit.Assert.assertEquals
import org.junit.Test

class SiteTitleTest {
    @Test
    fun dropsFacebookCounters() {
        assertEquals("محاولة للصلح", SiteTitle.clean("2M views · 21K reactions | محاولة للصلح"))
        assertEquals("Cat video", SiteTitle.clean("46K reactions · 3K shares | Cat video"))
        assertEquals("Song", SiteTitle.clean("2.2M views • 18K reactions | Song"))
        assertEquals("Clip", SiteTitle.clean("918K views | Clip"))
        assertEquals("مقطع", SiteTitle.clean("1.2K مشاهدة · 300 تفاعل | مقطع"))
    }

    @Test
    fun leavesNormalTitlesAlone() {
        assertEquals("Top 10 views of Cairo | Travel", SiteTitle.clean("Top 10 views of Cairo | Travel"))
        assertEquals("Plain title", SiteTitle.clean("Plain title"))
        // A number then a word is not a counter unless the word is one.
        assertEquals("2 Fast 2 Furious | Trailer", SiteTitle.clean("2 Fast 2 Furious | Trailer"))
        assertEquals("3 Idiots | Full movie", SiteTitle.clean("3 Idiots | Full movie"))
        // Nothing after the counters: keep what there is.
        assertEquals("2M views |", SiteTitle.clean("2M views |"))
    }

    @Test
    fun pythonPatternMatchesTheSameTitles() {
        // The Kotlin and yt-dlp patterns must agree on what they strip.
        val asKotlin = Regex(SiteTitle.PY_PATTERN.replace("\\u00b7", "\u00b7").replace("\\u2022", "\u2022"))
        assertEquals("Cat video", asKotlin.replace("46K reactions · 3K shares | Cat video", ""))
        assertEquals("Song", asKotlin.replace("2.2M views • 18K reactions | Song", ""))
        assertEquals("2 Fast 2 Furious | Trailer", asKotlin.replace("2 Fast 2 Furious | Trailer", ""))
    }
}
