package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.util.toCompactSize

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.AsyncImageImpl
import com.mo3gza.downit.ui.component.DownitBrandMark
import com.mo3gza.downit.ui.component.DownitDownloadButton
import com.mo3gza.downit.ui.component.DownitSwitch
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.isDownitDark
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.FloatingNavReservedHeight
import com.mo3gza.downit.ui.theme.accentWash
import com.mo3gza.downit.ui.theme.downitCard
import com.mo3gza.downit.ui.theme.glassCapsule
import com.mo3gza.downit.ui.theme.hairline
import com.mo3gza.downit.ui.theme.tintedRow
import com.mo3gza.downit.util.toDurationText
import com.mo3gza.downit.util.toFileSizeText

enum class TaskBadge {
    Done,
    Running,
    Fetching,
    Error,
    Canceled,
    Idle,
}

data class HomeTaskRow(
    val id: String,
    val title: String,
    val meta: String,
    val badge: TaskBadge,
    val progress: Float? = null,
    val isAudio: Boolean = false,
    /** Why it failed, shown in red under the name instead of the meta line. */
    val error: String? = null,
    /** Picks the tile icon; falls back to video/audio. */
    val kind: com.mo3gza.downit.util.FileKind? = null,
    /** Running: show a pause button. Paused: show a resume button. */
    val canPause: Boolean = false,
    val paused: Boolean = false,
    /** "Part 3 of 8" marks on the progress bar. */
    val parts: Int = 0,
)


/** What the Home screen needs from the outside; everything else is local UI state. */
data class HomeActions(
    val onUrlChange: (String) -> Unit,
    val onPaste: () -> Unit,
    val onClear: () -> Unit,
    val onRetry: () -> Unit,
    val onSelect: (Int) -> Unit,
    val onToggleFavorite: (Int) -> Unit,
    val onSubtitlesChange: (SubtitleMode) -> Unit,
    val onNameChange: (String) -> Unit = {},
    val onClipChange: (ClipRange?) -> Unit = {},
    val onDownload: () -> Unit,
    val onMoreFormats: () -> Unit,
    val onSchedule: (com.mo3gza.downit.download.ScheduleChoice) -> Unit = {},
)

/**
 * Downit home. Idle: the brand and the link box sit in the middle of the
 * screen. As soon as a link is pasted the box glides to the top and the
 * video appears in the middle, with every quality under it: 480/720/1080
 * up front, the rest (240p up to 2K/4K) under "Advanced options", a star to
 * keep a preferred quality, and one Download button.
 */
@Composable
fun DownitHomeContent(
    modifier: Modifier = Modifier,
    url: String,
    state: HomeUiState,
    selectedHeight: Int,
    favoriteHeight: Int,
    subtitles: SubtitleMode,
    actions: HomeActions,
    runningProgress: Float?,
    name: String = "",
    clip: ClipRange? = null,
    destination: String? = null,
    runningText: String,
    showDataSwitch: Boolean = false,
    dataAllowed: Boolean = false,
    onDataAllowedChange: (Boolean) -> Unit = {},
    clipUrl: String? = null,
    onUseClip: () -> Unit = {},
    onDismissClip: () -> Unit = {},
) {
    val idle = state is HomeUiState.Idle

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val reserved = FloatingNavReservedHeight
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Kept page header: big Bold title, round actions at the end.
            com.mo3gza.downit.ui.component.DownitTitleBar(
                title = stringResource(R.string.app_name),
                modifier = Modifier.padding(top = 12.dp, bottom = 14.dp),
            ) {
                DataSwitchPill(
                    visible = showDataSwitch,
                    checked = dataAllowed,
                    onCheckedChange = onDataAllowedChange,
                )
            }
            AnimatedVisibility(
                visible = idle && clipUrl != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                CopiedLinkBar(
                    url = clipUrl.orEmpty(),
                    onUse = onUseClip,
                    onDismiss = onDismissClip,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }
            LinkBox(
                url = url,
                fetching = state is HomeUiState.Fetching,
                onUrlChange = actions.onUrlChange,
                onPaste = actions.onPaste,
                onClear = actions.onClear,
            )
            AnimatedVisibility(visible = destination != null) {
                DestinationLine(destination.orEmpty())
            }
            AnimatedVisibility(
                visible = idle,
                enter = fadeIn(com.mo3gza.downit.ui.component.motionTween(200)) + expandVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                SupportedSites(modifier = Modifier.padding(top = 20.dp))
            }
            AnimatedVisibility(
                visible = !idle,
                enter = fadeIn(com.mo3gza.downit.ui.component.motionTween(200)) + slideInVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)) { it / 6 } + expandVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (state) {
                        is HomeUiState.Ready -> {
                            VideoCard(state = state)
                            NameField(name = name, onChange = actions.onNameChange)
                            QualityList(
                                ready = state,
                                selectedHeight = selectedHeight,
                                favoriteHeight = favoriteHeight,
                                subtitles = subtitles,
                                actions = actions,
                                clip = clip,
                            )
                        }
                        is HomeUiState.File -> {
                            FileCard(state = state)
                            NameField(name = name, onChange = actions.onNameChange)
                        }
                        is HomeUiState.Error -> ErrorCard(onRetry = actions.onRetry)
                        else -> VideoSkeleton()
                    }
                }
            }
            if (runningProgress != null) {
                Spacer(Modifier.height(14.dp))
                ProgressCard(progress = runningProgress, text = runningText)
            }
            Spacer(Modifier.height(reserved + if (state is HomeUiState.Ready || state is HomeUiState.File) 96.dp else 16.dp))
        }
        AnimatedVisibility(
            visible = state is HomeUiState.Ready || state is HomeUiState.File,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + androidx.compose.animation.slideOutVertically { it },
        ) {
            val bg = MaterialTheme.colorScheme.background
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .background(androidx.compose.ui.graphics.Brush.verticalGradient(0f to bg.copy(alpha = 0f), 0.35f to bg.copy(alpha = 0.92f), 1f to bg))
                        .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = reserved + 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                com.mo3gza.downit.ui.component.DownitCircleButton(
                    icon = DownitIcons.Schedule,
                    contentDescription = stringResource(R.string.schedule),
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { actions.onSchedule(com.mo3gza.downit.download.ScheduleChoice.NoTime) },
                )
                DownitDownloadButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.download),
                    onClick = actions.onDownload,
                )
            }
        }
    }
}

