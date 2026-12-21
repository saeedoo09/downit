package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.App
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.FAVORITE_QUALITY
import com.mo3gza.downit.util.Format
import com.mo3gza.downit.util.LinkSource
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.PreferenceUtil.updateInt
import com.mo3gza.downit.util.VideoInfo
import com.mo3gza.downit.util.matchUrlFromString
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * One video quality the link offers. [height] is what yt-dlp is asked for; [label] is the
 * short side, what people call the quality: a 1080×1920 phone video is "1080p", not "1920p".
 */
data class QualityOption(val height: Int, val sizeBytes: Double, val label: Int = height, val ext: String = "") {
    /** The site didn't say how tall the video is: there is one quality, the one it has. */
    val unknown: Boolean
        get() = height == UNKNOWN_HEIGHT

    companion object {
        /** Asked of yt-dlp as "up to this", which means the best there is. */
        const val UNKNOWN_HEIGHT = 9999
    }
}

/** "1080p", or "Best quality" when the site didn't say. */
@androidx.compose.runtime.Composable
fun QualityOption.title(): String =
    if (unknown) androidx.compose.ui.res.stringResource(com.mo3gza.downit.R.string.quality_best) else "${label}p"

/** One audio-only stream the link offers, for "Audio only": [abr] in kbps, 0 when unknown. */
data class AudioOption(val formatId: String, val abr: Int, val ext: String, val sizeBytes: Double)

/** Why a link could not be read, so the card can say it instead of a generic failure. */
enum class FetchFailure {
    /** The page has no video and it isn't a file either. */
    NoMedia,
    /** Private, age-gated or behind a login: cookies may help. */
    Login,
    Offline,
    Other;

    companion object {
        private val login =
            listOf(
                "sign in", "login", "log in", "cookies", "private video", "members-only", "members only",
                "confirm your age", "age-restricted", "authentication", "this content isn't available",
            )

        fun from(t: Throwable): FetchFailure {
            val m = (t.message ?: t.toString()).lowercase()
            return when {
                login.any(m::contains) -> Login
                else ->
                    when (com.mo3gza.downit.util.FailureKind.classify(m)) {
                        com.mo3gza.downit.util.FailureKind.Offline -> Offline
                        com.mo3gza.downit.util.FailureKind.Unsupported -> NoMedia
                        com.mo3gza.downit.util.FailureKind.Unavailable ->
                            if ("no video" in m || "does not exist" in m) NoMedia else Login
                        else -> Other
                    }
            }
        }
    }
}

sealed interface HomeUiState {
    data object Idle : HomeUiState

    /** [checking]: still finding out what the link is (a page or a file). */
    data class Fetching(val url: String, val checking: Boolean = true) : HomeUiState

    data class Ready(
        val url: String,
        val info: VideoInfo,
        /** Every video height available, highest first. */
        val qualities: List<QualityOption>,
        /** Approximate size of the audio-only download, 0 when unknown. */
        val audioSize: Double,
        /** Audio-only streams, best first; empty when the site lists none. */
        val audioOptions: List<AudioOption> = emptyList(),
        /** The way that worked to read the link; the download asks the same way. */
        val source: LinkSource = LinkSource(),
    ) : HomeUiState {
        /** Videos on the page or in the list, when there is more than one. */
        val count: Int
            get() = info.playlistCount?.takeIf { it > 1 } ?: 0
    }

    /** A plain file (zip, apk, pdf...): downloaded directly, no qualities to pick. */
    data class File(val url: String, val probe: com.mo3gza.downit.download.ProbeResult) : HomeUiState

    data class Error(val url: String, val reason: FetchFailure = FetchFailure.Other) : HomeUiState
}

/** Heights shown up front; every other available height lives under "Advanced options". */
val HomeMainHeights = listOf(480, 720, 1080)

