package com.mo3gza.downit.ui.page.settings.download

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitPillButton
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.component.KeptChip
import com.mo3gza.downit.ui.component.KeptDialog
import com.mo3gza.downit.ui.component.KeptSearchField
import com.mo3gza.downit.ui.component.KeptSegmented
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.util.AUTO_RESUME
import com.mo3gza.downit.util.FILENAME_DATE_FORMAT
import com.mo3gza.downit.util.FILENAME_TEMPLATE
import com.mo3gza.downit.util.FileNameTemplate
import com.mo3gza.downit.util.FullBackup
import com.mo3gza.downit.util.FullBackupUtil
import com.mo3gza.downit.util.MAX_CONCURRENT
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateInt
import com.mo3gza.downit.util.PreferenceUtil.updateString
import com.mo3gza.downit.util.QUEUE_SUMMARY
import com.mo3gza.downit.util.RETRY_COUNT
import com.mo3gza.downit.util.RETRY_DELAY
import com.mo3gza.downit.util.RETRY_MAX_DELAY
import com.mo3gza.downit.util.TYPE_FOLDERS
import com.mo3gza.downit.util.makeToast
import kotlinx.coroutines.launch

private val concurrencyChoices = listOf(1, 2, 3, 4, 5)
private val retryChoices = listOf(0, 1, 3, 5, 10)
private val delayChoices = listOf(5, 10, 30, 60)
private val capChoices = listOf(60, 300, 900)

/** Index of [value] in [choices], or of the closest one when the stored value isn't offered. */
private fun nearest(choices: List<Int>, value: Int): Int =
    choices.indices.minBy { kotlin.math.abs(choices[it] - value) }

private fun secondsLabel(s: Int): String = if (s < 60) "${s}s" else "${s / 60}m"

