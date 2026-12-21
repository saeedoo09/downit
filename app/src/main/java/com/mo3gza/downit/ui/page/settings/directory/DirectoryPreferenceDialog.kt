package com.mo3gza.downit.ui.page.settings.directory

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.component.KeptDialog
import com.mo3gza.downit.ui.icon.DownitIcons

/** Which folders a file goes under: the site's name, the playlist's name, both or neither. */
@Composable
fun DirectoryPreferenceDialog(
    onDismissRequest: () -> Unit = {},
    isWebsiteSelected: Boolean,
    isPlaylistTitleSelected: Boolean,
    onConfirm: (isWebsiteSelected: Boolean, isPlaylistTitleSelected: Boolean) -> Unit = { _, _ -> },
) {
    var website by remember { mutableStateOf(isWebsiteSelected) }
    var playlistTitle by remember { mutableStateOf(isPlaylistTitleSelected) }
    KeptDialog(
        title = stringResource(R.string.subdirectory),
        text = stringResource(R.string.subdirectory_desc),
        icon = DownitIcons.SnippetFolder,
        confirmText = stringResource(R.string.save),
        onDismissRequest = onDismissRequest,
        onConfirm = {
            onConfirm(website, playlistTitle)
            onDismissRequest()
        },
    ) {
        DownitSwitchRow(title = stringResource(R.string.website), checked = website, onCheckedChange = { website = it })
        DownitSwitchRow(title = stringResource(R.string.playlist_title), checked = playlistTitle, onCheckedChange = { playlistTitle = it })
        Text(
            text = stringResource(R.string.subdirectory_hint),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "…/" + (if (website) "website/" else "") + (if (playlistTitle) "playlist_title/" else "") + "file_name",
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
