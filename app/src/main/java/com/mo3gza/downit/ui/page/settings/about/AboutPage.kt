package com.mo3gza.downit.ui.page.settings.about

import com.mo3gza.downit.ui.theme.brandTitle
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.UrlAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.App
import com.mo3gza.downit.App.Companion.packageInfo
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.ConfirmButton
import com.mo3gza.downit.ui.component.DownitBrandMark
import com.mo3gza.downit.ui.component.DownitGradientButton
import com.mo3gza.downit.ui.component.DownitIconTile
import com.mo3gza.downit.ui.component.DownitNavRow
import com.mo3gza.downit.ui.component.DownitOutlinedButton
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitRow
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.component.rememberDownitTick
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.page.UpdateDialog
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.accentWash
import com.mo3gza.downit.ui.theme.downitCard
import com.mo3gza.downit.util.AUTO_UPDATE
import com.mo3gza.downit.util.PRE_RELEASE
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.PreferenceUtil.getLong
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateInt
import com.mo3gza.downit.util.PreferenceUtil.updateLong
import com.mo3gza.downit.util.STABLE
import com.mo3gza.downit.util.ToastUtil
import com.mo3gza.downit.util.UPDATE_CHANNEL
import com.mo3gza.downit.util.UPDATE_LAST_CHECKED
import com.mo3gza.downit.util.UpdateUtil
import com.mo3gza.downit.util.YT_DLP_VERSION
import com.yausername.youtubedl_android.YoutubeDL
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val YtdlpRepository = "https://github.com/yt-dlp/yt-dlp"
const val DownitRepository = "https://github.com/${UpdateUtil.DOWNIT_REPO}"
private const val releaseURL = "$DownitRepository/releases"

internal enum class CheckState {
    Idle,
    Checking,
    Latest,
    Available,
}

