package com.mo3gza.downit.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.mo3gza.downit.BuildConfig
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Tells the developer which site a download really failed on. The report carries ONLY the site's
 * domain, the failure kind and the app version: never the link, the title, a file name or
 * anything that identifies the person or the device. At most one report per site and kind a day.
 */
object FailureReporter {
    private const val TAG = "FailureReporter"
    private const val SENT_KEY = "report_sent_today"
    private val client by lazy { OkHttpClient() }

    /** "https://www.m.youtube.com/watch?v=x" -> "youtube.com". Null when there is no host. */
    fun siteOf(url: String): String? {
        val host = runCatching { Uri.parse(url.trim()).host }.getOrNull()?.lowercase() ?: return null
        val parts = host.split('.').filter { it.isNotEmpty() }
        if (parts.size < 2) return host
        // Keep the registrable domain; handle the common two-part public suffixes.
        val twoPart = setOf("co", "com", "org", "net", "gov", "ac")
        val take = if (parts.size >= 3 && parts[parts.size - 2] in twoPart && parts.last().length == 2) 3 else 2
        return parts.takeLast(take).joinToString(".")
    }

    fun payload(site: String, kind: FailureKind): String =
        buildJsonObject {
                put("site", site)
                put("kind", kind.name)
                put("app", BuildConfig.VERSION_NAME)
            }
            .toString()

    /** Fire and forget; silently does nothing when reporting is off or no endpoint is configured. */
    fun report(url: String, kind: FailureKind) {
        if (kind == FailureKind.Offline || kind == FailureKind.Storage) return
        if (!REPORT_FAILURES.getBoolean()) return
        val endpoint = BuildConfig.REPORT_URL
        if (endpoint.isBlank()) return
        val site = siteOf(url) ?: return
        val today = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val key = "$today|$site|${kind.name}"
        val sent = SENT_KEY.getString().split(';').filter { it.startsWith(today) }
        if (key in sent) return
        SENT_KEY.updateString((sent + key).takeLast(60).joinToString(";"))
        thread(name = "failure-report", isDaemon = true) {
            runCatching {
                val body = payload(site, kind).toRequestBody("application/json".toMediaType())
                client.newCall(Request.Builder().url(endpoint).post(body).build()).execute().close()
            }.onFailure { Log.d(TAG, "report not sent: ${it.message}") }
        }
    }

    /** Manual fallback: a share sheet pre-filled with the same minimal text. */
    fun shareIntent(url: String, kind: FailureKind): Intent? {
        val site = siteOf(url) ?: return null
        return Intent.createChooser(
            Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, "Downit $site ${kind.name} ${BuildConfig.VERSION_NAME}"),
            null,
        )
    }
}