/** The link field: Kept's search capsule with a link icon; it lights up while the link is checked. */
@Composable
private fun LinkBox(
    url: String,
    fetching: Boolean,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        com.mo3gza.downit.ui.component.KeptSearchField(
            value = url,
            onValueChange = onUrlChange,
            placeholder = stringResource(R.string.video_link),
            leadingIcon = DownitIcons.Link,
            imeAction = androidx.compose.ui.text.input.ImeAction.Go,
            highlighted = fetching,
            modifier = Modifier.testTag("downit_url_field"),
            trailing = {
                if (url.isNotEmpty())
                    com.mo3gza.downit.ui.component.KeptSmallIconButton(
                        icon = DownitIcons.Close,
                        contentDescription = stringResource(R.string.clear_link),
                        onClick = onClear,
                    )
                else
                    Text(
                        text = stringResource(R.string.paste),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        modifier =
                            Modifier.clip(DownitShapes.capsule)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { onPaste() }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                    )
            },
        )
        AnimatedVisibility(visible = fetching) {
            Row(
                modifier = Modifier.padding(top = 10.dp, start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.fetching_preview),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun VideoCard(state: HomeUiState.Ready) {
    val info = state.info
    Column(modifier = Modifier.fillMaxWidth().downitCard().padding(8.dp)) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(DownitShapes.inner(8.dp))
                    .background(DownitColors.Navy),
            contentAlignment = Alignment.Center,
        ) {
            if (!info.thumbnail.isNullOrEmpty()) {
                AsyncImageImpl(
                    model = info.thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            val duration = info.duration?.toInt() ?: 0
            if (duration > 0) {
                Text(
                    text = duration.toDurationText(),
                    color = Color.White,
                    style = TextStyle(fontSize = 11.sp, textDirection = TextDirection.Ltr),
                    modifier =
                        Modifier.align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(DownitShapes.capsule)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp)) {
            Text(
                text = info.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = com.mo3gza.downit.ui.component.pageStartAlign(),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val uploader = (info.uploader ?: info.channel)?.takeIf { it.isNotEmpty() && it != "null" }
            if (uploader != null) {
                Text(
                    text = uploader,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = com.mo3gza.downit.ui.component.pageStartAlign(),
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                )
            }
        }
    }
}

@Composable
internal fun VideoSkeleton() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by
        transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
            label = "skeletonAlpha",
        )
    val block = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(10.dp).alpha(alpha),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(DownitShapes.inner(10.dp)).background(block)
        )
        Box(Modifier.padding(horizontal = 8.dp).fillMaxWidth(0.8f).height(14.dp).clip(CircleShape).background(block))
        Box(Modifier.padding(horizontal = 8.dp).fillMaxWidth(0.45f).height(12.dp).clip(CircleShape).background(block))
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
internal fun ErrorCard(onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().downitCard()) {
        com.mo3gza.downit.ui.component.KeptEmptyState(
            icon = DownitIcons.ErrorOutline,
            title = stringResource(R.string.fetch_failed),
            description = stringResource(R.string.fetch_failed_desc),
            action = {
                com.mo3gza.downit.ui.component.DownitPillButton(
                    text = stringResource(R.string.retry),
                    icon = DownitIcons.Refresh,
                    onClick = onRetry,
                )
            },
        )
    }
}

@Composable
internal fun QualityList(
    ready: HomeUiState.Ready,
    selectedHeight: Int,
    favoriteHeight: Int,
    subtitles: SubtitleMode,
    actions: HomeActions,
    clip: ClipRange? = null,
) {
    var advanced by rememberSaveable { mutableStateOf(false) }
    val all = ready.qualities
    val mainHeights = HomeMainHeights.filter { h -> all.any { it.height == h } }
    val main =
        if (mainHeights.isNotEmpty()) all.filter { it.height in mainHeights }
        else all.take(3)
    val rest = all.filter { it !in main }

    com.mo3gza.downit.ui.component.DownitSectionHeader(
        stringResource(R.string.quality_title),
        modifier = Modifier.fillMaxWidth().padding(bottom = 0.dp),
    )
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(6.dp).animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        main.forEach { q ->
            QualityRow(
                title = "${q.height}p",
                subtitle = qualityName(q.height),
                size = q.sizeBytes,
                selected = selectedHeight == q.height,
                favorite = favoriteHeight == q.height,
                onClick = { actions.onSelect(q.height) },
                onFavorite = { actions.onToggleFavorite(q.height) },
            )
        }
        QualityRow(
            title = stringResource(R.string.audio_mp3),
            subtitle = stringResource(R.string.quality_audio_desc),
            size = ready.audioSize,
            selected = selectedHeight == 0,
            favorite = false,
            icon = DownitIcons.Music,
            onClick = { actions.onSelect(0) },
            onFavorite = null,
        )
        AnimatedVisibility(visible = advanced && rest.isNotEmpty()) {
            Column {
                rest.forEach { q ->
                    QualityRow(
                        title = "${q.height}p",
                        subtitle = qualityName(q.height),
                        size = q.sizeBytes,
                        selected = selectedHeight == q.height,
                        favorite = favoriteHeight == q.height,
                        onClick = { actions.onSelect(q.height) },
                        onFavorite = { actions.onToggleFavorite(q.height) },
                    )
                }
            }
        }
        if (rest.isNotEmpty()) {
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .clip(DownitShapes.row)
                        .clickable { advanced = !advanced }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.advanced_options),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = DownitIcons.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp).then(if (advanced) Modifier.alpha(0.6f) else Modifier),
                )
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(6.dp),
    ) {
        if (selectedHeight != 0) SubtitleChoice(subtitles, actions.onSubtitlesChange)
        val duration = ready.info.duration?.toInt() ?: 0
        if (duration > 2) ClipPicker(duration = duration, clip = clip, onChange = actions.onClipChange)
        com.mo3gza.downit.ui.component.DownitNavRow(
            title = stringResource(R.string.more_options),
            icon = DownitIcons.Tune,
            onClick = actions.onMoreFormats,
        )
    }
}

