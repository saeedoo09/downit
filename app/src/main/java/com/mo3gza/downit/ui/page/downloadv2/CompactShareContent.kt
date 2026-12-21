package com.mo3gza.downit.ui.page.downloadv2

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.mo3gza.downit.ui.theme.micro
import com.mo3gza.downit.util.toCompactSize

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.AsyncImageImpl
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.downitCard
import com.mo3gza.downit.util.toDurationText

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
    val mainHeights = HomeMainHeights.filter { h -> all.any { it.label == h } }
    val main =
        ((if (mainHeights.isNotEmpty()) all.filter { it.label in mainHeights } else all.take(3)) +
            all.filter { it.height == selectedHeight }.take(1)).distinct()
    val rest = all.filter { it !in main }
    val best = stringResource(R.string.quality_best)
    fun label(q: QualityOption): String =
        (if (q.unknown) best else "${q.label}p") + (q.sizeBytes.toLong().takeIf { it > 0 }?.let { " · " + it.toCompactSize() } ?: "")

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
        if (ready.count > 1) PageVideosLine(ready.count, actions.onMoreFormats)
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
