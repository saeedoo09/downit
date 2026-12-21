package com.mo3gza.downit.ui.page.settings.network

import com.mo3gza.downit.ui.icon.DownitIcons

import android.webkit.CookieManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.HapticFeedback.slightHapticFeedback
import com.mo3gza.downit.ui.common.booleanState
import com.mo3gza.downit.ui.component.HelpDialog
import com.mo3gza.downit.ui.component.PasteFromClipBoardButton
import com.mo3gza.downit.util.COOKIES
import com.mo3gza.downit.util.WebCookies
import com.mo3gza.downit.util.WebCookies.toCookiesFileContent
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateString
import com.mo3gza.downit.util.ToastUtil
import com.mo3gza.downit.util.YOUTUBE_PO_TOKEN
import com.mo3gza.downit.util.FileUtil.getImportedCookiesFile
import com.mo3gza.downit.util.USER_AGENT
import com.mo3gza.downit.util.matchUrlFromClipboard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CookieProfilePage(
    cookiesViewModel: CookiesViewModel,
    navigateToCookieGeneratorPage: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
) {
    val cookies = cookiesViewModel.cookiesFlow.collectAsState(emptyList()).value
    val scope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val state by cookiesViewModel.stateFlow.collectAsStateWithLifecycle()
    var showClearCookieDialog by remember { mutableStateOf(false) }
    var isCookieEnabled by remember { mutableStateOf(COOKIES.getBoolean()) }
    val cookieManager = CookieManager.getInstance()
    var showHelpDialog by remember { mutableStateOf(false) }
    val view = LocalView.current

    var cookieList by remember { mutableStateOf(listOf<Cookie>()) }

    var shouldUpdateCookies by remember { mutableStateOf(false) }

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    DisposableEffect(shouldUpdateCookies) {
        scope.launch(Dispatchers.IO) {
            WebCookies.getCookieListFromDatabase().getOrNull()?.let {
                cookieList = it
                WebCookies.refreshCookiesFile()
            }
        }
        onDispose { shouldUpdateCookies = false }
    }

    val exportLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->
            uri?.let {
                scope.launch(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(cookieList.toCookiesFileContent().toByteArray())
                    }
                }
            }
        }

    var poToken by remember { mutableStateOf(YOUTUBE_PO_TOKEN.getString()) }

    val importLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            uri?.let {
                scope.launch(Dispatchers.IO) {
                    val content =
                        runCatching {
                                context.contentResolver.openInputStream(uri)?.use { input ->
                                    input.readBytes().take(2_000_000).toByteArray()
                                        .decodeToString()
                                }
                            }
                            .getOrNull()
                    if (content != null && WebCookies.isValidNetscapeCookies(content)) {
                        FileUtil.writeContentToFile(content, context.getImportedCookiesFile())
                        WebCookies.refreshCookiesFile()
                        COOKIES.updateBoolean(true)
                        withContext(Dispatchers.Main) {
                            isCookieEnabled = true
                            ToastUtil.makeToast(R.string.cookies_imported)
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            ToastUtil.makeToast(R.string.cookies_import_failed)
                        }
                    }
                }
            }
        }

    com.mo3gza.downit.ui.component.DownitPage(
        title = stringResource(id = R.string.cookies),
        onNavigateBack = onNavigateBack,
        actions = {
            com.mo3gza.downit.ui.component.DownitCircleButton(
                icon = DownitIcons.HelpOutline,
                contentDescription = stringResource(R.string.how_does_it_work),
                size = 48.dp,
                onClick = { showHelpDialog = true },
            )
        },
    ) {
        item {
            com.mo3gza.downit.ui.component.DownitSection(title = null) {
                com.mo3gza.downit.ui.component.DownitSwitchRow(
                    title = stringResource(R.string.use_cookies),
                    icon = DownitIcons.Cookie,
                    checked = isCookieEnabled,
                    onCheckedChange = {
                        if (isCookieEnabled) {
                            isCookieEnabled = false
                            COOKIES.updateBoolean(false)
                        } else if (cookies.isEmpty() || !cookieManager.hasCookies()) {
                            showHelpDialog = true
                        } else {
                            isCookieEnabled = true
                            COOKIES.updateBoolean(true)
                        }
                    },
                )
                var userAgent by USER_AGENT.booleanState
                com.mo3gza.downit.ui.component.DownitSwitchRow(
                    title = stringResource(R.string.ua_header),
                    description = stringResource(R.string.ua_header_desc),
                    icon = DownitIcons.Fingerprint,
                    checked = userAgent,
                    onCheckedChange = {
                        userAgent = it
                        USER_AGENT.updateBoolean(it)
                    },
                )
            }
        }
        item {
            com.mo3gza.downit.ui.component.DownitSection(
                title = stringResource(R.string.cookies_in_database, cookieList.size.toString(), cookieList.distinctBy { it.domain }.size.toString())
            ) {
                cookies.forEach { item ->
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = item.url,
                        icon = DownitIcons.Public,
                        onClick = {
                            cookiesViewModel.setEditingProfile(item)
                            showEditDialog = true
                        },
                    ) {
                        com.mo3gza.downit.ui.component.KeptSmallIconButton(
                            icon = DownitIcons.Delete,
                            contentDescription = stringResource(R.string.remove),
                            tint = MaterialTheme.colorScheme.error,
                        ) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            cookiesViewModel.setEditingProfile(item)
                            showDeleteDialog = true
                        }
                    }
                }
                com.mo3gza.downit.ui.component.DownitRow(
                    title = stringResource(id = R.string.generate_new_cookies),
                    icon = DownitIcons.Add,
                    onClick = {
                        cookiesViewModel.setEditingProfile()
                        showEditDialog = true
                    },
                )
                com.mo3gza.downit.ui.component.DownitRow(
                    title = stringResource(id = R.string.import_cookies_file),
                    description = stringResource(id = R.string.import_cookies_desc),
                    icon = DownitIcons.FileCopy,
                    onClick = { importLauncher.launch(arrayOf("*/*")) },
                )
                if (cookieList.isNotEmpty()) {
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = stringResource(id = R.string.export_to_file),
                        icon = DownitIcons.DriveFileMove,
                        onClick = { exportLauncher.launch("cookies_exported${System.currentTimeMillis()}.txt") },
                    )
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = stringResource(id = R.string.clear_all_cookies),
                        icon = DownitIcons.DeleteForever,
                        danger = true,
                        onClick = { showClearCookieDialog = true },
                    )
                }
            }
        }
        item {
            com.mo3gza.downit.ui.component.DownitSection(title = null) {
                YoutubePoTokenPreference(
                    value = poToken,
                    onValueChange = {
                        poToken = it
                        YOUTUBE_PO_TOKEN.updateString(it)
                    },
                )
            }
        }
    }
    if (showEditDialog) {
        CookieGeneratorDialog(
            cookiesViewModel = cookiesViewModel,
            navigateToCookieGeneratorPage = {
                cookiesViewModel.updateCookieProfile()
                navigateToCookieGeneratorPage()
            },
        ) {
            showEditDialog = false
            shouldUpdateCookies = true
        }
    }

    if (showDeleteDialog) {
        DeleteCookieDialog(cookiesViewModel) { showDeleteDialog = false }
    }

    if (showHelpDialog) {
        HelpDialog(
            text = stringResource(id = R.string.cookies_usage_msg),
            onDismissRequest = { showHelpDialog = false },
        )
    }
    if (showClearCookieDialog) {
        ClearCookiesDialog(onDismissRequest = { showClearCookieDialog = false }) {
            view.slightHapticFeedback()
            scope
                .launch(Dispatchers.IO) { CookieManager.getInstance().removeAllCookies(null) }
                .invokeOnCompletion { shouldUpdateCookies = true }
        }
    }
}

