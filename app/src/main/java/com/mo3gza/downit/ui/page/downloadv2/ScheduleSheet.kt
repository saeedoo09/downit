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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer

/** Kept 0.7.4 icon button: 42dp, 14dp corners, accent wash fill + accent border, press scale 0.9. */
@Composable
fun ScheduleButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dark = com.mo3gza.downit.ui.theme.isDownitDark()
    val accent = MaterialTheme.colorScheme.primary
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by
        androidx.compose.animation.core.animateFloatAsState(
            if (pressed) 0.9f else 1f,
            com.mo3gza.downit.ui.component.motionSpring(0.6f, 400f),
            label = "pressScale",
        )
    Box(
        modifier =
            modifier
                .size(42.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(com.mo3gza.downit.ui.theme.DownitShapes.iconButton)
                .background(accent.copy(alpha = if (dark) 0.16f else 0.10f))
                .border(1.dp, accent.copy(alpha = 0.18f), com.mo3gza.downit.ui.theme.DownitShapes.iconButton)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.schedule),
                ) {
                    onClick()
                },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = DownitIcons.Schedule,
            contentDescription = stringResource(R.string.schedule),
            tint = accent,
            modifier = Modifier.size(22.dp),
        )
    }
}
