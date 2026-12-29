package com.mo3gza.downit

import android.annotation.SuppressLint
import android.app.Application
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.content.getSystemService
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.DownloaderV2Impl
import com.mo3gza.downit.ui.page.settings.directory.Directory
import com.mo3gza.downit.ui.page.settings.network.CookiesViewModel
import com.mo3gza.downit.ui.page.videolist.VideoListViewModel
import com.mo3gza.downit.util.AppLock
import com.mo3gza.downit.util.AUDIO_DIRECTORY
import com.mo3gza.downit.util.COMMAND_DIRECTORY
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.FileUtil.createEmptyFile
import com.mo3gza.downit.util.FileUtil.getExternalDownloadDirectory
import com.mo3gza.downit.util.FileUtil.getExternalPrivateDownloadDirectory
import com.mo3gza.downit.util.NotificationUtil
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateString
import com.mo3gza.downit.util.SDCARD_URI
import com.mo3gza.downit.util.UpdateUtil
import com.mo3gza.downit.util.VIDEO_DIRECTORY
import com.mo3gza.downit.util.YT_DLP_VERSION
import com.tencent.mmkv.MMKV
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        MMKV.initialize(this)
        context = applicationContext
        applicationScope = CoroutineScope(SupervisorJob())
        // The crash screen runs in its own process: there it needs settings only, not a
        // second download queue, yt-dlp or alarms.
        if (isCrashProcess()) return
        AppLock.start()
        // Set first, so a crash anywhere below is reported instead of freezing the app.
        Thread.setDefaultUncaughtExceptionHandler { _, e -> startCrashReportActivity(e, fatal = true) }

        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(
                module {
                    single<DownloaderV2> { DownloaderV2Impl(androidContext()) }
                    viewModel { com.mo3gza.downit.ui.page.downloadv2.HomeViewModel() }
                    viewModel { CookiesViewModel() }
                    viewModel { VideoListViewModel() }
                }
            )
        }

        // Any app screen coming up lets a refused download notification be shown again.
        registerActivityLifecycleCallbacks(
            object : ActivityLifecycleCallbacks {
                override fun onActivityStarted(activity: android.app.Activity) =
                    DownloadService.promoteIfRunning()

                override fun onActivityCreated(a: android.app.Activity, b: android.os.Bundle?) {}

                override fun onActivityResumed(a: android.app.Activity) {}

                override fun onActivityPaused(a: android.app.Activity) {}

                override fun onActivityStopped(a: android.app.Activity) {}

                override fun onActivitySaveInstanceState(a: android.app.Activity, b: android.os.Bundle) {}

                override fun onActivityDestroyed(a: android.app.Activity) {}
            }
        )
        packageInfo =
            packageManager.run {
                if (Build.VERSION.SDK_INT >= 33)
                    getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
                else getPackageInfo(packageName, 0)
            }
        // No dynamic colour: Downit keeps one fixed identity.

        clipboard = getSystemService()!!
        connectivityManager = getSystemService()!!

        // Before the queue can wake below: resumed downloads need the folders and channels.
        videoDownloadDir = VIDEO_DIRECTORY.getString(getExternalDownloadDirectory().absolutePath)

        audioDownloadDir = AUDIO_DIRECTORY.getString(File(videoDownloadDir, "Audio").absolutePath)
        if (!PreferenceUtil.containsKey(COMMAND_DIRECTORY)) {
            COMMAND_DIRECTORY.updateString(videoDownloadDir)
        }
        if (Build.VERSION.SDK_INT >= 26) NotificationUtil.createNotificationChannel()

        applicationScope.launch((Dispatchers.IO)) {
            try {
                YoutubeDL.init(this@App)
                FFmpeg.init(this@App)
                Aria2c.init(this@App)
                com.mo3gza.downit.util.WebCookies.refreshCookiesFile()
                UpdateUtil.deleteOutdatedApk()
                // Downloads left running when the app was killed, the phone restarted or the
                // app updated: wake the queue now (yt-dlp is ready) instead of waiting for the UI.
                if (PreferenceUtil.decodeTaskListBackup().isNotEmpty())
                    org.koin.core.context.GlobalContext.get().get<DownloaderV2>()
            } catch (th: Throwable) {
                withContext(Dispatchers.Main) { startCrashReportActivity(th) }
            }
        }

        // Scheduled downloads: start what is due, re-arm alarms, and wake on unmetered Wi-Fi.
        runCatching {
            com.mo3gza.downit.download.ScheduledDownloads.run {
                load()
                rescheduleAll(this@App)
                runDue(this@App)
            }
            connectivityManager.registerNetworkCallback(
                android.net.NetworkRequest.Builder()
                    .addTransportType(android.net.NetworkCapabilities.TRANSPORT_WIFI)
                    .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
                    .build(),
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: android.net.Network) {
                        android.os.Handler(mainLooper).post {
                            com.mo3gza.downit.download.ScheduledDownloads.runWifi(this@App)
                        }
                    }
                },
            )
        }
    }

    private fun isCrashProcess(): Boolean {
        val name =
            if (Build.VERSION.SDK_INT >= 28) getProcessName()
            else runCatching { File("/proc/self/cmdline").readText().trim('\u0000', ' ') }.getOrDefault("")
        return name.endsWith(":crash")
    }

    /**
     * Shows the error in the crash screen (its own process). For a crash, this process is then
     * ended: left alive with a dead main thread, the app froze on a blank screen instead.
     */
    private fun startCrashReportActivity(th: Throwable, fatal: Boolean = false) {
        android.util.Log.w("Downit", "failed", th)
        runCatching {
            val report = runCatching { getVersionReport() }.getOrDefault("") + "\n" + th.stackTraceToString()
            startActivity(
                Intent(this, CrashReportActivity::class.java)
                    .setAction("$packageName.error_report")
                    .apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        putExtra("error_report", report)
                    }
            )
        }
        if (fatal) {
            android.os.Process.killProcess(android.os.Process.myPid())
            kotlin.system.exitProcess(10)
        }
    }

    companion object {
        lateinit var clipboard: ClipboardManager
        lateinit var videoDownloadDir: String
        lateinit var audioDownloadDir: String
        lateinit var applicationScope: CoroutineScope
        lateinit var connectivityManager: ConnectivityManager
        lateinit var packageInfo: PackageInfo

        /** True from the moment we ask to bind until we unbind (not only once connected). */
        var isServiceRunning = false
            private set

        private val connection =
            object : ServiceConnection {
                override fun onServiceConnected(className: ComponentName, service: IBinder) {}

                override fun onServiceDisconnected(arg0: ComponentName) {}
            }

        // Bind and unbind are called from a worker thread as the queue changes; the flag
        // is set when the bind is asked for, so a task that ends before the service
        // connects still unbinds it (otherwise its notification stays up for good).
        @Synchronized
        fun startService() {
            if (isServiceRunning) return
            val intent = Intent(context.applicationContext, DownloadService::class.java)
            isServiceRunning =
                runCatching { context.applicationContext.bindService(intent, connection, Context.BIND_AUTO_CREATE) }
                    .getOrDefault(false)
        }

        @Synchronized
        fun stopService() {
            if (!isServiceRunning) return
            isServiceRunning = false
            runCatching { context.applicationContext.unbindService(connection) }
                .onFailure { android.util.Log.w("Downit", "failed", it) }
        }

        val privateDownloadDir: String
            get() =
                getExternalPrivateDownloadDirectory().run {
                    createEmptyFile(".nomedia")
                    absolutePath
                }

        fun updateDownloadDir(uri: Uri, directoryType: Directory) {
            when (directoryType) {
                Directory.AUDIO -> {
                    val path = FileUtil.getRealPath(uri)
                    audioDownloadDir = path
                    PreferenceUtil.encodeString(AUDIO_DIRECTORY, path)
                }

                Directory.VIDEO -> {
                    val path = FileUtil.getRealPath(uri)
                    videoDownloadDir = path
                    PreferenceUtil.encodeString(VIDEO_DIRECTORY, path)
                }

                Directory.CUSTOM_COMMAND -> {
                    val path = FileUtil.getRealPath(uri)
                    PreferenceUtil.encodeString(COMMAND_DIRECTORY, path)
                }

                Directory.SDCARD -> {
                    context.contentResolver?.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                    )
                    PreferenceUtil.encodeString(SDCARD_URI, uri.toString())
                }
            }
        }

        /** Reads the download folders from the settings again (after a restore). */
        fun reloadDownloadDirs() {
            videoDownloadDir = VIDEO_DIRECTORY.getString(getExternalDownloadDirectory().absolutePath)
            audioDownloadDir = AUDIO_DIRECTORY.getString(File(videoDownloadDir, "Audio").absolutePath)
        }

        fun getVersionReport(): String {
            val versionName = packageInfo.versionName
            val page = packageInfo
            val versionCode =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    packageInfo.longVersionCode
                } else {
                    packageInfo.versionCode.toLong()
                }
            val release =
                if (Build.VERSION.SDK_INT >= 30) {
                    Build.VERSION.RELEASE_OR_CODENAME
                } else {
                    Build.VERSION.RELEASE
                }
            return StringBuilder()
                .append("App version: $versionName ($versionCode)\n")
                .append("Device information: Android $release (API ${Build.VERSION.SDK_INT})\n")
                .append("Supported ABIs: ${Build.SUPPORTED_ABIS.contentToString()}\n")
                .append("Yt-dlp version: ${YT_DLP_VERSION.getString()}\n")
                .toString()
        }

        fun isFDroidBuild(): Boolean = BuildConfig.FLAVOR == "fdroid"

        fun isDebugBuild(): Boolean = BuildConfig.DEBUG

        @SuppressLint("StaticFieldLeak") private lateinit var appContext: Context
        @SuppressLint("StaticFieldLeak") private var localized: Pair<String, Context>? = null

        /**
         * The application context, in the language picked in Settings. It never holds an
         * activity (which would leak it and go stale after a rotation or theme change),
         * and strings follow the app language on every Android version.
         */
        var context: Context
            get() {
                val base = appContext
                val locales = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales()
                if (locales.isEmpty) return base
                val tag = locales.toLanguageTags()
                localized?.let { (cachedTag, ctx) -> if (cachedTag == tag) return ctx }
                val config = android.content.res.Configuration(base.resources.configuration)
                config.setLocales(android.os.LocaleList.forLanguageTags(tag))
                return base.createConfigurationContext(config).also { localized = tag to it }
            }
            set(value) {
                appContext = value.applicationContext ?: value
                localized = null
            }
    }
}