@Composable
fun CookieGeneratorDialog(
    cookiesViewModel: CookiesViewModel,
    navigateToCookieGeneratorPage: () -> Unit = {},
    onDismissRequest: () -> Unit,
) {

    val state by cookiesViewModel.stateFlow.collectAsStateWithLifecycle()
    val profile = state.editingCookieProfile
    val url = profile.url

    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { CookieManager.getInstance().flush() } }
    com.mo3gza.downit.ui.component.KeptDialog(
        title = stringResource(R.string.cookies),
        text = stringResource(R.string.cookie_site_desc),
        icon = DownitIcons.Cookie,
        confirmText = stringResource(R.string.save),
        confirmEnabled = url.isNotEmpty(),
        onDismissRequest = onDismissRequest,
        onConfirm = {
            cookiesViewModel.updateCookieProfile()
            onDismissRequest()
        },
    ) {
        com.mo3gza.downit.ui.component.KeptSearchField(
            value = url,
            onValueChange = { cookiesViewModel.updateUrl(it) },
            placeholder = "https://",
            leadingIcon = DownitIcons.Link,
            imeAction = ImeAction.Done,
            trailing = { PasteFromClipBoardButton { cookiesViewModel.updateUrl(matchUrlFromClipboard(it)) } },
        )
        com.mo3gza.downit.ui.component.DownitPillButton(
            text = stringResource(R.string.generate_new_cookies),
            icon = DownitIcons.OpenInNew,
            modifier = Modifier.fillMaxWidth(),
            enabled = url.isNotEmpty(),
            height = 48.dp,
        ) {
            navigateToCookieGeneratorPage()
        }
    }
}

@Composable
fun DeleteCookieDialog(cookiesViewModel: CookiesViewModel, onDismissRequest: () -> Unit = {}) {
    val state by cookiesViewModel.stateFlow.collectAsState()
    com.mo3gza.downit.ui.component.KeptDialog(
        title = stringResource(R.string.remove),
        text = stringResource(R.string.remove_cookie_profile_desc).format(state.editingCookieProfile.url),
        icon = DownitIcons.Delete,
        danger = true,
        confirmText = stringResource(R.string.remove),
        onDismissRequest = onDismissRequest,
        onConfirm = {
            cookiesViewModel.deleteCookieProfile()
            onDismissRequest()
        },
    )
}

@Composable
fun ClearCookiesDialog(onDismissRequest: () -> Unit = {}, onConfirm: () -> Unit) {
    com.mo3gza.downit.ui.component.KeptDialog(
        title = stringResource(R.string.clear_all_cookies),
        text = stringResource(R.string.clear_all_cookies_desc),
        icon = DownitIcons.DeleteForever,
        danger = true,
        confirmText = stringResource(R.string.clear),
        onDismissRequest = onDismissRequest,
        onConfirm = {
            onConfirm()
            onDismissRequest()
        },
    )
}

/** YouTube PO Token field, in the same capsule-row language as settings. */
@Composable
fun YoutubePoTokenPreference(value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
        Text(
            text = stringResource(R.string.youtube_po_token),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.youtube_po_token_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
        )
        com.mo3gza.downit.ui.component.KeptSearchField(
            value = value,
            onValueChange = onValueChange,
            placeholder = stringResource(R.string.youtube_po_token_hint),
            leadingIcon = DownitIcons.Key,
            imeAction = ImeAction.Done,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().testTag("downit_po_token_field"),
        )
    }
}
