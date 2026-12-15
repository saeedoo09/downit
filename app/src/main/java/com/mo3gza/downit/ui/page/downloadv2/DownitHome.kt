package com.mo3gza.downit.ui.page.downloadv2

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
)


/** What the Home screen needs from the outside; everything else is local UI state. */
data class HomeActions(
    val onUrlChange: (String) -> Unit,
    val onPaste: () -> Unit,
    val onClear: () -> Unit,
    val onRetry: () -> Unit,
    val onSelect: (Int) -> Unit,
    val onToggleFavorite: (Int) -> Unit,
    val onSubtitlesChange: (Boolean) -> Unit,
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
    subtitles: Boolean,
    actions: HomeActions,
    runningProgress: Float?,
    runningText: String,
    showDataSwitch: Boolean = false,
    dataAllowed: Boolean = false,
    onDataAllowedChange: (Boolean) -> Unit = {},
) {
    val idle = state is HomeUiState.Idle
    val density = LocalDensity.current
    var introHeight by remember { mutableStateOf(0.dp) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val reserved = FloatingNavReservedHeight
        // Idle: push the intro block down so it is vertically centred.
        val centredTop = ((maxHeight - reserved - introHeight) / 2).coerceAtLeast(16.dp)
        val topSpace by
            animateDpAsState(
                targetValue = if (idle) centredTop else 14.dp,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                label = "homeTop",
            )
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                DataSwitchPill(
                    visible = showDataSwitch,
                    checked = dataAllowed,
                    onCheckedChange = onDataAllowedChange,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Spacer(Modifier.height(topSpace))
            Column(
                modifier =
                    Modifier.fillMaxWidth().onSizeChanged {
                        if (idle) introHeight = with(density) { it.height.toDp() }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = idle,
                    enter = fadeIn(com.mo3gza.downit.ui.component.motionTween(200)) + expandVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)),
                    exit = fadeOut(tween(120)) + shrinkVertically(),
                ) {
                    SupportedSites(modifier = Modifier.padding(bottom = 12.dp))
                }
                LinkBox(
                    url = url,
                    fetching = state is HomeUiState.Fetching,
                    onUrlChange = actions.onUrlChange,
                    onPaste = actions.onPaste,
                    onClear = actions.onClear,
                )
            }
            AnimatedVisibility(
                visible = !idle,
                enter = fadeIn(com.mo3gza.downit.ui.component.motionTween(200)) + slideInVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)) { it / 6 } + expandVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (state) {
                        is HomeUiState.Ready -> {
                            VideoCard(state = state)
                            QualityList(
                                ready = state,
                                selectedHeight = selectedHeight,
                                favoriteHeight = favoriteHeight,
                                subtitles = subtitles,
                                actions = actions,
                            )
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
            Spacer(Modifier.height(reserved + if (state is HomeUiState.Ready) 96.dp else 16.dp))
        }
        AnimatedVisibility(
            visible = state is HomeUiState.Ready,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + androidx.compose.animation.slideOutVertically { it },
        ) {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = reserved + 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ScheduleButton(onClick = { actions.onSchedule(com.mo3gza.downit.download.ScheduleChoice.NoTime) })
                DownitDownloadButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.download),
                    onClick = actions.onDownload,
                )
            }
        }
    }
}

@Composable
private fun LinkBox(
    url: String,
    fetching: Boolean,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().downitCard().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier.weight(1f)
                        .glassCapsule()
                        .padding(start = 16.dp, end = 8.dp)
                        .heightIn(min = 46.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (url.isEmpty()) {
                            Text(
                                text = stringResource(R.string.video_link),
                                style =
                                    TextStyle(
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = url,
                            onValueChange = onUrlChange,
                            singleLine = true,
                            textStyle =
                                TextStyle(
                                    fontSize = 14.sp,
                                    textDirection = TextDirection.Ltr,
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().testTag("downit_url_field"),
                        )
                    }
                    if (url.isNotEmpty()) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).clickable { onClear() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = DownitIcons.Close,
                                contentDescription = stringResource(R.string.clear_link),
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.size(8.dp))
            Row(
                modifier =
                    Modifier.heightIn(min = 46.dp)
                        .clip(DownitShapes.capsule)
                        .background(DownitColors.gradient)
                        .clickable { onPaste() }
                        .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = DownitIcons.Paste,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.paste),
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
        AnimatedVisibility(visible = fetching) {
            Text(
                text = stringResource(R.string.fetching_preview),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp, start = 6.dp),
            )
        }
    }
}

