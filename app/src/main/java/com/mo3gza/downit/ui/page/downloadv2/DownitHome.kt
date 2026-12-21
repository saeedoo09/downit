package com.mo3gza.downit.ui.page.downloadv2


import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import com.mo3gza.downit.ui.theme.NavSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.AsyncImageImpl
import com.mo3gza.downit.ui.component.DownitDownloadButton
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.isDownitDark
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.FloatingNavReservedHeight

enum class TaskBadge {
    Done,
    Running,
    Fetching,
    Error,
    Canceled,
    Idle,
}

data class HomeTaskRow(
    val id: String,
    val title: String,
    val meta: String,
    val badge: TaskBadge,
    val progress: Float? = null,
    val isAudio: Boolean = false,
    /** Why it failed, shown in red under the name instead of the meta line. */
    val error: String? = null,
    /** Picks the tile icon; falls back to video/audio. */
    val kind: com.mo3gza.downit.util.FileKind? = null,
    /** Running: show a pause button. Paused: show a resume button. */
    val canPause: Boolean = false,
    val paused: Boolean = false,
    /** "Part 3 of 8" marks on the progress bar. */
    val parts: Int = 0,
)


/** What the Home screen needs from the outside; everything else is local UI state. */
data class HomeActions(
    val onUrlChange: (String) -> Unit,
    val onPaste: () -> Unit,
    val onClear: () -> Unit,
    val onRetry: () -> Unit,
    val onSelect: (Int) -> Unit,
    val onToggleFavorite: (Int) -> Unit,
    val onSubtitlesChange: (SubtitleMode) -> Unit,
    val onNameChange: (String) -> Unit = {},
    val onClipChange: (ClipRange?) -> Unit = {},
    val onDownload: () -> Unit,
    val onMoreFormats: () -> Unit,
    val onSchedule: (com.mo3gza.downit.download.ScheduleChoice) -> Unit = {},
    /** "Queue": added paused, started later from Downloads. */
    val onQueue: () -> Unit = {},
    /** An audio-only stream picked ("" = MP3). */
    val onSelectAudio: (String) -> Unit = {},
    /** Folder picked in the card ("" = the usual one). */
    val onFolder: (String) -> Unit = {},
    /** The list of supported sites. */
    val onOpenSites: () -> Unit = {},
    /** Opens a page in the in-app browser, to find the video in it or to sign in. */
    val onBrowse: (String) -> Unit = {},
)

/** The download running now, for the compact thumbnail card under the link box. */
data class HomeRunning(
    val title: String,
    val thumbnail: String?,
    /** "45% · 7.9 MB/s · 0:30 left" */
    val line: String,
    /** 0..1, or negative while unknown. */
    val progress: Float,
    val onPause: () -> Unit,
)

/**
 * Downit home.
 *
 * Idle: a faint grid with sparks (numbers, Download/Upload, arrows) from the
 * status bar down to the sites fan, the fan (×0.72) under them, and the link
 * box low under the fan. Once there is a link, or a download is running, the
 * fan goes, the box rises to the top and the sparks shrink to a band above it.
 * A pasted link shows a skeleton, then the video with its qualities; once the
 * download starts the box clears and a compact card filled with the thumbnail
 * shows the progress, speed and time left.
 */
