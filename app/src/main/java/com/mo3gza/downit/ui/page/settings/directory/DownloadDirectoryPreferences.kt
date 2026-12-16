@file:OptIn(ExperimentalPermissionsApi::class)

package com.mo3gza.downit.ui.page.settings.directory

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import com.mo3gza.downit.ui.icon.DownitIcons

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import com.mo3gza.downit.App
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.booleanState
import com.mo3gza.downit.ui.common.stringState
import com.mo3gza.downit.ui.component.BackButton
import com.mo3gza.downit.ui.component.ConfirmButton
import com.mo3gza.downit.ui.component.DialogSingleChoiceItem
import com.mo3gza.downit.ui.component.DismissButton
import com.mo3gza.downit.ui.component.LinkButton
import com.mo3gza.downit.ui.component.OutlinedButtonChip
import com.mo3gza.downit.ui.component.PreferenceInfo
import com.mo3gza.downit.ui.component.PreferenceItem
import com.mo3gza.downit.ui.component.PreferenceSubtitle
import com.mo3gza.downit.ui.component.PreferenceSwitch
import com.mo3gza.downit.ui.component.PreferenceSwitchWithDivider
import com.mo3gza.downit.ui.component.PreferencesHintCard
import com.mo3gza.downit.ui.component.DownitDialog
import com.mo3gza.downit.util.COMMAND_DIRECTORY
import com.mo3gza.downit.util.CUSTOM_COMMAND
import com.mo3gza.downit.util.CUSTOM_OUTPUT_TEMPLATE
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.FileUtil.getConfigDirectory
import com.mo3gza.downit.util.FileUtil.getExternalTempDir
import com.mo3gza.downit.util.OUTPUT_TEMPLATE
import com.mo3gza.downit.util.PRIVATE_DIRECTORY
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateString
import com.mo3gza.downit.util.RESTRICT_FILENAMES
import com.mo3gza.downit.util.SDCARD_DOWNLOAD
import com.mo3gza.downit.util.SDCARD_URI
import com.mo3gza.downit.util.SUBDIRECTORY_EXTRACTOR
import com.mo3gza.downit.util.SUBDIRECTORY_PLAYLIST_TITLE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ytdlpOutputTemplateReference = "https://github.com/yt-dlp/yt-dlp#output-template"
private val PublicDownloadsDirectory =
    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).path
private val PublicDocumentDirectory =
    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).path
private const val ytdlpFilesystemReference = "https://github.com/yt-dlp/yt-dlp#filesystem-options"

private fun String.isValidDirectory(): Boolean {
    return isEmpty() || contains(PublicDownloadsDirectory) || contains(PublicDocumentDirectory)
}

enum class Directory {
    AUDIO,
    VIDEO,
    SDCARD,
    CUSTOM_COMMAND,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun DownloadDirectoryPreferences(onNavigateBack: () -> Unit) {

    val uriHandler = LocalUriHandler.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
            rememberTopAppBarState(),
            canScroll = { true },
        )
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showSubdirectoryDialog by remember { mutableStateOf(false) }

    var isPrivateDirectoryEnabled by remember { mutableStateOf(PRIVATE_DIRECTORY.getBoolean()) }

    var videoDirectoryText by
        remember(isPrivateDirectoryEnabled) {
            mutableStateOf(
                if (!isPrivateDirectoryEnabled) App.videoDownloadDir else App.privateDownloadDir
            )
        }
    var audioDirectoryText by
        remember(isPrivateDirectoryEnabled) {
            mutableStateOf(
                if (!isPrivateDirectoryEnabled) App.audioDownloadDir else App.privateDownloadDir
            )
        }
    var sdcardUri by remember { mutableStateOf(SDCARD_URI.getString()) }
    var customCommandDirectory by COMMAND_DIRECTORY.stringState

    var sdcardDownload by remember { mutableStateOf(SDCARD_DOWNLOAD.getBoolean()) }

    var showClearTempDialog by remember { mutableStateOf(false) }
    var showCustomCommandDirectoryDialog by remember { mutableStateOf(false) }

    var editingDirectory by remember { mutableStateOf(Directory.VIDEO) }

    val isCustomCommandEnabled by remember { mutableStateOf(CUSTOM_COMMAND.getBoolean()) }

    var showOutputTemplateDialog by remember { mutableStateOf(false) }

    val storagePermission =
        rememberPermissionState(permission = Manifest.permission.WRITE_EXTERNAL_STORAGE)
    val showDirectoryAlert =
        Build.VERSION.SDK_INT >= 30 &&
            !Environment.isExternalStorageManager() &&
            (!audioDirectoryText.isValidDirectory() ||
                !videoDirectoryText.isValidDirectory() ||
                !customCommandDirectory.isValidDirectory())