@Composable
private fun VideoCard(state: HomeUiState.Ready) {
    val info = state.info
    Column(modifier = Modifier.fillMaxWidth().downitCard().padding(10.dp)) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(DownitShapes.inner(10.dp))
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
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
            Text(
                text = info.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val uploader = (info.uploader ?: info.channel)?.takeIf { it.isNotEmpty() && it != "null" }
            if (uploader != null) {
                Text(
                    text = uploader,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun VideoSkeleton() {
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
private fun ErrorCard(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = DownitIcons.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = stringResource(R.string.fetch_failed),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = stringResource(R.string.fetch_failed_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.retry),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier =
                Modifier.clip(DownitShapes.capsule)
                    .background(DownitColors.gradient)
                    .clickable { onRetry() }
                    .padding(horizontal = 26.dp, vertical = 11.dp),
        )
    }
}

@Composable
private fun QualityList(
    ready: HomeUiState.Ready,
    selectedHeight: Int,
    favoriteHeight: Int,
    subtitles: Boolean,
    actions: HomeActions,
) {
    var advanced by rememberSaveable { mutableStateOf(false) }
    val all = ready.qualities
    val mainHeights = HomeMainHeights.filter { h -> all.any { it.height == h } }
    val main =
        if (mainHeights.isNotEmpty()) all.filter { it.height in mainHeights }
        else all.take(3)
    val rest = all.filter { it !in main }

    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(horizontal = 8.dp, vertical = 10.dp).animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.quality_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp, bottom = 6.dp, top = 2.dp),
        )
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
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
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
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .clip(DownitShapes.row)
                    .clickable { actions.onSubtitlesChange(!subtitles) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = DownitIcons.Captions,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.subtitles_chip),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
            )
            DownitSwitch(checked = subtitles)
        }
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .clip(DownitShapes.row)
                    .clickable { actions.onMoreFormats() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.more_options),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = DownitIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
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
                    if (selected) Modifier.background(accentWash).border(1.dp, MaterialTheme.colorScheme.primary, shape)
                    else Modifier.border(1.dp, Color.Transparent, shape)
                )
                .clickable { onClick() }
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.padding(end = 10.dp).size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (size > 0) {
            Text(
                text = size.toFileSizeText(),
                style = TextStyle(fontSize = 12.sp, textDirection = TextDirection.Ltr),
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

@Composable
private fun ProgressCard(progress: Float, text: String) {
    val pct = if (progress < 0f) null else (progress * 100).toInt().coerceIn(0, 100)
    Column(modifier = Modifier.fillMaxWidth().downitCard().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.downloading_now),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = pct?.let { "$it%" } ?: "…",
                style = TextStyle(fontSize = 13.sp, textDirection = TextDirection.Ltr),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
        ) {
            Box(
                modifier =
                    Modifier.fillMaxWidth(fraction = (pct ?: 12) / 100f)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(DownitColors.gradient)
            )
        }
        if (text.isNotEmpty()) {
            Text(
                text = text,
                style = TextStyle(fontSize = 12.sp, textDirection = TextDirection.Ltr),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun TaskRow(task: HomeTaskRow, onClick: () -> Unit) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .tintedRow()
                .clickable { onClick() }
                .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier.size(38.dp)
                    .clip(DownitShapes.iconTile)
                    .background(
                        if (task.isAudio)
                            DownitColors.gradientAlpha(0.85f)
                        else DownitColors.gradientDiagonal
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (task.isAudio) DownitIcons.Music else DownitIcons.Play,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.size(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (task.meta.isNotEmpty()) {
                Text(
                    text = task.meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.size(8.dp))
        Badge(task = task)
        Icon(
            imageVector = DownitIcons.More,
            contentDescription = stringResource(R.string.show_more_actions),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun Badge(task: HomeTaskRow) {
    val (label, color) =
        when (task.badge) {
            TaskBadge.Done -> stringResource(R.string.done_badge) to DownitColors.Success
            TaskBadge.Running ->
                (task.progress?.takeIf { it >= 0 }?.let { "${(it * 100).toInt()}%" } ?: "…") to
                    DownitColors.BlueLight
            TaskBadge.Fetching -> stringResource(R.string.fetching_badge) to DownitColors.BlueLight
            TaskBadge.Error -> "!" to MaterialTheme.colorScheme.error
            TaskBadge.Canceled -> "—" to MaterialTheme.colorScheme.onSurfaceVariant
            TaskBadge.Idle -> "…" to MaterialTheme.colorScheme.onSurfaceVariant
        }
    Text(
        text = label,
        color = color,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        modifier =
            Modifier.clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                .background(color.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