/**
 * Home screen state. One link is fetched at a time: a new or cleared link
 * destroys the running yt-dlp process (not just the coroutine), so pasting
 * repeatedly can never stack Python processes and starve the UI.
 */
class HomeViewModel : ViewModel() {
    private val mState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val state: StateFlow<HomeUiState> = mState.asStateFlow()

    private val mUrl = MutableStateFlow("")
    val url: StateFlow<String> = mUrl.asStateFlow()

    private val mSelected = MutableStateFlow(0)

    /** Selected video height; 0 means "audio only". */
    val selectedHeight: StateFlow<Int> = mSelected.asStateFlow()

    private val mFavorite = MutableStateFlow(FAVORITE_QUALITY.getInt())
    val favoriteHeight: StateFlow<Int> = mFavorite.asStateFlow()

    /** Where a short or redirected link really goes, when that's another site. */
    private val mDestination = MutableStateFlow<String?>(null)
    val destination: StateFlow<String?> = mDestination.asStateFlow()

    private val mSubtitles = MutableStateFlow(SubtitleMode.None)
    val subtitles: StateFlow<SubtitleMode> = mSubtitles.asStateFlow()

    /** The name the user typed, null while they keep the suggested one. */
    private val mName = MutableStateFlow<String?>(null)
    val customName: StateFlow<String?> = mName.asStateFlow()

    private val mClip = MutableStateFlow<ClipRange?>(null)
    val clip: StateFlow<ClipRange?> = mClip.asStateFlow()

    /** With "Audio only": the stream picked, "" for MP3 (the converted default). */
    private val mAudioId = MutableStateFlow("")
    val audioFormatId: StateFlow<String> = mAudioId.asStateFlow()

    /** Folder picked in the card; "" = the usual folder. Kept from link to link. */
    private val mFolder = MutableStateFlow("")
    val folder: StateFlow<String> = mFolder.asStateFlow()

    fun selectAudio(formatId: String) {
        mAudioId.value = formatId
        mSelected.value = 0
    }

    fun setFolder(path: String) {
        mFolder.value = path
    }

    fun setSubtitles(mode: SubtitleMode) {
        mSubtitles.value = mode
    }

    fun setName(name: String?) {
        mName.value = name
    }

    fun setClip(range: ClipRange?) {
        mClip.value = range
    }

    /** Per-link choices start over with every new link. */
    private fun resetChoices() {
        mName.value = null
        mClip.value = null
        mSubtitles.value = SubtitleMode.None
        mAudioId.value = ""
    }

    private var fetchJob: Job? = null
    private var activeUrl: String = ""
    private val cache = LinkedHashMap<String, HomeUiState.Ready>()

    fun onUrlChange(text: String) {
        mUrl.value = text
        val matched = matchUrlFromString(text)
        if (matched.isEmpty()) {
            cancelFetch()
            activeUrl = ""
            mState.value = HomeUiState.Idle
            return
        }
        if (matched == activeUrl && mState.value !is HomeUiState.Error) return
        if (matched != activeUrl) resetChoices()
        activeUrl = matched
        cache[matched]?.let {
            cancelFetch()
            show(it)
            return
        }
        cancelFetch()
        mDestination.value = null
        mState.value = HomeUiState.Fetching(matched)
        fetchJob =
            viewModelScope.launch {
                delay(DEBOUNCE_MS)
                // Plain files skip yt-dlp; short links are followed to show where they go.
                val probe =
                    if (skipsProbe(matched)) null
                    else
                        withContext(Dispatchers.IO) {
                            withTimeoutOrNull(PROBE_TIMEOUT_MS) {
                                com.mo3gza.downit.download.DirectProbe.probe(matched).getOrNull()
                            }
                        }
                if (activeUrl != matched) return@launch
                if (probe?.isFile == true) {
                    mDestination.value = probe.finalUrl.takeIf { probe.redirected }
                    mState.value = HomeUiState.File(matched, probe)
                    return@launch
                }
                mDestination.value = probe?.finalUrl?.takeIf { probe.redirected }
                // A page, not a file: now it's yt-dlp reading the video.
                mState.value = HomeUiState.Fetching(matched, checking = false)
                val target = mDestination.value ?: matched
                val result =
                    withContext(Dispatchers.IO) {
                        // The real address first (yt-dlp then knows the site); the link as given if that fails.
                        read(target).let { if (it.isFailure && target != matched && activeUrl == matched) read(matched) else it }
                    }
                if (activeUrl != matched) return@launch
                result
                    .onSuccess { (info, source) ->
                        val ready = buildReady(matched, info).copy(source = source)
                        cache[matched] = ready
                        if (cache.size > CACHE_SIZE) cache.remove(cache.keys.first())
                        show(ready)
                    }
                    .onFailure { fail(matched, it) }
            }
    }

