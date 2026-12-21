package com.mo3gza.downit.util

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/** Reads `yt-dlp --dump-single-json`: one video, or a page or list with videos inside. */
object VideoInfoJson {
    private val json = Json { ignoreUnknownKeys = true }

    private fun JsonObject.text(key: String): String? = (this[key] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull

    /**
     * The video [out] describes. For a list it is the first video in it, with
     * [VideoInfo.playlistCount] and, when the videos share the page's address,
     * [VideoInfo.pageItem]. [url] is the link that was asked for.
     */
    fun decode(out: String, url: String): VideoInfo {
        val root = json.parseToJsonElement(out).jsonObject
        if (root.text("_type") !in listOf("playlist", "multi_video")) return json.decodeFromJsonElement(VideoInfo.serializer(), root)
        val (page, entry) = firstVideo(root) ?: throw IllegalStateException("No video could be found in this page: $url")
        val info = json.decodeFromJsonElement(VideoInfo.serializer(), entry)
        // Its own address: ask for that. The page's address: it takes the number to pick it.
        val own = info.webpageUrl?.takeIf { it != page.text("webpage_url") }
        return info.copy(
            originalUrl = info.originalUrl ?: own ?: url,
            playlist = info.playlist ?: root.text("title"),
            playlistIndex = info.playlistIndex ?: 1,
            playlistCount = root["playlist_count"]?.jsonPrimitive?.intOrNull ?: info.playlistCount,
            pageItem = if (own == null) info.playlistIndex ?: 1 else null,
        )
    }

    /** The first real video and the list right above it: a channel holds lists of lists. */
    private fun firstVideo(list: JsonObject): Pair<JsonObject, JsonObject>? {
        val entries = runCatching { list["entries"]?.jsonArray }.getOrNull().orEmpty()
        for (e in entries) {
            val o = e as? JsonObject ?: continue
            if ("entries" in o) firstVideo(o)?.let { return it } else return list to o
        }
        return null
    }
}
