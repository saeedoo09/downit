package com.mo3gza.downit.util

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Finds the links in whatever was pasted or shared, and turns each into the address yt-dlp
 * knows: out of "you are leaving Facebook" wrappers, and back from embed mirrors (fxtwitter,
 * ddinstagram...) to the real site. Pure text work: nothing is asked over the network.
 */
object LinkCleaner {
    // Anything up to a space or a character that never sits bare in a link. Letters of any
    // language are fine: many sites have Arabic paths.
    private const val STOP = """\s<>"`{}\\^\[\]«»“”|"""
    private val withScheme = Regex("""https?://[^$STOP]+""", RegexOption.IGNORE_CASE)

    // "youtu.be/abc" or "www.site.com" without a scheme: a dotted name that ends in letters,
    // then a path. Not after "@" (an email) and not inside a longer word.
    private val withoutScheme =
        Regex("""(?<![\w@/.\-])(?:www\.[\w\-]+(?:\.[\w\-]+)*\.[a-z]{2,}(?:/[^$STOP]*)?|[a-z0-9\-]+(?:\.[a-z0-9\-]+)*\.[a-z]{2,}/[^$STOP]+)""", RegexOption.IGNORE_CASE)

    fun find(text: String): List<String> {
        val full = withScheme.findAll(text).map { trimEnd(it.value) }.filter { hasDomain(it) }.toList()
        val links = full.ifEmpty { withoutScheme.findAll(text).map { "https://" + trimEnd(it.value) }.toList() }
        return links.map(::clean)
    }

    private fun hasDomain(url: String): Boolean =
        url.substringAfter("://").substringBefore('/').substringBefore('?').let { it.contains('.') && !it.startsWith('.') && !it.endsWith('.') }

    /** Punctuation that ends the sentence, not the link; a ")" stays when the link opened one. */
    private fun trimEnd(link: String): String {
        var s = link
        while (s.isNotEmpty()) {
            val last = s.last()
            val drop =
                when (last) {
                    '.', ',', ';', ':', '!', '\'', '*', '…', '،', '؛', '؟' -> true
                    ')' -> s.count { it == ')' } > s.count { it == '(' }
                    else -> false
                }
            if (!drop) break
            s = s.dropLast(1)
        }
        return s
    }

    fun clean(url: String): String {
        var current = url
        repeat(3) {
            val next = unwrap(current) ?: return mirror(current)
            current = next
        }
        return mirror(current)
    }

    /** Host (without www.) and path start → the parameters that may hold the real link. */
    private val wrappers: List<Triple<String, String, List<String>>> =
        listOf(
            Triple("l.facebook.com", "/l.php", listOf("u")),
            Triple("lm.facebook.com", "/l.php", listOf("u")),
            Triple("l.messenger.com", "/l.php", listOf("u")),
            Triple("l.instagram.com", "/", listOf("u")),
            Triple("l.threads.com", "/", listOf("u")),
            Triple("youtube.com", "/redirect", listOf("q")),
            Triple("out.reddit.com", "/", listOf("url")),
            Triple("t.umblr.com", "/redirect", listOf("z")),
            Triple("vk.com", "/away.php", listOf("to")),
            Triple("steamcommunity.com", "/linkfilter", listOf("u", "url")),
            Triple("duckduckgo.com", "/l/", listOf("uddg")),
            Triple("slack-redir.net", "/link", listOf("url")),
        )

    private fun HttpUrl.bareHost() = host.removePrefix("www.")

    private fun unwrap(url: String): String? {
        val u = url.toHttpUrlOrNull() ?: return null
        val host = u.bareHost()
        val path = u.encodedPath
        if (host == "href.li") return url.substringAfter('?', "").takeIf(::isWeb)
        val google = Regex("""google(\.[a-z]{2,3}){1,2}""").matches(host)
        if (google && path == "/url") return listOf("q", "url").firstNotNullOfOrNull { p -> u.queryParameter(p)?.takeIf(::isWeb) }
        if (google && path.startsWith("/amp/s/")) return "https://" + url.substringAfter("/amp/s/")
        return wrappers
            .firstOrNull { (h, p, _) -> host == h && path.startsWith(p) }
            ?.third
            ?.firstNotNullOfOrNull { p -> u.queryParameter(p)?.takeIf(::isWeb) }
    }

    private fun isWeb(s: String) = s.startsWith("http://", true) || s.startsWith("https://", true)

    /** Sites that only re-show another one, for nicer previews in chats. */
    private val mirrors =
        mapOf(
            "fxtwitter.com" to "x.com",
            "vxtwitter.com" to "x.com",
            "fixupx.com" to "x.com",
            "fixvx.com" to "x.com",
            "twittpr.com" to "x.com",
            "ddinstagram.com" to "www.instagram.com",
            "kkinstagram.com" to "www.instagram.com",
            "vxtiktok.com" to "www.tiktok.com",
            "tnktok.com" to "www.tiktok.com",
            "rxddit.com" to "www.reddit.com",
            "vxreddit.com" to "www.reddit.com",
            "yewtu.be" to "www.youtube.com",
        )

    private fun mirror(url: String): String {
        val u = url.toHttpUrlOrNull() ?: return url
        val real = mirrors[u.bareHost()] ?: return url
        return u.newBuilder().scheme("https").host(real).build().toString()
    }
}
