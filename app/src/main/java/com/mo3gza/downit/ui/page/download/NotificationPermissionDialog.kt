package com.mo3gza.downit.ui.page.download

import com.mo3gza.downit.ui.icon.DownitIcons

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mo3gza.downit.R

@Composable
@Preview
fun NotificationPermissionDialog(
    onDismissRequest: () -> Unit = {},
    onPermissionGranted: () -> Unit = {},
) {
    com.mo3gza.downit.ui.component.DownitAlertDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            Icon(imageVector = DownitIcons.NotificationsActive, contentDescription = null)
        },
        text = { Text(text = stringResource(id = R.string.enable_notifications_desc)) },
        title = { Text(text = stringResource(id = R.string.enable_notifications)) },
        confirmButton = {
            Button(onClick = onPermissionGranted) {
                Text(text = stringResource(id = R.string.okay))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismissRequest) {
                Text(text = stringResource(id = R.string.disable))
            }
        },
    )
}
