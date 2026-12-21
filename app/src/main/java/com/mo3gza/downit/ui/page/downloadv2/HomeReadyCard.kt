package com.mo3gza.downit.ui.page.downloadv2

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.download.ScheduleChoice
import com.mo3gza.downit.ui.common.AsyncImageImpl
import com.mo3gza.downit.ui.component.DownitCircleButton
import com.mo3gza.downit.ui.component.DownitDownloadButton
import com.mo3gza.downit.ui.component.DownitModalBottomSheet
import com.mo3gza.downit.ui.component.DownitPillButton
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.component.KeptSegmented
import com.mo3gza.downit.ui.component.rememberDownitTick
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.downitCard
import com.mo3gza.downit.ui.theme.hairline
import com.mo3gza.downit.ui.theme.micro
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.MERGE_OUTPUT_MKV
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.ToastUtil
import com.mo3gza.downit.util.toCompactSize
import com.mo3gza.downit.util.toDurationText
import java.io.File

/**
 * The download card under the link box: it fills the screen down to the nav, so nothing
 * needs a scroll. The video in one row, the name, Video or Audio only, the qualities in one
 * row of chips (each with its format and size), the subtitles, "Cut a part" (its handles
 * open in a sheet), where it is saved with the free space, then schedule, Queue and
 * Download. On a small screen or with big text only the middle of the card scrolls.
 */
@Composable
internal fun ReadyCard(
    state: HomeUiState.Ready,
    name: String,
    selectedHeight: Int,
    favoriteHeight: Int,
    subtitles: SubtitleMode,
    clip: ClipRange?,
    actions: HomeActions,
    modifier: Modifier = Modifier,
    folder: String = "",
    audioFormatId: String = "",
) {
    val duration = state.info.duration?.toInt() ?: 0
    val audio = selectedHeight == 0
    var cutOpen by rememberSaveable { mutableStateOf(false) }
    var folderOpen by rememberSaveable { mutableStateOf(false) }
    var scheduleOpen by rememberSaveable { mutableStateOf(false) }
    val need = HomeDownload.expectedBytes(state, selectedHeight, audioFormatId)
    val defaultDir = remember(audio) { runCatching { HomeDownload.defaultDir(audio) }.getOrDefault("") }
    val dir = folder.ifBlank { defaultDir }
    // A volume that reports no size counts as unknown, not as full.
    val space = remember(dir) { if (dir.isEmpty()) null else spaceOf(File(dir))?.takeIf { it.second > 0 } }
    val enough = space == null || need <= 0 || need < space.first

    // The card is sized to fit one screen: a large system font would push its last rows out
    // of sight, so inside it text grows no bigger than the default size.
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1f))) {
    Column(modifier = modifier.fillMaxSize().downitCard().padding(10.dp)) {
        Column(
            modifier = Modifier.weight(1f, fill = true).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VideoHeaderRow(state)
            if (state.count > 1) PageVideosLine(state.count, actions.onMoreFormats)
            com.mo3gza.downit.ui.component.KeptSearchField(
                value = name,
                onValueChange = actions.onNameChange,
                placeholder = stringResource(R.string.file_name),
                leadingIcon = DownitIcons.Edit,
                imeAction = androidx.compose.ui.text.input.ImeAction.Done,
                compact = true,
            )
            if (state.qualities.isNotEmpty()) ModeRow(state, audio, favoriteHeight, audioFormatId, actions)
            if (audio) AudioChips(state, audioFormatId, actions)
            else QualityChips(state, selectedHeight, favoriteHeight, subtitles, actions)
            if (!audio) {
                // The subtitles icon names the row; no label line above it.
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        DownitIcons.Subtitles,
                        contentDescription = stringResource(R.string.subtitles_chip),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 6.dp).size(20.dp),
                    )
                    KeptSegmented(
                        options =
                            listOf(
                                stringResource(R.string.subtitles_none),
                                stringResource(R.string.subtitles_embedded),
                                stringResource(R.string.subtitles_separate),
                            ),
                        selectedIndex = subtitles.ordinal,
                        onSelect = { actions.onSubtitlesChange(SubtitleMode.entries[it]) },
                        compact = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (duration > 2) {
                CutRow(
                    clip = clip,
                    onToggle = { on ->
                        actions.onClipChange(if (on) ClipRange(0, duration) else null)
                        cutOpen = on
                    },
                    onOpen = { cutOpen = true },
                )
            }
            FolderRow(dir = dir, need = need, space = space, enough = enough, onClick = { folderOpen = true })
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DownitCircleButton(
                icon = DownitIcons.Schedule,
                contentDescription = stringResource(R.string.schedule),
                tint = MaterialTheme.colorScheme.primary,
                onClick = { scheduleOpen = true },
            )
            DownitPillButton(
                text = stringResource(R.string.queue_add),
                icon = DownitIcons.PlaylistAdd,
                height = 52.dp,
                onClick = actions.onQueue,
            )
            DownitDownloadButton(
                modifier = Modifier.weight(1f),
                // Size and space are on the folder line (red when it won't fit); the button
                // stays one word, and the space question still comes up on tap.
                text = stringResource(R.string.download),
                onClick = actions.onDownload,
            )
        }
    }
    }
    if (cutOpen && clip != null) {
        CutSheet(duration = duration, clip = clip, onChange = actions.onClipChange, onDismiss = { cutOpen = false })
    }
    if (folderOpen) {
        FolderSheet(
            current = dir,
            defaultDir = defaultDir,
            onPick = { path ->
                if (path != defaultDir) rememberFolder(path)
                actions.onFolder(if (path == defaultDir) "" else path)
                folderOpen = false
            },
            onDismiss = { folderOpen = false },
        )
    }
    if (scheduleOpen) {
        ScheduleSheet(
            onPick = {
                scheduleOpen = false
                actions.onSchedule(it)
            },
            onDismiss = { scheduleOpen = false },
        )
    }
}

