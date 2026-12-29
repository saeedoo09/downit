package com.mo3gza.downit.util

import com.mo3gza.downit.App.Companion.context
import com.mo3gza.downit.util.PreferenceUtil.COOKIE_HEADER
import java.io.File

/**
 * Cookies are secrets: they stay encrypted with [SecretCodec] in the app's
 * private folder. yt-dlp needs a plain cookies.txt, so one is written to the
 * cache folder only when needed; the clear-temp button deletes it again.
 * Plain files from older versions are moved into the vault once.
 */
object CookieVault {
    private const val COOKIES = "cookies"
    private const val IMPORTED = "imported_cookies"

    private fun encFile(key: String) = File(context.filesDir, "$key.enc")

    private fun plainFiles(key: String) =
        listOf(File(context.filesDir, "$key.txt"), File(context.cacheDir, "$key.txt"))

    @Synchronized
    private fun write(key: String, content: String) {
        val sealedValue = SecretCodec.seal(content) ?: return
        runCatching {
            encFile(key).writeText(sealedValue)
            plainFiles(key).forEach { it.delete() }
        }
    }

    @Synchronized
    private fun read(key: String): String? {
        val file = encFile(key)
        if (file.exists()) {
            val stored = runCatching { file.readText() }.getOrNull().orEmpty()
            // Empty or undecryptable (key lost): behave as if there are no cookies.
            return stored.takeIf { it.isNotEmpty() }?.let { SecretCodec.open(it) }
        }
        val legacy = plainFiles(key).firstOrNull { it.exists() && it.length() > 0 } ?: return null
        val content = runCatching { legacy.readText() }.getOrNull() ?: return null
        write(key, content)
        return content
    }

    fun saveCookies(content: String) = write(COOKIES, content)

    fun cookiesContent(): String? = read(COOKIES)

    fun saveImported(content: String) = write(IMPORTED, content)

    fun importedContent(): String? = read(IMPORTED)

    /**
     * Plain cookies.txt for yt-dlp, written from the vault into the cache
     * folder. A temp file is written first, so a reader never sees half a file.
     */
    @Synchronized
    fun plainCookiesFile(): File {
        val dir = File(context.cacheDir, "cookie-vault").apply { mkdirs() }
        val out = File(dir, "$COOKIES.txt")
        val content = cookiesContent() ?: COOKIE_HEADER
        runCatching {
            val tmp = File(dir, "$COOKIES.tmp")
            tmp.writeText(content)
            if (!tmp.renameTo(out)) {
                out.writeText(content)
                tmp.delete()
            }
        }.onFailure { runCatching { out.writeText(content) } }
        return out
    }
}