@Composable
fun DownitHomeContent(
    modifier: Modifier = Modifier,
    url: String,
    state: HomeUiState,
    selectedHeight: Int,
    favoriteHeight: Int,
    subtitles: SubtitleMode,
    actions: HomeActions,
    running: HomeRunning? = null,
    name: String = "",
    clip: ClipRange? = null,
    folder: String = "",
    audioFormatId: String = "",
    destination: String? = null,
    showDataSwitch: Boolean = false,
    dataAllowed: Boolean = false,
    onDataAllowedChange: (Boolean) -> Unit = {},
    clipUrl: String? = null,
    onUseClip: () -> Unit = {},
    onDismissClip: () -> Unit = {},
    /** The plain-file card, shown in the same place as the video card. */
    fileCard: @Composable (HomeUiState.File) -> Unit = {},
) {
    val idle = state is HomeUiState.Idle
    // The full idle layout (fan + low box) only while nothing else is on screen.
    val showcase = idle && running == null
    val obstacles = rememberSparkObstacles()
    val rest = rememberIdleRest()
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize().wakeOnTouch(rest)) {
        val reserved = FloatingNavReservedHeight
        val scroll = rememberScrollState()
        // Where the link box sits: low under the fan when idle, near the top otherwise.
        val idleGap = (maxHeight * 0.30f - 44.dp).coerceAtLeast(24.dp)
        val gap by animateDpAsState(
            if (showcase) idleGap else 112.dp,
            spring(dampingRatio = 0.85f, stiffness = 380f),
            label = "boxGap",
        )
        var boxTop by remember { mutableStateOf(0.dp) }
        // Grid + sparks behind everything, from the top down to where the box starts.
        // Decoration is for the quiet screen only: it leaves as soon as a link is in.
        val sparkHeight = boxTop.coerceAtLeast(0.dp)
        if (sparkHeight > 48.dp && state is HomeUiState.Idle) {
            Box(
                Modifier.fillMaxWidth()
                    .height(sparkHeight)
                    .graphicsLayer { translationY = -scroll.value.toFloat() }
                    .idleGrid(glowY = if (showcase) 0.62f else 0.4f)
            ) {
                GridSparks(obstacles, Modifier.fillMaxSize(), set = SparkSet.Mixed, paused = rest.resting)
            }
        }
        // With a link in, the screen holds still: sites, link box, then the card down to
        // the nav. Only the card's own middle can scroll, and only if it has to.
        val linkMode = !idle
        val sitesScale by animateFloatAsState(if (linkMode) 0.4f else 0.72f, spring(dampingRatio = 0.85f, stiffness = 380f), label = "sitesScale")
        Column(
            modifier =
                Modifier.fillMaxSize()
                    // Typing the name: the keyboard shrinks the card, whose middle scrolls.
                    .then(if (linkMode) Modifier.imePadding() else Modifier.verticalScroll(scroll))
                    .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // No title: the mobile-data switch alone in the corner.
            Row(
                modifier = Modifier.fillMaxWidth().height(44.dp).padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DataSwitchPill(
                    visible = showDataSwitch,
                    checked = dataAllowed,
                    onCheckedChange = onDataAllowedChange,
                    modifier = Modifier.sparkObstacle(obstacles, "switch"),
                )
            }
            AnimatedVisibility(
                visible = idle && clipUrl != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                CopiedLinkBar(
                    url = clipUrl.orEmpty(),
                    onUse = onUseClip,
                    onDismiss = onDismissClip,
                    modifier = Modifier.padding(top = 4.dp).sparkObstacle(obstacles, "clip"),
                )
            }
            Spacer(Modifier.height(if (linkMode) 0.dp else gap))
            AnimatedVisibility(
                visible = showcase || linkMode,
                enter = fadeIn(com.mo3gza.downit.ui.component.motionTween(200)) + expandVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                SupportedSites(
                    scale = sitesScale,
                    modifier = Modifier.padding(bottom = if (linkMode) 8.dp else 24.dp).sparkObstacle(obstacles, "sites"),
                )
            }
            Box(
                Modifier.onGloballyPositioned {
                    // Already in content coordinates (the scroll moves the parent, not this).
                    boxTop = with(density) { it.positionInParent().y.toDp() }
                }
            ) {
                LinkBox(
                    url = url,
                    fetching = state is HomeUiState.Fetching,
                    checking = (state as? HomeUiState.Fetching)?.checking == true,
                    ready = state is HomeUiState.Ready || state is HomeUiState.File,
                    onUrlChange = actions.onUrlChange,
                    onPaste = actions.onPaste,
                    onClear = actions.onClear,
                    onDownload = actions.onDownload,
                    onRetry = actions.onRetry,
                )
            }
            AnimatedVisibility(visible = destination != null) {
                DestinationLine(destination.orEmpty())
            }
            AnimatedVisibility(visible = showcase, enter = fadeIn(), exit = fadeOut(tween(100))) {
                SitesLine(actions.onOpenSites, Modifier.padding(top = 4.dp).sparkObstacle(obstacles, "sitesLine"))
            }
            AnimatedVisibility(
                visible = running != null && idle,
                enter = fadeIn(com.mo3gza.downit.ui.component.motionTween(220)) + expandVertically(com.mo3gza.downit.ui.component.motionSpring(0.85f, 380f)),
                exit = fadeOut(tween(150)) + shrinkVertically(),
            ) {
                var last by remember { mutableStateOf(running) }
                if (running != null) last = running
                last?.let { RunningCard(it, Modifier.padding(top = 14.dp)) }
            }
            if (linkMode) {
                // The card fills what is left above the nav.
                Box(
                    Modifier.weight(1f)
                        .fillMaxWidth()
                        // Down to 8dp above the floating bar (its height and margin, no slack),
                        // which itself sits above the system navigation.
                        .navigationBarsPadding()
                        .padding(top = 10.dp, bottom = NavSpec.Height + NavSpec.BottomMargin + 8.dp)
                ) {
                    androidx.compose.animation.AnimatedContent(
                        targetState = state,
                        contentKey = { it::class },
                        transitionSpec = {
                            fadeIn(com.mo3gza.downit.ui.component.motionTween(200)) togetherWith fadeOut(tween(120))
                        },
                        label = "homeCard",
                        modifier = Modifier.fillMaxSize(),
                    ) { shown ->
                        when (shown) {
                            is HomeUiState.Ready ->
                                ReadyCard(
                                    state = shown,
                                    name = name,
                                    selectedHeight = selectedHeight,
                                    favoriteHeight = favoriteHeight,
                                    subtitles = subtitles,
                                    clip = clip,
                                    folder = folder,
                                    audioFormatId = audioFormatId,
                                    actions = actions,
                                )
                            is HomeUiState.File -> fileCard(shown)
                            is HomeUiState.Error -> ErrorCard(reason = shown.reason, onRetry = actions.onRetry, onBrowse = { actions.onBrowse(shown.url) })
                            else -> VideoSkeleton()
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(reserved + 16.dp))
            }
        }
    }
}

/**
 * The running download on Home: a compact card filled with the video's
 * thumbnail under a dark fade, the title, "45% · 7.9 MB/s · 0:30 left", a
 * round pause button and a thin progress bar along the bottom.
 */
@Composable
internal fun RunningCard(item: HomeRunning, modifier: Modifier = Modifier) {
    val shape = DownitShapes.card
    Box(
        modifier =
            modifier.fillMaxWidth()
                .height(112.dp)
                .clip(shape)
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(DownitColors.Brand, Color(0xFF0E1B3D))
                    )
                )
    ) {
        if (!item.thumbnail.isNullOrEmpty())
            AsyncImageImpl(
                model = item.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        Box(
            Modifier.fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f),
                        1f to Color.Black.copy(alpha = 0.78f),
                    )
                )
        )
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 18.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.line.ifEmpty { stringResource(R.string.downloading_now) },
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier =
                    Modifier.size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .clickable(onClick = item.onPause),
                contentAlignment = Alignment.Center,
            ) {
                Icon(DownitIcons.Pause, stringResource(R.string.pause), tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        // Thin progress bar along the bottom edge.
        val p = item.progress
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(4.dp).background(Color.White.copy(alpha = 0.18f))) {
            if (p >= 0f)
                Box(
                    Modifier.fillMaxWidth(p.coerceIn(0f, 1f))
                        .height(4.dp)
                        .background(if (isDownitDark) DownitColors.BrandSoft else Color.White)
                )
        }
    }
}