    private fun read(link: String, source: LinkSource = LinkSource()): Result<Pair<VideoInfo, LinkSource>> {
        val wanted = activeUrl
        return DownloadUtil.fetchWithFallbacks(
            url = link,
            taskKey = TASK_KEY,
            preferences =
                DownloadUtil.DownloadPreferences.createFromPreferences().copy(extractAudio = false, autoSubtitle = false),
            source = source,
            stillWanted = { activeUrl == wanted },
        )
    }

    private var lastPick: BrowserPick? = null

    /**
     * Something picked in the in-app browser: a stream found on a page, or the page itself after
     * signing in. It is asked for like the browser did: same page before it, name and cookies.
     */
    fun open(pick: BrowserPick) {
        cancelFetch()
        resetChoices()
        lastPick = pick
        val link = pick.url
        activeUrl = link
        mUrl.value = link
        mDestination.value = null
        mName.value = pick.title.takeIf { it.isNotBlank() }
        mState.value = HomeUiState.Fetching(link, checking = false)
        fetchJob =
            viewModelScope.launch {
                val result =
                    withContext(Dispatchers.IO) {
                        com.mo3gza.downit.util.WebCookies.refreshCookiesFile()
                        read(link, LinkSource(referer = pick.referer, userAgent = pick.userAgent))
                    }
                if (activeUrl != link) return@launch
                result
                    .onSuccess { (info, source) ->
                        // A stream is called "master" or "index": the page's title says what it is.
                        val named = if (pick.title.isBlank()) info else info.copy(title = pick.title)
                        show(buildReady(link, named).copy(source = source))
                    }
                    .onFailure { fail(link, it) }
            }
    }

    private fun fail(link: String, error: Throwable) {
        val offline = App.connectivityManager.activeNetwork == null
        mState.value = HomeUiState.Error(link, if (offline) FetchFailure.Offline else FetchFailure.from(error))
    }

    fun retry() {
        val current = mUrl.value
        lastPick?.takeIf { it.url == current }?.let {
            open(it)
            return
        }
        activeUrl = ""
        onUrlChange(current)
    }

    fun clear() {
        cancelFetch()
        activeUrl = ""
        mDestination.value = null
        resetChoices()
        mUrl.value = ""
        mState.value = HomeUiState.Idle
    }

    fun select(height: Int) {
        mSelected.value = height
    }

    fun toggleFavorite(height: Int) {
        val newValue = if (mFavorite.value == height) 0 else height
        mFavorite.value = newValue
        FAVORITE_QUALITY.updateInt(newValue)
    }

    private fun show(ready: HomeUiState.Ready) {
        mSelected.value = pickDefault(ready.qualities, mFavorite.value)
        mState.value = ready
    }

    private fun cancelFetch() {
        fetchJob?.cancel()
        fetchJob = null
        // The coroutine ending does not stop yt-dlp's Python process; destroy it.
        runCatching { YoutubeDL.destroyProcessById(TASK_KEY) }
    }

    override fun onCleared() {
        cancelFetch()
    }

