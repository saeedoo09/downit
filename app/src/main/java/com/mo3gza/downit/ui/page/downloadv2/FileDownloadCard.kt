package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.ui.theme.downitCard
import androidx.compose.foundation.layout.fillMaxSize
import com.mo3gza.downit.ui.theme.sheetTitle
import com.mo3gza.downit.ui.theme.action
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.view.Window
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.mo3gza.downit.R
import com.mo3gza.downit.download.DirectFiles
import com.mo3gza.downit.download.ScheduleChoice
import com.mo3gza.downit.ui.component.DownitCircleButton
import com.mo3gza.downit.ui.component.DownitDownloadButton
import com.mo3gza.downit.ui.component.DownitIconTile
import com.mo3gza.downit.ui.component.DownitSwitch
import com.mo3gza.downit.ui.component.KeptProgressBar
import com.mo3gza.downit.ui.component.KeptSearchField
import com.mo3gza.downit.ui.component.KeptSmallIconButton
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.hairline
import com.mo3gza.downit.ui.theme.isDownitDark
import com.mo3gza.downit.ui.theme.rowTint
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateString
import com.mo3gza.downit.util.RETRY_COUNT
import com.mo3gza.downit.util.toCompactSize
import java.io.File
import java.text.NumberFormat

/** What the download card hands back: whether to retry on its own, and the folder picked ("" = usual). */
data class FileCardChoice(val autoRetry: Boolean, val folder: String)

private const val RECENT_FOLDERS = "recent_file_folders"

/** Accent for text on the dark card: the brand blue is too dark to read there. */
internal val accentText: Color
    @Composable get() = if (isDownitDark) Color(0xFF8DB2F5) else MaterialTheme.colorScheme.primary

/** "Download/Downit/Documents" instead of the full /storage/emulated/0/... path. */
internal fun shortPath(path: String): String {
    val root = Environment.getExternalStorageDirectory().absolutePath
    return path.removePrefix(root).trimStart('/').ifEmpty { path }
}

/** Free and total bytes where [dir] lives (or its nearest existing parent). */
internal fun spaceOf(dir: File): Pair<Long, Long>? {
    var d: File? = dir
    while (d != null && !d.exists()) d = d.parentFile
    return runCatching { StatFs((d ?: return null).absolutePath).let { it.availableBytes to it.totalBytes } }.getOrNull()
}

internal fun recentFolders(): List<String> =
    runCatching { RECENT_FOLDERS.getString() }.getOrDefault("").split('\n').filter { it.isNotBlank() }

internal fun rememberFolder(path: String) {
    RECENT_FOLDERS.updateString((listOf(path) + recentFolders().filter { it != path }).take(4).joinToString("\n"))
}

/**
 * Asks the window behind to blur lightly instead of dimming (Android 12+ when
 * the phone allows it). Elsewhere a faint veil keeps the card readable.
 */
fun Window.useBlurBehind(context: Context, radiusPx: Int) {
    setDimAmount(0f)
    val canBlur =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).isCrossWindowBlurEnabled
    if (canBlur) {
        addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        attributes = attributes.apply { blurBehindRadius = radiusPx }
    } else {
        clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        setDimAmount(0.22f)
    }
}

/** The download card for a plain file, as a dialog in the middle of the screen over a light blur. */
@Composable
fun FileDownloadDialog(
    state: HomeUiState.File,
    name: String,
    onNameChange: (String) -> Unit,
    onEditUrl: (String) -> Unit,
    onClose: () -> Unit,
    onDownload: (FileCardChoice) -> Unit,
    onSchedule: (ScheduleChoice, FileCardChoice) -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val view = LocalView.current
        val context = LocalContext.current
        val radius = with(LocalDensity.current) { 18.dp.roundToPx() }
        SideEffect { (view.parent as? DialogWindowProvider)?.window?.useBlurBehind(context, radius) }
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .clickable(interactionSource = null, indication = null, onClick = onClose)
                    .padding(horizontal = 14.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            FileDownloadCard(
                state = state,
                name = name,
                onNameChange = onNameChange,
                onEditUrl = onEditUrl,
                onClose = onClose,
                onDownload = onDownload,
                onSchedule = onSchedule,
            )
        }
    }
}

/**
 * IDM's "Download file" window in Downit's look: the file (resume support,
 * link, name, size), where it goes, one retry switch, and "Schedule" next to
 * "Download now". Formal Arabic on purpose.
 */
