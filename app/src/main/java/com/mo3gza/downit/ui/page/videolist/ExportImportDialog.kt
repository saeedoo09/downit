package com.mo3gza.downit.ui.page.videolist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.database.backup.BackupUtil.BackupDestination
import com.mo3gza.downit.database.backup.BackupUtil.BackupType
import com.mo3gza.downit.ui.component.KeptDialog
import com.mo3gza.downit.ui.component.KeptSegmented
import com.mo3gza.downit.ui.icon.DownitIcons

private val types = listOf(BackupType.DownloadHistory, BackupType.URLList)
private val places = listOf(BackupDestination.File, BackupDestination.Clipboard)

/** A small label over a two-way choice. */
@Composable
private fun Choice(label: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        KeptSegmented(options = options, selectedIndex = selected, onSelect = onSelect, compact = true)
    }
}

@Composable
private fun PlaceChoice(label: String, place: BackupDestination, onSelect: (BackupDestination) -> Unit) =
    Choice(
        label = label,
        options = listOf(stringResource(R.string.file), stringResource(R.string.clipboard)),
        selected = places.indexOf(place),
        onSelect = { onSelect(places[it]) },
    )

@Composable
fun ExportDialog(
    itemCount: Int = 0,
    onDismissRequest: () -> Unit = {},
    onExport: (BackupType, BackupDestination) -> Unit,
) {
    var type by remember { mutableStateOf(BackupType.DownloadHistory) }
    var destination by remember { mutableStateOf(BackupDestination.File) }
    KeptDialog(
        title = stringResource(R.string.export_download_history),
        text =
            stringResource(R.string.export_download_history_msg)
                .format(pluralStringResource(R.plurals.item_count, itemCount).format(itemCount)),
        icon = DownitIcons.DriveFileMove,
        confirmText = stringResource(R.string.action_export),
        onDismissRequest = onDismissRequest,
        onConfirm = { onExport(type, destination) },
    ) {
        Choice(
            label = stringResource(R.string.backup_type),
            options = listOf(stringResource(R.string.full_backup), stringResource(R.string.video_url)),
            selected = types.indexOf(type),
            onSelect = { type = types[it] },
        )
        PlaceChoice(stringResource(R.string.export_to), destination) { destination = it }
    }
}

@Composable
fun ImportDialog(onDismissRequest: () -> Unit = {}, onImport: (BackupDestination) -> Unit) {
    var destination by remember { mutableStateOf(BackupDestination.File) }
    KeptDialog(
        title = stringResource(R.string.import_download_history),
        text = stringResource(R.string.import_download_history_msg),
        icon = DownitIcons.Restore,
        confirmText = stringResource(R.string.action_import),
        onDismissRequest = onDismissRequest,
        onConfirm = { onImport(destination) },
    ) {
        PlaceChoice(stringResource(R.string.import_from), destination) { destination = it }
    }
}
