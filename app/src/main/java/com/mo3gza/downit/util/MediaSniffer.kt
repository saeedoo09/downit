package com.mo3gza.downit.util

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** What the in-app browser found on a page. */
enum class FoundKind { Stream, Video, Audio, Embed }

/** One thing to download from a page; [referer] is the page (or frame) that asked for it. */
data class FoundMedia(val url: String, val kind: FoundKind, val referer: String) {
    val host: String
        get() = url.toHttpUrlOrNull()?.host.orEmpty().removePrefix("www.")

    val fileName: String
        get() = url.toHttpUrlOrNull()?.pathSegments?.lastOrNull { it.isNotEmpty() }.orEmpty()
}

/**
 * Tells the media among everything a page loads: stream lists (HLS, DASH), whole video and
 * audio files, and players of sites yt-dlp knows. The thousands of little pieces a stream is
 * made of are not media here: the list they come from is.
 */
object MediaSniffer {
    private val video = setOf("mp4", "webm", "m4v", "mov", "mkv", "flv", "3gp", "avi", "ogv")
    private val audio = setOf("mp3", "m4a", "ogg", "opus", "wav", "flac")
    private val stream = setOf("m3u8", "mpd")

    // "seg-12-v1.mp4", "init.mp4", "chunk_3.webm", "video/0/frag5.mp4": pieces of a stream.
    private val piece = Regex("""(^|[\-_./])(seg(ment)?|init|chunk|frag(ment)?|part)[\-_]?\d*([\-_.]|$)""")

    /** Players other pages embed; yt-dlp reads these addresses itself. */
    private val embeds =
        listOf(
            Regex("""(^|\.)youtube(-nocookie)?\.com/embed/[\w\-]{6,}"""),
            Regex("""^player\.vimeo\.com/video/\d+"""),
            Regex("""(^|\.)dailymotion\.com/embed/video/\w+"""),
            Regex("""^geo\.dailymotion\.com/player"""),
            Regex("""(^|\.)facebook\.com/plugins/video\.php"""),
            Regex("""(^|\.)ok\.ru/videoembed/\d+"""),
            Regex("""(^|\.)vk(video)?\.(com|ru)/video_ext\.php"""),
            Regex("""(^|\.)rumble\.com/embed/\w+"""),
            Regex("""(^|\.)streamable\.com/[eo]/\w+"""),
            Regex("""^w\.soundcloud\.com/player"""),
            Regex("""(^|\.)tiktok\.com/(embed|player)/"""),
            Regex("""(^|\.)rutube\.ru/play/embed/\w+"""),
            Regex("""^drive\.google\.com/file/d/[\w\-]+"""),
            Regex("""^fast\.wistia\.(net|com)/embed/"""),
            Regex("""^player\.twitch\.tv/"""),
        )

    fun classify(url: String, headers: Map<String, String> = emptyMap()): FoundKind? {
        val u = url.toHttpUrlOrNull() ?: return null
        val path = u.encodedPath.lowercase()
        val host = u.host.removePrefix("www.")
        val address = host + u.encodedPath
        if (embeds.any { it.containsMatchIn(address) }) return FoundKind.Embed
        // YouTube's own pieces: its player above is the thing to download.
        if (host.endsWith("googlevideo.com")) return null
        val last = path.substringAfterLast('/')
        val ext = last.substringAfterLast('.', "")
        if (ext in stream || path.endsWith(".ism/manifest")) return FoundKind.Stream
        if (piece.containsMatchIn(last)) return null
        if (ext in video) return FoundKind.Video
        if (ext in audio) return FoundKind.Audio
        // No name to go by: the browser asks for media whole and by range, unlike anything else.
        val h = headers.mapKeys { it.key.lowercase() }
        val asMedia = h["range"]?.startsWith("bytes=") == true && h["accept-encoding"]?.contains("identity") == true
        return if (asMedia && ext !in setOf("ts", "m4s", "aac", "vtt")) FoundKind.Video else null
    }

    /** Adds [item] unless the same file is there under another token. Streams come first. */
    fun add(list: List<FoundMedia>, item: FoundMedia): List<FoundMedia> {
        if (list.size >= MAX || list.any { key(it) == key(item) }) return list
        return (list + item).sortedBy { it.kind.ordinal }
    }

    private fun key(m: FoundMedia): String {
        val u = m.url.toHttpUrlOrNull() ?: return m.url
        val named = u.pathSegments.lastOrNull().orEmpty().contains('.')
        return if (named) u.host + u.encodedPath else m.url
    }

    /** What was typed in the browser's box, as an address; null when it isn't one. */
    fun address(typed: String): String? {
        val t = typed.trim()
        if (t.isEmpty()) return null
        LinkCleaner.find(t).firstOrNull()?.let { return it }
        return t.takeIf { Regex("""^[\w\-]+(\.[\w\-]+)*\.[a-zA-Z]{2,}(:\d+)?/?$""").matches(it) }?.let { "https://$it" }
    }

    private const val MAX = 40
}