@Composable
fun FileDownloadCard(
    state: HomeUiState.File,
    name: String,
    onNameChange: (String) -> Unit,
    onEditUrl: (String) -> Unit,
    onClose: () -> Unit,
    onDownload: (FileCardChoice) -> Unit,
    onSchedule: (ScheduleChoice, FileCardChoice) -> Unit,
    modifier: Modifier = Modifier,
    /** On Home under the link box: fills the space, no close button (the box has an X). */
    inline: Boolean = false,
) {
    val p = state.probe
    val host = remember(state.url) { runCatching { Uri.parse(p.finalUrl.ifEmpty { state.url }).host?.removePrefix("www.") }.getOrNull().orEmpty() }
    var autoRetry by rememberSaveable { mutableStateOf(true) }
    var folder by rememberSaveable { mutableStateOf("") }
    var scheduleOpen by rememberSaveable { mutableStateOf(false) }
    var picked by rememberSaveable { mutableStateOf<Int?>(null) }
    val choices =
        listOf(
            ScheduleChoice.NoTime to (R.string.card_when_later to R.string.card_when_later_desc),
            ScheduleChoice.InOneHour to (R.string.schedule_in_hour to R.string.card_when_hour_desc),
            ScheduleChoice.Tonight to (R.string.card_when_tonight to R.string.card_when_tonight_desc),
            ScheduleChoice.OnWifi to (R.string.card_when_wifi to R.string.card_when_wifi_desc),
        )
    val choice = FileCardChoice(autoRetry = autoRetry, folder = folder)

    Column(
        modifier =
            if (inline)
                modifier.fillMaxSize().downitCard().padding(12.dp)
            else
                modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .clip(com.mo3gza.downit.ui.theme.DownitShapes.cardLarge)
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, hairline, com.mo3gza.downit.ui.theme.DownitShapes.cardLarge)
                    // Swallow taps so they don't close the dialog.
                    .clickable(interactionSource = null, indication = null) {}
                    .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (inline) 10.dp else 12.dp),
    ) {
        // Header: what it is and where it comes from.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DownitIconTile(icon = p.kind.icon, size = 44.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    text =
                        if (inline)
                            stringResource(p.kind.labelRes) + if (p.size > 0) " · \u2066" + p.size.toCompactSize() + "\u2069" else ""
                        else stringResource(R.string.card_title),
                    style = MaterialTheme.typography.sheetTitle,
                    modifier = Modifier.semantics { heading() },
                )
                if (inline) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = host,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    ResumeBadge(p.resumable)
                } else Text(
                    text = stringResource(R.string.card_from, stringResource(p.kind.labelRes), host),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!inline) DownitCircleButton(icon = DownitIcons.Close, contentDescription = stringResource(R.string.close), size = 40.dp, onClick = onClose)
        }

        Column(
            modifier = Modifier.weight(1f, fill = inline).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FileSection(state = state, name = name, onNameChange = onNameChange, onEditUrl = onEditUrl, compact = inline)
            FolderSection(state = state, folder = folder, onFolder = { folder = it })
            RetrySwitch(checked = autoRetry, onChange = { autoRetry = it })
            AnimatedVisibility(
                visible = scheduleOpen,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                CardSection {
                    SectionLabel(stringResource(R.string.card_when_title))
                    choices.chunked(2).forEachIndexed { row, pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEachIndexed { col, (_, labels) ->
                                val index = row * 2 + col
                                WhenTile(
                                    title = stringResource(labels.first),
                                    desc = stringResource(labels.second),
                                    selected = picked == index,
                                    onClick = { picked = if (picked == index) null else index },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Schedule (clock) and download, in one row.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val active = scheduleOpen || picked != null
            Row(
                modifier =
                    Modifier.height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, if (active) accentText else hairline, RoundedCornerShape(50))
                        .clickable(role = Role.Button) { scheduleOpen = !scheduleOpen }
                        .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(DownitIcons.Clock, null, tint = if (active) accentText else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                Text(
                    text = picked?.let { stringResource(choices[it].second.first) } ?: stringResource(R.string.schedule),
                    style = MaterialTheme.typography.action,
                    color = if (active) accentText else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
            DownitDownloadButton(
                modifier = Modifier.weight(1f),
                text = stringResource(if (picked != null) R.string.card_confirm_schedule else R.string.card_download_now),
                onClick = {
                    if (folder.isNotBlank()) rememberFolder(folder)
                    val i = picked
                    if (i != null) onSchedule(choices[i].first, choice) else onDownload(choice)
                },
            )
        }
    }
}

@Composable
private fun CardSection(content: @Composable () -> Unit) {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, hairline, RoundedCornerShape(20.dp))
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        content()
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
private fun FileSection(
    state: HomeUiState.File,
    name: String,
    onNameChange: (String) -> Unit,
    onEditUrl: (String) -> Unit,
    /** On Home: the name alone; link, size and resume are already above it. */
    compact: Boolean = false,
) {
    val p = state.probe
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var editing by remember { mutableStateOf(false) }
    var draft by remember(state.url) { mutableStateOf(state.url) }
    val ext = remember(name) { name.substringAfterLast('.', "").takeIf { it.isNotEmpty() && it.length <= 6 && it != name } }
    val stem = if (ext != null) name.removeSuffix(".$ext") else name
    val nameField: @Composable () -> Unit = {
        KeptSearchField(
            value = stem,
            onValueChange = { onNameChange(if (ext != null) "$it.$ext" else it) },
            placeholder = stringResource(R.string.file_name),
            leadingIcon = DownitIcons.Edit,
            imeAction = androidx.compose.ui.text.input.ImeAction.Done,
            compact = compact,
            trailing =
                ext?.let {
                    {
                        Text(
                            text = ".$it",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, textDirection = TextDirection.Ltr),
                            color = accentText,
                            modifier =
                                Modifier.clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                },
        )
    }
    if (compact) {
        nameField()
        return
    }

    CardSection {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(R.string.card_section_file), Modifier.weight(1f))
            ResumeBadge(p.resumable)
        }
        if (editing) {
            KeptSearchField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = stringResource(R.string.card_link),
                leadingIcon = DownitIcons.Link,
                imeAction = androidx.compose.ui.text.input.ImeAction.Done,
                onImeAction = {
                    editing = false
                    if (draft.isNotBlank() && draft != state.url) onEditUrl(draft.trim())
                },
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(14.dp)).background(rowTint).padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(DownitIcons.Link, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Text(
                    text = state.url.substringAfter("://"),
                    style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Ltr),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                KeptSmallIconButton(DownitIcons.ContentCopy, stringResource(R.string.copy_link)) {
                    clipboard.setText(AnnotatedString(state.url))
                    android.widget.Toast.makeText(context, R.string.link_copied, android.widget.Toast.LENGTH_SHORT).show()
                }
                KeptSmallIconButton(DownitIcons.Edit, stringResource(R.string.card_edit_link)) { editing = true }
            }
        }
        SectionLabel(stringResource(R.string.card_save_as))
        nameField()
        Text(
            text =
                if (p.size > 0)
                    stringResource(R.string.card_size, p.size.toCompactSize(), NumberFormat.getIntegerInstance(java.util.Locale.US).format(p.size))
                else stringResource(R.string.size_unknown),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ResumeBadge(resumable: Boolean) {
    val color = if (resumable) DownitColors.Success else MaterialTheme.colorScheme.error
    Row(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(if (resumable) DownitIcons.Check else DownitIcons.Warning, null, tint = color, modifier = Modifier.size(13.dp))
        Text(
            text = stringResource(if (resumable) R.string.card_resumable else R.string.card_not_resumable),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
        )
    }
}

@Composable
private fun FolderSection(state: HomeUiState.File, folder: String, onFolder: (String) -> Unit) {
    val defaultDir =
        remember(state.probe.kind) {
            runCatching { DirectFiles.defaultDir(state.probe.kind).absolutePath }
                .getOrDefault(File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Downit").absolutePath)
        }
    val current = folder.ifBlank { defaultDir }
    var open by remember { mutableStateOf(false) }
    val space = remember(current) { spaceOf(File(current)) }
    val chevron by animateFloatAsState(if (open) 180f else 0f, label = "chevron")
    val options = remember(defaultDir, open) { (listOf(defaultDir) + recentFolders()).distinct().take(4) }
    val picker =
        rememberLauncherForActivityResult(
            object : ActivityResultContracts.OpenDocumentTree() {
                override fun createIntent(context: Context, input: Uri?): Intent =
                    super.createIntent(context, input).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }
        ) { uri ->
            uri?.let {
                val path = FileUtil.getRealPath(it)
                onFolder(if (path == defaultDir) "" else path)
                open = false
            }
        }

    CardSection {
        SectionLabel(stringResource(R.string.card_section_folder))
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button) { open = !open },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DownitIconTile(icon = DownitIcons.Folder, size = 40.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    text = shortPath(current),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, textDirection = TextDirection.Ltr),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                space?.let { (free, total) ->
                    Text(
                        text = stringResource(R.string.card_free_of, free.toCompactSize(), total.toCompactSize()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.card_change), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = accentText)
                Icon(DownitIcons.ExpandMore, null, tint = accentText, modifier = Modifier.size(18.dp).rotate(chevron))
            }
        }
        space?.let { (free, total) ->
            if (total > 0) KeptProgressBar(progress = 1f - free.toFloat() / total, height = 4.dp)
        }
        AnimatedVisibility(visible = open, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { path ->
                    val selected = path == current
                    Text(
                        text = shortPath(path),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, textDirection = TextDirection.Ltr),
                        color = if (selected) accentText else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else rowTint)
                                .clickable(role = Role.Button) {
                                    onFolder(if (path == defaultDir) "" else path)
                                    open = false
                                }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.card_other_folder),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = accentText,
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { picker.launch(null) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                )
            }
        }
    }
}

@Composable
private fun RetrySwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val tries = remember { runCatching { RETRY_COUNT.getInt() }.getOrDefault(3).coerceIn(0, 10) }
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, hairline, RoundedCornerShape(20.dp))
                .clickable(role = Role.Switch) { onChange(!checked) }
                .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DownitIconTile(icon = DownitIcons.Refresh, size = 40.dp)
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.card_auto_retry), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
            Text(
                text = stringResource(R.string.card_auto_retry_desc, tries.toString()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DownitSwitch(checked = checked)
    }
}

@Composable
private fun WhenTile(title: String, desc: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .heightIn(min = 64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else rowTint)
                .border(1.dp, if (selected) accentText else hairline, RoundedCornerShape(14.dp))
                .clickable(role = Role.RadioButton, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) accentText else MaterialTheme.colorScheme.onSurface,
        )
        Text(text = desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
