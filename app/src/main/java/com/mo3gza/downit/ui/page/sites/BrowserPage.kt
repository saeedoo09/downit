package com.mo3gza.downit.ui.page.sites

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitCircleButton
import com.mo3gza.downit.ui.component.DownitModalBottomSheet
import com.mo3gza.downit.ui.component.DownitNavRow
import com.mo3gza.downit.ui.component.DownitPillButton
import com.mo3gza.downit.ui.component.KeptEmptyState
import com.mo3gza.downit.ui.component.KeptProgressBar
import com.mo3gza.downit.ui.component.KeptSearchField
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.page.downloadv2.BrowserPick
import com.mo3gza.downit.ui.page.downloadv2.PendingLink
import com.mo3gza.downit.util.FoundKind
import com.mo3gza.downit.util.FoundMedia
import com.mo3gza.downit.util.MediaSniffer
import com.mo3gza.downit.util.makeToast
import kotlinx.coroutines.delay
import org.json.JSONArray

/** What the page's own tags point at: players that only start after a tap load nothing before it. */
private const val READ_TAGS =
    """(function(){var o=[];function a(u){if(u&&/^https?:/.test(u)&&o.indexOf(u)<0)o.push(u)}
document.querySelectorAll('video,audio').forEach(function(v){a(v.currentSrc);a(v.src);v.querySelectorAll('source').forEach(function(s){a(s.src)})});
document.querySelectorAll('iframe').forEach(function(f){a(f.src)});
document.querySelectorAll('meta[property="og:video"],meta[property="og:video:url"],meta[property="og:video:secure_url"],meta[property="og:audio"]').forEach(function(m){a(m.content)});
return o})()"""

/** The browser's state, kept out of the WebView callbacks (some come on other threads). */
private class BrowserState {
    var address by mutableStateOf("")
    var page by mutableStateOf("")
    var title by mutableStateOf("")
    var progress by mutableFloatStateOf(1f)
    var found by mutableStateOf<List<FoundMedia>>(emptyList())
    var canGoBack by mutableStateOf(false)
    private val main = Handler(Looper.getMainLooper())

    /** From any thread. */
    fun add(url: String, headers: Map<String, String> = emptyMap()) {
        val kind = MediaSniffer.classify(url, headers) ?: return
        val from = headers.entries.firstOrNull { it.key.equals("Referer", true) }?.value
        main.post { found = MediaSniffer.add(found, FoundMedia(url, kind, from ?: page)) }
    }

    fun started(url: String) {
        // The same page moving on its own (a new "#", a script) keeps what it found.
        if (url.substringBefore('#') != page.substringBefore('#')) found = emptyList()
        page = url
        address = url
    }
}

