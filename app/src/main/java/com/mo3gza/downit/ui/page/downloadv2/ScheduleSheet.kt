package com.mo3gza.downit.ui.page.downloadv2

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.download.ScheduleChoice
import com.mo3gza.downit.ui.component.DownitRow
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.hairline

/** Round clock button that sits beside the Download button. */
@Composable
fun ScheduleButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(1.dp, hairline, CircleShape)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.schedule)) {
                    onClick()
                },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = DownitIcons.Schedule,
            contentDescription = stringResource(R.string.schedule),
            modifier = Modifier.size(22.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleSheet(onDismiss: () -> Unit, onChoice: (ScheduleChoice) -> Unit) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(Modifier.navigationBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp)) {
            DownitRow(
                title = stringResource(R.string.schedule_no_time),
                icon = DownitIcons.Schedule,
                onClick = { onChoice(ScheduleChoice.NoTime) },
            )
            DownitRowDivider()
            DownitRow(
                title = stringResource(R.string.schedule_in_hour),
                icon = DownitIcons.Schedule,
                onClick = { onChoice(ScheduleChoice.InOneHour) },
            )
            DownitRowDivider()
            DownitRow(
                title = stringResource(R.string.schedule_tonight),
                icon = DownitIcons.Schedule,
                onClick = { onChoice(ScheduleChoice.Tonight) },
            )
            DownitRowDivider()
            DownitRow(
                title = stringResource(R.string.schedule_on_wifi),
                icon = DownitIcons.Schedule,
                onClick = { onChoice(ScheduleChoice.OnWifi) },
            )
            DownitRowDivider()
            DownitRow(
                title = stringResource(R.string.schedule_pick_time),
                icon = DownitIcons.Schedule,
                onClick = {
                    TimePickerDialog(
                            context,
                            { _, h, m -> onChoice(ScheduleChoice.At(h, m)) },
                            12,
                            0,
                            android.text.format.DateFormat.is24HourFormat(context),
                        )
                        .show()
                },
            )
        }
    }
}
