package com.mo3gza.downit.util

/**
 * Facebook (and a few others) put the counters first: "2M views · 21K reactions | Real title".
 * Every video then reads the same in the list and in the file name, so that lead is dropped.
 * Only counter words count, so "2 Fast 2 Furious | Trailer" keeps its name.
 */
object SiteTitle {
    private const val WORDS =
        "views?|reactions?|likes?|comments?|shares?|plays?|" +
            "مشاهدات|مشاهدة|تفاعلات|تفاعل|تعليقات|تعليق|مشاركات|مشاركة|إعجابات|إعجاب"

    /** Counters ("2M views", "3.5K shares") joined by "·", "•" or ",", then a "|". */
    private val counters = Regex("""^\s*(?:[\d.,]+\s*[KkMmBb]?\s+(?:$WORDS)\s*[·•,]?\s*)+\|\s*""", RegexOption.IGNORE_CASE)

    /** The same rule for yt-dlp's --replace-in-metadata (Python regex). */
    const val PY_PATTERN = """(?i)^\s*(?:[\d.,]+\s*[KkMmBb]?\s+(?:$WORDS)\s*[\u00b7\u2022,]?\s*)+\|\s*"""

    fun clean(title: String): String {
        val rest = counters.replace(title, "")
        return rest.ifBlank { title }
    }
}