@Composable
private fun qualityName(height: Int): String =
    stringResource(
        when {
            height >= 2160 -> R.string.quality_4k
            height >= 1440 -> R.string.quality_2k
            height >= 1080 -> R.string.quality_fhd
            height >= 720 -> R.string.quality_hd
            height >= 360 -> R.string.quality_sd
            else -> R.string.quality_low
        }
    )

@Composable
private fun QualityRow(
    title: String,
    subtitle: String,
    size: Double,
    selected: Boolean,
    favorite: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
    onFavorite: (() -> Unit)?,
) {
    val shape = DownitShapes.row
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(shape)
                .then(
                    if (selected) Modifier.background(accentWash).border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
                    else Modifier.border(1.dp, Color.Transparent, shape)
                )
                .clickable { onClick() }
                .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        com.mo3gza.downit.ui.component.DownitIconTile(icon ?: DownitIcons.Movie)
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (size > 0) {
            Text(
                text = size.toFileSizeText(),
                style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Ltr, fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
        if (onFavorite != null) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).clickable { onFavorite() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (favorite) DownitIcons.StarFilled else DownitIcons.Star,
                    contentDescription = stringResource(R.string.favorite_quality_set),
                    tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            Spacer(Modifier.size(40.dp))
        }
    }
}

/** The running download on Home: a KCard with the title line and a Kept progress track. */
@Composable
private fun ProgressCard(progress: Float, text: String) {
    val pct = if (progress < 0f) null else (progress * 100).toInt().coerceIn(0, 100)
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.downloading_now),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = pct?.let { "$it%" } ?: "…",
                style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr, fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        com.mo3gza.downit.ui.component.KeptProgressBar(progress = pct?.let { it / 100f })
    }
}

