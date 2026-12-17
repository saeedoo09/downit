package com.mo3gza.downit.ui

import com.mo3gza.downit.ui.page.downloadv2.HomeViewModel
import com.mo3gza.downit.util.Format
import com.mo3gza.downit.util.VideoInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeModelTest {
    private fun video(id: String, h: Int, ext: String, size: Double) =
        Format(formatId = id, ext = ext, videoExt = ext, vcodec = "avc1", acodec = "none", height = h.toDouble(), width = (h * 16 / 9).toDouble(), fileSize = size)

    private fun audio(id: String, abr: Double, ext: String, size: Double) =
        Format(formatId = id, ext = ext, audioExt = ext, vcodec = "none", acodec = "mp4a", abr = abr, fileSize = size)

    @Test
    fun chipShowsTheFormatOfTheBiggestStreamAtThatHeight() {
        val info =
            VideoInfo(
                formats =
                    listOf(
                        video("137", 1080, "mp4", 200.0),
                        video("248", 1080, "webm", 300.0),
                        video("136", 720, "mp4", 100.0),
                        audio("140", 129.5, "m4a", 10.0),
                    )
            )
        val ready = HomeViewModel.buildReady("u", info)
        assertEquals(listOf("webm", "mp4"), ready.qualities.map { it.ext })
        // Video-only streams carry the audio's size too.
        assertEquals(310.0, ready.qualities.first().sizeBytes, 0.01)
    }

    @Test
    fun audioOptionsAreBestFirstAndSkipVideoAndStoryboards() {
        val formats =
            listOf(
                audio("139", 48.0, "m4a", 3.0),
                audio("251", 160.0, "webm", 15.0),
                audio("140", 129.4, "m4a", 12.0),
                audio("140-drc", 129.4, "m4a", 11.0),
                video("137", 1080, "mp4", 200.0),
                Format(formatId = "sb0", ext = "mhtml", vcodec = "none", acodec = "none"),
            )
        val options = HomeViewModel.audioOptions(formats)
        assertEquals(listOf("251", "140", "139"), options.map { it.formatId })
        assertEquals(listOf(160, 129, 48), options.map { it.abr })
    }
}
