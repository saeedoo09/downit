package com.mo3gza.downit.ui.page.downloadv2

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
internal fun VideoCard(state: HomeUiState.Ready) {
    val info = state.info
    Column(modifier = Modifier.fillMaxWidth().downitCard().padding(8.dp)) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(DownitShapes.inner(8.dp))
                    .background(DownitColors.Navy),
            contentAlignment = Alignment.Center,
        ) {
            if (!info.thumbnail.isNullOrEmpty()) {
                AsyncImageImpl(
                    model = info.thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            val duration = info.duration?.toInt() ?: 0
            if (duration > 0) {
                Text(
                    text = duration.toDurationText(),
                    color = Color.White,
                    style = MaterialTheme.typography.micro,
                    modifier =
                        Modifier.align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(DownitShapes.capsule)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp)) {
            Text(
                text = info.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = com.mo3gza.downit.ui.component.pageStartAlign(),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val uploader = (info.uploader ?: info.channel)?.takeIf { it.isNotEmpty() && it != "null" }
            if (uploader != null) {
                Text(
                    text = uploader,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = com.mo3gza.downit.ui.component.pageStartAlign(),
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                )
            }
        }
    }
}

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
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(10.dp).alpha(alpha),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(DownitShapes.inner(10.dp)).background(block)
        )
        Box(Modifier.padding(horizontal = 8.dp).fillMaxWidth(0.8f).height(14.dp).clip(CircleShape).background(block))
        Box(Modifier.padding(horizontal = 8.dp).fillMaxWidth(0.45f).height(12.dp).clip(CircleShape).background(block))
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
internal fun ErrorCard(onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().downitCard()) {
        com.mo3gza.downit.ui.component.KeptEmptyState(
            icon = DownitIcons.ErrorOutline,
            title = stringResource(R.string.fetch_failed),
            description = stringResource(R.string.fetch_failed_desc),
            action = {
                com.mo3gza.downit.ui.component.DownitPillButton(
                    text = stringResource(R.string.retry),
                    icon = DownitIcons.Refresh,
                    onClick = onRetry,
                )
            },
        )
    }
}

@Composable
internal fun QualityList(
    ready: HomeUiState.Ready,
    selectedHeight: Int,
    favoriteHeight: Int,
    subtitles: SubtitleMode,
    actions: HomeActions,
    clip: ClipRange? = null,
    initiallyAdvanced: Boolean = false,
) {
    var advanced by rememberSaveable { mutableStateOf(initiallyAdvanced) }
    val all = ready.qualities
    val mainHeights = HomeMainHeights.filter { h -> all.any { it.height == h } }
    val main =
        if (mainHeights.isNotEmpty()) all.filter { it.height in mainHeights }
        else all.take(3)
    val rest = all.filter { it !in main }

    com.mo3gza.downit.ui.component.DownitSectionHeader(
        stringResource(R.string.quality_title),
        modifier = Modifier.fillMaxWidth().padding(bottom = 0.dp),
    )
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(6.dp).animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        main.forEach { q ->
            QualityRow(
                title = "${q.height}p",
                subtitle = qualityName(q.height),
                size = q.sizeBytes,
                selected = selectedHeight == q.height,
                favorite = favoriteHeight == q.height,
                onClick = { actions.onSelect(q.height) },
                onFavorite = { actions.onToggleFavorite(q.height) },
            )
        }
        QualityRow(
            title = stringResource(R.string.audio_mp3),
            subtitle = stringResource(R.string.quality_audio_desc),
            size = ready.audioSize,
            selected = selectedHeight == 0,
            favorite = false,
            icon = DownitIcons.Music,
            onClick = { actions.onSelect(0) },
            onFavorite = null,
        )
        AnimatedVisibility(visible = advanced && rest.isNotEmpty()) {
            Column {
                rest.forEach { q ->
                    QualityRow(
                        title = "${q.height}p",
                        subtitle = qualityName(q.height),
                        size = q.sizeBytes,
                        selected = selectedHeight == q.height,
                        favorite = favoriteHeight == q.height,
                        onClick = { actions.onSelect(q.height) },
                        onFavorite = { actions.onToggleFavorite(q.height) },
                    )
                }
            }
        }
        if (rest.isNotEmpty()) {
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .clip(DownitShapes.row)
                        .clickable { advanced = !advanced }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.advanced_options),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = DownitIcons.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp).then(if (advanced) Modifier.alpha(0.6f) else Modifier),
                )
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth().downitCard().padding(6.dp),
    ) {
        if (selectedHeight != 0) SubtitleChoice(subtitles, actions.onSubtitlesChange)
        val duration = ready.info.duration?.toInt() ?: 0
        if (duration > 2) ClipPicker(duration = duration, clip = clip, onChange = actions.onClipChange)
        com.mo3gza.downit.ui.component.DownitNavRow(
            title = stringResource(R.string.more_options),
            icon = DownitIcons.Tune,
            onClick = actions.onMoreFormats,
        )
    }
}

@Composable
internal fun qualityName(height: Int): String =
    stringResource(
        when {
            height >= 2160 -> R.string.quality_4k
            height >= 1440 -> R.string.quality_2k
            height >= 1080 -> R.string.quality_fhd
            height >= 720 -> R.string.quality_hd
            height >= 360 -> R.string.quality_sd
            else -> R.string.quality_low
        }
    )

@Composable
internal fun QualityRow(
    title: String,
    subtitle: String,
    size: Double,
    selected: Boolean,
    favorite: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
    onFavorite: (() -> Unit)?,
) {
    val shape = DownitShapes.row
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(shape)
                .then(
                    if (selected) Modifier.background(accentWash).border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
                    else Modifier.border(1.dp, Color.Transparent, shape)
                )
                .clickable { onClick() }
                .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        com.mo3gza.downit.ui.component.DownitIconTile(icon ?: DownitIcons.Movie)
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (size > 0) {
            Text(
                text = size.toFileSizeText(),
                style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Ltr, fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
        if (onFavorite != null) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).clickable { onFavorite() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (favorite) DownitIcons.StarFilled else DownitIcons.Star,
                    contentDescription = stringResource(R.string.favorite_quality_set),
                    tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            Spacer(Modifier.size(40.dp))
        }
    }
}
