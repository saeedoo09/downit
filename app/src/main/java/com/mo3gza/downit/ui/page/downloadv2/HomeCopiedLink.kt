package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.ui.theme.action

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.icon.DownitIcons

/** "Download the link you copied?": offered once per new link on the clipboard. */
@Composable
internal fun CopiedLinkBar(url: String, onUse: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    com.mo3gza.downit.ui.component.KeptCard(
        modifier = modifier.fillMaxWidth(),
        padding = androidx.compose.foundation.layout.PaddingValues(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        onClick = onUse,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            com.mo3gza.downit.ui.component.DownitIconTile(DownitIcons.ContentPaste)
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.copied_link_title),
                    style = MaterialTheme.typography.action,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = android.net.Uri.parse(url).let { (it.host?.removePrefix("www.") ?: "") + (it.path ?: "") }.ifEmpty { url },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            com.mo3gza.downit.ui.component.DownitPillButton(
                text = stringResource(R.string.use_link),
                filled = true,
                height = 36.dp,
                onClick = onUse,
            )
            com.mo3gza.downit.ui.component.KeptSmallIconButton(
                icon = DownitIcons.Close,
                contentDescription = stringResource(R.string.close),
                onClick = onDismiss,
            )
        }
    }
}
