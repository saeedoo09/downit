package com.mo3gza.downit.ui.page.download

import com.mo3gza.downit.ui.icon.DownitIcons

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.booleanState
import com.mo3gza.downit.ui.common.intState
import com.mo3gza.downit.ui.common.motion.materialSharedAxisYIn
import com.mo3gza.downit.ui.component.ButtonChip
import com.mo3gza.downit.ui.component.DismissButton
import com.mo3gza.downit.ui.component.DrawerSheetSubtitle
import com.mo3gza.downit.ui.component.FilledButtonWithIcon
import com.mo3gza.downit.ui.component.OutlinedButtonWithIcon
import com.mo3gza.downit.ui.component.DownitModalBottomSheet
import com.mo3gza.downit.ui.component.DownitModalBottomSheetM2
import com.mo3gza.downit.ui.component.SingleChoiceChip
import com.mo3gza.downit.ui.component.VideoFilterChip
import com.mo3gza.downit.ui.page.command.TemplatePickerDialog
import com.mo3gza.downit.ui.page.settings.command.CommandTemplateDialog
import com.mo3gza.downit.ui.page.settings.format.AudioConversionQuickSettingsDialog
import com.mo3gza.downit.ui.page.settings.format.FormatSortingDialog
import com.mo3gza.downit.ui.page.settings.format.VideoFormatDialog
import com.mo3gza.downit.ui.page.settings.format.VideoQualityDialog
import com.mo3gza.downit.ui.page.settings.network.CookiesQuickSettingsDialog
import com.mo3gza.downit.util.AUDIO_CONVERSION_FORMAT
import com.mo3gza.downit.util.AUDIO_CONVERT
import com.mo3gza.downit.util.CONVERT_M4A
import com.mo3gza.downit.util.CONVERT_MP3
import com.mo3gza.downit.util.COOKIES
import com.mo3gza.downit.util.CUSTOM_COMMAND
import com.mo3gza.downit.util.DOWNLOAD_TYPE_INITIALIZATION
import com.mo3gza.downit.util.DatabaseUtil
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.DownloadUtil.toFormatSorter
import com.mo3gza.downit.util.EXTRACT_AUDIO
import com.mo3gza.downit.util.FORMAT_SELECTION
import com.mo3gza.downit.util.FORMAT_SORTING
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.FileUtil.getCookiesFile
import com.mo3gza.downit.util.PLAYLIST
import com.mo3gza.downit.util.PreferenceStrings
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateInt
import com.mo3gza.downit.util.PreferenceUtil.updateString
import com.mo3gza.downit.util.SORTING_FIELDS
import com.mo3gza.downit.util.SUBTITLE
import com.mo3gza.downit.util.TEMPLATE_ID
import com.mo3gza.downit.util.THUMBNAIL
import com.mo3gza.downit.util.USE_PREVIOUS_SELECTION
import com.mo3gza.downit.util.VIDEO_FORMAT
import com.mo3gza.downit.util.VIDEO_QUALITY
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class DownloadType {
    Audio,
    Video,
    Playlist,
    Command,
}

@Composable
private fun DownloadType.label(): String =
    stringResource(
        when (this) {
            DownloadType.Audio -> R.string.audio
            DownloadType.Video -> R.string.video
            DownloadType.Command -> R.string.commands
            DownloadType.Playlist -> R.string.playlist
        }
    )

