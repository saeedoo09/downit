package com.junkfood.seal.ui.page.downloadv2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junkfood.seal.R
import com.junkfood.seal.ui.common.AsyncImageImpl
import com.junkfood.seal.ui.component.DownitChip
import com.junkfood.seal.ui.component.DownitDownloadButton
import com.junkfood.seal.ui.icon.DownitIcons
import com.junkfood.seal.ui.theme.DownitColors
import com.junkfood.seal.ui.theme.DownitShapes
import com.junkfood.seal.ui.theme.downitCard
import com.junkfood.seal.ui.theme.glassCapsule
import com.junkfood.seal.ui.theme.tintedRow
import com.junkfood.seal.util.toDurationText
import com.junkfood.seal.util.toFileSizeText

enum class DownitPreset {
    P1080,
    P720,
    P480,
    MP3,
}

data class HomePreview(
    val title: String = "",
    val uploader: String = "",
    val thumbnailUrl: String? = null,
    val durationSec: Int = 0,
    val fileSizeApprox: Double = 0.0,
)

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

/**
 * Downit home, exactly as the approved mockup: link capsule + paste,
 * preview card, format/quality chips, big gradient download button inside
 * the screen (no floating button anywhere near the tab bar), progress
 * card. Task rows live in the Queue/Downloads tabs, not duplicated here.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DownitHomeContent(
    modifier: Modifier = Modifier,
    url: String,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    preview: HomePreview?,
    fetchingPreview: Boolean,
    preset: DownitPreset,
    onPresetChange: (DownitPreset) -> Unit,
    subtitles: Boolean,
    onSubtitlesChange: (Boolean) -> Unit,
    onDownload: () -> Unit,
    onAdvanced: () -> Unit,
    runningProgress: Float?,
    runningText: String,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding =
            androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { HomeHeader(onAdvanced = onAdvanced) }
        item {
            LinkCard(url = url, onUrlChange = onUrlChange, onPaste = onPaste)
        }
        if (preview != null || fetchingPreview) {
            item { PreviewCard(preview = preview, fetching = fetchingPreview) }
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().downitCard().padding(14.dp)) {
                CardLabel(stringResource(R.string.format_quality))
                FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                    DownitChip(
                        label = "1080p",
                        selected = preset == DownitPreset.P1080,
                        onClick = { onPresetChange(DownitPreset.P1080) },
                    )
                    DownitChip(
                        label = "720p",
                        selected = preset == DownitPreset.P720,
                        onClick = { onPresetChange(DownitPreset.P720) },
                    )
                    DownitChip(
                        label = "480p",
                        selected = preset == DownitPreset.P480,
                        onClick = { onPresetChange(DownitPreset.P480) },
                    )
                    DownitChip(
                        label = stringResource(R.string.audio_mp3),
                        icon = DownitIcons.Music,
                        selected = preset == DownitPreset.MP3,
                        onClick = { onPresetChange(DownitPreset.MP3) },
                    )
                    DownitChip(
                        label = stringResource(R.string.subtitles_chip),
                        icon = DownitIcons.Captions,
                        selected = subtitles,
                        onClick = { onSubtitlesChange(!subtitles) },
                    )
                }
            }
        }
        item {
            Column {
                DownitDownloadButton(
                    text = stringResource(R.string.download),
                    onClick = onDownload,
                )
                Text(
                    text = stringResource(R.string.advanced_options),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier.fillMaxWidth()
                            .clickable { onAdvanced() }
                            .padding(vertical = 10.dp),
                )
            }
        }
        if (runningProgress != null) {
            item { ProgressCard(progress = runningProgress, text = runningText) }
        }
    }
}

@Composable
private fun HomeHeader(onAdvanced: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
                Modifier.size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(DownitColors.gradientDiagonal),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = DownitIcons.Download,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.size(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.downit_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier =
                Modifier.size(40.dp).glassCapsule(RoundedCornerShape(12.dp)).clickable {
                    onAdvanced()
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = DownitIcons.Sliders,
                contentDescription = stringResource(R.string.advanced_options),
                modifier = Modifier.size(19.dp),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun CardLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun LinkCard(url: String, onUrlChange: (String) -> Unit, onPaste: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().downitCard().padding(14.dp)) {
        CardLabel(stringResource(R.string.video_link))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier.weight(1f)
                        .glassCapsule()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                if (url.isEmpty()) {
                    Text(
                        text = "https://youtube.com/watch?v=…",
                        style =
                            TextStyle(
                                fontSize = 13.sp,
                                textDirection = TextDirection.Ltr,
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
                            fontSize = 13.sp,
                            textDirection = TextDirection.Ltr,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier =
                        Modifier.fillMaxWidth()
                            .testTag("downit_url_field"),
                )
            }
            Spacer(Modifier.size(8.dp))
            Row(
                modifier =
                    Modifier.clip(DownitShapes.capsule)
                        .background(DownitColors.gradient)
                        .clickable { onPaste() }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
    }
}

@Composable
private fun PreviewCard(preview: HomePreview?, fetching: Boolean) {
    Column(modifier = Modifier.fillMaxWidth().downitCard().padding(14.dp)) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1E3A8A), Color(0xFF7C3AED), Color(0xFFDB2777))
                        )
                    ),
            contentAlignment = Alignment.Center,
        ) {
            if (!preview?.thumbnailUrl.isNullOrEmpty()) {
                AsyncImageImpl(
                    model = preview?.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                modifier =
                    Modifier.size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.20f))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DownitIcons.Play,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            if (preview != null && preview.durationSec > 0) {
                Text(
                    text = preview.durationSec.toDurationText(),
                    color = Color.White,
                    style = TextStyle(fontSize = 11.sp, textDirection = TextDirection.Ltr),
                    modifier =
                        Modifier.align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text =
                when {
                    fetching -> stringResource(R.string.fetching_preview)
                    !preview?.title.isNullOrEmpty() -> preview!!.title
                    else -> stringResource(R.string.preview_placeholder)
                },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val meta =
            listOfNotNull(
                    preview?.uploader?.takeIf { it.isNotEmpty() && it != "null" },
                    preview?.takeIf { it.fileSizeApprox > 0 }?.fileSizeApprox?.toFileSizeText(),
                )
                .joinToString(" · ")
        if (meta.isNotEmpty()) {
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}

@Composable
private fun ProgressCard(progress: Float, text: String) {
    val pct = if (progress < 0f) null else (progress * 100).toInt().coerceIn(0, 100)
    Column(modifier = Modifier.fillMaxWidth().downitCard().padding(14.dp)) {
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
                            Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF22C55E)))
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
            Modifier.clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