    val launcher =
        rememberLauncherForActivityResult(
            object : ActivityResultContracts.OpenDocumentTree() {
                override fun createIntent(context: Context, input: Uri?): Intent {
                    return (super.createIntent(context, input)).apply {
                        flags =
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                    }
                }
            }
        ) {
            it?.let { uri ->
                App.updateDownloadDir(uri, editingDirectory)
                if (editingDirectory != Directory.SDCARD) {
                    val path = FileUtil.getRealPath(uri)
                    when (editingDirectory) {
                        Directory.AUDIO -> {
                            audioDirectoryText = path
                        }

                        Directory.VIDEO -> {
                            videoDirectoryText = path
                        }

                        Directory.SDCARD -> {
                            sdcardUri = uri.toString()
                        }

                        Directory.CUSTOM_COMMAND -> {
                            customCommandDirectory = path
                        }
                    }
                }
            }
        }

    fun openDirectoryChooser(directory: Directory = Directory.VIDEO) {
        editingDirectory = directory
        if (Build.VERSION.SDK_INT > 29 || storagePermission.status == PermissionStatus.Granted)
            launcher.launch(null)
        else storagePermission.launchPermissionRequest()
    }

    Box(Modifier.fillMaxSize()) {
        com.mo3gza.downit.ui.component.DownitPage(
            title = stringResource(id = R.string.download_directory),
            onNavigateBack = onNavigateBack,
        ) {
            if (isCustomCommandEnabled || showDirectoryAlert)
                item {
                    com.mo3gza.downit.ui.component.DownitSection(title = null) {
                        if (isCustomCommandEnabled)
                            com.mo3gza.downit.ui.component.DownitRow(
                                title = stringResource(id = R.string.custom_command_enabled_hint),
                                icon = DownitIcons.Info,
                            )
                        if (showDirectoryAlert)
                            com.mo3gza.downit.ui.component.DownitRow(
                                title = stringResource(R.string.permission_issue),
                                description = stringResource(R.string.permission_issue_desc),
                                icon = DownitIcons.SdCardAlert,
                                danger = true,
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= 30 && !Environment.isExternalStorageManager()) {
                                        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                            data = Uri.parse("package:" + context.packageName)
                                            if (resolveActivity(context.packageManager) != null)
                                                context.startActivity(this)
                                        }
                                    }
                                },
                            )
                    }
                }
            item {
                com.mo3gza.downit.ui.component.DownitSection(title = stringResource(R.string.general_settings)) {
                    if (!isCustomCommandEnabled) {
                        com.mo3gza.downit.ui.component.DownitRow(
                            title = stringResource(id = R.string.video_directory),
                            description = videoDirectoryText,
                            enabled = !isPrivateDirectoryEnabled && !sdcardDownload,
                            icon = DownitIcons.VideoLibrary,
                            onClick = { openDirectoryChooser(directory = Directory.VIDEO) },
                        )
                        com.mo3gza.downit.ui.component.DownitRow(
                            title = stringResource(id = R.string.audio_directory),
                            description = audioDirectoryText,
                            enabled = !isPrivateDirectoryEnabled && !sdcardDownload,
                            icon = DownitIcons.LibraryMusic,
                            onClick = { openDirectoryChooser(directory = Directory.AUDIO) },
                        )
                    }
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = stringResource(id = R.string.custom_command_directory),
                        description = customCommandDirectory.ifEmpty { stringResource(id = R.string.set_directory_desc) },
                        icon = DownitIcons.Folder,
                        onClick = { showCustomCommandDirectoryDialog = true },
                    )
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = stringResource(id = R.string.sdcard_directory),
                        description = sdcardUri.ifEmpty { stringResource(id = R.string.set_directory_desc) },
                        icon = DownitIcons.SdCard,
                        enabled = !isCustomCommandEnabled,
                        onClick = { openDirectoryChooser(Directory.SDCARD) },
                    ) {
                        Box(
                            Modifier.clickable(enabled = !isCustomCommandEnabled) {
                                if (sdcardUri.isNotEmpty()) {
                                    sdcardDownload = !sdcardDownload
                                    PreferenceUtil.updateValue(SDCARD_DOWNLOAD, sdcardDownload)
                                } else {
                                    openDirectoryChooser(Directory.SDCARD)
                                }
                            }
                        ) {
                            com.mo3gza.downit.ui.component.DownitSwitch(checked = sdcardDownload, enabled = !isCustomCommandEnabled)
                        }
                    }
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = stringResource(id = R.string.subdirectory),
                        description = stringResource(id = R.string.subdirectory_desc),
                        icon = DownitIcons.SnippetFolder,
                        enabled = !isCustomCommandEnabled && !sdcardDownload,
                        onClick = { showSubdirectoryDialog = true },
                    )
                }
            }
            item {
                com.mo3gza.downit.ui.component.DownitSection(title = stringResource(R.string.privacy)) {
                    com.mo3gza.downit.ui.component.DownitSwitchRow(
                        title = stringResource(id = R.string.private_directory),
                        description = stringResource(R.string.private_directory_desc),
                        icon = DownitIcons.TabUnselected,
                        enabled = !showDirectoryAlert && !sdcardDownload && !isCustomCommandEnabled,
                        checked = isPrivateDirectoryEnabled,
                        onCheckedChange = {
                            isPrivateDirectoryEnabled = it
                            PreferenceUtil.updateValue(PRIVATE_DIRECTORY, isPrivateDirectoryEnabled)
                        },
                    )
                }
            }
            item {
                var restrictFilenames by RESTRICT_FILENAMES.booleanState
                com.mo3gza.downit.ui.component.DownitSection(title = stringResource(R.string.advanced_settings)) {
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = stringResource(R.string.output_template),
                        description = stringResource(id = R.string.output_template_desc),
                        icon = DownitIcons.FolderSpecial,
                        enabled = !isCustomCommandEnabled && !sdcardDownload,
                        onClick = { showOutputTemplateDialog = true },
                    )
                    com.mo3gza.downit.ui.component.DownitSwitchRow(
                        title = stringResource(id = R.string.restrict_filenames),
                        description = stringResource(id = R.string.restrict_filenames_desc),
                        icon = DownitIcons.Spellcheck,
                        checked = restrictFilenames,
                        onCheckedChange = {
                            restrictFilenames = it
                            RESTRICT_FILENAMES.updateBoolean(it)
                        },
                    )
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = stringResource(R.string.clear_temp_files),
                        description = stringResource(R.string.clear_temp_files_desc),
                        icon = DownitIcons.FolderDelete,
                        onClick = { showClearTempDialog = true },
                    )
                }
            }
        }
        SnackbarHost(
            modifier = Modifier.align(Alignment.BottomCenter).systemBarsPadding(),
            hostState = snackbarHostState,
        )
    }

    if (showClearTempDialog) {
        // Paused and waiting downloads keep their progress in these files.
        val unfinished =
            org.koin.compose.koinInject<com.mo3gza.downit.download.DownloaderV2>()
                .getTaskStateMap()
                .values
                .count { it.downloadState !is com.mo3gza.downit.download.Task.DownloadState.Completed }
        com.mo3gza.downit.ui.component.KeptDialog(
            title = stringResource(id = R.string.clear_temp_files),
            text =
                stringResource(R.string.clear_temp_files_info, getExternalTempDir().absolutePath) +
                    if (unfinished > 0) "\n\n" + stringResource(R.string.clear_temp_unfinished, unfinished) else "",
            icon = DownitIcons.FolderDelete,
            danger = true,
            confirmText = stringResource(R.string.clear),
            onDismissRequest = { showClearTempDialog = false },
            onConfirm = {
                showClearTempDialog = false
                scope.launch(Dispatchers.IO) {
                    FileUtil.clearTempFiles(context.getConfigDirectory())
                    val count =
                        FileUtil.run {
                            clearTempFiles(getExternalTempDir()) +
                                clearTempFiles(context.getSdcardTempDir(null)) +
                                clearTempFiles(context.getInternalTempDir())
                        }
                    withContext(Dispatchers.Main) {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.clear_temp_files_count).format(count)
                        )
                    }
                }
            },
        )
    }
    val outputTemplate by
        remember(showOutputTemplateDialog) { mutableStateOf(OUTPUT_TEMPLATE.getString()) }
    val customTemplate by
        remember(showOutputTemplateDialog) { mutableStateOf(CUSTOM_OUTPUT_TEMPLATE.getString()) }
    if (showOutputTemplateDialog) {
        OutputTemplateDialog(
            selectedTemplate = outputTemplate,
            customTemplate = customTemplate,
            onDismissRequest = { showOutputTemplateDialog = false },
            onConfirm = { selected, custom ->
                OUTPUT_TEMPLATE.updateString(selected)
                CUSTOM_OUTPUT_TEMPLATE.updateString(custom)
                showOutputTemplateDialog = false
            },
        )
    }
    if (showCustomCommandDirectoryDialog) {
        com.mo3gza.downit.ui.component.DownitAlertDialog(
            onDismissRequest = { showCustomCommandDirectoryDialog = false },
            icon = { Icon(imageVector = DownitIcons.Folder, contentDescription = null) },
            title = {
                Text(
                    text = stringResource(id = R.string.custom_command_directory),
                    textAlign = TextAlign.Center,
                )
            },
            confirmButton = {
                ConfirmButton {
                    COMMAND_DIRECTORY.updateString(customCommandDirectory)
                    showCustomCommandDirectoryDialog = false
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        text = stringResource(R.string.custom_command_directory_desc),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    OutlinedTextField(
                        modifier = Modifier.padding(vertical = 8.dp),
                        value = customCommandDirectory,
                        onValueChange = { customCommandDirectory = it },
                        leadingIcon = { Text(text = "-P", fontFamily = FontFamily.Monospace) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        OutlinedButtonChip(
                            modifier = Modifier.padding(end = 8.dp),
                            label = stringResource(id = R.string.folder_picker),
                            icon = DownitIcons.FolderOpen,
                        ) {
                            openDirectoryChooser(Directory.CUSTOM_COMMAND)
                        }
                        OutlinedButtonChip(
                            label = stringResource(R.string.yt_dlp_docs),
                            icon = DownitIcons.OpenInNew,
                        ) {
                            uriHandler.openUri(ytdlpFilesystemReference)
                        }
                    }
                }
            },
            dismissButton = { DismissButton { showCustomCommandDirectoryDialog = false } },
        )
    }
    if (showSubdirectoryDialog) {
        DirectoryPreferenceDialog(
            onDismissRequest = { showSubdirectoryDialog = false },
            isWebsiteSelected = SUBDIRECTORY_EXTRACTOR.getBoolean(),
            isPlaylistTitleSelected = SUBDIRECTORY_PLAYLIST_TITLE.getBoolean(),
            onConfirm = { isWebsiteSelected, isPlaylistTitleSelected ->
                SUBDIRECTORY_EXTRACTOR.updateBoolean(isWebsiteSelected)
                SUBDIRECTORY_PLAYLIST_TITLE.updateBoolean(isPlaylistTitleSelected)
            },
        )
    }
}

