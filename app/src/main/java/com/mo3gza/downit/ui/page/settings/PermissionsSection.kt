package com.mo3gza.downit.ui.page.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitRow
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes
import com.tencent.mmkv.MMKV

/** What the app may do on this phone, read fresh every time it's asked. */
object AppPermissions {
    fun notificationsAllowed(context: Context): Boolean {
        val runtime =
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return runtime && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** Android 11+: "All files access"; older phones: the storage permission. */
    fun filesAllowed(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= 30) runCatching { Environment.isExternalStorageManager() }.getOrDefault(false)
        else ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

    fun notificationSettings(context: Context): Intent =
        if (Build.VERSION.SDK_INT >= 26)
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))

    fun allFilesSettings(context: Context): Intent =
        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${context.packageName}"))

    fun open(context: Context, intent: Intent) {
        runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .recoverCatching {
                // Some phones hide the per-app page; fall back to the app's info page.
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
    }
}

private const val ASKED_NOTIFICATIONS = "asked_notifications_once"

/**
 * Asks for the notification permission once, the first time the app opens on
 * Android 13+. Downloads run with a progress notification, so without it the
 * user sees nothing while the app is in the background. Never asks again;
 * the permissions section in Settings is there after that.
 */
@Composable
fun AskNotificationsOnce() {
    if (Build.VERSION.SDK_INT < 33) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        val kv = runCatching { MMKV.defaultMMKV() }.getOrNull() ?: return@LaunchedEffect
        if (kv.decodeBool(ASKED_NOTIFICATIONS, false) || AppPermissions.notificationsAllowed(context)) return@LaunchedEffect
        kv.encode(ASKED_NOTIFICATIONS, true)
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

/** Settings → Permissions: notifications and files, each with its state and a way to allow it. */
@Composable
fun PermissionsSection() {
    val context = LocalContext.current
    var notifications by remember { mutableStateOf(AppPermissions.notificationsAllowed(context)) }
    var files by remember { mutableStateOf(AppPermissions.filesAllowed(context)) }

    // Back from the system's settings page: read both again.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifications = AppPermissions.notificationsAllowed(context)
                files = AppPermissions.filesAllowed(context)
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val notifyLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            notifications = AppPermissions.notificationsAllowed(context)
            // Refused for good (or switched off in system settings): the only way left is the settings page.
            if (!granted || !notifications) AppPermissions.open(context, AppPermissions.notificationSettings(context))
        }
    val storageLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            files = AppPermissions.filesAllowed(context)
        }

    DownitSection(title = stringResource(R.string.permissions)) {
        DownitRow(
            title = stringResource(R.string.perm_notifications),
            description = stringResource(R.string.perm_notifications_desc),
            icon = DownitIcons.Bell,
            onClick =
                if (notifications) null
                else {
                    {
                        val runtimeMissing =
                            Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        if (runtimeMissing) notifyLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else AppPermissions.open(context, AppPermissions.notificationSettings(context))
                    }
                },
        ) {
            PermissionState(notifications)
        }
        DownitRowDivider()
        DownitRow(
            title = stringResource(R.string.perm_files),
            description = stringResource(R.string.perm_files_desc),
            icon = DownitIcons.Folder,
            onClick =
                if (files) null
                else {
                    {
                        if (Build.VERSION.SDK_INT >= 30) AppPermissions.open(context, AppPermissions.allFilesSettings(context))
                        else storageLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }
                },
        ) {
            PermissionState(files)
        }
    }
}

/** "Allowed" in green, or an "Allow" capsule that reads as the action. */
@Composable
private fun PermissionState(allowed: Boolean) {
    val color = if (allowed) DownitColors.Success else MaterialTheme.colorScheme.primary
    Text(
        text = stringResource(if (allowed) R.string.perm_allowed else R.string.allow),
        color = if (allowed) color else MaterialTheme.colorScheme.onPrimary,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        modifier =
            Modifier.clip(DownitShapes.capsule)
                .background(if (allowed) color.copy(alpha = 0.12f) else color)
                .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}
