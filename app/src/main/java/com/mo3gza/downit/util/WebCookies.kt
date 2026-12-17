package com.mo3gza.downit.util

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabase.OPEN_READONLY
import android.webkit.CookieManager
import androidx.annotation.CheckResult
import com.mo3gza.downit.App.Companion.context
import com.mo3gza.downit.ui.page.settings.network.Cookie
import com.mo3gza.downit.util.FileUtil.getCookiesFile
import com.mo3gza.downit.util.FileUtil.getImportedCookiesFile
import com.mo3gza.downit.util.PreferenceUtil.COOKIE_HEADER

/** Cookies for yt-dlp: exported from the in-app browser, merged with an imported cookies.txt. */
object WebCookies {
    object CookieScheme {
        const val NAME = "name"
        const val VALUE = "value"
        const val SECURE = "is_secure"
        const val EXPIRY = "expires_utc"
        const val HOST = "host_key"
        const val PATH = "path"
    }

    @CheckResult
    fun getCookieListFromDatabase(): Result<List<Cookie>> = runCatching {
        CookieManager.getInstance().run {
            if (!hasCookies()) throw Exception("There is no cookies in the database!")
            flush()
        }
        SQLiteDatabase.openDatabase(
                context.dataDir.resolve("app_webview/Default/Cookies").absolutePath,
                null,
                OPEN_READONLY,
            )
            .run {
                val projection =
                    arrayOf(
                        CookieScheme.HOST,
                        CookieScheme.EXPIRY,
                        CookieScheme.PATH,
                        CookieScheme.NAME,
                        CookieScheme.VALUE,
                        CookieScheme.SECURE,
                    )
                val cookieList = mutableListOf<Cookie>()
                query("cookies", projection, null, null, null, null, null).run {
                    while (moveToNext()) {
                        val expiry = getLong(getColumnIndexOrThrow(CookieScheme.EXPIRY))
                        val name = getString(getColumnIndexOrThrow(CookieScheme.NAME))
                        val value = getString(getColumnIndexOrThrow(CookieScheme.VALUE))
                        val path = getString(getColumnIndexOrThrow(CookieScheme.PATH))
                        val secure = getLong(getColumnIndexOrThrow(CookieScheme.SECURE)) == 1L
                        val hostKey = getString(getColumnIndexOrThrow(CookieScheme.HOST))

                        val host = if (hostKey[0] != '.') ".$hostKey" else hostKey
                        cookieList.add(
                            Cookie(
                                domain = host,
                                name = name,
                                value = value,
                                path = path,
                                secure = secure,
                                expiry = expiry,
                            )
                        )
                    }
                    close()
                }
                close()
                cookieList
            }
    }

    fun List<Cookie>.toCookiesFileContent(): String =
        this.fold(StringBuilder(COOKIE_HEADER)) { acc, cookie ->
                acc.append(cookie.toNetscapeCookieString()).append("\n")
            }
            .toString()

    fun getCookiesContentFromDatabase(): Result<String> =
        getCookieListFromDatabase().mapCatching { it.toCookiesFileContent() }

    /** A Netscape cookies.txt has tab-separated rows with at least 7 fields. */
    fun isValidNetscapeCookies(content: String): Boolean =
        content.lineSequence().any { line ->
            val trimmed = line.trim()
            trimmed.isNotEmpty() &&
                !trimmed.startsWith("#") &&
                trimmed.split("\t").size >= 7
        }

    /**
     * Regenerate cookies.txt from the in-app WebView database, merging in
     * any imported cookies.txt so an import survives app restarts instead
     * of being overwritten by the WebView export.
     */
    fun refreshCookiesFile(): Result<String> = runCatching {
        val generated =
            getCookiesContentFromDatabase().getOrElse { COOKIE_HEADER }
        val importedFile = context.getImportedCookiesFile()
        val importedLines =
            if (importedFile.exists()) {
                importedFile
                    .readLines()
                    .filter { it.isNotBlank() && !it.startsWith("#") }
            } else {
                emptyList()
            }
        val merged =
            buildString {
                append(generated)
                if (!generated.endsWith("\n")) append("\n")
                importedLines.forEach { append(it).append("\n") }
            }
        FileUtil.writeContentToFile(merged, context.getCookiesFile())
        merged
    }
}
