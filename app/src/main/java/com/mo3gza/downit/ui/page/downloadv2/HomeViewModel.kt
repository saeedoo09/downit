package com.mo3gza.downit.ui.page.downloadv2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.FAVORITE_QUALITY
import com.mo3gza.downit.util.Format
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

/** One video quality the link offers: a height in pixels and its approximate size. */
data class QualityOption(val height: Int, val sizeBytes: Double)

sealed interface HomeUiState {
    data object Idle : HomeUiState

    data class Fetching(val url: String) : HomeUiState

    data class Ready(
        val url: String,
        val info: VideoInfo,
        /** Every video height available, highest first. */
        val qualities: List<QualityOption>,
        /** Approximate size of the audio-only download, 0 when unknown. */
        val audioSize: Double,
    ) : HomeUiState

    data class Error(val url: String) : HomeUiState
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
        activeUrl = matched
        cache[matched]?.let {
            cancelFetch()
            show(it)
            return
        }
        cancelFetch()
        mState.value = HomeUiState.Fetching(matched)
        fetchJob =
            viewModelScope.launch {
                delay(DEBOUNCE_MS)
                val result =
                    withContext(Dispatchers.IO) {
                        DownloadUtil.fetchVideoInfoFromUrl(
                            url = matched,
                            taskKey = TASK_KEY,
                            preferences =
                                DownloadUtil.DownloadPreferences.createFromPreferences()
                                    .copy(extractAudio = false, autoSubtitle = false),
                        )
                    }
                if (activeUrl != matched) return@launch
                result
                    .onSuccess { info ->
                        val ready = buildReady(matched, info)
                        cache[matched] = ready
                        if (cache.size > CACHE_SIZE) cache.remove(cache.keys.first())
                        show(ready)
                    }
                    .onFailure { mState.value = HomeUiState.Error(matched) }
            }
    }

    fun retry() {
        val current = mUrl.value
        activeUrl = ""
        onUrlChange(current)
    }

    fun clear() {
        cancelFetch()
        activeUrl = ""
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
                        val video = list.maxOf { it.size() }
                        val needsAudio = list.none { it.containsAudio() }
                        QualityOption(height, video + if (needsAudio) audioSize else 0.0)
                    }
                    .sortedByDescending { it.height }
            return HomeUiState.Ready(url, info, qualities, audioSize)
        }

        /** The favourite (or the nearest below it), else the best up to 1080p, else the best. */
        internal fun pickDefault(qualities: List<QualityOption>, favorite: Int): Int {
            if (qualities.isEmpty()) return 0
            if (favorite > 0) {
                qualities.firstOrNull { it.height <= favorite }?.let { return it.height }
                return qualities.last().height
            }
            return qualities.firstOrNull { it.height <= 1080 }?.height ?: qualities.last().height
        }

        private fun Format.size(): Double = fileSize ?: fileSizeApprox ?: 0.0
    }
}