/**
 * How downloads behave: how many at once, how failures are retried, what
 * happens after a restart, where files go and how they're named, and the
 * backup file.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DownloadBehaviourPage(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var concurrency by remember { mutableIntStateOf(MAX_CONCURRENT.getInt()) }
    var summary by remember { mutableStateOf(QUEUE_SUMMARY.getBoolean()) }
    var retries by remember { mutableIntStateOf(RETRY_COUNT.getInt()) }
    var delay by remember { mutableIntStateOf(RETRY_DELAY.getInt()) }
    var cap by remember { mutableIntStateOf(RETRY_MAX_DELAY.getInt()) }
    var autoResume by remember { mutableStateOf(AUTO_RESUME.getBoolean()) }
    var typeFolders by remember { mutableStateOf(TYPE_FOLDERS.getBoolean()) }
    var template by remember { mutableStateOf(FILENAME_TEMPLATE.getString()) }
    var dateFormat by remember { mutableStateOf(FileNameTemplate.dateFormat) }

    var pendingRestore by remember { mutableStateOf<FullBackup?>(null) }

    val exportLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            uri ?: return@rememberLauncherForActivityResult
            scope.launch {
                FullBackupUtil.export(context, uri)
                    .onSuccess { context.makeToast(R.string.backup_saved) }
                    .onFailure { context.makeToast(it.message ?: context.getString(R.string.backup_failed)) }
            }
        }
    val importLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri ?: return@rememberLauncherForActivityResult
            scope.launch {
                FullBackupUtil.read(context, uri)
                    .onSuccess { pendingRestore = it }
                    .onFailure { context.makeToast(it.message ?: context.getString(R.string.backup_failed)) }
            }
        }

    DownitPage(title = stringResource(R.string.download_behaviour), onNavigateBack = onNavigateBack) {
        item {
            DownitSection(title = stringResource(R.string.section_queue)) {
                Setting(stringResource(R.string.max_concurrent), stringResource(R.string.max_concurrent_desc)) {
                    KeptSegmented(
                        options = concurrencyChoices.map { it.toString() },
                        selectedIndex = nearest(concurrencyChoices, concurrency),
                        onSelect = {
                            concurrency = concurrencyChoices[it]
                            MAX_CONCURRENT.updateInt(concurrency)
                        },
                    )
                }
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.queue_summary),
                    description = stringResource(R.string.queue_summary_desc),
                    icon = DownitIcons.Bell,
                    checked = summary,
                ) {
                    summary = it
                    QUEUE_SUMMARY.updateBoolean(it)
                }
            }
        }
        item {
            DownitSection(title = stringResource(R.string.section_failures)) {
                Setting(stringResource(R.string.retry_count), stringResource(R.string.retry_count_desc)) {
                    KeptSegmented(
                        options = retryChoices.map { it.toString() },
                        selectedIndex = nearest(retryChoices, retries),
                        onSelect = {
                            retries = retryChoices[it]
                            RETRY_COUNT.updateInt(retries)
                        },
                    )
                }
                DownitRowDivider()
                Setting(stringResource(R.string.retry_delay), stringResource(R.string.retry_delay_desc)) {
                    KeptSegmented(
                        options = delayChoices.map(::secondsLabel),
                        selectedIndex = nearest(delayChoices, delay),
                        onSelect = {
                            delay = delayChoices[it]
                            RETRY_DELAY.updateInt(delay)
                        },
                    )
                }
                DownitRowDivider()
                Setting(stringResource(R.string.retry_max_delay), stringResource(R.string.retry_max_delay_desc)) {
                    KeptSegmented(
                        options = capChoices.map(::secondsLabel),
                        selectedIndex = nearest(capChoices, cap),
                        onSelect = {
                            cap = capChoices[it]
                            RETRY_MAX_DELAY.updateInt(cap)
                        },
                    )
                }
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.auto_resume),
                    description = stringResource(R.string.auto_resume_desc),
                    icon = DownitIcons.Restore,
                    checked = autoResume,
                ) {
                    autoResume = it
                    AUTO_RESUME.updateBoolean(it)
                }
            }
        }
        item {
            DownitSection(title = stringResource(R.string.section_files)) {
                DownitSwitchRow(
                    title = stringResource(R.string.type_folders),
                    description = stringResource(R.string.type_folders_desc),
                    icon = DownitIcons.Folder,
                    checked = typeFolders,
                ) {
                    typeFolders = it
                    TYPE_FOLDERS.updateBoolean(it)
                }
                DownitRowDivider()
                Setting(stringResource(R.string.filename_template), stringResource(R.string.filename_template_desc)) {
                    KeptSearchField(
                        value = template,
                        onValueChange = {
                            template = it
                            FILENAME_TEMPLATE.updateString(it)
                        },
                        placeholder = "{title} {quality}",
                        leadingIcon = DownitIcons.Edit,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FileNameTemplate.placeholders.forEach { ph ->
                            KeptChip(
                                text = ph,
                                selected = false,
                                onClick = {
                                    template = (template.trimEnd() + " " + ph).trim()
                                    FILENAME_TEMPLATE.updateString(template)
                                },
                            )
                        }
                    }
                    KeptSegmented(
                        options = FileNameTemplate.dateFormats,
                        selectedIndex = FileNameTemplate.dateFormats.indexOf(dateFormat).coerceAtLeast(0),
                        onSelect = {
                            dateFormat = FileNameTemplate.dateFormats[it]
                            FILENAME_DATE_FORMAT.updateString(dateFormat)
                        },
                    )
                    val preview =
                        FileNameTemplate.render(
                            title = stringResource(R.string.sample_title),
                            quality = "1080p",
                            site = "YouTube",
                            id = "dQw4w9WgXcQ",
                            template = template.ifBlank { "{title}" },
                            dateFormat = dateFormat,
                        ) + ".mp4"
                    Text(
                        text = stringResource(R.string.filename_preview, preview),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        item {
            DownitSection(title = stringResource(R.string.section_backup)) {
                Setting(stringResource(R.string.backup_title), stringResource(R.string.backup_desc)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DownitPillButton(
                            text = stringResource(R.string.backup_export),
                            icon = DownitIcons.Storage,
                            modifier = Modifier.weight(1f),
                            height = 48.dp,
                        ) {
                            exportLauncher.launch(FullBackupUtil.fileName())
                        }
                        DownitPillButton(
                            text = stringResource(R.string.backup_import),
                            icon = DownitIcons.Restore,
                            modifier = Modifier.weight(1f),
                            height = 48.dp,
                        ) {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                        }
                    }
                }
            }
        }
    }

    pendingRestore?.let { backup ->
        fun restore(replace: Boolean) {
            pendingRestore = null
            scope.launch {
                runCatching { FullBackupUtil.apply(context, backup, replace) }
                    .onSuccess {
                        context.makeToast(
                            context.getString(R.string.backup_restored, it.settings, it.history, it.tasks, it.scheduled)
                        )
                    }
                    .onFailure { context.makeToast(it.message ?: context.getString(R.string.backup_failed)) }
            }
        }
        KeptDialog(
            title = stringResource(R.string.backup_restore_title),
            text =
                stringResource(
                    R.string.backup_restore_text,
                    backup.history.size,
                    com.mo3gza.downit.util.PreferenceUtil.decodeTasks(backup.tasks)
                        .count {
                            it.key.type !is com.mo3gza.downit.download.Task.TypeInfo.CustomCommand
                        },
                ),
            confirmText = stringResource(R.string.backup_merge),
            icon = DownitIcons.Restore,
            onConfirm = { restore(replace = false) },
            onDismissRequest = { pendingRestore = null },
        ) {
            Text(
                text = stringResource(R.string.backup_replace_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            DownitPillButton(
                text = stringResource(R.string.backup_replace),
                danger = true,
                modifier = Modifier.fillMaxWidth(),
                height = 44.dp,
            ) {
                restore(replace = true)
            }
        }
    }
}

/** A setting with its control under the title, for choices that don't fit on one line. */
@Composable
private fun Setting(title: String, description: String, control: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        control()
    }
}
