package com.mo3gza.downit.util

/**
 * What changes on each yt-dlp retry. A quality or stream the user picked is never traded
 * for "best": only the way of asking changes. Without a pick the format is loosened too.
 * Every YouTube argument goes through [youtubeArgs], so the PO token rides along.
 */
object RetryLadder {
    const val MAX_RETRIES = 4

    fun options(
        attempt: Int,
        picked: Boolean,
        audioOnly: Boolean,
        youtubeArgs: (client: String) -> String = { "youtube:player_client=$it" },
    ): List<Pair<String, String?>> =
        when (attempt) {
            1 -> listOf("-4" to null)
            2 -> listOf("--extractor-args" to youtubeArgs("android,web"))
            3 ->
                if (picked) listOf("--extractor-args" to youtubeArgs("web_safari"))
                else listOf("-f" to if (audioOnly) "ba/b" else "bv*+ba/b")
            else ->
                buildList {
                    add("--extractor-args" to youtubeArgs("ios,tv"))
                    if (!picked) add("-f" to if (audioOnly) "ba/b" else "b")
                }
        }
}
