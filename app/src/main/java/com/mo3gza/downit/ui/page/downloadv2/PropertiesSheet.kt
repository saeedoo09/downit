package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.ui.theme.pageTitle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.R
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.Paused
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.ui.component.DownitPillButton
import com.mo3gza.downit.ui.component.KeptCard
import com.mo3gza.downit.ui.component.KeptInfoRow
import com.mo3gza.downit.ui.component.KeptProgressBar
import com.mo3gza.downit.ui.component.KeptSearchField
import com.mo3gza.downit.ui.component.KeptSegmented
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.util.FileHash
import com.mo3gza.downit.util.FileHashes
import com.mo3gza.downit.util.makeToast
import com.mo3gza.downit.util.toCompactSize
import com.mo3gza.downit.util.toSpeedText
import java.io.File
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Everything known about one download, IDM style. Long-press any value to
 * copy it. Also where priority is set, a dead link is refreshed and a
 * finished file is checked against the hash its site publishes.
 */
@Composable
fun PropertiesContent(
    task: Task,
    state: Task.State,
    onPriority: (Int) -> Unit,
    onRefreshLink: () -> Unit,
    /** Takes it off the list (a half-downloaded file is discarded); null hides the button. */
    onRemove: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val ds = state.downloadState
    val meta = state.meta
    val path = (ds as? Completed)?.filePath ?: meta.filePath.takeIf { it.isNotBlank() }

    fun copy(value: String) {
        clipboard.setText(AnnotatedString(value))
        context.makeToast(R.string.prop_copied)
    }

    val rows = buildList {
        add(stringResource(R.string.prop_name) to task.displayTitle(state))
        add(stringResource(R.string.prop_type) to stringResource(task.fileKind.labelRes))
        add(stringResource(R.string.prop_page_link) to task.url)
        meta.finalUrl.takeIf { it.isNotBlank() && it != task.url }?.let {
            add(stringResource(R.string.prop_download_link) to it)
        }
        path?.let { add(stringResource(R.string.prop_path) to it) }
        val total =
            meta.totalBytes.takeIf { it > 0 }
                ?: (task.type as? Task.TypeInfo.DirectFile)?.size?.takeIf { it > 0 }
                ?: state.viewState.fileSizeApprox.toLong().takeIf { it > 0 }
        val partText =
            (ds as? Running)?.takeIf { it.partCount > 1 }?.let {
                stringResource(R.string.prop_parts, it.part.coerceAtLeast(1), it.partCount)
            }
        val sizeText = listOfNotNull(total?.toCompactSize(), partText).joinToString(" · ")
        if (sizeText.isNotEmpty()) add(stringResource(R.string.prop_size) to sizeText)
        if (meta.downloadedBytes > 0) add(stringResource(R.string.prop_downloaded) to meta.downloadedBytes.toCompactSize())
        meta.averageSpeed.takeIf { it > 0 }?.let { add(stringResource(R.string.prop_avg_speed) to it.toSpeedText()) }
        add(stringResource(R.string.prop_resume) to stringResource(if (meta.resumable) R.string.yes_ else R.string.no_))
        add(
            stringResource(R.string.prop_added) to
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, com.mo3gza.downit.util.displayLocale()).format(Date(meta.addedAt))
        )
    }

    Column(
        modifier =
            Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.properties),
            style = MaterialTheme.typography.pageTitle,
            color = MaterialTheme.colorScheme.onSurface,
        )
        KeptCard(padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            rows.forEachIndexed { i, (label, value) ->
                KeptInfoRow(
                    label = label,
                    value = value,
                    showDivider = i != rows.lastIndex,
                    onLongClick = { copy(value) },
                )
            }
        }

        if (ds !is Completed && task.type !is Task.TypeInfo.CustomCommand) {
            Text(
                text = stringResource(R.string.priority),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // Shown high → low, stored as 1 / 0 / -1.
            KeptSegmented(
                options =
                    listOf(
                        stringResource(R.string.priority_high),
                        stringResource(R.string.priority_normal),
                        stringResource(R.string.priority_low),
                    ),
                selectedIndex = 1 - meta.priority.coerceIn(-1, 1),
                onSelect = { onPriority(1 - it) },
            )
        }

        if ((ds is Error || ds is Paused || ds is Canceled) && task.type !is Task.TypeInfo.CustomCommand) {
            DownitPillButton(
                text = stringResource(R.string.refresh_link),
                icon = DownitIcons.Refresh,
                modifier = Modifier.fillMaxWidth(),
                onClick = onRefreshLink,
            )
        }

        if (ds is Completed && path != null && File(path).isFile) VerifyPanel(File(path))

        if (onRemove != null)
            DownitPillButton(
                text = stringResource(R.string.remove),
                icon = DownitIcons.Delete,
                danger = true,
                modifier = Modifier.fillMaxWidth(),
                onClick = onRemove,
            )
    }
}

/** Hashes the file once on demand and compares it with whatever the user pastes. */
@Composable
private fun VerifyPanel(file: File) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var job by remember { mutableStateOf<Job?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var hashes by remember { mutableStateOf<FileHashes?>(null) }
    var expected by remember { mutableStateOf("") }

    val h = hashes
    if (h == null) {
        if (job == null)
            DownitPillButton(
                text = stringResource(R.string.verify_file),
                icon = DownitIcons.Fingerprint,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    job =
                        scope.launch {
                            runCatching { FileHash.compute(file) { progress = it } }
                                .onSuccess { hashes = it }
                                .onFailure { context.makeToast(R.string.file_unavailable) }
                            job = null
                        }
                },
            )
        else
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.verifying),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                KeptProgressBar(progress = progress)
            }
        return
    }

    KeptCard(padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
        listOf("MD5" to h.md5, "SHA-1" to h.sha1, "SHA-256" to h.sha256).forEachIndexed { i, (label, value) ->
            KeptInfoRow(
                label = label,
                value = value,
                showDivider = i != 2,
                onLongClick = {
                    clipboard.setText(AnnotatedString(value))
                    context.makeToast(R.string.prop_copied)
                },
            )
        }
    }
    KeptSearchField(
        value = expected,
        onValueChange = { expected = it },
        placeholder = stringResource(R.string.hash_paste),
        leadingIcon = DownitIcons.Fingerprint,
    )
    if (expected.isNotBlank()) {
        val match = h.match(expected)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text =
                    if (match != null) "✓ " + stringResource(R.string.hash_match, match)
                    else "✗ " + stringResource(R.string.hash_mismatch),
                color = if (match != null) DownitColors.Success else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
    Spacer(Modifier.height(4.dp))
}
