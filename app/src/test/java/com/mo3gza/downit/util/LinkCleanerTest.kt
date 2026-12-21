package com.mo3gza.downit.util

import org.junit.Assert.assertEquals
import org.junit.Test

class LinkCleanerTest {
    private fun one(text: String) = LinkCleaner.find(text).firstOrNull()

    @Test
    fun findsLinksInsideText() {
        assertEquals("https://youtu.be/abc", one("شوف ده https://youtu.be/abc، جامد"))
        assertEquals("https://a.com/x", one("(https://a.com/x)"))
        assertEquals("https://en.wikipedia.org/wiki/Film_(1965)", one("https://en.wikipedia.org/wiki/Film_(1965)."))
        assertEquals("https://a.com/watch?v=1&t=2#x", one("<a href=\"https://a.com/watch?v=1&t=2#x\">"))
        assertEquals(listOf("https://a.com/1", "https://b.com/2"), LinkCleaner.find("https://a.com/1\nhttps://b.com/2"))
        assertEquals(null, one("no link here. And/or 1.5/2"))
        assertEquals(null, one("http://"))
        assertEquals(null, one("mail me@site.com/now"))
    }

    @Test
    fun keepsArabicAndOddCharacters() {
        assertEquals("https://www.site.com/فيديو/جديد-1", one("https://www.site.com/فيديو/جديد-1"))
        assertEquals("https://a.com/v;id=3,5/x!y", one("https://a.com/v;id=3,5/x!y"))
        assertEquals("https://موقع.com/a", one("https://موقع.com/a"))
    }

    @Test
    fun acceptsLinksWithoutHttps() {
        assertEquals("https://youtu.be/abc", one("youtu.be/abc"))
        assertEquals("https://www.vimeo.com", one("www.vimeo.com"))
        assertEquals("https://m.site.co.uk/v/1", one("شوف m.site.co.uk/v/1"))
        // A full link in the same text wins.
        assertEquals("https://a.com/1", one("b.com/2 https://a.com/1"))
    }

    @Test
    fun unwrapsRedirectPages() {
        val real = "https://vimeo.com/123?a=1"
        val e = "https%3A%2F%2Fvimeo.com%2F123%3Fa%3D1"
        assertEquals(real, LinkCleaner.clean("https://l.facebook.com/l.php?u=$e&h=AT0"))
        assertEquals(real, LinkCleaner.clean("https://l.instagram.com/?u=$e&e=x"))
        assertEquals(real, LinkCleaner.clean("https://www.google.com/url?sa=t&url=$e"))
        assertEquals(real, LinkCleaner.clean("https://www.google.com.eg/url?q=$e"))
        assertEquals(real, LinkCleaner.clean("https://www.youtube.com/redirect?event=d&q=$e"))
        assertEquals(real, LinkCleaner.clean("https://href.li/?$real"))
        assertEquals("https://news.com/a", LinkCleaner.clean("https://www.google.com/amp/s/news.com/a"))
        // One wrapper inside another.
        val inner = java.net.URLEncoder.encode("https://out.reddit.com/t3?url=$e", "UTF-8")
        assertEquals(real, LinkCleaner.clean("https://l.facebook.com/l.php?u=$inner"))
        // Not a web address inside: left as it is.
        assertEquals("https://l.facebook.com/l.php?u=javascript:1", LinkCleaner.clean("https://l.facebook.com/l.php?u=javascript:1"))
        assertEquals("https://www.google.com/search?q=x", LinkCleaner.clean("https://www.google.com/search?q=x"))
    }

    @Test
    fun mirrorsGoBackToTheRealSite() {
        assertEquals("https://x.com/a/status/1", LinkCleaner.clean("https://vxtwitter.com/a/status/1"))
        assertEquals("https://x.com/a/status/1", LinkCleaner.clean("https://www.fxtwitter.com/a/status/1"))
        assertEquals("https://www.instagram.com/reel/x/", LinkCleaner.clean("https://ddinstagram.com/reel/x/"))
        // Everything else is untouched, to the letter.
        assertEquals("https://a.com/A%2Fb?q=%D8%A7", LinkCleaner.clean("https://a.com/A%2Fb?q=%D8%A7"))
    }
}
