package com.mo3gza.downit.ui.page.settings.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.page.settings.download.Setting
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitPillButton
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.KeptDialog
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.util.FullBackup
import com.mo3gza.downit.util.FullBackupUtil
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.makeToast
import kotlinx.coroutines.launch

/** One file with everything the app remembers: save it, or bring one back. */
@Composable
fun BackupPage(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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

    DownitPage(title = stringResource(R.string.section_backup), onNavigateBack = onNavigateBack) {
        item {
            DownitSection(title = null) {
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
                    com.mo3gza.downit.util.PreferenceUtil.decodeTasks(backup.tasks).size,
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