private fun DownloadType.updatePreference() {
    when (this) {
        DownloadType.Audio -> {
            EXTRACT_AUDIO.updateBoolean(true)
            CUSTOM_COMMAND.updateBoolean(false)
        }

        DownloadType.Video -> {
            EXTRACT_AUDIO.updateBoolean(false)
            CUSTOM_COMMAND.updateBoolean(false)
        }

        DownloadType.Command -> {
            CUSTOM_COMMAND.updateBoolean(true)
        }

        DownloadType.Playlist -> {
            PLAYLIST.updateBoolean(true)
            CUSTOM_COMMAND.updateBoolean(false)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadSettingDialog(
    useDialog: Boolean = false,
    showDialog: Boolean = false,
    isQuickDownload: Boolean = false,
    onNavigateToCookieGeneratorPage: (String) -> Unit = {},
    onDownloadConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    //    val audio by remember { mutableStateOf(EXTRACT_AUDIO.getBoolean()) }

    var thumbnail by remember { mutableStateOf(THUMBNAIL.getBoolean()) }
    var subtitle by remember { mutableStateOf(SUBTITLE.getBoolean()) }
    var formatSelection by FORMAT_SELECTION.booleanState
    var videoFormatPreference by VIDEO_FORMAT.intState
    var videoQuality by VIDEO_QUALITY.intState
    var cookies by COOKIES.booleanState
    var formatSorting by FORMAT_SORTING.booleanState

    val downloadTypes =
        remember(isQuickDownload) {
            if (isQuickDownload) {
                DownloadType.entries - DownloadType.Playlist
            } else {
                DownloadType.entries
            }
        }

    var selectedType by
        remember(showDialog) {
            mutableStateOf(
                when (DOWNLOAD_TYPE_INITIALIZATION.getInt()) {
                    USE_PREVIOUS_SELECTION -> {
                        if (CUSTOM_COMMAND.getBoolean()) {
                            DownloadType.Command
                        } else if (EXTRACT_AUDIO.getBoolean()) {
                            DownloadType.Audio
                        } else {
                            DownloadType.Video
                        }
                    }

                    else -> {
                        null
                    }
                }
            )
        }

    var showAudioSettingsDialog by remember { mutableStateOf(false) }
    var showVideoQualityDialog by remember { mutableStateOf(false) }
    var showVideoFormatDialog by remember { mutableStateOf(false) }
    var showAudioConversionDialog by remember { mutableStateOf(false) }
    var showFormatSortingDialog by remember { mutableStateOf(false) }

    var sortingFields by
        remember(showFormatSortingDialog) { mutableStateOf(SORTING_FIELDS.getString()) }

    var showTemplateSelectionDialog by remember { mutableStateOf(false) }
    var showTemplateCreatorDialog by remember { mutableStateOf(false) }
    var showTemplateEditorDialog by remember { mutableStateOf(false) }

    var showCookiesDialog by rememberSaveable { mutableStateOf(false) }

    val cookiesProfiles by DatabaseUtil.getCookiesFlow().collectAsStateWithLifecycle(emptyList())

    val template by
        remember(showTemplateCreatorDialog, showTemplateSelectionDialog, showTemplateEditorDialog) {
            mutableStateOf(PreferenceUtil.getTemplate())
        }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(showCookiesDialog) {
        withContext(Dispatchers.IO) {
            DownloadUtil.refreshCookiesFile()
        }
    }

    val downloadButtonCallback = {
        onDismissRequest()
        onDownloadConfirm()
    }

    val sheetContent: @Composable () -> Unit = {
        Column {
            DrawerSheetSubtitle(text = stringResource(id = R.string.download_type))

            LazyRow(modifier = Modifier.fillMaxWidth()) {
                items(downloadTypes) { type ->
                    SingleChoiceChip(selected = type == selectedType, label = type.label()) {
                        selectedType = type
                        type.updatePreference()
                    }
                }
            }

            if (!isQuickDownload) {
                DrawerSheetSubtitle(text = stringResource(id = R.string.format_selection))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    SingleChoiceChip(
                        selected = !formatSelection || selectedType == DownloadType.Playlist,
                        onClick = {
                            formatSelection = false
                            FORMAT_SELECTION.updateBoolean(false)
                        },
                        enabled = selectedType != DownloadType.Command,
                        label = stringResource(id = R.string.auto),
                    )
                    SingleChoiceChip(
                        selected = formatSelection && selectedType != DownloadType.Playlist,
                        onClick = {
                            formatSelection = true
                            FORMAT_SELECTION.updateBoolean(true)
                        },
                        enabled =
                            selectedType != DownloadType.Command &&
                                selectedType != DownloadType.Playlist,
                        label = stringResource(id = R.string.custom),
                    )
                }
            }

            DrawerSheetSubtitle(
                text =
                    stringResource(
                        id =
                            if (selectedType == DownloadType.Command) R.string.template_selection
                            else R.string.format_preference
                    )
            )
            AnimatedContent(
                targetState = selectedType,
                label = "",
                transitionSpec = {
                    (materialSharedAxisYIn(initialOffsetY = { it / 4 })).togetherWith(
                        fadeOut(tween(durationMillis = 80))
                    )
                },
            ) { type ->
                when (type) {
                    DownloadType.Command -> {
                        LazyRow(modifier = Modifier) {
                            item {
                                ButtonChip(
                                    icon = DownitIcons.Code,
                                    label = template.name,
                                    onClick = { showTemplateSelectionDialog = true },
                                )
                            }
                            item {
                                ButtonChip(
                                    icon = DownitIcons.NewLabel,
                                    label = stringResource(id = R.string.new_template),
                                    onClick = { showTemplateCreatorDialog = true },
                                )
                            }
                            item {
                                ButtonChip(
                                    icon = DownitIcons.Edit,
                                    label =
                                        stringResource(id = R.string.edit_template, template.name),
                                    onClick = { showTemplateEditorDialog = true },
                                )
                            }
                        }
                    }

                    else -> {
                        Row(
                            modifier =
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                        ) {
                            if (type != DownloadType.Audio) {
                                ButtonChip(
                                    onClick = { showVideoFormatDialog = true },
                                    enabled = !formatSorting && type != null,
                                    label =
                                        PreferenceStrings.getVideoFormatLabel(
                                            videoFormatPreference
                                        ),
                                    icon = DownitIcons.VideoFile,
                                    iconDescription =
                                        stringResource(id = R.string.video_format_preference),
                                )
                                ButtonChip(
                                    label = PreferenceStrings.getVideoResolutionDesc(),
                                    icon = DownitIcons.HighQuality,
                                    enabled = !formatSorting && type != null,
                                    iconDescription = stringResource(id = R.string.video_quality),
                                ) {
                                    showVideoQualityDialog = true
                                }
                            }
                            ButtonChip(
                                onClick = { showAudioSettingsDialog = true },
                                enabled = !formatSorting && type != null,
                                label = stringResource(R.string.audio_format),
                                icon = DownitIcons.AudioFile,
                            )
                            val convertToMp3 = stringResource(id = R.string.convert_to, "mp3")
                            val convertToM4a = stringResource(id = R.string.convert_to, "m4a")
                            val notConvert = stringResource(id = R.string.not_convert)

                            if (type == DownloadType.Audio) {
                                val convertAudioLabelText by
                                    remember(showAudioConversionDialog, type) {
                                        derivedStateOf {
                                            if (!AUDIO_CONVERT.getBoolean()) {
                                                notConvert
                                            } else {
                                                val format = AUDIO_CONVERSION_FORMAT.getInt()
                                                when (format) {
                                                    CONVERT_MP3 -> convertToMp3
                                                    CONVERT_M4A -> convertToM4a
                                                    else -> notConvert
                                                }
                                            }
                                        }
                                    }
                                ButtonChip(
                                    label = convertAudioLabelText,
                                    icon = DownitIcons.Sync,
                                ) {
                                    showAudioConversionDialog = true
                                }
                            }
                        }
                    }
                }
            }

            DrawerSheetSubtitle(text = stringResource(R.string.additional_settings))

            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                if (cookiesProfiles.isNotEmpty()) {
                    VideoFilterChip(
                        selected = cookies,
                        onClick = {
                            if (isQuickDownload) {
                                cookies = !cookies
                                COOKIES.updateBoolean(cookies)
                            } else {
                                showCookiesDialog = true
                            }
                        },
                        label = stringResource(id = R.string.cookies),
                    )
                }
                if (sortingFields.isNotEmpty()) {
                    FilterChip(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        selected = formatSorting,
                        enabled = selectedType != DownloadType.Command,
                        onClick = { showFormatSortingDialog = true },
                        label = { Text(text = stringResource(id = R.string.format_sorting)) },
                    )
                }

                VideoFilterChip(
                    selected = subtitle,
                    enabled = selectedType != DownloadType.Command,
                    onClick = {
                        subtitle = !subtitle
                        SUBTITLE.updateBoolean(subtitle)
                    },
                    label = stringResource(id = R.string.download_subtitles),
                )
                VideoFilterChip(
                    selected = thumbnail,
                    enabled = selectedType != DownloadType.Command,
                    onClick = {
                        thumbnail = !thumbnail
                        THUMBNAIL.updateBoolean(thumbnail)
                    },
                    label = stringResource(R.string.create_thumbnail),
                )
            }
        }
    }
    if (showDialog) {

        @Composable
        fun SheetContent(onDismissRequest: () -> Unit) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Icon(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    imageVector = DownitIcons.DoneAll,
                    contentDescription = null,
                )
                Text(
                    text = stringResource(R.string.settings_before_download),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier =
                        Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                sheetContent()
                val state = rememberLazyListState()
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.End,
                    state = state,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        OutlinedButtonWithIcon(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            onClick = onDismissRequest,
                            icon = DownitIcons.Cancel,
                            text = stringResource(R.string.cancel),
                        )
                    }
                    item {
                        FilledButtonWithIcon(
                            onClick = downloadButtonCallback,
                            icon = DownitIcons.DownloadDone,
                            text = stringResource(R.string.start_download),
                            enabled = selectedType != null,
                        )
                    }
                }
            }
        }

        if (!useDialog) {
            val useMD2BottomSheet = Build.VERSION.SDK_INT < 30
            if (useMD2BottomSheet) {
                val sheetState =
                    androidx.compose.material.rememberModalBottomSheetState(
                        initialValue = ModalBottomSheetValue.Hidden,
                        skipHalfExpanded = true,
                    )

                BackHandler(sheetState.targetValue == ModalBottomSheetValue.Expanded) {
                    scope.launch { sheetState.hide() }
                }

                LaunchedEffect(Unit) { sheetState.show() }

                LaunchedEffect(sheetState.isVisible) {
                    if (sheetState.targetValue == ModalBottomSheetValue.Hidden) {
                        onDismissRequest()
                    }
                }

                DownitModalBottomSheetM2(
                    sheetState = sheetState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    sheetContent = {
                        SheetContent(onDismissRequest = { scope.launch { sheetState.hide() } })
                    },
                )
            } else {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                val onSheetDismiss: () -> Unit = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onDismissRequest() }
                }

                DownitModalBottomSheet(
                    sheetState = sheetState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    onDismissRequest = onDismissRequest,
                    content = { SheetContent(onDismissRequest = onSheetDismiss) },
                )
            }
        } else {
            AlertDialog(
                onDismissRequest = onDismissRequest,
                confirmButton = {
                    TextButton(onClick = downloadButtonCallback) {
                        Text(text = stringResource(R.string.start_download))
                    }
                },
                dismissButton = { DismissButton { onDismissRequest() } },
                icon = { Icon(imageVector = DownitIcons.DoneAll, contentDescription = null) },
                title = {
                    Text(
                        stringResource(R.string.settings_before_download),
                        textAlign = TextAlign.Center,
                    )
                },
                text = { Column(Modifier.verticalScroll(rememberScrollState())) { sheetContent() } },
            )
        }
    }

    if (showAudioSettingsDialog) {
        //        AudioQuickSettingsDialog(onDismissRequest = { showAudioSettingsDialog = false })
    }
    if (showVideoFormatDialog) {
        VideoFormatDialog(
            videoFormatPreference = videoFormatPreference,
            onDismissRequest = { showVideoFormatDialog = false },
            onConfirm = {
                videoFormatPreference = it
                VIDEO_FORMAT.updateInt(it)
            },
        )
    }
    if (showVideoQualityDialog) {
        VideoQualityDialog(
            videoQuality = videoQuality,
            onDismissRequest = { showVideoQualityDialog = false },
            onConfirm = {
                VIDEO_QUALITY.updateInt(it)
                videoQuality = it
            },
        )
    }

    if (showTemplateSelectionDialog) {
        TemplatePickerDialog { showTemplateSelectionDialog = false }
    }
    if (showTemplateCreatorDialog) {
        CommandTemplateDialog(
            onDismissRequest = { showTemplateCreatorDialog = false },
            confirmationCallback = { scope.launch { TEMPLATE_ID.updateInt(it) } },
        )
    }
    if (showTemplateEditorDialog) {
        CommandTemplateDialog(
            commandTemplate = template,
            onDismissRequest = { showTemplateEditorDialog = false },
        )
    }
    if (showCookiesDialog && cookiesProfiles.isNotEmpty()) {
        CookiesQuickSettingsDialog(
            onDismissRequest = { showCookiesDialog = false },
            onConfirm = {},
            cookieProfiles = cookiesProfiles,
            onCookieProfileClicked = { onNavigateToCookieGeneratorPage(it.url) },
            isCookiesEnabled = cookies,
            onCookiesToggled = {
                cookies = it
                COOKIES.updateBoolean(cookies)
            },
        )
    }
    if (showAudioConversionDialog) {
        AudioConversionQuickSettingsDialog(onDismissRequest = { showAudioConversionDialog = false })
    }
    if (showFormatSortingDialog) {
        FormatSortingDialog(
            fields = sortingFields,
            showSwitch = true,
            toggleableValue = formatSorting,
            onSwitchChecked = {
                formatSorting = it
                FORMAT_SORTING.updateBoolean(it)
            },
            onImport = {
                sortingFields =
                    DownloadUtil.DownloadPreferences.createFromPreferences().toFormatSorter()
            },
            onDismissRequest = { showFormatSortingDialog = false },
            onConfirm = {
                sortingFields = it
                SORTING_FIELDS.updateString(it)
            },
        )
    }
}