    companion object {
        private const val TASK_KEY = "HomeFetch"
        private const val DEBOUNCE_MS = 500L
        private const val CACHE_SIZE = 8
        private const val PROBE_TIMEOUT_MS = 6000L

        /** Sites yt-dlp knows well: asking them first only adds a round trip. */
        private val noProbeHosts =
            setOf("youtube.com", "m.youtube.com", "music.youtube.com", "youtu.be", "instagram.com", "x.com", "twitter.com", "facebook.com", "tiktok.com")

        private fun skipsProbe(url: String): Boolean =
            runCatching { java.net.URI(url).host.orEmpty().lowercase().removePrefix("www.") in noProbeHosts }
                .getOrDefault(false)

        /** Video heights and sizes from the formats yt-dlp reported, highest first. */
        internal fun buildReady(url: String, info: VideoInfo): HomeUiState.Ready {
            val formats = info.formats.orEmpty()
            val audioSize =
                formats.filter { it.isAudioOnly() }.maxOfOrNull { it.size() } ?: 0.0
            val byHeight =
                formats
                    .filter { it.containsVideo() && (it.height ?: 0.0) > 0.0 }
                    .groupBy { it.height!!.toInt() }
            val qualities =
                byHeight
                    .map { (height, list) ->
                        val best = list.maxBy { it.size() }
                        val video = best.size()
                        val needsAudio = list.none { it.containsAudio() }
                        val width = list.firstNotNullOfOrNull { it.width?.toInt()?.takeIf { w -> w > 0 } } ?: height
                        QualityOption(
                            height,
                            video + if (needsAudio) audioSize else 0.0,
                            label = minOf(width, height),
                            ext = best.videoExt?.takeIf { it.isNotEmpty() && it != "none" } ?: best.ext.orEmpty(),
                        )
                    }
                    .sortedByDescending { it.height }
                    .ifEmpty {
                        // A video whose height nobody tells still is a video, not "audio only".
                        val video = formats.filter { it.containsVideo() }
                        if (video.isEmpty()) emptyList()
                        else {
                            val best = video.maxBy { it.size() }
                            val ext = best.videoExt?.takeIf { it.isNotEmpty() && it != "none" } ?: best.ext.orEmpty()
                            listOf(QualityOption(QualityOption.UNKNOWN_HEIGHT, best.size(), ext = ext))
                        }
                    }
            return HomeUiState.Ready(url, info, qualities, audioSize, audioOptions(formats))
        }

        /** Audio-only streams, one per format and bitrate, best first (at most 4). */
        internal fun audioOptions(formats: List<Format>): List<AudioOption> =
            formats
                .filter { it.containsAudio() && !it.containsVideo() && !it.formatId.isNullOrEmpty() }
                .map { f ->
                    val ext = f.audioExt?.takeIf { it.isNotEmpty() && it != "none" } ?: f.ext.orEmpty()
                    AudioOption(f.formatId!!, ((f.abr ?: f.tbr ?: 0.0) + 0.5).toInt(), ext, f.size())
                }
                .groupBy { it.ext to it.abr }
                .map { (_, same) -> same.maxBy { it.sizeBytes } }
                .sortedWith(compareByDescending<AudioOption> { it.abr }.thenByDescending { it.sizeBytes })
                .take(4)

        /**
         * The favourite (or the nearest below it), else the best up to 1080p, else the best.
         * Compared by [QualityOption.label], so a phone video's 1080p counts as 1080p.
         */
        internal fun pickDefault(qualities: List<QualityOption>, favorite: Int): Int {
            if (qualities.isEmpty()) return 0
            if (favorite > 0) {
                qualities.firstOrNull { it.label <= favorite }?.let { return it.height }
                return qualities.last().height
            }
            return qualities.firstOrNull { it.label <= 1080 }?.height ?: qualities.last().height
        }

        private fun Format.size(): Double = fileSize ?: fileSizeApprox ?: 0.0
    }
}