/** Video or Audio only; while on video, the long-press hint sits beside it until a favorite exists. */
@Composable
private fun ModeRow(state: HomeUiState.Ready, audio: Boolean, favoriteHeight: Int, audioFormatId: String, actions: HomeActions) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KeptSegmented(
            options = listOf(stringResource(R.string.video), stringResource(R.string.mode_audio_only)),
            selectedIndex = if (audio) 1 else 0,
            onSelect = {
                if (it == 1) actions.onSelectAudio(audioFormatId)
                else actions.onSelect(HomeViewModel.pickDefault(state.qualities, favoriteHeight))
            },
            compact = true,
            modifier = Modifier.width(196.dp).height(40.dp),
        )
        if (!audio && favoriteHeight <= 0)
            Text(
                text = stringResource(R.string.favorite_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
    }
}

/** Where the file goes, the space it takes and what's free; red when it won't fit. */
@Composable
private fun FolderRow(dir: String, need: Long, space: Pair<Long, Long>?, enough: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tick = rememberDownitTick()
    val shape = DownitShapes.row
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clip(shape)
                .background(colors.surfaceContainer)
                .then(if (enough) Modifier else Modifier.border(1.dp, colors.error.copy(alpha = 0.6f), shape))
                .clickable(role = Role.Button) {
                    tick()
                    onClick()
                }
                .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(DownitIcons.Folder, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Text(
                text = shortPath(dir),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, textDirection = TextDirection.Ltr),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.card_change),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = accentText,
            )
        }
        if (space != null && space.second > 0) {
            val (free, total) = space
            val used = (1f - free.toFloat() / total).coerceIn(0f, 1f)
            val adds = (minOf(need, free).toFloat() / total).coerceIn(0f, 1f - used)
            val needColor = if (enough) colors.primary else colors.error
            // Used space, then (in color) what this download adds.
            Box(Modifier.fillMaxWidth().height(4.dp).clip(DownitShapes.capsule).background(colors.surfaceVariant)) {
                if (need > 0)
                    Box(Modifier.fillMaxWidth((used + adds).coerceAtLeast(used + 0.015f).coerceAtMost(1f)).fillMaxHeight().background(needColor))
                Box(Modifier.fillMaxWidth(used).fillMaxHeight().background(colors.onSurfaceVariant.copy(alpha = 0.55f)))
            }
            Text(
                text =
                    when {
                        !enough -> stringResource(R.string.space_not_enough, need.toCompactSize(), free.toCompactSize())
                        need > 0 -> stringResource(R.string.space_will_take, need.toCompactSize(), free.toCompactSize(), total.toCompactSize())
                        else -> stringResource(R.string.card_free_of, free.toCompactSize(), total.toCompactSize())
                    },
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = if (enough) colors.onSurfaceVariant else colors.error,
            )
        }
    }
}

