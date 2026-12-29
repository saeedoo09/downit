package com.mo3gza.downit.ui.page.settings

import com.mo3gza.downit.ui.icon.DownitIcons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.ui.component.DownitBrandMark
import com.mo3gza.downit.ui.component.DownitNavRow
import com.mo3gza.downit.ui.component.DownitRow
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.theme.FloatingNavReservedHeight
import com.mo3gza.downit.util.HAPTICS
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.App
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.Route
import com.mo3gza.downit.ui.common.intState
import com.mo3gza.downit.ui.component.BackButton
import com.mo3gza.downit.ui.component.SettingItem
import com.mo3gza.downit.util.APP_LOCK
import com.mo3gza.downit.util.AppLock
import com.mo3gza.downit.util.PRIVATE_MODE
import com.mo3gza.downit.util.EXTRACT_AUDIO
import com.mo3gza.downit.util.NOTIFICATION
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateInt
import com.mo3gza.downit.util.ToastUtil

@SuppressLint("BatteryLife")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPage(onNavigateBack: () -> Unit, onNavigateTo: (String) -> Unit) {
    val context = LocalContext.current
    var incognito by remember { mutableStateOf(PRIVATE_MODE.getBoolean()) }
    var appLock by remember { mutableStateOf(AppLock.isEnabled()) }
    var notifyDone by remember { mutableStateOf(NOTIFICATION.getBoolean()) }
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    var showBatteryHint by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                !pm.isIgnoringBatteryOptimizations(context.packageName)
            } else {
                false
            }
        )
    }
    val intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        } else {
            Intent()
        }
    val isActivityAvailable: Boolean =
        if (Build.VERSION.SDK_INT < 23) false
        else if (Build.VERSION.SDK_INT < 33)
            context.packageManager
                .queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .isNotEmpty()
        else
            context.packageManager
                .queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_SYSTEM_ONLY.toLong()),
                )
                .isNotEmpty()

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                showBatteryHint = !pm.isIgnoringBatteryOptimizations(context.packageName)
            }
        }
    var haptics by remember { mutableStateOf(HAPTICS.getBoolean()) }

    LazyColumn(
        modifier =
            Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = FloatingNavReservedHeight + 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { com.mo3gza.downit.ui.component.DownitTitleBar(title = stringResource(id = R.string.settings)) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            item {
                AnimatedVisibility(
                    visible = showBatteryHint && isActivityAvailable,
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    com.mo3gza.downit.ui.component.KeptCard(modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.foundation.layout.Row(
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            com.mo3gza.downit.ui.component.DownitIconTile(DownitIcons.EnergySavingsLeaf)
                            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.battery_configuration), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    stringResource(R.string.battery_configuration_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
                        com.mo3gza.downit.ui.component.DownitPillButton(
                            text = stringResource(R.string.allow),
                            icon = DownitIcons.Bolt,
                            filled = true,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            launcher.launch(intent)
                            showBatteryHint = !pm.isIgnoringBatteryOptimizations(context.packageName)
                        }
                    }
                }
            }
        }
        item { PermissionsSection() }
        item {
            DownitSection(title = stringResource(R.string.download)) {
                DownitSwitchRow(
                    title = stringResource(R.string.notify_when_done),
                    description = stringResource(R.string.notify_when_done_desc),
                    icon = DownitIcons.Bell,
                    checked = notifyDone,
                ) {
                    notifyDone = it
                    NOTIFICATION.updateBoolean(it)
                }
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.private_mode),
                    description = stringResource(R.string.private_mode_desc),
                    icon = DownitIcons.VisibilityOff,
                    checked = incognito,
                ) {
                    incognito = it
                    PRIVATE_MODE.updateBoolean(it)
                }
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.app_lock),
                    description = stringResource(R.string.app_lock_desc),
                    icon = DownitIcons.Fingerprint,
                    checked = appLock,
                ) { checked ->
                    if (checked) {
                        if (AppLock.canLock(context)) {
                            appLock = true
                            APP_LOCK.updateBoolean(true)
                        } else {
                            appLock = false
                            ToastUtil.makeToast(R.string.app_lock_no_screen_lock)
                        }
                    } else {
                        appLock = false
                        APP_LOCK.updateBoolean(false)
                        AppLock.unlock()
                    }
                }
                DownitRowDivider()
                DownitNavRow(
                    title = stringResource(id = R.string.download_behaviour),
                    description = stringResource(id = R.string.download_behaviour_desc),
                    icon = DownitIcons.Tune,
                ) { onNavigateTo(Route.DOWNLOAD_BEHAVIOUR) }
                DownitRowDivider()
                DownitNavRow(
                    title = stringResource(id = R.string.download_directory),
                    description = stringResource(id = R.string.download_directory_desc),
                    icon = DownitIcons.Folder,
                ) { onNavigateTo(Route.DOWNLOAD_DIRECTORY) }
                DownitRowDivider()
                DownitNavRow(
                    title = stringResource(id = R.string.cookies),
                    description = stringResource(id = R.string.cookies_desc),
                    icon = DownitIcons.Cookie,
                ) { onNavigateTo(Route.COOKIE_PROFILE) }
            }
        }
        item {
            DownitSection(title = stringResource(R.string.interface_and_interaction)) {
                DownitSwitchRow(
                    title = stringResource(R.string.haptics),
                    description = stringResource(R.string.haptics_desc),
                    icon = DownitIcons.Vibration,
                    checked = haptics,
                ) {
                    haptics = it
                    HAPTICS.updateBoolean(it)
                }
                DownitRowDivider()
                DownitNavRow(
                    title = stringResource(id = R.string.look_and_feel),
                    description = stringResource(id = R.string.display_settings),
                    icon = DownitIcons.Palette,
                ) { onNavigateTo(Route.APPEARANCE) }
            }
        }
        item {
            DownitSection(title = stringResource(id = R.string.about)) {
                DownitRow(
                    title = stringResource(R.string.about_downit),
                    description = stringResource(R.string.version_name, App.packageInfo.versionName.orEmpty()) +
                        " · " + stringResource(R.string.check_for_updates),
                    onClick = { onNavigateTo(Route.ABOUT) },
                    leading = { DownitBrandMark(size = 42.dp) },
                ) {
                    Icon(
                        imageVector = DownitIcons.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
