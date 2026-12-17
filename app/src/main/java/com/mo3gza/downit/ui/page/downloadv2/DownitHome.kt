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
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.graphicsLayer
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

/** The download running now, for the compact thumbnail card under the link box. */
data class HomeRunning(
    val title: String,
    val thumbnail: String?,
    /** "45% · 7.9 MB/s · 0:30 left" */
    val line: String,
    /** 0..1, or negative while unknown. */
    val progress: Float,
    val onPause: () -> Unit,
)

/**
 * Downit home.
 *
 * Idle: a faint grid with sparks (numbers, Download/Upload, arrows) from the
 * status bar down to the sites fan, the fan (×0.72) under them, and the link
 * box low under the fan. Once there is a link, or a download is running, the
 * fan goes, the box rises to the top and the sparks shrink to a band above it.
 * A pasted link shows a skeleton, then the video with its qualities; once the
 * download starts the box clears and a compact card filled with the thumbnail
 * shows the progress, speed and time left.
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
    running: HomeRunning? = null,
    name: String = "",
    clip: ClipRange? = null,
    destination: String? = null,
    showDataSwitch: Boolean = false,
    dataAllowed: Boolean = false,
    onDataAllowedChange: (Boolean) -> Unit = {},
    clipUrl: String? = null,
    onUseClip: () -> Unit = {},
    onDismissClip: () -> Unit = {},
) {
    val idle = state is HomeUiState.Idle
    // The full idle layout (fan + low box) only while nothing else is on screen.
    val showcase = idle && running == null
    val obstacles = rememberSparkObstacles()
    val rest = rememberIdleRest()
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize().wakeOnTouch(rest)) {
        val reserved = FloatingNavReservedHeight
        val scroll = rememberScrollState()
        // Where the link box sits: low under the fan when idle, near the top otherwise.
        val idleGap = (maxHeight * 0.30f - 44.dp).coerceAtLeast(24.dp)
        val gap by animateDpAsState(
            if (showcase) idleGap else 112.dp,
            spring(dampingRatio = 0.85f, stiffness = 380f),
            label = "boxGap",
        )
        var boxTop by remember { mutableStateOf(0.dp) }
        // Grid + sparks behind everything, from the top down to just above the box.
        val sparkHeight = (boxTop - 16.dp).coerceAtLeast(0.dp)
        if (sparkHeight > 48.dp && state !is HomeUiState.Ready) {
            Box(
                Modifier.fillMaxWidth()
                    .height(sparkHeight)
                    .graphicsLayer { translationY = -scroll.value.toFloat() }
                    .idleGrid(glowY = if (showcase) 0.62f else 0.4f)
            ) {
                GridSparks(obstacles, Modifier.fillMaxSize(), set = SparkSet.Mixed, paused = rest.resting)
            }
        }
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // No title: the mobile-data switch alone in the corner.
            Row(
                modifier = Modifier.fillMaxWidth().height(44.dp).padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DataSwitchPill(
                    visible = showDataSwitch,
                    checked = dataAllowed,
                    onCheckedChange = onDataAllowedChange,
                    modifier = Modifier.sparkObstacle(obstacles, "switch"),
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
                    modifier = Modifier.padding(top = 4.dp).sparkObstacle(obstacles, "clip"),
                )
            }
            Spacer(Modifier.height(gap))
            AnimatedVisibility(
                visible = showcase,
                enter = fadeIn(com.mo3gza.downit.ui.component.motionTween(200)) + expandVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                SupportedSites(
                    scale = 0.72f,
                    modifier = Modifier.padding(bottom = 24.dp).sparkObstacle(obstacles, "sites"),
                )
            }
            Box(
                Modifier.onGloballyPositioned {
                    boxTop = with(density) { (it.positionInParent().y + scroll.value).toDp() }
                }
            ) {
                LinkBox(
                    url = url,
                    fetching = state is HomeUiState.Fetching,
                    ready = state is HomeUiState.Ready || state is HomeUiState.File,
                    onUrlChange = actions.onUrlChange,
                    onPaste = actions.onPaste,
                    onClear = actions.onClear,
                    onDownload = actions.onDownload,
                    onRetry = actions.onRetry,
                )
            }
            AnimatedVisibility(visible = destination != null) {
                DestinationLine(destination.orEmpty())
            }
            AnimatedVisibility(visible = showcase, enter = fadeIn(), exit = fadeOut(tween(100))) {
                Text(
                    text = stringResource(R.string.paste_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
            AnimatedVisibility(
                visible = running != null,
                enter = fadeIn(com.mo3gza.downit.ui.component.motionTween(220)) + expandVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)),
                exit = fadeOut(tween(150)) + shrinkVertically(),
            ) {
                var last by remember { mutableStateOf(running) }
                if (running != null) last = running
                last?.let { RunningCard(it, Modifier.padding(top = 14.dp)) }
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
                        // A plain file opens the download card in the middle of the screen instead.
                        is HomeUiState.File -> Unit
                        is HomeUiState.Error -> ErrorCard(onRetry = actions.onRetry)
                        else -> VideoSkeleton()
                    }
                }
            }
            Spacer(Modifier.height(reserved + if (state is HomeUiState.Ready) 96.dp else 16.dp))
        }
        AnimatedVisibility(
            visible = state is HomeUiState.Ready,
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

/**
 * The running download on Home: a compact card filled with the video's
 * thumbnail under a dark fade, the title, "45% · 7.9 MB/s · 0:30 left", a
 * round pause button and a thin progress bar along the bottom.
 */