@Composable
@Preview
fun OutputTemplateDialog(
    selectedTemplate: String = DownloadUtil.OUTPUT_TEMPLATE_DEFAULT,
    customTemplate: String = DownloadUtil.OUTPUT_TEMPLATE_ID,
    onDismissRequest: () -> Unit = {},
    onConfirm: (String, String) -> Unit = { s, s1 -> },
) {
    var editingTemplate by remember { mutableStateOf(customTemplate) }

    var selectedItem by remember {
        mutableIntStateOf(
            when (selectedTemplate) {
                DownloadUtil.OUTPUT_TEMPLATE_DEFAULT -> 1
                DownloadUtil.OUTPUT_TEMPLATE_ID -> 2
                else -> 3
            }
        )
    }

    var error by remember { mutableIntStateOf(0) }

    DownitDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            ConfirmButton(enabled = error == 0) {
                onConfirm(
                    when (selectedItem) {
                        1 -> DownloadUtil.OUTPUT_TEMPLATE_DEFAULT
                        2 -> DownloadUtil.OUTPUT_TEMPLATE_ID
                        else -> editingTemplate
                    },
                    editingTemplate,
                )
            }
        },
        dismissButton = { DismissButton { onDismissRequest() } },
        title = { Text(text = stringResource(id = R.string.output_template)) },
        icon = { Icon(imageVector = DownitIcons.FolderSpecial, contentDescription = null) },
        text = {
            Column {
                Text(
                    text = stringResource(id = R.string.output_template_desc),
                    modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 12.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )

                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    CompositionLocalProvider(
                        LocalTextStyle provides
                            LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
                    ) {
                        DialogSingleChoiceItem(
                            text = DownloadUtil.OUTPUT_TEMPLATE_DEFAULT,
                            selected = selectedItem == 1,
                        ) {
                            selectedItem = 1
                        }
                        DialogSingleChoiceItem(
                            text = DownloadUtil.OUTPUT_TEMPLATE_ID,
                            selected = selectedItem == 2,
                        ) {
                            selectedItem = 2
                        }
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                                    .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                        ) {
                            RadioButton(
                                modifier = Modifier.clearAndSetSemantics {},
                                selected = selectedItem == 3,
                                onClick = { selectedItem = 3 },
                            )
                            OutlinedTextField(
                                value = editingTemplate,
                                onValueChange = {
                                    error =
                                        if (!it.contains(DownloadUtil.BASENAME)) {
                                            1
                                        } else if (!it.endsWith(DownloadUtil.EXTENSION)) {
                                            2
                                        } else {
                                            0
                                        }
                                    editingTemplate = it
                                },
                                isError = error != 0,
                                supportingText = {
                                    Text(
                                        "Required: ${DownloadUtil.BASENAME}, ${DownloadUtil.EXTENSION}",
                                        fontFamily = FontFamily.Monospace,
                                    )
                                },
                                label = { Text(text = stringResource(id = R.string.custom)) },
                            )
                        }
                    }
                }

                LinkButton(
                    link = ytdlpOutputTemplateReference,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        },
    )
}