/** The link field: Kept's search capsule with a link icon; it lights up while the link is checked. */
@Composable
internal fun LinkBox(
    url: String,
    fetching: Boolean,
    ready: Boolean,
    onUrlChange: (String) -> Unit,
    checking: Boolean = false,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onDownload: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        com.mo3gza.downit.ui.component.KeptSearchField(
            value = url,
            onValueChange = onUrlChange,
            placeholder = stringResource(R.string.video_link),
            leadingIcon = DownitIcons.Link,
            imeAction = androidx.compose.ui.text.input.ImeAction.Go,
            highlighted = fetching,
            fieldModifier = Modifier.testTag("downit_url_field"),
            trailing = {
                // Empty: "Paste". With a link: only an X; "Download" lives in the card below.
                val hasUrl = url.isNotEmpty()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (hasUrl)
                        com.mo3gza.downit.ui.component.KeptSmallIconButton(
                            icon = DownitIcons.Close,
                            contentDescription = stringResource(R.string.clear_link),
                            onClick = onClear,
                        )
                    if (!hasUrl) Row(
                        modifier =
                            Modifier.clip(DownitShapes.capsule)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (hasUrl && fetching) 0.55f else 1f))
                                .clickable {
                                    when {
                                        !hasUrl -> onPaste()
                                        ready -> onDownload()
                                        !fetching -> onRetry()
                                    }
                                }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (hasUrl)
                            Icon(DownitIcons.Download, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                        Text(
                            text = stringResource(if (hasUrl) R.string.download else R.string.paste),
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            },
        )
        AnimatedVisibility(visible = fetching) {
            Row(
                modifier = Modifier.padding(top = 10.dp, start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(if (checking) R.string.checking_link else R.string.fetching_preview),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Under the link box: what to paste, and how many sites there are; a tap opens the list. */
@Composable
private fun SitesLine(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val count = remember { com.mo3gza.downit.util.Sites.roundedCount(context) }
    val accent = MaterialTheme.colorScheme.primary
    Text(
        text =
            androidx.compose.ui.text.buildAnnotatedString {
                append(stringResource(R.string.paste_hint))
                append(" ")
                pushStyle(androidx.compose.ui.text.SpanStyle(color = accent, fontWeight = FontWeight.SemiBold))
                append(stringResource(R.string.sites_more, count.toString()))
                pop()
            },
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.clip(DownitShapes.capsule).clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp),
    )
}
