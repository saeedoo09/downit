package com.mo3gza.downit.ui.page.downloadv2


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.icon.DownitIcons

/** Where a short or redirected link really goes. */
@Composable
internal fun DestinationLine(url: String) {
    val shown = remember(url) {
        runCatching { java.net.URI(url).let { it.host.orEmpty().removePrefix("www.") + it.path.orEmpty() } }
            .getOrDefault(url)
            .let { if (it.length > 60) it.take(57) + "…" else it }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(DownitIcons.Link, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
        Text(
            text = stringResource(R.string.goes_to, shown),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The name the file will get; editable, the extension is added on its own. */
@Composable
internal fun NameField(name: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        com.mo3gza.downit.ui.component.DownitSectionHeader(stringResource(R.string.file_name), modifier = Modifier.padding(bottom = 0.dp))
        com.mo3gza.downit.ui.component.KeptSearchField(
            value = name,
            onValueChange = onChange,
            placeholder = stringResource(R.string.file_name),
            leadingIcon = DownitIcons.Edit,
            imeAction = androidx.compose.ui.text.input.ImeAction.Done,
        )
    }
}

/** Subtitles for this download: none, inside the video, or a separate .srt. */
@Composable
internal fun SubtitleChoice(mode: SubtitleMode, onChange: (SubtitleMode) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(DownitIcons.Subtitles, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.subtitles_chip), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        }
        com.mo3gza.downit.ui.component.KeptSegmented(
            options = listOf(
                stringResource(R.string.subtitles_none),
                stringResource(R.string.subtitles_embedded),
                stringResource(R.string.subtitles_separate),
            ),
            selectedIndex = mode.ordinal,
            onSelect = { onChange(SubtitleMode.entries[it]) },
        )
        if (mode != SubtitleMode.None)
            Text(
                text = stringResource(
                    R.string.subtitles_lang_hint,
                    java.util.Locale.getDefault().getDisplayLanguage(java.util.Locale.getDefault()),
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
    }
}

internal fun clock(seconds: Int): String =
    if (seconds >= 3600) "%d:%02d:%02d".format(java.util.Locale.US, seconds / 3600, seconds / 60 % 60, seconds % 60)
    else "%d:%02d".format(java.util.Locale.US, seconds / 60, seconds % 60)

/** Keep only part of the video: two handles over its length, and an exact-cut option. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun ClipPicker(duration: Int, clip: ClipRange?, onChange: (ClipRange?) -> Unit) {
    com.mo3gza.downit.ui.component.DownitSwitchRow(
        title = stringResource(R.string.cut_part),
        icon = DownitIcons.ContentCut,
        checked = clip != null,
        onCheckedChange = { on -> onChange(if (on) ClipRange(0, duration) else null) },
    )
    if (clip == null) return
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        androidx.compose.material3.RangeSlider(
            value = clip.start.toFloat()..clip.end.toFloat(),
            onValueChange = { r ->
                val start = r.start.toInt()
                val end = r.endInclusive.toInt().coerceAtLeast(start + 1)
                onChange(clip.copy(start = start, end = end.coerceAtMost(duration)))
            },
            valueRange = 0f..duration.toFloat(),
        )
        Text(
            text = stringResource(R.string.cut_range, clock(clip.start), clock(clip.end)),
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.primary,
        )
    }
    com.mo3gza.downit.ui.component.DownitSwitchRow(
        title = stringResource(R.string.cut_accurate),
        checked = clip.accurate,
        onCheckedChange = { onChange(clip.copy(accurate = it)) },
    )
}
