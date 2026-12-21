package com.mo3gza.downit.ui.page.downloadv2

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mo3gza.downit.R
import com.mo3gza.downit.database.objects.CommandTemplate
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.download.TaskFactory
import com.mo3gza.downit.ui.component.DownitChoiceRow
import com.mo3gza.downit.ui.component.DownitNavRow
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitPillButton
import com.mo3gza.downit.ui.component.DownitRow
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.KeptSegmented
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.util.DatabaseUtil
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.Format
import com.mo3gza.downit.util.PlaylistResult
import com.mo3gza.downit.util.makeToast
import com.mo3gza.downit.util.toCompactSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.koin.compose.koinInject

/** What Home already picked; this page only refines it. */
data class HomePicks(
    val height: Int,
    val subtitles: SubtitleMode,
    val name: String?,
    val clip: ClipRange?,
    /** Folder picked in the card; "" = the usual folder. */
    val folder: String = "",
)

/** The yt-dlp `-f` value for a pick on this page; "" leaves the choice to the quality on Home. */
internal fun formatStringFor(audioOnly: Boolean, video: Format?, audio: Format?, height: Int): String {
    val a = audio?.formatId
    if (audioOnly) return a.orEmpty()
    val v = video?.formatId
    return when {
        v == null && a == null -> formatForHeight(height)
        v == null -> "bv*[height<=$height]+$a/bv*+$a"
        video.containsAudio() -> v
        else -> "$v+${a ?: "ba"}"
    }
}

/** True for links that name a playlist (YouTube's `list=`), or info that came from one. */
internal fun isPlaylistLink(url: String, ready: HomeUiState.Ready): Boolean =
    ready.info.playlist != null || url.toHttpUrlOrNull()?.queryParameter("list")?.isNotBlank() == true

private fun Format.size(): Long = (fileSize ?: fileSizeApprox ?: 0.0).toLong()

private fun Format.videoTitle(): String {
    val h = height?.toInt()
    val f = fps?.toInt()
    return when {
        h != null && h > 0 -> "${h}p" + if (f != null && f > 30) f.toString() else ""
        !resolution.isNullOrBlank() -> resolution
        else -> formatNote ?: formatId.orEmpty()
    }
}

private fun Format.audioTitle(): String =
    abr?.takeIf { it > 0 }?.let { "${it.toInt()} kbps" } ?: formatNote ?: formatId.orEmpty()

private fun Format.details(codec: String?): String =
    listOfNotNull(
            ext?.takeIf { it.isNotBlank() },
            codec?.substringBefore('.')?.takeIf { it.isNotBlank() && it != "none" },
            formatNote?.takeIf { it.isNotBlank() },
            size().takeIf { it > 0 }?.toCompactSize(),
        )
        .distinct()
        .joinToString(" · ")

/**
 * "More formats": every stream the site offers, the playlist this video sits
 * in, and the user's command templates. Opened from Home with the link
 * already read, so nothing is fetched again except a playlist.
 */
@Composable
fun MoreFormatsPage(
    ready: HomeUiState.Ready,
    picks: HomePicks,
    onDismiss: () -> Unit,
    onQueued: () -> Unit,
    downloader: DownloaderV2 = koinInject(),
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        MoreFormatsContent(ready, picks, onDismiss, onQueued, downloader)
    }
}

