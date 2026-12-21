package com.mo3gza.downit.ui.page.downloadv2

import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.mo3gza.downit.ui.theme.action
import com.mo3gza.downit.ui.theme.micro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.AsyncImageImpl
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.accentWash
import com.mo3gza.downit.ui.theme.downitCard
import com.mo3gza.downit.util.toDurationText
import com.mo3gza.downit.util.toFileSizeText

@Composable
internal fun VideoSkeleton() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by
        transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
            label = "skeletonAlpha",
        )
    val block = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    // The same shape as the card that replaces it: video row, name, a row of qualities.
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(12.dp).alpha(alpha),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 112.dp, height = 63.dp).clip(DownitShapes.inner(10.dp)).background(block))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth(0.9f).height(14.dp).clip(CircleShape).background(block))
                Box(Modifier.fillMaxWidth(0.6f).height(14.dp).clip(CircleShape).background(block))
                Box(Modifier.fillMaxWidth(0.35f).height(10.dp).clip(CircleShape).background(block))
            }
        }
        Box(Modifier.fillMaxWidth().height(52.dp).clip(DownitShapes.capsule).background(block))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { Box(Modifier.size(width = 76.dp, height = 56.dp).clip(DownitShapes.row).background(block)) }
        }
    }
}

@Composable
internal fun ErrorCard(
    onRetry: () -> Unit,
    reason: FetchFailure = FetchFailure.Other,
    /** Opens the page in the in-app browser: to find the video in it, or to sign in. */
    onBrowse: (() -> Unit)? = null,
) {
    val (title, desc, icon) =
        when (reason) {
            FetchFailure.NoMedia -> Triple(R.string.fetch_no_media, R.string.fetch_no_media_desc, DownitIcons.ErrorOutline)
            FetchFailure.Login -> Triple(R.string.fetch_login, R.string.fetch_login_desc, DownitIcons.Cookie)
            FetchFailure.Offline -> Triple(R.string.fetch_offline, R.string.fetch_offline_desc, DownitIcons.WifiOff)
            FetchFailure.Other -> Triple(R.string.fetch_failed, R.string.fetch_failed_desc, DownitIcons.ErrorOutline)
        }
    // Scrolls on a short screen, so the last button is never squeezed.
    Column(
        Modifier.fillMaxWidth().downitCard().verticalScroll(androidx.compose.foundation.rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        com.mo3gza.downit.ui.component.KeptEmptyState(
            compact = true,
            icon = icon,
            title = stringResource(title),
            description = stringResource(desc),
            action = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (onBrowse != null && reason != FetchFailure.Offline)
                        com.mo3gza.downit.ui.component.DownitPillButton(
                            text = stringResource(if (reason == FetchFailure.Login) R.string.browser_sign_in else R.string.browser_find),
                            icon = if (reason == FetchFailure.Login) DownitIcons.Key else DownitIcons.Search,
                            filled = true,
                            onClick = onBrowse,
                        )
                    com.mo3gza.downit.ui.component.DownitPillButton(
                        text = stringResource(R.string.retry),
                        icon = DownitIcons.Refresh,
                        onClick = onRetry,
                    )
                }
            },
        )
    }
}
