package com.mo3gza.downit.ui.component

import com.mo3gza.downit.ui.theme.rowText
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.sp

import com.mo3gza.downit.ui.icon.DownitIcons

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.AsyncImageImpl
import com.mo3gza.downit.util.toFileSizeText
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.tintedRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape

private const val AUDIO_REGEX = "\\.(mp3|aac|opus|m4a|flac|wav)"

@Composable
@Preview
fun MediaListItemPreview() {
    MaterialTheme() {
        Surface() {
            MediaListItem(
                title = stringResource(id = R.string.video_title_sample_text),
                author = stringResource(id = (R.string.video_creator_sample_text)),
                videoFileSize = 5678 * 1024 * 1024L,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaListItem(
    modifier: Modifier = Modifier,
    title: String = "",
    author: String = "",
    thumbnailUrl: String = "",
    videoPath: String = "",
    videoUrl: String = "",
    videoFileSize: Long = 0L,
    isSelectEnabled: () -> Boolean = { false },
    isSelected: () -> Boolean = { false },
    onSelect: () -> Unit = {},
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onShowContextMenu: () -> Unit = {},
) {
    val isAudio = videoPath.contains(Regex(AUDIO_REGEX))
    val haptic = LocalHapticFeedback.current
    val isFileAvailable = videoFileSize != 0L
    val fileSizeText = videoFileSize.toFileSizeText()
    val selecting = isSelectEnabled()
    val selected = selecting && isSelected()

    // Kept list card: 20dp all round, no divider; selection recolours the card itself.
    KeptCard(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
        selected = selected,
        padding = androidx.compose.foundation.layout.PaddingValues(14.dp),
        onClick = { if (selecting) onSelect() else onClick() },
        onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (selecting) onSelect() else onLongClick()
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val kind = com.mo3gza.downit.util.FileKind.ofName(videoPath.substringAfterLast('/'))
            if (kind != null && thumbnailUrl.isEmpty()) DownitIconTile(icon = kind.icon)
            else MediaImage(modifier = Modifier, imageModel = thumbnailUrl, isAudio = isAudio)
            Column(
                modifier = Modifier.padding(horizontal = 12.dp).weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Kept top line: source and details in 12sp `sub`.
                Text(
                    text =
                        listOfNotNull(
                                author.takeIf { it.isNotEmpty() && it != "null" },
                                if (isFileAvailable) fileSizeText else null,
                            )
                            .joinToString(" · ")
                            .ifEmpty { if (isFileAvailable) fileSizeText else "" },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.rowText,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!isFileAvailable)
                    DownitPill(text = stringResource(R.string.unavailable))
            }
            AnimatedVisibility(
                visible = !selecting,
                enter = fadeIn(tween(100)),
                exit = fadeOut(tween(100)),
            ) {
                KeptSmallIconButton(
                    icon = DownitIcons.MoreVert,
                    contentDescription = stringResource(id = R.string.show_more_actions),
                    onClick = onShowContextMenu,
                )
            }
            AnimatedVisibility(visible = selected, enter = fadeIn(tween(100)), exit = fadeOut(tween(100))) {
                Icon(
                    imageVector = DownitIcons.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp).size(24.dp),
                )
            }
        }
    }
}

@Composable
fun MediaImage(
    modifier: Modifier = Modifier,
    imageModel: String,
    isAudio: Boolean = false,
    contentDescription: String? = null,
) {
    if (imageModel.isEmpty()) {
        // No thumbnail: the same square icon tile the live rows use.
        Box(modifier) { DownitIconTile(icon = if (isAudio) DownitIcons.MusicNote else DownitIcons.Movie) }
    } else {
        AsyncImageImpl(
            modifier =
                modifier
                    .height(56.dp)
                    .aspectRatio(
                        if (!isAudio) 16f / 9f else 1f,
                        matchHeightConstraintsFirst = true,
                    )
                    .clip(com.mo3gza.downit.ui.theme.DownitShapes.thumb)
                    .border(1.dp, com.mo3gza.downit.ui.theme.hairline, com.mo3gza.downit.ui.theme.DownitShapes.thumb),
            model = imageModel,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
        )
    }
}
