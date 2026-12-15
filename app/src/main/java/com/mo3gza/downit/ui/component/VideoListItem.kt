package com.mo3gza.downit.ui.component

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
    val context = LocalContext.current
    val isFileAvailable = videoFileSize != 0L
    val fileSizeText = videoFileSize.toFileSizeText()

    Box(
        modifier =
            with(modifier) {
                    if (!isSelectEnabled())
                        combinedClickable(
                            enabled = true,
                            onClick = { onClick() },
                            onClickLabel = stringResource(R.string.open_file),
                            onLongClick = {
                                onLongClick()
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onLongClickLabel = stringResource(R.string.multiselect_mode),
                        )
                    else selectable(selected = isSelected(), onClick = onSelect)
                }
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .tintedRow()
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            AnimatedVisibility(
                modifier = Modifier.align(Alignment.CenterVertically),
                visible = isSelectEnabled(),
            ) {
                Checkbox(
                    modifier = Modifier.padding(start = 4.dp, end = 16.dp),
                    checked = isSelected(),
                    onCheckedChange = null,
                )
            }
            MediaImage(modifier = Modifier, imageModel = thumbnailUrl, isAudio = isAudio)
            Column(
                modifier = Modifier.padding(horizontal = 12.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.Top,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (author != "null")
                    Text(
                        modifier = Modifier.padding(top = 3.dp),
                        text = author,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                Text(
                    modifier = Modifier.padding(top = 3.dp),
                    text =
                        if (isFileAvailable) fileSizeText else stringResource(R.string.unavailable),
                    style = MaterialTheme.typography.labelSmall,
                    color =
                        with(MaterialTheme.colorScheme) {
                            if (isFileAvailable) onSurfaceVariant else error
                        },
                    maxLines = 1,
                )
                Text(
                    text =
                        if (isFileAvailable) stringResource(R.string.done_badge)
                        else stringResource(R.string.unavailable),
                    color =
                        if (isFileAvailable) DownitColors.Success
                        else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                    modifier =
                        Modifier.padding(top = 6.dp)
                            .clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                            .background(
                                (if (isFileAvailable) DownitColors.Success
                                 else MaterialTheme.colorScheme.error)
                                    .copy(alpha = 0.16f)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        AnimatedVisibility(
            modifier = Modifier.align(Alignment.CenterEnd),
            visible = !isSelectEnabled(),
            enter = fadeIn(tween(100)),
            exit = fadeOut(tween(100)),
        ) {
            IconButton(modifier = Modifier.clearAndSetSemantics {}, onClick = onShowContextMenu) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = DownitIcons.MoreVert,
                    contentDescription = stringResource(id = R.string.show_more_actions),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
        Box(
            modifier =
                modifier
                    .height(64.dp)
                    .aspectRatio(if (!isAudio) 16f / 9f else 1f, matchHeightConstraintsFirst = true)
                    .clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                    .background(DownitColors.gradientAlpha(0.85f))
                    .border(1.dp, com.mo3gza.downit.ui.theme.hairline, RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isAudio) DownitIcons.Music else DownitIcons.Play,
                contentDescription = contentDescription,
                tint = DownitColors.OnAccent,
                modifier = Modifier.size(22.dp),
            )
        }
    } else {
        AsyncImageImpl(
            modifier =
                modifier
                    .height(64.dp)
                    .aspectRatio(
                        if (!isAudio) 16f / 9f else 1f,
                        matchHeightConstraintsFirst = true,
                    )
                    .clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                    .border(1.dp, com.mo3gza.downit.ui.theme.hairline, RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius)),
            model = imageModel,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
        )
    }
}
