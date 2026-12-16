package com.mo3gza.downit.ui.page.videolist

import com.mo3gza.downit.ui.icon.DownitIcons

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.database.objects.DownloadedVideoInfo
import com.mo3gza.downit.ui.component.CheckBoxItem
import com.mo3gza.downit.ui.component.DownitDialog

@Composable
fun RemoveItemDialog(
    deleteFile: Boolean = false,
    onDeleteFileToggled: (Boolean) -> Unit = {},
    info: DownloadedVideoInfo,
    onRemoveConfirm: (Boolean) -> Unit = {},
    onDismissRequest: () -> Unit = {},
) {
    com.mo3gza.downit.ui.component.KeptDialog(
        title = stringResource(R.string.delete_info),
        text = stringResource(R.string.delete_info_msg).format(info.videoTitle),
        icon = DownitIcons.Delete,
        danger = true,
        confirmText = stringResource(R.string.remove),
        onDismissRequest = onDismissRequest,
        onConfirm = {
            onDismissRequest()
            onRemoveConfirm(deleteFile)
        },
    ) {
        com.mo3gza.downit.ui.component.DownitSwitchRow(
            title = stringResource(R.string.delete_file),
            checked = deleteFile,
            onCheckedChange = onDeleteFileToggled,
        )
    }
}