@Composable
internal fun MoreFormatsContent(
    ready: HomeUiState.Ready,
    picks: HomePicks,
    onDismiss: () -> Unit,
    onQueued: () -> Unit,
    downloader: DownloaderV2,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val formats = ready.info.formats.orEmpty()
    val videoFormats =
        remember(formats) {
            formats
                .filter { it.containsVideo() && !it.formatId.isNullOrBlank() }
                .sortedWith(compareByDescending<Format> { it.height ?: 0.0 }.thenByDescending { it.tbr ?: 0.0 })
        }
    val audioFormats =
        remember(formats) {
            formats
                .filter { it.isAudioOnly() && it.containsAudio() && !it.formatId.isNullOrBlank() }
                .sortedByDescending { it.abr ?: it.tbr ?: 0.0 }
        }

    var audioOnly by remember { mutableStateOf(picks.height == 0) }
    var video by remember { mutableStateOf<Format?>(null) }
    var audio by remember { mutableStateOf<Format?>(null) }
    val showAudio = audioOnly || video == null || video?.containsAudio() == false

    var playlist by remember { mutableStateOf<PlaylistResult?>(null) }
    var playlistLoading by remember { mutableStateOf(false) }
    val templates by remember { DatabaseUtil.getTemplateFlow() }.collectAsState(initial = emptyList())

    fun preferences(): DownloadUtil.DownloadPreferences {
        val height = if (audioOnly) 0 else picks.height.takeIf { it > 0 } ?: 1080
        val base = homeDownloadPreferences(height, picks.subtitles, picks.name, picks.clip, folder = picks.folder, source = ready.source)
        return base.copy(formatIdString = formatStringFor(audioOnly, video, audio, height))
    }

    fun download() {
        val prefs = preferences()
        val info = ready.info.let { i -> picks.name?.takeIf { it.isNotBlank() }?.let { i.copy(title = it) } ?: i }
        val chosen = listOfNotNull(video.takeIf { !audioOnly }, audio.takeIf { showAudio })
        val view =
            Task.ViewState.fromVideoInfo(info)
                .copy(
                    videoFormats = chosen.filter { it.containsVideo() },
                    audioOnlyFormats = chosen.filter { it.isAudioOnly() },
                )
        downloader.enqueue(Task(url = ready.url, preferences = prefs), Task.State(Task.DownloadState.ReadyWithInfo, info, view))
        context.makeToast(startedText(downloader))
        onQueued()
    }

    fun runCommand(template: CommandTemplate) {
        downloader.enqueue(
            Task(url = ready.url, type = Task.TypeInfo.CustomCommand(template = template), preferences = preferences())
        )
        context.makeToast(R.string.mo_command_started)
        onQueued()
    }

    fun openPlaylist() {
        if (playlistLoading) return
        playlistLoading = true
        scope.launch {
            val result =
                withContext(Dispatchers.IO) {
                    DownloadUtil.getPlaylistOrVideoInfo(playlistURL = ready.url, downloadPreferences = preferences())
                }
            playlistLoading = false
            val list = result.getOrNull() as? PlaylistResult
            if (list?.entries.isNullOrEmpty()) context.makeToast(R.string.mo_playlist_failed) else playlist = list
        }
    }

    val shownPlaylist = playlist
    if (shownPlaylist != null) {
        PlaylistPicker(
            result = shownPlaylist,
            onBack = { playlist = null },
            onDownload = { indexes ->
                val tasks =
                    TaskFactory.createWithPlaylistResult(
                        playlistUrl = ready.url,
                        indexList = indexes,
                        playlistResult = shownPlaylist,
                        preferences = preferences().copy(newTitle = "", outputTemplate = DownloadUtil.DownloadPreferences.createFromPreferences().outputTemplate),
                    )
                tasks.forEach { downloader.enqueue(it) }
                context.makeToast(startedText(downloader))
                onQueued()
            },
        )
        return
    }

    BackHandler(onBack = onDismiss)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DownitPage(title = stringResource(R.string.more_options), onNavigateBack = onDismiss) {
            // The other videos of the link come first: that is what most people open this for.
            if (isPlaylistLink(ready.url, ready)) {
                item {
                    DownitSection(stringResource(R.string.playlist)) {
                        DownitRow(
                            title = stringResource(R.string.mo_playlist_open),
                            description =
                                stringResource(if (playlistLoading) R.string.mo_playlist_loading else R.string.mo_playlist_desc),
                            icon = DownitIcons.List,
                            onClick = ::openPlaylist,
                        ) {
                            if (playlistLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            else Icon(DownitIcons.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                KeptSegmented(
                    options = listOf(stringResource(R.string.mo_video_tab), stringResource(R.string.mo_audio_tab)),
                    selectedIndex = if (audioOnly) 1 else 0,
                    onSelect = { audioOnly = it == 1 },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (videoFormats.isEmpty() && audioFormats.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.mo_no_formats),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
            if (!audioOnly && videoFormats.isNotEmpty()) {
                item {
                    DownitSection(stringResource(R.string.mo_video_section)) {
                        DownitChoiceRow(
                            title = stringResource(R.string.mo_best),
                            description = stringResource(R.string.mo_best_video_desc),
                            selected = video == null,
                            onClick = { video = null },
                        )
                        videoFormats.forEach { f ->
                            DownitChoiceRow(
                                title = f.videoTitle(),
                                description = f.details(f.vcodec) + if (!f.containsAudio()) "" else " · ♪",
                                selected = video?.formatId == f.formatId,
                                onClick = { video = f },
                            )
                        }
                    }
                }
            }
            if (showAudio && audioFormats.isNotEmpty()) {
                item {
                    DownitSection(stringResource(R.string.mo_audio_section)) {
                        DownitChoiceRow(
                            title = stringResource(R.string.mo_best),
                            description = stringResource(R.string.mo_best_audio_desc),
                            selected = audio == null,
                            onClick = { audio = null },
                        )
                        audioFormats.forEach { f ->
                            DownitChoiceRow(
                                title = f.audioTitle(),
                                description = f.details(f.acodec),
                                selected = audio?.formatId == f.formatId,
                                onClick = { audio = f },
                            )
                        }
                    }
                }
            }
            if (templates.isNotEmpty()) {
                item {
                    DownitSection(stringResource(R.string.commands)) {
                        Text(
                            text = stringResource(R.string.mo_commands_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                        templates.forEach { t ->
                            DownitNavRow(title = t.name, icon = DownitIcons.Terminal, onClick = { runCommand(t) })
                        }
                    }
                }
            }
            // Room for the button that floats over the list.
            item { Box(Modifier.padding(bottom = 64.dp)) }
        }
        DownitPillButton(
            text = stringResource(R.string.download),
            icon = DownitIcons.Download,
            filled = true,
            modifier =
                Modifier.align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(16.dp)
                    .fillMaxWidth(),
            onClick = ::download,
        )
    }
}

/** Every video of the playlist with a check each; "Download N" queues the picked ones. */
@Composable
private fun PlaylistPicker(result: PlaylistResult, onBack: () -> Unit, onDownload: (List<Int>) -> Unit) {
    val entries = result.entries.orEmpty()
    // 1-based, the way yt-dlp numbers playlist items.
    val picked = remember(result) { mutableStateListOf<Int>().apply { addAll(entries.indices.map { it + 1 }) } }
    BackHandler(onBack = onBack)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DownitPage(
            title = result.title ?: stringResource(R.string.playlist),
            onNavigateBack = onBack,
        ) {
            item {
                DownitSection(null) {
                    DownitChoiceRow(
                        title = stringResource(R.string.select_all),
                        description = stringResource(R.string.selected_count, picked.size),
                        selected = picked.size == entries.size,
                        onClick = {
                            if (picked.size == entries.size) picked.clear()
                            else {
                                picked.clear()
                                picked.addAll(entries.indices.map { it + 1 })
                            }
                        },
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    DownitSection(null) {
                        entries.forEachIndexed { i, entry ->
                            val index = i + 1
                            DownitChoiceRow(
                                title = entry.title ?: "${result.title.orEmpty()} $index",
                                description = listOfNotNull(entry.uploader ?: entry.channel, entry.duration?.takeIf { it > 0 }?.toInt()?.let { formatDuration(it) })
                                    .joinToString(" · ")
                                    .ifEmpty { null },
                                selected = index in picked,
                                onClick = { if (index in picked) picked.remove(index) else picked.add(index) },
                            )
                        }
                    }
                }
            }
            item { Box(Modifier.padding(bottom = 64.dp)) }
        }
        DownitPillButton(
            text = stringResource(R.string.mo_download_n, picked.size),
            icon = DownitIcons.Download,
            filled = true,
            enabled = picked.isNotEmpty(),
            modifier =
                Modifier.align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(16.dp)
                    .fillMaxWidth(),
            onClick = { onDownload(picked.sorted()) },
        )
    }
}

private fun formatDuration(seconds: Int): String {
    val h = seconds / 3600
    val m = seconds % 3600 / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(java.util.Locale.US, h, m, s) else "%d:%02d".format(java.util.Locale.US, m, s)
}
