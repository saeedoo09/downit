package com.mo3gza.downit.ui.page

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mo3gza.downit.App.Companion.packageInfo
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitBrandMark
import com.mo3gza.downit.ui.component.DownitGradientButton
import com.mo3gza.downit.ui.component.DownitModalBottomSheet
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.downitCard
import com.mo3gza.downit.ui.theme.hairline
import com.mo3gza.downit.ui.theme.rowTint
import com.mo3gza.downit.util.ToastUtil
import com.mo3gza.downit.util.UpdateUtil
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun UpdateDialog(onDismissRequest: () -> Unit, release: UpdateUtil.Release) {
    var currentDownloadStatus by remember {
        mutableStateOf(UpdateUtil.DownloadStatus.NotYet as UpdateUtil.DownloadStatus)
    }
    val context = LocalContext.current

    val scope = rememberCoroutineScope()
    UpdateDialogImpl(
        onDismissRequest = onDismissRequest,
        title = release.name.toString(),
        onConfirmUpdate = {
            scope.launch(Dispatchers.IO) {
                runCatching {
                        UpdateUtil.downloadApk(release = release).collect { downloadStatus ->
                            currentDownloadStatus = downloadStatus
                            if (downloadStatus is UpdateUtil.DownloadStatus.Finished) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                    UpdateUtil.installLatestApk()
                                }
                            }
                        }
                    }
                    .onFailure {
                        it.printStackTrace()
                        currentDownloadStatus = UpdateUtil.DownloadStatus.NotYet
                        ToastUtil.makeToastSuspend(context.getString(R.string.app_update_failed))
                        return@launch
                    }
            }
        },
        releaseNote = release.body.toString(),
        downloadStatus = currentDownloadStatus,
        details = release.describe(),
    )
}

/** "1.3 → 1.4 · 18.6 MB · arm64-v8a" for the APK this device would get. */
fun UpdateUtil.Release.describe(): String {
    val current = packageInfo.versionName.orEmpty()
    val next = (tagName ?: name).orEmpty().removePrefix("v")
    val abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty()
    val apk =
        assets?.filter { it.name?.endsWith(".apk", ignoreCase = true) == true }?.let { apks ->
            apks.firstOrNull { it.name?.contains(abi) == true } ?: apks.firstOrNull()
        }
    val size = apk?.size?.let { String.format(Locale.US, "%.1f MB", it / 1_048_576f) }
    return listOfNotNull("$current → $next", size, abi.takeIf { it.isNotEmpty() }).joinToString(" · ")
}

/** Release notes as short lines: markdown bullets and headings flattened. */
internal fun String.toNoteLines(): List<String> =
    lines()
        .map { it.trim().trimStart('-', '*', '•', '#', ' ').trim() }
        .filter { it.isNotEmpty() && it != "null" }
        .take(12)

/** The update sheet: what's new, then download & install with live progress. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun UpdateDialogImpl(
    onDismissRequest: () -> Unit,
    title: String,
    onConfirmUpdate: () -> Unit,
    releaseNote: String,
    downloadStatus: UpdateUtil.DownloadStatus,
    details: String = "",
) {
    val downloading = downloadStatus is UpdateUtil.DownloadStatus.Progress
    val percent = (downloadStatus as? UpdateUtil.DownloadStatus.Progress)?.percent ?: 0
    val progress by animateFloatAsState(percent / 100f, label = "progress")
    val notes = remember(releaseNote) { releaseNote.toNoteLines() }

    DownitModalBottomSheet(
        onDismissRequest = onDismissRequest,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DownitBrandMark(size = 48.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(R.string.version_ready, title.removePrefix("v")),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 19.sp),
                    )
                    if (details.isNotEmpty())
                        Text(
                            text = details,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                }
            }
            if (notes.isNotEmpty())
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .downitCard(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.whats_new),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    notes.forEach { line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                Modifier.padding(top = 8.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(DownitColors.gradient)
                            )
                            Text(line, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp))
                        }
                    }
                }
            if (downloading) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius)).background(rowTint)) {
                        Box(
                            Modifier.fillMaxWidth(progress.coerceIn(0f, 1f))
                                .height(8.dp)
                                .clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                                .background(DownitColors.gradient)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "$percent%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            stringResource(R.string.signature_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    SecondaryButton(stringResource(R.string.cancel), onDismissRequest)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DownitGradientButton(modifier = Modifier.fillMaxWidth().height(52.dp), onClick = onConfirmUpdate) {
                        Icon(DownitIcons.Download, null, tint = DownitColors.OnAccent, modifier = Modifier.size(20.dp))
                        Text(
                            text = stringResource(R.string.download_and_install),
                            color = DownitColors.OnAccent,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.later),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier =
                            Modifier.align(Alignment.CenterHorizontally)
                                .clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                                .clickable { onDismissRequest() }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit) {
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                .border(1.dp, hairline, RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview
@Composable
private fun Preview() {
    var b by remember { mutableStateOf(false) }
    val flow: MutableStateFlow<UpdateUtil.DownloadStatus> = remember {
        MutableStateFlow(UpdateUtil.DownloadStatus.NotYet)
    }

    LaunchedEffect(b) {
        if (b) {
            repeat(100) { i ->
                flow.update { UpdateUtil.DownloadStatus.Progress(percent = i) }
                delay(50)
            }
        } else {
            flow.update { UpdateUtil.DownloadStatus.NotYet }
        }
    }

    val status by flow.collectAsStateWithLifecycle()

    UpdateDialogImpl(
        onDismissRequest = { b = false },
        title = "v1.4",
        onConfirmUpdate = { b = true },
        releaseNote = "- One\n- Two",
        downloadStatus = status,
    )
}

/** The latest release's notes as a permanent card (About → What's new). */
@Composable
fun WhatsNewCard(release: UpdateUtil.Release, modifier: Modifier = Modifier) {
    val notes = remember(release.body) { release.body.orEmpty().toNoteLines() }
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .downitCard(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.whats_new),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = (release.tagName ?: release.name).orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (notes.isEmpty()) {
            Text(
                text = release.name.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            notes.forEach { line ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier.padding(top = 8.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(DownitColors.gradient)
                    )
                    Text(line, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp))
                }
            }
        }
    }
}
