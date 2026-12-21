package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.ui.theme.rowTitle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.isDownitDark
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes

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
    /** Shows the drag handle in place of the badge; the modifier makes it drag. */
    handle: Modifier? = null,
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
                    style = MaterialTheme.typography.rowTitle,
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
                handle != null ->
                    Box(handle.size(40.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            DownitIcons.DragHandle,
                            contentDescription = stringResource(R.string.queue_drag),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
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
internal fun Badge(task: HomeTaskRow) {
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
