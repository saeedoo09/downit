package com.mo3gza.downit.util

import com.mo3gza.downit.ui.page.downloadv2.HomeViewModel
import com.mo3gza.downit.ui.page.downloadv2.QualityOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** The shapes here are what yt-dlp 2026.12 really prints for a page with two videos, a list and an HLS link. */
class VideoInfoJsonTest {
    private val page = "https://a.com/two.html"

    @Test
    fun aPageWithSeveralVideosGivesTheFirstAndHowMany() {
        val info =
            VideoInfoJson.decode(
                """{"_type":"playlist","title":"Two clips","playlist_count":2,"webpage_url":"$page","original_url":"$page",
                "entries":[{"id":"1","title":"Two clips (1)","playlist":"Two clips","playlist_index":1,"webpage_url":"$page","ext":"mp4",
                "formats":[{"format_id":"0","ext":"mp4","video_ext":"mp4"}]}]}""",
                page,
            )
        assertEquals("Two clips (1)", info.title)
        assertEquals(2, info.playlistCount)
        // Same address for all of them: the download has to say which.
        assertEquals(1, info.pageItem)
        assertEquals(page, info.originalUrl)
    }

    @Test
    fun aVideoOfAListKeepsItsOwnAddress() {
        val info =
            VideoInfoJson.decode(
                """{"_type":"playlist","title":"Tabs","webpage_url":"https://y.com/c","entries":[
                {"_type":"playlist","title":"Videos","webpage_url":"https://y.com/c/videos","entries":[null,
                {"id":"v","title":"V","playlist_index":2,"webpage_url":"https://y.com/watch?v=v"}]}],"playlist_count":3}""",
                "https://y.com/c",
            )
        assertNull(info.pageItem)
        assertEquals("https://y.com/watch?v=v", info.originalUrl)
        assertEquals("https://y.com/watch?v=v", info.webpageUrl)
    }

    @Test
    fun oneVideoIsReadAsBefore() {
        val info = VideoInfoJson.decode("""{"_type":"video","id":"a","title":"a","original_url":"$page"}""", page)
        assertNull(info.pageItem)
        assertNull(info.playlistCount)
    }

    @Test
    fun anEmptyListSaysThereIsNoVideo() {
        val e = assertThrows(IllegalStateException::class.java) { VideoInfoJson.decode("""{"_type":"playlist","entries":[]}""", page) }
        assertEquals(com.mo3gza.downit.ui.page.downloadv2.FetchFailure.NoMedia, com.mo3gza.downit.ui.page.downloadv2.FetchFailure.from(e))
    }

    @Test
    fun hlsWithoutCodecNamesStillOffersItsQualities() {
        val info =
            VideoInfoJson.decode(
                """{"id":"m","title":"master","formats":[{"format_id":"800","height":360,"ext":"mp4","video_ext":"mp4"},
                {"format_id":"2800","height":720,"ext":"mp4","video_ext":"mp4"}]}""",
                page,
            )
        assertEquals(listOf(720, 360), HomeViewModel.buildReady(page, info).qualities.map { it.height })
    }

    @Test
    fun aVideoOfUnknownHeightIsNotAudioOnly() {
        fun ready(format: String) = HomeViewModel.buildReady(page, VideoInfoJson.decode("""{"id":"m","formats":[$format]}""", page))
        val video = ready("""{"format_id":"0","ext":"mp4","video_ext":"mp4"}""")
        assertTrue(video.qualities.single().unknown)
        assertEquals(QualityOption.UNKNOWN_HEIGHT, HomeViewModel.pickDefault(video.qualities, 0))
        assertEquals(QualityOption.UNKNOWN_HEIGHT, HomeViewModel.pickDefault(video.qualities, 720))
        // A real audio file stays audio.
        assertTrue(ready("""{"format_id":"0","ext":"mp3","vcodec":"none","acodec":"mp3","video_ext":"none","audio_ext":"mp3"}""").qualities.isEmpty())
        assertTrue(ready("""{"format_id":"0","ext":"mp3","video_ext":"none","audio_ext":"mp3"}""").qualities.isEmpty())
    }
}