/** About Downit: version, check for updates, the download engine, and credits. */
@Composable
fun AboutPage(
    onNavigateBack: () -> Unit,
    onNavigateToCreditsPage: () -> Unit,
    onNavigateToUpdatePage: () -> Unit = {},
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val tick = rememberDownitTick()
    val isFDroid = App.isFDroidBuild()

    var shareReports by remember { mutableStateOf(com.mo3gza.downit.util.REPORT_FAILURES.getBoolean()) }
    var autoUpdate by remember { mutableStateOf(PreferenceUtil.isAutoUpdateEnabled()) }
    var preRelease by remember { mutableStateOf(UPDATE_CHANNEL.getInt() == PRE_RELEASE) }
    var lastChecked by remember { mutableStateOf(UPDATE_LAST_CHECKED.getLong()) }
    var state by remember { mutableStateOf(CheckState.Idle) }
    var release by remember { mutableStateOf(UpdateUtil.Release()) }
    var showSheet by remember { mutableStateOf(false) }
    var latestRelease by remember { mutableStateOf<UpdateUtil.Release?>(null) }
    LaunchedEffect(Unit) {
        if (!isFDroid) latestRelease = withContext(Dispatchers.IO) { UpdateUtil.latestReleaseOrNull() }
    }
    var engineVersion by remember { mutableStateOf(YT_DLP_VERSION.getString()) }
    var updatingEngine by remember { mutableStateOf(false) }
    var showUnavailableDialog by remember { mutableStateOf(false) }
    var showWhatsNew by remember { mutableStateOf(false) }

    val versionName = packageInfo.versionName.orEmpty()
    val lastCheckedText =
        if (lastChecked <= 0L) stringResource(R.string.never_checked)
        else
            stringResource(
                R.string.last_checked,
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, com.mo3gza.downit.util.displayLocale()).format(Date(lastChecked)),
            )

    fun check() {
        if (isFDroid) {
            showUnavailableDialog = true
            return
        }
        if (state == CheckState.Checking) return
        tick()
        state = CheckState.Checking
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { UpdateUtil.checkForUpdate() } }
                .onSuccess {
                    val now = System.currentTimeMillis()
                    UPDATE_LAST_CHECKED.updateLong(now)
                    lastChecked = now
                    if (it != null) {
                        release = it
                        state = CheckState.Available
                        showSheet = true
                    } else state = CheckState.Latest
                }
                .onFailure {
                    android.util.Log.w("Downit", "failed", it)
                    state = CheckState.Idle
                    ToastUtil.makeToastSuspend(context.getString(R.string.app_update_failed))
                }
        }
    }

    AboutContent(
        onNavigateBack = onNavigateBack,
        versionName = versionName,
        lastCheckedText = lastCheckedText,
        state = state,
        onCheck = { check() },
        onShowSheet = { showSheet = true },
        onWhatsNew = { showWhatsNew = true },
        onCopyVersion = {
            clipboard.setText(AnnotatedString(App.getVersionReport()))
            ToastUtil.makeToast(R.string.info_copied)
        },
        latestRelease = latestRelease,
        autoUpdate = autoUpdate,
        onAutoUpdate = {
            autoUpdate = it
            AUTO_UPDATE.updateBoolean(it)
        },
        preRelease = preRelease,
        onPreRelease = {
            preRelease = it
            UPDATE_CHANNEL.updateInt(if (it) PRE_RELEASE else STABLE)
        },
        shareReports = shareReports,
        onShareReports = {
            shareReports = it
            com.mo3gza.downit.util.REPORT_FAILURES.updateBoolean(it)
        },
        isFDroid = isFDroid,
        engineVersion = engineVersion,
        updatingEngine = updatingEngine,
        onUpdateEngine = {
                        if (!updatingEngine) {
                            tick()
                            updatingEngine = true
                            scope.launch {
                                runCatching { UpdateUtil.updateYtDlp() }
                                    .onSuccess { status ->
                                        engineVersion = YT_DLP_VERSION.getString()
                                        ToastUtil.makeToastSuspend(
                                            if (status == YoutubeDL.UpdateStatus.DONE)
                                                context.getString(R.string.engine_updated, engineVersion)
                                            else context.getString(R.string.engine_up_to_date)
                                        )
                                    }
                                    .onFailure {
                                        android.util.Log.w("Downit", "failed", it)
                                        ToastUtil.makeToastSuspend(context.getString(R.string.yt_dlp_update_fail))
                                    }
                                updatingEngine = false
                            }
                        }
        },
        onCredits = onNavigateToCreditsPage,
        onOpen = { uriHandler.openUri(it) },
    )

    if (showSheet)
        UpdateDialog(
            onDismissRequest = {
                showSheet = false
                if (state == CheckState.Available) state = CheckState.Available
            },
            release = release,
        )

    if (showUnavailableDialog) AutoUpdateUnavailableDialog { showUnavailableDialog = false }
    if (showWhatsNew)
        com.mo3gza.downit.ui.component.DownitAlertDialog(
            onDismissRequest = { showWhatsNew = false },
            confirmButton = { ConfirmButton(stringResource(id = R.string.got_it)) { showWhatsNew = false } },
            icon = { Icon(DownitIcons.Sparkles, null) },
            title = { Text(stringResource(R.string.whats_new)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(R.string.whats_new_sites, R.string.whats_new_queue, R.string.whats_new_tidy).forEach { line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Box(Modifier.padding(top = 7.dp).size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                            Text(stringResource(line), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
        )
}

@Composable
private fun StatusPill(
    text: String,
    color: androidx.compose.ui.graphics.Color = DownitColors.Primary,
    onClick: (() -> Unit)? = null,
    leading: @Composable () -> Unit,
) {
    Row(
        modifier =
            Modifier.heightIn(min = 48.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f))
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
                .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        leading()
        Text(text = text, color = color, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
@Preview
fun AutoUpdateUnavailableDialog(onDismissRequest: () -> Unit = {}) {
    val uriHandler = LocalUriHandler.current
    val hapticFeedback = LocalHapticFeedback.current
    val hyperLinkText = stringResource(id = R.string.switch_to_github_builds)
    val text = stringResource(id = R.string.auto_update_disabled_msg, "F-Droid", hyperLinkText)

    val annotatedString = buildAnnotatedString {
        append(text)
        val startIndex = text.indexOf(hyperLinkText)
        val endIndex = startIndex + hyperLinkText.length
        if (startIndex >= 0) {
            addUrlAnnotation(UrlAnnotation("$releaseURL/latest"), start = startIndex, end = endIndex)
            addStyle(
                SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline),
                start = startIndex,
                end = endIndex,
            )
        }
    }
    com.mo3gza.downit.ui.component.DownitAlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = { ConfirmButton(stringResource(id = R.string.got_it)) { onDismissRequest() } },
        icon = { Icon(DownitIcons.UpdateDisabled, null) },
        title = { Text(text = stringResource(id = R.string.feature_unavailable), textAlign = TextAlign.Center) },
        text = {
            ClickableText(
                text = annotatedString,
                onClick = { index ->
                    annotatedString.getUrlAnnotations(index, index).firstOrNull()?.let {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        uriHandler.openUri(it.item.url)
                    }
                },
                style = MaterialTheme.typography.bodyMedium.copy(MaterialTheme.colorScheme.onSurfaceVariant),
            )
        },
    )
}

/**
 * The developer's GitHub, as in Kept's About: avatar, "GitHub profile" and the
 * address, and under it three shortcuts (profile, repositories, stars).
 */

/** The About page itself, without state: what [AboutPage] shows (and what screenshots render). */
@Composable
internal fun AboutContent(
    onNavigateBack: () -> Unit,
    versionName: String,
    lastCheckedText: String,
    state: CheckState,
    onCheck: () -> Unit,
    onShowSheet: () -> Unit,
    onWhatsNew: () -> Unit,
    onCopyVersion: () -> Unit,
    latestRelease: UpdateUtil.Release?,
    autoUpdate: Boolean,
    onAutoUpdate: (Boolean) -> Unit,
    preRelease: Boolean,
    onPreRelease: (Boolean) -> Unit,
    shareReports: Boolean,
    onShareReports: (Boolean) -> Unit,
    isFDroid: Boolean,
    engineVersion: String,
    updatingEngine: Boolean,
    onUpdateEngine: () -> Unit,
    onCredits: () -> Unit,
    onOpen: (String) -> Unit,
) {
    DownitPage(title = stringResource(R.string.about), onNavigateBack = onNavigateBack) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().downitCard(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius)).padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DownitBrandMark(size = 64.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Downit $versionName",
                        style = MaterialTheme.typography.brandTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.clickable(onClick = onCopyVersion),
                    )
                    Text(
                        text = lastCheckedText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AnimatedContent(targetState = state, label = "check") { s ->
                    when (s) {
                        CheckState.Idle ->
                            com.mo3gza.downit.ui.component.DownitPillButton(
                                text = stringResource(R.string.check_for_updates),
                                icon = DownitIcons.Update,
                                filled = true,
                                onClick = onCheck,
                            )
                        CheckState.Checking ->
                            StatusPill(text = stringResource(R.string.checking_updates)) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = DownitColors.Primary,
                                    trackColor = accentWash,
                                )
                            }
                        CheckState.Latest ->
                            StatusPill(
                                text = stringResource(R.string.on_latest_version),
                                color = DownitColors.Success,
                                onClick = onCheck,
                            ) {
                                Icon(DownitIcons.Check, null, tint = DownitColors.Success, modifier = Modifier.size(18.dp))
                            }
                        CheckState.Available ->
                            StatusPill(
                                text = stringResource(R.string.new_version_available),
                                onClick = onShowSheet,
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(DownitColors.Primary))
                            }
                    }
                }
            }
        }
        // 1 · Updates
        item {
            DownitSection(title = stringResource(R.string.updates_title)) {
                DownitNavRow(
                    title = stringResource(R.string.whats_new),
                    description = versionName,
                    icon = DownitIcons.Sparkles,
                    onClick = onWhatsNew,
                )
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.check_automatically),
                    description = stringResource(R.string.check_automatically_desc),
                    checked = autoUpdate,
                    enabled = !isFDroid,
                    onCheckedChange = onAutoUpdate,
                )
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.pre_releases),
                    description = stringResource(R.string.pre_releases_desc),
                    checked = preRelease,
                    enabled = !isFDroid,
                    onCheckedChange = onPreRelease,
                )
            }
        }
        // 2 · Download engine
        item {
            DownitSection(title = stringResource(R.string.download_engine)) {
                DownitRow(title = "yt-dlp", description = engineVersion.ifEmpty { "—" }, icon = DownitIcons.Code)
                DownitRowDivider()
                DownitRow(
                    title = stringResource(R.string.update_engine),
                    icon = DownitIcons.Sync,
                    enabled = !updatingEngine,
                    onClick = onUpdateEngine,
                ) {
                    if (updatingEngine)
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = DownitColors.Primary)
                }
            }
        }
        // 3 · Privacy
        item {
            DownitSection(title = stringResource(R.string.privacy)) {
                DownitSwitchRow(
                    title = stringResource(R.string.share_failure_reports),
                    description = stringResource(R.string.share_failure_reports_desc),
                    checked = shareReports,
                    onCheckedChange = onShareReports,
                )
            }
        }
        // 4 · GitHub: the profile and its shortcuts
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                com.mo3gza.downit.ui.component.DownitSectionHeader("GitHub")
                GitHubCard(
                    owner = UpdateUtil.DOWNIT_REPO.substringBefore('/'),
                    onOpen = onOpen,
                )
            }
        }
        // 5 · The project: source, releases, thanks
        item {
            DownitSection(title = stringResource(R.string.about_project)) {
                DownitNavRow(
                    title = stringResource(R.string.source_code),
                    description = "github.com/${UpdateUtil.DOWNIT_REPO}",
                    icon = DownitIcons.OpenInNew,
                    onClick = { onOpen(DownitRepository) },
                )
                DownitRowDivider()
                DownitNavRow(
                    title = stringResource(R.string.release),
                    description = stringResource(R.string.release_desc),
                    icon = DownitIcons.Description,
                    onClick = { onOpen(releaseURL) },
                )
                DownitRowDivider()
                DownitNavRow(
                    title = stringResource(R.string.credits_title),
                    icon = DownitIcons.Info,
                    onClick = onCredits,
                )
            }
        }
    }

}

