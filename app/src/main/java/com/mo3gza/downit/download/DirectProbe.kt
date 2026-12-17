package com.mo3gza.downit.download

import android.webkit.MimeTypeMap
import com.mo3gza.downit.util.FileKind
import java.net.URLDecoder
import java.util.concurrent.TimeUnit
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

/** What a link really points at, after following its redirects. */
data class ProbeResult(
    val originalUrl: String,
    val finalUrl: String,
    /** True for a plain file (zip, apk, pdf, mp4...), false for a page yt-dlp should read. */
    val isFile: Boolean,
    val fileName: String,
    /** Bytes, -1 when the server doesn't say. */
    val size: Long,
    val mime: String,
    /** The server answers byte ranges: pause/resume and parallel parts work. */
    val resumable: Boolean,
    val etag: String? = null,
) {
    val kind: FileKind
        get() = FileKind.of(fileName, mime)

    val redirected: Boolean
        get() = finalUrl.isNotEmpty() && hostOf(finalUrl) != hostOf(originalUrl)
}

private fun hostOf(url: String): String = url.toHttpUrlOrNull()?.host.orEmpty().removePrefix("www.")

/**
 * Looks at a link before anything is downloaded: follows short and redirected
 * links to their real address and tells a plain file from a web page.
 */
object DirectProbe {
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    /** A desktop-browser user agent: some file hosts refuse unknown clients. */
    const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36"

    private val pageTypes = listOf("text/html", "application/xhtml", "application/json", "text/plain", "application/javascript")

    /** Blocking network call: run it off the main thread. */
    fun probe(url: String): Result<ProbeResult> = runCatching {
        // Ask for one byte: works where HEAD is refused and still shows the full size.
        val request =
            Request.Builder().url(url).header("User-Agent", USER_AGENT).header("Range", "bytes=0-0").get().build()
        client.newCall(request).execute().use { response -> response.toProbe(url) }
    }

    internal fun Response.toProbe(originalUrl: String): ProbeResult {
        val finalUrl = request.url.toString()
        val mime = header("Content-Type").orEmpty().substringBefore(';').trim().lowercase()
        val disposition = header("Content-Disposition").orEmpty()
        val total =
            header("Content-Range")?.substringAfter('/', "")?.toLongOrNull()
                ?: header("Content-Length")?.toLongOrNull()?.takeIf { code == 200 }
                ?: -1L
        val resumable = code == 206 || header("Accept-Ranges").equals("bytes", ignoreCase = true)
        val name = fileNameFrom(disposition, finalUrl, mime)
        val looksLikePage = pageTypes.any { mime.startsWith(it) } && !disposition.contains("attachment", true)
        // Stream manifests are a list of pieces, not the video: yt-dlp assembles those.
        val isManifest =
            mime.contains("mpegurl") || mime.contains("dash+xml") ||
                name.endsWith(".m3u8", true) || name.endsWith(".mpd", true)
        val isFile =
            code in 200..299 &&
                !looksLikePage &&
                !isManifest &&
                (mime.isNotEmpty() || FileKind.ofName(name) != null || disposition.isNotEmpty())
        return ProbeResult(
            originalUrl = originalUrl,
            finalUrl = finalUrl,
            isFile = isFile,
            fileName = name,
            size = total,
            mime = mime,
            resumable = resumable && total > 0,
            etag = header("ETag"),
        )
    }

    /** Name from Content-Disposition, else the last path segment, else "download" + an extension for the type. */
    fun fileNameFrom(disposition: String, url: String, mime: String): String {
        val star = Regex("""filename\*\s*=\s*[^']*'[^']*'([^;]+)""", RegexOption.IGNORE_CASE).find(disposition)
        val plain = Regex("""filename\s*=\s*"?([^";]+)"?""", RegexOption.IGNORE_CASE).find(disposition)
        val fromHeader =
            star?.groupValues?.get(1)?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrNull() }
                ?: plain?.groupValues?.get(1)
        // OkHttp decodes each path segment once and accepts the spaces and Arabic letters
        // java.net.URI refuses; URLDecoder would also turn a real "+" into a space.
        val fromUrl = url.toHttpUrlOrNull()?.pathSegments?.lastOrNull()
        var name = sanitizeFileName((fromHeader ?: fromUrl).orEmpty().trim())
        if (name.isEmpty()) name = "download"
        if (!name.contains('.')) {
            MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.let { name = "$name.$it" }
        }
        return name
    }
}

/** Removes characters Android file systems refuse, and keeps the name a sane length. */
fun sanitizeFileName(name: String): String {
    val cleaned = name.replace(Regex("""[\\/:*?"<>|\u0000-\u001F]"""), "_").trim().trim('.')
    if (cleaned.length <= 180) return cleaned
    val ext = cleaned.substringAfterLast('.', "").take(8)
    return cleaned.take(170) + if (ext.isNotEmpty()) ".$ext" else ""
}