/** The usual folder, the last ones used and "Choose another folder", each with its free space. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FolderSheet(current: String, defaultDir: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val options = remember(defaultDir) { (listOf(defaultDir) + recentFolders()).filter { it.isNotBlank() }.distinct().take(4) }
    val picker =
        rememberLauncherForActivityResult(
            object : ActivityResultContracts.OpenDocumentTree() {
                override fun createIntent(context: Context, input: Uri?): Intent =
                    super.createIntent(context, input).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }
        ) { uri ->
            uri?.let { onPick(FileUtil.getRealPath(it)) }
        }
    DownitModalBottomSheet(onDismissRequest = onDismiss, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.card_section_folder),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            options.forEach { path ->
                val selected = path == current
                val space = remember(path) { spaceOf(File(path)) }
                SheetRow(
                    icon = DownitIcons.Folder,
                    title = shortPath(path),
                    ltrTitle = true,
                    desc = space?.let { (free, total) -> stringResource(R.string.card_free_of, free.toCompactSize(), total.toCompactSize()) },
                    selected = selected,
                    onClick = { onPick(path) },
                )
            }
            SheetRow(
                icon = DownitIcons.Add,
                title = stringResource(R.string.card_other_folder),
                desc = null,
                selected = false,
                accent = true,
                onClick = { picker.launch(null) },
            )
        }
    }
}

/** "When should it start?": in an hour, tonight or on Wi-Fi. "Queue" covers "later". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleSheet(onPick: (ScheduleChoice) -> Unit, onDismiss: () -> Unit) {
    val choices =
        listOf(
            Triple(ScheduleChoice.InOneHour, R.string.schedule_in_hour, R.string.card_when_hour_desc),
            Triple(ScheduleChoice.Tonight, R.string.card_when_tonight, R.string.card_when_tonight_desc),
            Triple(ScheduleChoice.OnWifi, R.string.card_when_wifi, R.string.card_when_wifi_desc),
        )
    DownitModalBottomSheet(onDismissRequest = onDismiss, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.card_when_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            choices.forEach { (choice, title, desc) ->
                SheetRow(
                    icon = if (choice == ScheduleChoice.OnWifi) DownitIcons.Wifi else DownitIcons.Schedule,
                    title = stringResource(title),
                    desc = stringResource(desc),
                    selected = false,
                    onClick = { onPick(choice) },
                )
            }
        }
    }
}

@Composable
private fun SheetRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String?,
    selected: Boolean,
    onClick: () -> Unit,
    ltrTitle: Boolean = false,
    accent: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val shape = DownitShapes.row
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(shape)
                .background(colors.surfaceContainer)
                .then(if (selected) Modifier.border(1.dp, accentText, shape) else Modifier)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, tint = if (accent) accentText else colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    textDirection = if (ltrTitle) TextDirection.Ltr else TextDirection.Content,
                ),
                color = if (accent) accentText else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (desc != null)
                Text(desc, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1)
        }
        if (selected) Icon(DownitIcons.Check, null, tint = accentText, modifier = Modifier.size(18.dp))
    }
}

/** Thumbnail beside the title, the channel and the length. */
@Composable
internal fun VideoHeaderRow(state: HomeUiState.Ready) {
    val info = state.info
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier =
                Modifier.size(width = 104.dp, height = 58.dp).clip(DownitShapes.inner(10.dp)).background(DownitColors.Navy)
        ) {
            if (!info.thumbnail.isNullOrEmpty())
                AsyncImageImpl(
                    model = info.thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            val duration = info.duration?.toInt() ?: 0
            if (duration > 0)
                Text(
                    text = duration.toDurationText(),
                    color = Color.White,
                    style = MaterialTheme.typography.micro,
                    modifier =
                        Modifier.align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .clip(DownitShapes.capsule)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = info.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val uploader = (info.uploader ?: info.channel)?.takeIf { it.isNotEmpty() && it != "null" }
            if (uploader != null)
                Text(
                    text = uploader,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
        }
    }
}

/** The link holds more than the video shown: how many, and the way to pick them. */
@Composable
internal fun PageVideosLine(count: Int, onClick: () -> Unit) {
    val tick = rememberDownitTick()
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(DownitShapes.row)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                .clickable(role = Role.Button) {
                    tick()
                    onClick()
                }
                .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(DownitIcons.List, null, tint = accentText, modifier = Modifier.size(18.dp))
        Text(
            text = stringResource(R.string.page_videos, count.toString()),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = accentText,
        )
    }
}