@Composable
internal fun GitHubCard(owner: String, onOpen: (String) -> Unit) {
    val base = "https://github.com/$owner"
    Column(modifier = Modifier.fillMaxWidth().downitCard(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { onOpen(base) }.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(DownitIcons.Code, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                // The real avatar covers the icon once it loads; offline, the icon stays.
                com.mo3gza.downit.ui.common.AsyncImageImpl(
                    model = "$base.png?size=160",
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(R.string.github_profile),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "github.com/$owner",
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }
            Icon(DownitIcons.OpenInNew, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).size(height = 1.dp, width = 0.dp).background(com.mo3gza.downit.ui.theme.hairline))
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp)) {
            GitHubLink(DownitIcons.Person, stringResource(R.string.gh_profile), Modifier.weight(1f)) { onOpen(base) }
            GitHubLink(DownitIcons.Folder, stringResource(R.string.gh_repositories), Modifier.weight(1f)) { onOpen("$base?tab=repositories") }
            GitHubLink(DownitIcons.Star, stringResource(R.string.gh_stars), Modifier.weight(1f)) { onOpen("$base?tab=stars") }
        }
    }
}

@Composable
private fun GitHubLink(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    // Icon over the label: a third of the card is too narrow for both side by side
    // ("Repositories" got cut to "Repositor").
    Column(
        modifier = modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}
