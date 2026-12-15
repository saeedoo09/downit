package com.mo3gza.downit.ui.page.settings.about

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

private enum class CheckState {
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

    val versionName = packageInfo.versionName.orEmpty()
    val lastCheckedText =
        if (lastChecked <= 0L) stringResource(R.string.never_checked)
        else
            stringResource(
                R.string.last_checked,
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(lastChecked)),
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
                    it.printStackTrace()
                    state = CheckState.Idle
                    ToastUtil.makeToastSuspend(context.getString(R.string.app_update_failed))
                }
        }
    }

    DownitPage(title = stringResource(R.string.updates_title), onNavigateBack = onNavigateBack) {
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
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 19.sp),
                        modifier =
                            Modifier.clickable {
                                clipboard.setText(AnnotatedString(App.getVersionReport()))
                                ToastUtil.makeToast(R.string.info_copied)
                            },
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
                            DownitGradientButton(onClick = { check() }) {
                                Icon(DownitIcons.Update, null, tint = DownitColors.OnAccent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = stringResource(R.string.check_for_updates),
                                    color = DownitColors.OnAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(start = 8.dp),
                                )
                            }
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
                                onClick = { check() },
                            ) {
                                Icon(DownitIcons.Check, null, tint = DownitColors.Success, modifier = Modifier.size(18.dp))
                            }
                        CheckState.Available ->
                            StatusPill(
                                text = stringResource(R.string.new_version_available),
                                onClick = { showSheet = true },
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(DownitColors.Primary))
                            }
                    }
                }
            }
        }
        latestRelease?.let { latest -> item { com.mo3gza.downit.ui.page.WhatsNewCard(latest) } }
        item {
            DownitSection(title = null) {
                DownitSwitchRow(
                    title = stringResource(R.string.check_automatically),
                    description = stringResource(R.string.check_automatically_desc),
                    checked = autoUpdate,
                    enabled = !isFDroid,
                ) {
                    autoUpdate = it
                    AUTO_UPDATE.updateBoolean(it)
                }
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.pre_releases),
                    description = stringResource(R.string.pre_releases_desc),
                    checked = preRelease,
                    enabled = !isFDroid,
                ) {
                    preRelease = it
                    UPDATE_CHANNEL.updateInt(if (it) PRE_RELEASE else STABLE)
                }
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.share_failure_reports),
                    description = stringResource(R.string.share_failure_reports_desc),
                    checked = shareReports,
                ) {
                    shareReports = it
                    com.mo3gza.downit.util.REPORT_FAILURES.updateBoolean(it)
                }
            }
        }
        item {
            DownitSection(title = stringResource(R.string.download_engine)) {
                DownitRow(title = "yt-dlp", description = engineVersion.ifEmpty { "—" }, icon = DownitIcons.Code)
                DownitRowDivider()
                DownitRow(
                    title = stringResource(R.string.update_engine),
                    icon = DownitIcons.Sync,
                    enabled = !updatingEngine,
                    onClick = {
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
                                        it.printStackTrace()
                                        ToastUtil.makeToastSuspend(context.getString(R.string.yt_dlp_update_fail))
                                    }
                                updatingEngine = false
                            }
                        }
                    },
                ) {
                    if (updatingEngine)
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = DownitColors.Primary)
                }
            }
        }
        item {
            DownitSection(title = null) {
                DownitNavRow(
                    title = stringResource(R.string.credits_title),
                    icon = DownitIcons.Info,
                    onClick = onNavigateToCreditsPage,
                )
                DownitRowDivider()
                DownitNavRow(
                    title = stringResource(R.string.source_code),
                    description = "github.com/${UpdateUtil.DOWNIT_REPO}",
                    icon = DownitIcons.OpenInNew,
                    onClick = { uriHandler.openUri(DownitRepository) },
                )
                DownitRowDivider()
                DownitNavRow(
                    title = stringResource(R.string.release),
                    description = stringResource(R.string.release_desc),
                    icon = DownitIcons.Description,
                    onClick = { uriHandler.openUri(releaseURL) },
                )
            }
        }
    }

    if (showSheet)
        UpdateDialog(
            onDismissRequest = {
                showSheet = false
                if (state == CheckState.Available) state = CheckState.Available
            },
            release = release,
        )

    if (showUnavailableDialog) AutoUpdateUnavailableDialog { showUnavailableDialog = false }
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
                .clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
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
    AlertDialog(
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