/** "MP4 · 245 MB": the format the file ends up in, then its size. */
private fun chipLine(ext: String, size: Double): String =
    listOfNotNull(ext.uppercase().takeIf { it.isNotEmpty() }, size.takeIf { it > 0 }?.toLong()?.toCompactSize()).joinToString(" · ")

/** Every video quality in one sideways row, then "More formats". A long press makes one the favorite. */
@Composable
private fun QualityChips(
    state: HomeUiState.Ready,
    selectedHeight: Int,
    favoriteHeight: Int,
    subtitles: SubtitleMode,
    actions: HomeActions,
) {
    val context = LocalContext.current
    // Embedded subtitles, or the MKV setting, put the video in an MKV.
    val mkv = remember(subtitles) { subtitles == SubtitleMode.Embedded || runCatching { MERGE_OUTPUT_MKV.getBoolean() }.getOrDefault(false) }
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.qualities.forEach { q ->
            val label = q.title()
            QualityChip(
                title = label,
                line = chipLine(if (mkv) "mkv" else q.ext, q.sizeBytes),
                selected = selectedHeight == q.height,
                favorite = favoriteHeight == q.label,
                onClick = { actions.onSelect(q.height) },
                onLongClick = if (q.unknown) null else ({
                    val clearing = favoriteHeight == q.label
                    actions.onToggleFavorite(q.label)
                    actions.onSelect(q.height)
                    ToastUtil.makeToast(
                        if (clearing) context.getString(R.string.favorite_cleared)
                        else context.getString(R.string.favorite_set_to, label)
                    )
                }),
            )
        }
        MoreFormatsChip(actions.onMoreFormats)
    }
}

/** Audio only: MP3 (converted, as the settings say), then each stream the site offers in kbps. */
@Composable
private fun AudioChips(state: HomeUiState.Ready, audioFormatId: String, actions: HomeActions) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QualityChip(
            title = "MP3",
            line = chipLine("", state.audioSize),
            selected = audioFormatId.isEmpty(),
            favorite = false,
            icon = DownitIcons.Music,
            onClick = { actions.onSelectAudio("") },
            onLongClick = null,
        )
        state.audioOptions.forEach { a ->
            QualityChip(
                // Latin digits, like the sizes beside it.
                title = if (a.abr > 0) "${a.abr} kbps" else a.ext.uppercase(),
                line = chipLine(if (a.abr > 0) a.ext else "", a.sizeBytes),
                selected = audioFormatId == a.formatId,
                favorite = false,
                onClick = { actions.onSelectAudio(a.formatId) },
                onLongClick = null,
            )
        }
        MoreFormatsChip(actions.onMoreFormats)
    }
}

