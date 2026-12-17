package com.mo3gza.downit.util

/**
 * YouTube PO Token support. Accepts either a raw token (assumed to be
 * for the web GVS client) or a full `client.context+token` value as
 * documented by yt-dlp, and builds the `--extractor-args` value,
 * merging with the translated-subtitles skip when both apply.
 */
object YoutubePoToken {
    fun normalize(raw: String): String {
        val cleaned = raw.trim().trim('"', '\'').replace(Regex("\\s+"), "")
        if (cleaned.isEmpty()) return ""
        val value =
            cleaned
                .removePrefix("youtube:po_token=")
                .removePrefix("po_token=")
        return if ("+" in value) value else "web.gvs+$value"
    }

    fun extractorArgs(
        rawToken: String,
        skipTranslatedSubs: Boolean = false,
        playerClient: String? = null,
    ): String? {
        // yt-dlp keeps only the last --extractor-args per site, so every youtube
        // argument travels in one value: a retry's client never drops the token.
        val parts = mutableListOf<String>()
        playerClient?.let { parts += "player_client=$it" }
        normalize(rawToken).takeIf { it.isNotEmpty() }?.let { parts += "po_token=$it" }
        if (skipTranslatedSubs) parts += "skip=translated_subs"
        return parts.takeIf { it.isNotEmpty() }?.joinToString(";", prefix = "youtube:")
    }
}
