package com.mo3gza.downit.ui.page.videolist

import com.mo3gza.downit.ui.icon.DownitIcons

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import com.mo3gza.downit.ui.page.downloadv2.downloadsGrid
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mo3gza.downit.App
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.theme.DownitColors
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import com.mo3gza.downit.database.backup.BackupUtil
import com.mo3gza.downit.database.backup.BackupUtil.BackupDestination.Clipboard
import com.mo3gza.downit.database.backup.BackupUtil.BackupDestination.File
import com.mo3gza.downit.database.backup.BackupUtil.toJsonString
import com.mo3gza.downit.database.backup.BackupUtil.toURLListString
import com.mo3gza.downit.database.objects.DownloadedVideoInfo
import com.mo3gza.downit.ui.common.HapticFeedback.slightHapticFeedback
import com.mo3gza.downit.ui.common.LocalWindowWidthState
import com.mo3gza.downit.ui.component.BackButton
import com.mo3gza.downit.ui.component.CheckBoxItem
import com.mo3gza.downit.ui.component.ConfirmButton
import com.mo3gza.downit.ui.component.DismissButton
import com.mo3gza.downit.ui.component.MediaListItem
import com.mo3gza.downit.ui.component.DownitDialog
import com.mo3gza.downit.ui.component.DownitCircleButton
import com.mo3gza.downit.ui.component.DownitSectionHeader
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.component.DownitTitleBar
import com.mo3gza.downit.ui.component.KeptChip
import com.mo3gza.downit.util.FileKind
import com.mo3gza.downit.ui.component.KeptChipStyle
import com.mo3gza.downit.ui.component.KeptDialog
import com.mo3gza.downit.ui.component.KeptEmptyState
import com.mo3gza.downit.ui.component.KeptSearchField
import com.mo3gza.downit.ui.component.KeptSmallIconButton
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.border
import com.mo3gza.downit.ui.component.VideoFilterChip
import com.mo3gza.downit.ui.svg.DynamicColorImageVectors
import com.mo3gza.downit.ui.svg.drawablevectors.videoSteaming
import com.mo3gza.downit.util.AUDIO_REGEX
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.ToastUtil
import com.mo3gza.downit.util.toFileSizeText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

fun DownloadedVideoInfo.filterByType(
    videoFilter: Boolean = false,
    audioFilter: Boolean = true,
): Boolean {
    return if (!(videoFilter || audioFilter)) true
    else if (audioFilter) this.videoPath.contains(Regex(AUDIO_REGEX))
    else !this.videoPath.contains(Regex(AUDIO_REGEX))
}

fun DownloadedVideoInfo.filterSort(
    viewState: VideoListViewModel.VideoListViewState,
    filterSet: Set<String>,
): Boolean {
    return filterByType(videoFilter = viewState.videoFilter, audioFilter = viewState.audioFilter) &&
        filterByExtractor(filterSet.elementAtOrNull(viewState.activeFilterIndex))
}

fun DownloadedVideoInfo.filterByExtractor(extractor: String?): Boolean {
    return extractor.isNullOrEmpty() || (this.extractor == extractor)
}

private const val TAG = "VideoListPage"

enum class HistorySort(val labelRes: Int) {
    Date(R.string.sort_date),
    Size(R.string.sort_size),
    Name(R.string.sort_name),
    Type(R.string.sort_type),
}

/** What the saved file is: by its extension, else video/audio by the old rule. */
fun DownloadedVideoInfo.kind(): FileKind =
    FileKind.ofName(videoPath.substringAfterLast('/'))
        ?: if (videoPath.contains(Regex(AUDIO_REGEX))) FileKind.Audio else FileKind.Video

/** When the file was saved: the file's own time (yt-dlp runs with --no-mtime). 0 when unknown. */
fun DownloadedVideoInfo.savedAt(): Long =
    if (videoPath.startsWith("content://")) 0L else java.io.File(videoPath).lastModified()