@Composable
private fun RunningCard(item: HomeRunning, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier =
            modifier.fillMaxWidth()
                .height(112.dp)
                .clip(shape)
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(DownitColors.Brand, Color(0xFF0E1B3D))
                    )
                )
    ) {
        if (!item.thumbnail.isNullOrEmpty())
            AsyncImageImpl(
                model = item.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        Box(
            Modifier.fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f),
                        1f to Color.Black.copy(alpha = 0.78f),
                    )
                )
        )
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 18.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.line.ifEmpty { stringResource(R.string.downloading_now) },
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier =
                    Modifier.size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .clickable(onClick = item.onPause),
                contentAlignment = Alignment.Center,
            ) {
                Icon(DownitIcons.Pause, stringResource(R.string.pause), tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        // Thin progress bar along the bottom edge.
        val p = item.progress
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(4.dp).background(Color.White.copy(alpha = 0.18f))) {
            if (p >= 0f)
                Box(
                    Modifier.fillMaxWidth(p.coerceIn(0f, 1f))
                        .height(4.dp)
                        .background(if (isDownitDark) DownitColors.BrandSoft else Color.White)
                )
        }
    }
}

/** The link field: Kept's search capsule with a link icon; it lights up while the link is checked. */
@Composable
private fun LinkBox(
    url: String,
    fetching: Boolean,
    ready: Boolean,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onDownload: () -> Unit,
    onRetry: () -> Unit,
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
                // Empty: "Paste". With a link: an X to clear and "Download".
                val hasUrl = url.isNotEmpty()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (hasUrl)
                        com.mo3gza.downit.ui.component.KeptSmallIconButton(
                            icon = DownitIcons.Close,
                            contentDescription = stringResource(R.string.clear_link),
                            onClick = onClear,
                        )
                    Row(
                        modifier =
                            Modifier.clip(DownitShapes.capsule)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (hasUrl && fetching) 0.55f else 1f))
                                .clickable {
                                    when {
                                        !hasUrl -> onPaste()
                                        ready -> onDownload()
                                        !fetching -> onRetry()
                                    }
                                }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (hasUrl)
                            Icon(DownitIcons.Download, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                        Text(
                            text = stringResource(if (hasUrl) R.string.download else R.string.paste),
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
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
    initiallyAdvanced: Boolean = false,
) {
    var advanced by rememberSaveable { mutableStateOf(initiallyAdvanced) }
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

/** Subtitles for this download: none, inside the video, or a separate .srt. */
@Composable
private fun SubtitleChoice(mode: SubtitleMode, onChange: (SubtitleMode) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(DownitIcons.Subtitles, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.subtitles_chip), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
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

/**
 * The share window's content, sized to fit on one screen without scrolling:
 * a small video row (thumbnail, title, channel · length), the file name, the
 * qualities as one row of chips (480/720/1080 and MP3), then "Advanced
 * options". Everything else (other heights, subtitles, cutting a part, more
 * formats) stays hidden until Advanced is tapped, and opens under it.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun CompactShareContent(
    ready: HomeUiState.Ready,
    name: String,
    selectedHeight: Int,
    subtitles: SubtitleMode,
    actions: HomeActions,
    clip: ClipRange? = null,
    initiallyAdvanced: Boolean = false,
) {
    var advanced by rememberSaveable { mutableStateOf(initiallyAdvanced) }
    val info = ready.info
    val all = ready.qualities
    val mainHeights = HomeMainHeights.filter { h -> all.any { it.height == h } }
    val main =
        ((if (mainHeights.isNotEmpty()) all.filter { it.height in mainHeights } else all.take(3)) +
            all.filter { it.height == selectedHeight }.take(1)).distinct()
    val rest = all.filter { it !in main }
    fun label(q: QualityOption): String =
        "${q.height}p" + (q.sizeBytes.toLong().takeIf { it > 0 }?.let { " · " + it.toCompactSize() } ?: "")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.animateContentSize()) {
        // The video, small: thumbnail beside the title.
        Row(
            modifier = Modifier.fillMaxWidth().downitCard().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(width = 112.dp, height = 63.dp).clip(DownitShapes.inner(8.dp)).background(DownitColors.Navy),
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
                        style = TextStyle(fontSize = 10.sp, textDirection = TextDirection.Ltr),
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
        NameField(name = name, onChange = actions.onNameChange)
        // Quality: one row of chips.
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            com.mo3gza.downit.ui.component.DownitSectionHeader(stringResource(R.string.quality_title), modifier = Modifier.padding(bottom = 0.dp))
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                main.forEach { q ->
                    com.mo3gza.downit.ui.component.KeptChip(
                        text = label(q),
                        selected = selectedHeight == q.height,
                        onClick = { actions.onSelect(q.height) },
                    )
                }
                com.mo3gza.downit.ui.component.KeptChip(
                    text = "MP3" + (ready.audioSize.toLong().takeIf { it > 0 }?.let { " · " + it.toCompactSize() } ?: ""),
                    icon = DownitIcons.Music,
                    selected = selectedHeight == 0,
                    onClick = { actions.onSelect(0) },
                )
            }
        }
        // Advanced: closed by default; opens everything else under it.
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .clip(DownitShapes.row)
                    .clickable { advanced = !advanced }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(DownitIcons.Tune, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(
                text = stringResource(R.string.advanced_options),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            val turn by androidx.compose.animation.core.animateFloatAsState(if (advanced) 180f else 0f, label = "chevron")
            Icon(
                DownitIcons.ExpandMore,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = turn },
            )
        }
        AnimatedVisibility(visible = advanced, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (rest.isNotEmpty())
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rest.forEach { q ->
                            com.mo3gza.downit.ui.component.KeptChip(
                                text = label(q),
                                selected = selectedHeight == q.height,
                                onClick = { actions.onSelect(q.height) },
                            )
                        }
                    }
                Column(Modifier.fillMaxWidth().downitCard().padding(6.dp)) {
                    if (selectedHeight != 0) SubtitleChoice(subtitles, actions.onSubtitlesChange)
                    val duration = info.duration?.toInt() ?: 0
                    if (duration > 2) ClipPicker(duration = duration, clip = clip, onChange = actions.onClipChange)
                    com.mo3gza.downit.ui.component.DownitNavRow(
                        title = stringResource(R.string.more_options),
                        icon = DownitIcons.Tune,
                        onClick = actions.onMoreFormats,
                    )
                }
            }
        }
    }
}
