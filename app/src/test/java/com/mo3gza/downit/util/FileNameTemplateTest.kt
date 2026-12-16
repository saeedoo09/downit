package com.mo3gza.downit.util

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FileNameTemplateTest {
    @Test
    fun emptyTemplateKeepsDefault() {
        assertNull(FileNameTemplate.toYtDlp(template = "", dateFormat = "yyyy-MM-dd"))
        assertNull(FileNameTemplate.toYtDlp(template = "just text", dateFormat = "yyyy-MM-dd"))
    }

    @Test
    fun convertsToYtDlp() {
        assertEquals(
            "%(title).200B %(height&{}p|)s [%(extractor_key)s] 100%% %(epoch>%d-%m-%Y)s.%(ext)s",
            FileNameTemplate.toYtDlp("{title}  {quality} [{site}] 100% {date}", "dd-MM-yyyy"),
        )
    }

    @Test
    fun rendersDirectly() {
        val date = Calendar.getInstance().apply { set(2026, 0, 5) }.time
        assertEquals(
            "Song 720p 20260105",
            FileNameTemplate.render(title = "Song", quality = "720p", template = "{title} {quality} {date}", dateFormat = "yyyyMMdd", date = date),
        )
        assertEquals("a_b", FileNameTemplate.render(title = "a/b", template = "{title} {quality}", dateFormat = "yyyyMMdd"))
    }

    @Test
    fun literalOutputEscapesPercent() {
        assertEquals("50%% off.%(ext)s", FileNameTemplate.literalOutput(" 50% off "))
    }
}