private fun sortHistory(
    list: List<DownloadedVideoInfo>,
    sort: HistorySort,
    sizes: Map<Int, Long>,
    times: Map<Int, Long>,
): List<DownloadedVideoInfo> =
    when (sort) {
        // Newest first; rows without a file time keep their insertion order at the end.
        HistorySort.Date -> list.sortedWith(compareByDescending<DownloadedVideoInfo> { times[it.id] ?: 0L }.thenByDescending { it.id })
        HistorySort.Size -> list.sortedByDescending { sizes[it.id] ?: 0L }
        HistorySort.Name -> list.sortedBy { it.videoTitle.lowercase() }
        HistorySort.Type -> list.sortedWith(compareBy<DownloadedVideoInfo> { it.kind() }.thenBy { it.videoTitle.lowercase() })
    }

/** "Today", "Yesterday", the weekday this week, else the date. */
private fun dayLabel(context: android.content.Context, time: Long): String {
    if (time <= 0L) return context.getString(R.string.day_earlier)
    val cal = java.util.Calendar.getInstance()
    fun startOfDay(offsetDays: Int): Long =
        (cal.clone() as java.util.Calendar).apply {
            timeInMillis = System.currentTimeMillis()
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
            add(java.util.Calendar.DAY_OF_YEAR, -offsetDays)
        }.timeInMillis
    return when {
        time >= startOfDay(0) -> context.getString(R.string.day_today)
        time >= startOfDay(1) -> context.getString(R.string.day_yesterday)
        time >= startOfDay(6) ->
            java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault()).format(java.util.Date(time))
        else -> java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(java.util.Date(time))
    }
}