/**
 * A download in the list, as a Kept list card: 20dp, 14dp padding, a 42dp
 * accent icon tile, the title in 16sp, one 12sp `sub` line, and a progress
 * track while it runs.
 */
@Composable
internal fun TaskRow(
    task: HomeTaskRow,
    onClick: () -> Unit,
    onRetry: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onPauseToggle: (() -> Unit)? = null,
    selected: Boolean = false,
) {
    com.mo3gza.downit.ui.component.KeptCard(
        modifier = Modifier.fillMaxWidth(),
        selected = selected,
        padding = androidx.compose.foundation.layout.PaddingValues(14.dp),
        onClick = onClick,
        onLongClick = onLongClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            com.mo3gza.downit.ui.component.DownitIconTile(
                icon =
                    when {
                        selected -> DownitIcons.CheckBox
                        task.kind != null -> task.kind.icon
                        task.isAudio -> DownitIcons.MusicNote
                        else -> DownitIcons.Movie
                    },
                danger = task.badge == TaskBadge.Error,
            )
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val line = task.error ?: task.meta
                if (line.isNotEmpty()) {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        color = if (task.error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (task.error != null) 2 else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
            when {
                task.badge == TaskBadge.Error && onRetry != null ->
                    com.mo3gza.downit.ui.component.KeptSmallIconButton(
                        icon = DownitIcons.Refresh,
                        contentDescription = stringResource(R.string.retry),
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onRetry,
                    )
                (task.canPause || task.paused) && onPauseToggle != null ->
                    com.mo3gza.downit.ui.component.KeptSmallIconButton(
                        icon = if (task.paused) DownitIcons.PlayArrow else DownitIcons.Pause,
                        contentDescription = stringResource(if (task.paused) R.string.resume else R.string.pause),
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onPauseToggle,
                    )
                else -> Badge(task = task)
            }
        }
        if (task.badge == TaskBadge.Running || task.badge == TaskBadge.Fetching || task.paused) {
            Spacer(Modifier.height(12.dp))
            com.mo3gza.downit.ui.component.KeptProgressBar(
                progress = task.progress?.takeIf { it >= 0f && task.badge != TaskBadge.Fetching },
                parts = task.parts,
                paused = task.paused,
            )
        }
    }
}

@Composable
private fun Badge(task: HomeTaskRow) {
    val (label, color) =
        when (task.badge) {
            TaskBadge.Done -> stringResource(R.string.done_badge) to DownitColors.Success
            TaskBadge.Running ->
                (task.progress?.takeIf { it >= 0 }?.let { "${(it * 100).toInt()}%" } ?: "…") to
                    MaterialTheme.colorScheme.primary
            TaskBadge.Fetching -> stringResource(R.string.fetching_badge) to MaterialTheme.colorScheme.primary
            TaskBadge.Error -> "!" to MaterialTheme.colorScheme.error
            TaskBadge.Canceled -> "—" to MaterialTheme.colorScheme.onSurfaceVariant
            TaskBadge.Idle -> "…" to MaterialTheme.colorScheme.onSurfaceVariant
        }
    Text(
        text = label,
        color = color,
        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
        maxLines = 1,
        modifier =
            Modifier.clip(DownitShapes.capsule)
                .background(color.copy(alpha = if (isDownitDark) 0.16f else 0.10f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}


/** "Download the link you copied?": offered once per new link on the clipboard. */
@Composable
private fun CopiedLinkBar(url: String, onUse: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    com.mo3gza.downit.ui.component.KeptCard(
        modifier = modifier.fillMaxWidth(),
        padding = androidx.compose.foundation.layout.PaddingValues(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        onClick = onUse,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            com.mo3gza.downit.ui.component.DownitIconTile(DownitIcons.ContentPaste)
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.copied_link_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = android.net.Uri.parse(url).let { (it.host?.removePrefix("www.") ?: "") + (it.path ?: "") }.ifEmpty { url },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            com.mo3gza.downit.ui.component.DownitPillButton(
                text = stringResource(R.string.use_link),
                filled = true,
                height = 36.dp,
                onClick = onUse,
            )
            com.mo3gza.downit.ui.component.KeptSmallIconButton(
                icon = DownitIcons.Close,
                contentDescription = stringResource(R.string.close),
                onClick = onDismiss,
            )
        }
    }
}


/** Where a short or redirected link really goes. */
@Composable
private fun DestinationLine(url: String) {
    val shown = remember(url) {
        runCatching { java.net.URI(url).let { it.host.orEmpty().removePrefix("www.") + it.path.orEmpty() } }
            .getOrDefault(url)
            .let { if (it.length > 60) it.take(57) + "…" else it }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(DownitIcons.Link, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
        Text(
            text = stringResource(R.string.goes_to, shown),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The name the file will get; editable, the extension is added on its own. */
@Composable
internal fun NameField(name: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        com.mo3gza.downit.ui.component.DownitSectionHeader(stringResource(R.string.file_name), modifier = Modifier.padding(bottom = 0.dp))
        com.mo3gza.downit.ui.component.KeptSearchField(
            value = name,
            onValueChange = onChange,
            placeholder = stringResource(R.string.file_name),
            leadingIcon = DownitIcons.Edit,
            imeAction = androidx.compose.ui.text.input.ImeAction.Done,
        )
    }
}

/** A plain file link: its type, name, size and whether a pause can be resumed. */
@Composable
internal fun FileCard(state: HomeUiState.File) {
    val p = state.probe
    com.mo3gza.downit.ui.component.KeptCard(modifier = Modifier.fillMaxWidth(), padding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            com.mo3gza.downit.ui.component.DownitIconTile(icon = p.kind.icon, size = 52.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = p.fileName,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        listOf(
                                stringResource(p.kind.labelRes),
                                if (p.size > 0) p.size.toCompactSize()
                                else stringResource(R.string.size_unknown),
                            )
                            .joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(if (p.resumable) R.string.file_resumable else R.string.file_not_resumable),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (p.resumable) DownitColors.Success else MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

/** Subtitles for this download: none, inside the video, or a separate .srt. */
@Composable
private fun SubtitleChoice(mode: SubtitleMode, onChange: (SubtitleMode) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(DownitIcons.Subtitles, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.subtitles_chip), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        }
        com.mo3gza.downit.ui.component.KeptSegmented(
            options = listOf(
                stringResource(R.string.subtitles_none),
                stringResource(R.string.subtitles_embedded),
                stringResource(R.string.subtitles_separate),
            ),
            selectedIndex = mode.ordinal,
            onSelect = { onChange(SubtitleMode.entries[it]) },
        )
        if (mode != SubtitleMode.None)
            Text(
                text = stringResource(
                    R.string.subtitles_lang_hint,
                    java.util.Locale.getDefault().getDisplayLanguage(java.util.Locale.getDefault()),
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
    }
}

private fun clock(seconds: Int): String =
    if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, seconds / 60 % 60, seconds % 60)
    else "%d:%02d".format(seconds / 60, seconds % 60)

/** Keep only part of the video: two handles over its length, and an exact-cut option. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ClipPicker(duration: Int, clip: ClipRange?, onChange: (ClipRange?) -> Unit) {
    com.mo3gza.downit.ui.component.DownitSwitchRow(
        title = stringResource(R.string.cut_part),
        icon = DownitIcons.ContentCut,
        checked = clip != null,
        onCheckedChange = { on -> onChange(if (on) ClipRange(0, duration) else null) },
    )
    if (clip == null) return
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        androidx.compose.material3.RangeSlider(
            value = clip.start.toFloat()..clip.end.toFloat(),
            onValueChange = { r ->
                val start = r.start.toInt()
                val end = r.endInclusive.toInt().coerceAtLeast(start + 1)
                onChange(clip.copy(start = start, end = end.coerceAtMost(duration)))
            },
            valueRange = 0f..duration.toFloat(),
        )
        Text(
            text = stringResource(R.string.cut_range, clock(clip.start), clock(clip.end)),
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.primary,
        )
    }
    com.mo3gza.downit.ui.component.DownitSwitchRow(
        title = stringResource(R.string.cut_accurate),
        checked = clip.accurate,
        onCheckedChange = { onChange(clip.copy(accurate = it)) },
    )
}
