package com.mo3gza.downit.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaSnifferTest {
    private fun kind(url: String, vararg h: Pair<String, String>) = MediaSniffer.classify(url, mapOf(*h))

    @Test
    fun knowsStreamsFilesAndPlayers() {
        assertEquals(FoundKind.Stream, kind("https://cdn.a.com/x/master.m3u8?token=1"))
        assertEquals(FoundKind.Stream, kind("https://cdn.a.com/x/manifest.mpd"))
        assertEquals(FoundKind.Video, kind("https://cdn.a.com/Movie.MP4?x=.jpg"))
        assertEquals(FoundKind.Audio, kind("https://cdn.a.com/ep1.mp3"))
        assertEquals(FoundKind.Embed, kind("https://www.youtube.com/embed/dQw4w9WgXcQ?rel=0"))
        assertEquals(FoundKind.Embed, kind("https://player.vimeo.com/video/123"))
        assertEquals(FoundKind.Embed, kind("https://ok.ru/videoembed/55"))
    }

    @Test
    fun ignoresEverythingElse() {
        listOf(
                "https://a.com/page.html", "https://a.com/x.jpg", "https://a.com/app.js?v=.mp4", "blob:https://a.com/1", "data:video/mp4;base64,AA",
                "https://a.com/seg-12-v1.ts", "https://a.com/chunk_3.m4s", "https://a.com/init.mp4", "https://a.com/v/seg-3-v1-a1.mp4",
                "https://a.com/video/0/frag5.mp4", "https://rr1.googlevideo.com/videoplayback?mime=video/mp4", "https://notyoutube.co/embed/abcdefg",
            )
            .forEach { assertNull(it, kind(it)) }
        // Names that only look like pieces.
        assertEquals(FoundKind.Video, kind("https://a.com/party-in-paris.mp4"))
        assertEquals(FoundKind.Video, kind("https://a.com/segway.mp4"))
    }

    @Test
    fun aMediaRequestWithoutANameIsCaught() {
        val url = "https://a.com/stream?id=7"
        assertNull(kind(url))
        assertEquals(FoundKind.Video, kind(url, "Range" to "bytes=0-", "Accept-Encoding" to "identity;q=1, *;q=0"))
        assertNull(kind(url, "Range" to "bytes=0-"))
    }

    @Test
    fun theSameFileIsListedOnceAndStreamsComeFirst() {
        fun f(u: String, k: FoundKind) = FoundMedia(u, k, "https://p.com")
        var list = MediaSniffer.add(emptyList(), f("https://a.com/x.mp4?t=1", FoundKind.Video))
        list = MediaSniffer.add(list, f("https://a.com/x.mp4?t=2", FoundKind.Video))
        list = MediaSniffer.add(list, f("https://a.com/m.m3u8", FoundKind.Stream))
        assertEquals(listOf(FoundKind.Stream, FoundKind.Video), list.map { it.kind })
        // Without a file name the parameters are what tells two videos apart.
        list = MediaSniffer.add(list, f("https://a.com/get?id=1", FoundKind.Video))
        list = MediaSniffer.add(list, f("https://a.com/get?id=2", FoundKind.Video))
        assertEquals(4, list.size)
    }

    @Test
    fun readsWhatWasTypedAsAnAddress() {
        assertEquals("https://example.com", MediaSniffer.address(" example.com "))
        assertEquals("https://a.com/x", MediaSniffer.address("https://a.com/x"))
        assertNull(MediaSniffer.address("cat videos"))
        assertNull(MediaSniffer.address("file:///sdcard/x"))
        assertNull(MediaSniffer.address("javascript:alert(1)"))
    }
}
