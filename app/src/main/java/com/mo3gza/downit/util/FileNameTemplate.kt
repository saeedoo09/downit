package com.mo3gza.downit.util

import com.mo3gza.downit.download.sanitizeFileName
import com.mo3gza.downit.util.PreferenceUtil.getString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The user's file name pattern: `{title} {quality} {date} {site} {id}`.
 * One pattern gives a yt-dlp output template for videos and a plain name
 * for direct files, so both kinds of download are named the same way.
 */
object FileNameTemplate {
    val placeholders = listOf("{title}", "{quality}", "{date}", "{site}", "{id}")
    val dateFormats = listOf("yyyy-MM-dd", "dd-MM-yyyy", "yyyyMMdd")

    private val strftime = mapOf("yyyy-MM-dd" to "%Y-%m-%d", "dd-MM-yyyy" to "%d-%m-%Y", "yyyyMMdd" to "%Y%m%d")

    val current: String
        get() = FILENAME_TEMPLATE.getString().trim()

    val dateFormat: String
        get() = FILENAME_DATE_FORMAT.getString().takeIf { it in dateFormats } ?: dateFormats.first()

    /** yt-dlp `-o` for [template], or null when the user kept the default naming. */
    fun toYtDlp(template: String = current, dateFormat: String = this.dateFormat): String? {
        if (template.isBlank() || placeholders.none { it in template }) return null
        // Literal text first: a % in it would be read as a yt-dlp field.
        var out = template.replace("%", "%%")
        out = out.replace("{title}", DownloadUtil.BASENAME)
            .replace("{quality}", "%(height&{}p|)s")
            .replace("{date}", "%(epoch>${strftime[dateFormat] ?: "%Y-%m-%d"})s")
            .replace("{site}", "%(extractor_key)s")
            .replace("{id}", "%(id)s")
        // A blank quality or site leaves doubled spaces behind; yt-dlp keeps them, so collapse here.
        return out.replace(Regex("\\s+"), " ").trim().replace("/", "_") + DownloadUtil.EXTENSION
    }

    /** The same pattern filled in directly: direct files and the settings preview. */
    fun render(
        title: String,
        quality: String = "",
        site: String = "",
        id: String = "",
        template: String = current,
        dateFormat: String = this.dateFormat,
        date: Date = Date(),
    ): String {
        if (template.isBlank()) return title
        val filled =
            template
                .replace("{title}", title)
                .replace("{quality}", quality)
                .replace("{date}", SimpleDateFormat(dateFormat, Locale.US).format(date))
                .replace("{site}", site)
                .replace("{id}", id)
                .replace(Regex("\\s+"), " ")
                .trim()
        return sanitizeFileName(filled).ifBlank { title }
    }

    /** A direct file renamed by the pattern, keeping its extension. */
    fun renderFileName(original: String, site: String = ""): String {
        if (current.isBlank()) return original
        val ext = original.substringAfterLast('.', "").takeIf { it.isNotEmpty() && it.length <= 5 && '.' in original }
        val base = if (ext != null) original.substringBeforeLast('.') else original
        val name = render(title = base, site = site)
        return if (ext != null) "$name.$ext" else name
    }

    /** yt-dlp `-o` for a name the user typed: literal text, the extension comes from the download. */
    fun literalOutput(name: String): String {
        val clean = sanitizeFileName(name.trim()).ifBlank { "download" }
        return clean.replace("%", "%%") + DownloadUtil.EXTENSION
    }
}