/**
 * A small browser for two jobs: catching the video of a page yt-dlp can't read, and signing in
 * to a site whose videos ask for it. It watches what the page loads and lists the media at the
 * bottom; a pick goes to Home with the page it came from, this browser's name and its cookies.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BrowserPage(onNavigateBack: () -> Unit, onPick: (BrowserPick) -> Unit) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val state = remember { BrowserState() }
    var start by rememberSaveable { mutableStateOf<String?>(null) }
    var web by remember { mutableStateOf<WebView?>(null) }
    var listOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        PendingLink.browse.value?.let {
            if (it.isNotEmpty()) {
                start = it
                state.address = it
            }
            PendingLink.browse.value = null
        }
    }
    // The tags change as the page works: look again while it is open.
    LaunchedEffect(web) {
        val view = web ?: return@LaunchedEffect
        while (true) {
            delay(1500)
            view.evaluateJavascript(READ_TAGS) { json ->
                runCatching { JSONArray(json) }.getOrNull()?.let { list -> repeat(list.length()) { state.add(list.optString(it)) } }
            }
            state.canGoBack = view.canGoBack()
        }
    }
    BackHandler(enabled = state.canGoBack) { web?.goBack() }

    fun pick(url: String, referer: String, title: String) {
        CookieManager.getInstance().flush()
        onPick(BrowserPick(url = url, referer = referer, userAgent = web?.settings?.userAgentString.orEmpty(), title = title))
    }
    fun pick(media: FoundMedia) {
        listOpen = false
        // An embedded player is a page of its own: it has its own title.
        pick(media.url, media.referer, if (media.kind == FoundKind.Embed) "" else state.title.trim())
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DownitCircleButton(icon = DownitIcons.Close, contentDescription = stringResource(R.string.close), size = 44.dp, onClick = onNavigateBack)
            KeptSearchField(
                value = state.address,
                onValueChange = { state.address = it },
                placeholder = stringResource(R.string.browser_address),
                leadingIcon = DownitIcons.Public,
                imeAction = ImeAction.Go,
                compact = true,
                modifier = Modifier.weight(1f),
                onImeAction = {
                    val url = MediaSniffer.address(state.address)
                    if (url == null) context.makeToast(R.string.browser_bad_address)
                    else {
                        focus.clearFocus()
                        if (web != null) web?.loadUrl(url) else start = url
                    }
                },
            )
            DownitCircleButton(icon = DownitIcons.Refresh, contentDescription = stringResource(R.string.browser_reload), size = 44.dp, onClick = { web?.reload() })
        }
        Box(Modifier.fillMaxWidth().height(3.dp)) {
            if (state.progress < 1f) KeptProgressBar(progress = state.progress, height = 3.dp)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val first = start
            if (first == null)
                KeptEmptyState(
                    icon = DownitIcons.Public,
                    title = stringResource(R.string.browser_empty),
                    description = stringResource(R.string.browser_empty_desc),
                )
            else PageView(first, state, Modifier.fillMaxSize()) { web = it }
        }
        if (start != null)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val n = state.found.size
                if (n == 0)
                    Text(
                        text = stringResource(R.string.browser_hint),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                else
                    DownitPillButton(
                        text = stringResource(R.string.browser_found, n.toString()),
                        icon = DownitIcons.Download,
                        filled = true,
                        modifier = Modifier.weight(1f),
                        onClick = { if (n == 1) pick(state.found.first()) else listOpen = true },
                    )
                DownitPillButton(
                    text = stringResource(R.string.browser_use_page),
                    icon = DownitIcons.Link,
                    onClick = { if (state.page.isNotEmpty()) pick(state.page, "", "") },
                )
            }
    }

    if (listOpen)
        DownitModalBottomSheet(
            onDismissRequest = { listOpen = false },
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        ) {
            FoundList(state.found, ::pick)
        }
}

/** Everything the page loaded that can be downloaded: streams first, they carry every quality. */
@Composable
internal fun FoundList(found: List<FoundMedia>, onPick: (FoundMedia) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.browser_found_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp).padding(bottom = 6.dp),
        )
        found.forEach { m ->
            DownitNavRow(
                title =
                    stringResource(
                        when (m.kind) {
                            FoundKind.Stream -> R.string.found_stream
                            FoundKind.Video -> R.string.found_video
                            FoundKind.Audio -> R.string.found_audio
                            FoundKind.Embed -> R.string.found_embed
                        }
                    ),
                description = listOf(m.host, m.fileName).filter { it.isNotEmpty() }.joinToString(" · ").take(80),
                icon =
                    when (m.kind) {
                        FoundKind.Stream -> DownitIcons.HighQuality
                        FoundKind.Video -> DownitIcons.Movie
                        FoundKind.Audio -> DownitIcons.MusicNote
                        FoundKind.Embed -> DownitIcons.PlayArrow
                    },
                onClick = { onPick(m) },
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PageView(first: String, state: BrowserState, modifier: Modifier, onReady: (WebView?) -> Unit) {
    var made by remember { mutableStateOf<WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            onReady(null)
            CookieManager.getInstance().flush()
            made?.run {
                stopLoading()
                (parent as? ViewGroup)?.removeView(this)
                destroy()
            }
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                settings.run {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    // Pages from the web only: nothing here may read the phone's files.
                    allowFileAccess = false
                    allowContentAccess = false
                    // No pop-up windows: ads open them.
                    setSupportMultipleWindows(false)
                    javaScriptCanOpenWindowsAutomatically = false
                }
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                webViewClient =
                    object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                            // "intent://", "market://"...: a page may not open other apps.
                            request.url.scheme?.lowercase() !in setOf("http", "https")

                        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                            // Only looks; the page loads as usual.
                            state.add(request.url.toString(), request.requestHeaders.orEmpty())
                            return null
                        }

                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) = state.started(url)

                        override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                            state.started(url)
                            state.canGoBack = view.canGoBack()
                        }
                    }
                webChromeClient =
                    object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView, newProgress: Int) {
                            state.progress = newProgress / 100f
                        }

                        override fun onReceivedTitle(view: WebView, title: String?) {
                            state.title = title.orEmpty()
                        }
                    }
                // A link to a file: that is the thing to download.
                setDownloadListener { url, _, _, mime, _ ->
                    val kind = if (mime.orEmpty().startsWith("audio")) FoundKind.Audio else FoundKind.Video
                    if (url.startsWith("http")) state.found = MediaSniffer.add(state.found, FoundMedia(url, kind, state.page))
                }
                loadUrl(first)
                made = this
                onReady(this)
            }
        },
    )
}