@Composable
private fun SortButton(current: HistorySort, onChange: (HistorySort) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        com.mo3gza.downit.ui.component.KeptSmallIconButton(
            icon = DownitIcons.Sort,
            contentDescription = stringResource(R.string.sort_by),
            onClick = { open = true },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            HistorySort.entries.forEach { s ->
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(s.labelRes),
                            color = if (s == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    onClick = {
                        open = false
                        onChange(s)
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoListPage(viewModel: VideoListViewModel = koinViewModel(), onNavigateBack: () -> Unit) {
    val viewState by viewModel.stateFlow.collectAsStateWithLifecycle()
    val fullVideoList by viewModel.videoListFlow.collectAsStateWithLifecycle(emptyList())
    val searchedVideoList by
        viewModel.searchedVideoListFlow.collectAsStateWithLifecycle(emptyList())

    val videoList = if (viewState.isSearching) searchedVideoList else fullVideoList
    val filterSet by viewModel.filterSetFlow.collectAsState(mutableSetOf())

    val scrollBehavior =
        if (fullVideoList.isNotEmpty())
            TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
                rememberTopAppBarState(),
                canScroll = { true },
            )
        else TopAppBarDefaults.pinnedScrollBehavior()

    val scope = rememberCoroutineScope()
    val softKeyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val fileSizeMap by
        viewModel.fileSizeMapFlow.collectAsStateWithLifecycle(initialValue = emptyMap())
    var sortBy by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(HistorySort.Date) }
    var kindFilter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<FileKind?>(null) }
    val dayContext = androidx.compose.ui.platform.LocalContext.current
    // File times read once per list change, not on every recomposition.
    val savedTimes = remember(fullVideoList) { fullVideoList.associate { it.id to it.savedAt() } }
    val extraKinds = remember(fullVideoList) {
        fullVideoList.map { it.kind() }.filter { it != FileKind.Video && it != FileKind.Audio }.distinct().sorted()
    }
    val sheetState = rememberModalBottomSheetState(initialValue = ModalBottomSheetValue.Hidden)
    val hostState = remember { SnackbarHostState() }

    var currentVideoInfo by remember { mutableStateOf(DownloadedVideoInfo()) }

    var isSelectEnabled by remember { mutableStateOf(false) }
    var showRemoveMultipleItemsDialog by remember { mutableStateOf(false) }

    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    val lazyListState = rememberLazyListState()

    /** Kept filter chips: All / Video / Audio, then one chip per site. */
    @Composable
    fun FilterChips(modifier: Modifier = Modifier) {
        Row(
            modifier.horizontalScroll(rememberScrollState()).selectableGroup().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KeptChip(
                text = stringResource(R.string.filter_all),
                selected = !viewState.audioFilter && !viewState.videoFilter && viewState.activeFilterIndex == -1,
                onClick = {
                    if (viewState.audioFilter) viewModel.clickAudioFilter()
                    if (viewState.videoFilter) viewModel.clickVideoFilter()
                    if (viewState.activeFilterIndex != -1) viewModel.clickExtractorFilter(viewState.activeFilterIndex)
                    kindFilter = null
                },
            )
            KeptChip(
                text = stringResource(id = R.string.video),
                icon = DownitIcons.Movie,
                selected = viewState.videoFilter,
                onClick = { viewModel.clickVideoFilter() },
            )
            KeptChip(
                text = stringResource(id = R.string.audio),
                icon = DownitIcons.MusicNote,
                selected = viewState.audioFilter,
                onClick = { viewModel.clickAudioFilter() },
            )
            extraKinds.forEach { k ->
                KeptChip(
                    text = stringResource(k.labelRes),
                    icon = k.icon,
                    selected = kindFilter == k,
                    onClick = { kindFilter = if (kindFilter == k) null else k },
                )
            }
            if (filterSet.size > 1) {
                for (i in 0 until filterSet.size) {
                    KeptChip(
                        text = filterSet.elementAt(i),
                        style = KeptChipStyle.Secondary,
                        selected = viewState.activeFilterIndex == i,
                        onClick = { viewModel.clickExtractorFilter(i) },
                    )
                }
            }
        }
    }

    val selectedItemIds = remember(videoList, viewState) { mutableStateListOf<Int>() }

    LaunchedEffect(isSelectEnabled) {
        if (!isSelectEnabled) {
            delay(200)
            selectedItemIds.clear()
        }
    }

    val selectedVideoCount =
        remember(selectedItemIds.size) {
            mutableIntStateOf(
                videoList.count { info ->
                    selectedItemIds.contains(info.id) &&
                        info.filterByType(videoFilter = true, audioFilter = false)
                }
            )
        }
    val selectedAudioCount =
        remember(selectedItemIds.size) {
            mutableIntStateOf(
                videoList.count { info ->
                    selectedItemIds.contains(info.id) &&
                        info.filterByType(videoFilter = false, audioFilter = true)
                }
            )
        }

    val selectedFileSizeSum by
        remember(selectedItemIds.size) {
            derivedStateOf {
                selectedItemIds.fold(0L) { acc: Long, id: Int ->
                    acc + fileSizeMap.getOrElse(id) { 0L }
                }
            }
        }

    val visibleItemCount =
        remember(videoList, viewState) {
            mutableIntStateOf(videoList.count { it.filterSort(viewState, filterSet) })
        }

    val checkBoxState by
        remember(selectedItemIds, visibleItemCount) {
            derivedStateOf {
                if (selectedItemIds.isEmpty()) ToggleableState.Off
                else if (
                    selectedItemIds.size == visibleItemCount.intValue &&
                        selectedItemIds.isNotEmpty()
                )
                    ToggleableState.On
                else ToggleableState.Indeterminate
            }
        }

    var showRemoveDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    BackHandler(isSelectEnabled || viewState.isSearching) {
        if (isSelectEnabled) {
            isSelectEnabled = false
        } else {
            viewModel.toggleSearch(false)
        }
    }

    LaunchedEffect(sheetState.targetValue, isSelectEnabled) {
        if (showBottomSheet || isSelectEnabled) {
            softKeyboardController?.hide()
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        val nowHasItems =
            com.mo3gza.downit.ui.page.downloadv2.nowHasItems(
                historyPaths = fullVideoList.map { it.videoPath }.toSet()
            )
        // The quiet grid behind the top of the page; it scrolls away with the title.
        Box(
            Modifier.fillMaxWidth()
                .height(380.dp)
                .graphicsLayer {
                    translationY =
                        if (lazyListState.firstVisibleItemIndex == 0) -lazyListState.firstVisibleItemScrollOffset.toFloat()
                        else -size.height
                }
                .downloadsGrid()
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = lazyListState,
            contentPadding =
                androidx.compose.foundation.layout.PaddingValues(
                    bottom = com.mo3gza.downit.ui.theme.FloatingNavReservedHeight + if (isSelectEnabled) 76.dp else 0.dp
                ),
        ) {
            val historyPaths = fullVideoList.map { it.videoPath }.toSet()
            item(key = "header") {
                // Kept title over a quiet grid; while something downloads, the speed and the dropping arrow sit under it.
                val summary = com.mo3gza.downit.ui.page.downloadv2.downloadsSummary()
                Column(Modifier.fillMaxWidth()) {
                    DownitTitleBar(
                        title = stringResource(R.string.downloads_history),
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = if (summary != null) 2.dp else 14.dp),
                    ) {
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            DownitCircleButton(
                                icon = DownitIcons.MoreVert,
                                contentDescription = stringResource(id = R.string.show_more_actions),
                                onClick = { expanded = true },
                            )
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                shape = com.mo3gza.downit.ui.theme.DownitShapes.row,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                if (visibleItemCount.intValue > 0) {
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(DownitIcons.DriveFileMove, null, tint = MaterialTheme.colorScheme.primary) },
                                        text = { Text(stringResource(id = R.string.export_backup), style = MaterialTheme.typography.bodyLarge) },
                                        onClick = {
                                            showExportDialog = true
                                            expanded = false
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    leadingIcon = { Icon(DownitIcons.Restore, null, tint = MaterialTheme.colorScheme.primary) },
                                    text = { Text(stringResource(id = R.string.import_backup), style = MaterialTheme.typography.bodyLarge) },
                                    onClick = {
                                        showImportDialog = true
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }
                    if (summary != null)
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        )
                    com.mo3gza.downit.ui.page.downloadv2.DownloadsHero(Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp))
                }
            }
            if (fullVideoList.isNotEmpty()) {
                item(key = "search") {
                    KeptSearchField(
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp),
                        value = viewState.searchText,
                        onValueChange = {
                            if (!viewState.isSearching) viewModel.toggleSearch(true)
                            viewModel.updateSearchText(it)
                            if (it.isEmpty()) viewModel.toggleSearch(false)
                        },
                        placeholder = stringResource(R.string.search_in_downloads),
                        trailing = { SortButton(sortBy) { sortBy = it } },
                    )
                }
                item(key = "chips") { FilterChips(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) }
            }
            item(key = "now") {
                com.mo3gza.downit.ui.page.downloadv2.NowSection(historyPaths = historyPaths)
            }
            if (fullVideoList.isEmpty() && !nowHasItems) {
                item(key = "empty") {
                    Box(modifier = Modifier.fillParentMaxHeight(0.65f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        KeptEmptyState(
                            icon = DownitIcons.Download,
                            title = stringResource(R.string.no_downloaded_media),
                            description = stringResource(R.string.no_downloads_desc),
                        )
                    }
                }
            }
            if (fullVideoList.isNotEmpty()) {
                item(key = "historyHeader") {
                    DownitSectionHeader(
                        text = stringResource(R.string.section_history),
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
                    )
                }
            }
            val ordered = sortHistory(videoList, sortBy, fileSizeMap, savedTimes)
            var lastDay: String? = null
            for (info in ordered) {
                if (sortBy == HistorySort.Date && info.filterSort(viewState, filterSet) && (kindFilter == null || info.kind() == kindFilter)) {
                    val day = dayLabel(dayContext, savedTimes[info.id] ?: 0L)
                    if (day != lastDay) {
                        lastDay = day
                        item(key = "day_${day}_${info.id}") {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 4.dp),
                            )
                        }
                    }
                }
                item(key = info.id, contentType = { info.videoPath.contains(AUDIO_REGEX) }) {
                    with(info) {
                        AnimatedVisibility(
                            modifier = Modifier,
                            visible = info.filterSort(viewState, filterSet) && (kindFilter == null || info.kind() == kindFilter),
                            exit = shrinkVertically() + fadeOut(),
                            enter = expandVertically() + fadeIn(),
                        ) {
                            MediaListItem(
                                modifier = Modifier,
                                title = videoTitle,
                                author = videoAuthor,
                                thumbnailUrl = thumbnailUrl,
                                videoPath = videoPath,
                                videoFileSize = fileSizeMap.getOrElse(id) { 0L },
                                videoUrl = videoUrl,
                                isSelectEnabled = { isSelectEnabled },
                                isSelected = { selectedItemIds.contains(id) },
                                onSelect = {
                                    if (selectedItemIds.contains(id)) selectedItemIds.remove(id)
                                    else selectedItemIds.add(id)
                                },
                                onClick = {
                                    FileUtil.openFile(path = videoPath) {
                                        ToastUtil.makeToastSuspend(
                                            App.context.getString(R.string.file_unavailable)
                                        )
                                    }
                                },
                                onLongClick = {
                                    isSelectEnabled = true
                                    selectedItemIds.add(id)
                                },
                                onShowContextMenu = {
                                    view.slightHapticFeedback()
                                    currentVideoInfo = info
                                    scope.launch {
                                        showBottomSheet = true
                                        delay(50)
                                        sheetState.show()
                                    }
                                },
                            )
                        }
                    }
                }
            }
            item { Box(Modifier.height(24.dp)) }
        }

        // Kept selection bar: a glass capsule above the tab bar.
        AnimatedVisibility(
            visible = isSelectEnabled,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Row(
                modifier =
                    Modifier.padding(start = 14.dp, end = 14.dp, bottom = com.mo3gza.downit.ui.theme.FloatingNavReservedHeight - 8.dp)
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(com.mo3gza.downit.ui.theme.DownitShapes.navBar)
                        .background(com.mo3gza.downit.ui.theme.navFill)
                        .border(1.dp, com.mo3gza.downit.ui.theme.hairline, com.mo3gza.downit.ui.theme.DownitShapes.navBar)
                        .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                KeptSmallIconButton(
                    icon = DownitIcons.Close,
                    contentDescription = stringResource(R.string.cancel),
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = { isSelectEnabled = false },
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.selected_count, selectedItemIds.size),
                    style = MaterialTheme.typography.titleMedium,
                )
                KeptSmallIconButton(
                    icon = if (checkBoxState == ToggleableState.On) DownitIcons.RemoveDone else DownitIcons.SelectAll,
                    contentDescription = stringResource(R.string.select_all),
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        view.slightHapticFeedback()
                        when (checkBoxState) {
                            ToggleableState.On -> selectedItemIds.clear()
                            else ->
                                for (item in videoList) {
                                    if (!selectedItemIds.contains(item.id) && item.filterSort(viewState, filterSet))
                                        selectedItemIds.add(item.id)
                                }
                        }
                    },
                )
                KeptSmallIconButton(
                    icon = DownitIcons.Delete,
                    contentDescription = stringResource(id = R.string.remove),
                    tint = MaterialTheme.colorScheme.error,
                    onClick = {
                        if (selectedItemIds.isNotEmpty()) {
                            view.slightHapticFeedback()
                            showRemoveMultipleItemsDialog = true
                        }
                    },
                )
            }
        }
        SnackbarHost(hostState = hostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    if (showBottomSheet) {
        val isFileAvailable = fileSizeMap[currentVideoInfo.id] != 0L
        VideoDetailDrawer(
            sheetState = sheetState,
            info = currentVideoInfo,
            isFileAvailable = isFileAvailable,
            onDismissRequest = {
                scope.launch { sheetState.hide() }.invokeOnCompletion { showBottomSheet = false }
            },
            onDelete = { showRemoveDialog = true },
        )
    }

    var deleteFile by remember { mutableStateOf(false) }

    if (showRemoveDialog) {
        RemoveItemDialog(
            info = currentVideoInfo,
            deleteFile = deleteFile,
            onDeleteFileToggled = { deleteFile = it },
            onRemoveConfirm = {
                viewModel.deleteDownloadHistory(listOf(currentVideoInfo), deleteFile = deleteFile)
            },
            onDismissRequest = { showRemoveDialog = false },
        )
    }

    if (showRemoveMultipleItemsDialog) {
        KeptDialog(
            title = stringResource(R.string.delete_info),
            text = stringResource(R.string.delete_multiple_items_msg).format(selectedItemIds.size),
            icon = DownitIcons.Delete,
            danger = true,
            confirmText = stringResource(R.string.remove),
            onDismissRequest = { showRemoveMultipleItemsDialog = false },
            onConfirm = {
                viewModel.deleteDownloadHistory(
                    infoList = videoList.filter { selectedItemIds.contains(it.id) },
                    deleteFile = deleteFile,
                )
                showRemoveMultipleItemsDialog = false
                isSelectEnabled = false
            },
        ) {
            DownitSwitchRow(
                title = stringResource(R.string.delete_file),
                description = selectedFileSizeSum.toFileSizeText(),
                checked = deleteFile,
                onCheckedChange = { deleteFile = it },
            )
        }
    }

    var backupString by remember { mutableStateOf("") }

    val exportLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->
            uri?.let {
                scope.launch(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(backupString.toByteArray())
                    }
                    withContext(Dispatchers.Main) { showExportDialog = false }
                }
            }
        }

    if (showExportDialog) {
        val list =
            if (selectedItemIds.isNotEmpty()) {
                videoList.filter { selectedItemIds.contains(it.id) }
            } else {
                videoList.filter { it.filterSort(viewState, filterSet) }
            }

        ExportDialog(onDismissRequest = { showExportDialog = false }, itemCount = list.size) {
            type,
            destination ->
            list.backupToString(type).let {
                when (destination) {
                    Clipboard -> clipboardManager.setText(AnnotatedString(it))
                    File -> {
                        backupString = it
                        exportLauncher.launch(
                            BackupUtil.getDownloadHistoryExportFilename(context = context)
                        )
                    }
                }
                view.slightHapticFeedback()
                showExportDialog = false
            }
        }
    }

    val importLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                viewModel.importBackupFromUri(context, uri) {
                    viewModel.showImportedSnackbar(hostState, context, it)
                }
            }
        }

    if (showImportDialog) {

        ImportDialog(onDismissRequest = { showImportDialog = false }) { destination ->
            scope.launch {
                when (destination) {
                    Clipboard -> {
                        clipboardManager.getText()?.text?.let { str ->
                            viewModel.importBackupFromText(str) {
                                viewModel.showImportedSnackbar(hostState, context, it)
                            }
                        }
                    }

                    File -> {
                        importLauncher.launch("text/plain")
                    }
                }
            }
            view.slightHapticFeedback()
            showImportDialog = false
        }
    }
}

private fun List<DownloadedVideoInfo>.backupToString(type: BackupUtil.BackupType): String {
    return when (type) {
        BackupUtil.BackupType.DownloadHistory -> reversed().toJsonString()
        BackupUtil.BackupType.URLList -> toURLListString()
        else -> throw IllegalArgumentException()
    }
}