/** The last chip: every stream, in the More formats page. */
@Composable
private fun MoreFormatsChip(onClick: () -> Unit) {
    val tick = rememberDownitTick()
    val shape = DownitShapes.row
    Row(
        modifier =
            Modifier.heightIn(min = 52.dp)
                .clip(shape)
                .border(1.dp, hairline, shape)
                .clickable(role = Role.Button) {
                    tick()
                    onClick()
                }
                .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(DownitIcons.Tune, null, tint = accentText, modifier = Modifier.size(16.dp))
        Text(
            text = stringResource(R.string.formats_more_chip),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = accentText,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QualityChip(
    title: String,
    line: String,
    selected: Boolean,
    favorite: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    val colors = MaterialTheme.colorScheme
    val tick = rememberDownitTick()
    val shape = DownitShapes.row
    val favoriteText = stringResource(R.string.favorite_quality_set)
    Column(
        modifier =
            Modifier.heightIn(min = 52.dp)
                .clip(shape)
                .background(if (selected) colors.primary else colors.surfaceContainer)
                .then(if (selected) Modifier else Modifier.border(1.dp, hairline, shape))
                .combinedClickable(
                    role = Role.RadioButton,
                    onClick = {
                        tick()
                        onClick()
                    },
                    onLongClick =
                        onLongClick?.let {
                            {
                                tick()
                                it()
                            }
                        },
                )
                .semantics { if (favorite) contentDescription = "$title, $favoriteText" }
                .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val content = if (selected) colors.onPrimary else colors.onSurface
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (icon != null) Icon(icon, null, tint = content, modifier = Modifier.size(16.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = content)
            if (favorite) Icon(DownitIcons.StarFilled, null, tint = content, modifier = Modifier.size(14.dp))
        }
        if (line.isNotEmpty())
            Text(
                text = line,
                style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr, fontFeatureSettings = "tnum"),
                color = content.copy(alpha = 0.75f),
            )
    }
}

/** "Cut a part" in one slim line; once on, the range shows and a tap reopens the sheet. */
@Composable
private fun CutRow(clip: ClipRange?, onToggle: (Boolean) -> Unit, onOpen: () -> Unit) {
    val tick = rememberDownitTick()
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(DownitShapes.row)
                .clickable {
                    tick()
                    if (clip != null) onOpen() else onToggle(true)
                }
                .padding(start = 6.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(DownitIcons.ContentCut, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Text(
            text = stringResource(R.string.cut_part),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (clip != null)
            Text(
                text = stringResource(R.string.cut_range, clock(clip.start), clock(clip.end)),
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        else Spacer(Modifier.weight(1f))
        // The switch alone turns it off; the rest of the line opens the handles.
        Box(
            Modifier.clip(DownitShapes.capsule).clickable(role = Role.Switch) {
                tick()
                onToggle(clip == null)
            }.padding(6.dp)
        ) {
            com.mo3gza.downit.ui.component.DownitSwitch(checked = clip != null)
        }
    }
}

/** The handles for "Cut a part", in their own sheet so the card stays put. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CutSheet(duration: Int, clip: ClipRange, onChange: (ClipRange?) -> Unit, onDismiss: () -> Unit) {
    DownitModalBottomSheet(onDismissRequest = onDismiss, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.cut_pick),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.cut_range, clock(clip.start), clock(clip.end)),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary,
            )
            RangeSlider(
                value = clip.start.toFloat()..clip.end.toFloat(),
                onValueChange = { r ->
                    val start = r.start.toInt()
                    val end = r.endInclusive.toInt().coerceAtLeast(start + 1)
                    onChange(clip.copy(start = start, end = end.coerceAtMost(duration)))
                },
                valueRange = 0f..duration.toFloat(),
            )
            Row {
                Text(clock(0), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text(clock(duration), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(Modifier.fillMaxWidth().downitCard().padding(horizontal = 4.dp)) {
                DownitSwitchRow(
                    title = stringResource(R.string.cut_accurate),
                    checked = clip.accurate,
                    onCheckedChange = { onChange(clip.copy(accurate = it)) },
                )
            }
            Spacer(Modifier.height(4.dp))
            DownitDownloadButton(text = stringResource(R.string.done), onClick = onDismiss)
        }
    }
}
