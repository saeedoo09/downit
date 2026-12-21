package com.mo3gza.downit.util

import kotlinx.serialization.Serializable

/**
 * How a link must be asked for, when the plain way doesn't work. It is found while reading the
 * link and travels with the download, so the download asks the same way.
 */
@Serializable
data class LinkSource(
    /** The page a stream was found on: many hosts refuse a stream asked for without it. */
    val referer: String = "",
    /** The in-app browser's name; set together with its cookies when the link came from there. */
    val userAgent: String = "",
    /** A yt-dlp site reader that is broken right now: skip it and read the page as any page. */
    val skipExtractor: String = "",
    /** For old servers that speak TLS the old way. The certificate is still checked. */
    val legacyTls: Boolean = false,
) {
    fun options(): List<Pair<String, String?>> = buildList {
        if (referer.isNotEmpty()) add("--referer" to referer)
        if (skipExtractor.isNotEmpty()) add("--ies" to "default,-$skipExtractor")
        if (legacyTls) add("--legacy-server-connect" to null)
    }

    /**
     * Another way to ask for [url] after it failed with [message], or null when nothing would
     * help (private, removed, offline, unsupported...).
     */
    fun next(url: String, message: String?): LinkSource? {
        val m = message.orEmpty()
        val low = m.lowercase()
        if (!legacyTls && "unsafe_legacy_renegotiation" in low) return copy(legacyTls = true)
        val broken = brokenReader.any(low::contains)
        if (broken && skipExtractor.isEmpty()) {
            val reader = readerName.find(m)?.groupValues?.get(1).orEmpty()
            // YouTube and the like build their page from scripts: read as a plain page there is nothing in it.
            if (reader.isNotEmpty() && reader != "generic" && needReader.none { reader.lowercase().startsWith(it) })
                return copy(skipExtractor = reader)
        }
        if (referer.isEmpty() && ("http error 403" in low || "http error 401" in low)) {
            val origin = Regex("""^https?://[^/?#]+""").find(url)?.value ?: return null
            return copy(referer = "$origin/")
        }
        return null
    }

    companion object {
        private val brokenReader =
            listOf("unable to extract", "an extractor error has occurred", "failed to parse json", "please report this issue")
        private val readerName = Regex("""ERROR:\s*\[([\w:.\-]+)]""")
        private val needReader = listOf("youtube", "tiktok", "instagram", "facebook", "twitter")
    }
}

/** These preferences, asking for the link the way [source] says. */
fun DownloadUtil.DownloadPreferences.withSource(source: LinkSource): DownloadUtil.DownloadPreferences =
    copy(
        source = source,
        cookies = cookies || source.userAgent.isNotEmpty(),
        userAgentString = source.userAgent.ifEmpty { userAgentString },
    )
