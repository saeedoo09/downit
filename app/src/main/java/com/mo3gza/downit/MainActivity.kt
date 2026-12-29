package com.mo3gza.downit

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.mo3gza.downit.ui.common.LocalDarkTheme
import com.mo3gza.downit.ui.common.SettingsProvider
import com.mo3gza.downit.ui.page.AppEntry
import com.mo3gza.downit.ui.page.LockScreen
import com.mo3gza.downit.ui.theme.DownitTheme
import com.mo3gza.downit.util.AppLock
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.matchUrlFromSharedText
import com.mo3gza.downit.util.setLanguage
import org.koin.compose.KoinContext

class MainActivity : AppCompatActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT < 33) {
            // A quick settings read: no coroutine, nothing blocks the main thread.
            setLanguage(PreferenceUtil.getLocaleFromPreference())
        }
        enableEdgeToEdge()

        if (savedInstanceState == null) handleLink(intent)
        setContent {
            KoinContext {
                val windowSizeClass = calculateWindowSizeClass(this)
                SettingsProvider(windowWidthSizeClass = windowSizeClass.widthSizeClass) {
                    DownitTheme(
                        darkTheme = LocalDarkTheme.current.isDarkTheme(),
                        isHighContrastModeEnabled = LocalDarkTheme.current.isHighContrastModeEnabled,
                    ) {
                        if (AppLock.isLocked) LockScreen() else AppEntry()
                    }
                }
            }
        }
    }

    /**
     * Shares go to the small share window (QuickDownloadActivity). The app itself only takes a
     * link handed over from inside Downit, and puts it in the Home link box.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLink(intent)
    }

    override fun onResume() {
        super.onResume()
        AppLock.onResume()
    }

    override fun onStop() {
        super.onStop()
        // Lock again when the app goes to the background (not on a screen rotation).
        if (!isChangingConfigurations) AppLock.onStop()
    }

    // Every screen the app opens outside itself (file picker, share sheet, system dialog)
    // stops this activity. Mark it first so the app does not lock over those screens.
    override fun startActivity(intent: Intent) {
        AppLock.noteOutsideLaunch()
        super.startActivity(intent)
    }

    override fun startActivity(intent: Intent, options: Bundle?) {
        AppLock.noteOutsideLaunch()
        super.startActivity(intent, options)
    }

    override fun startActivityForResult(intent: Intent, requestCode: Int) {
        AppLock.noteOutsideLaunch()
        super.startActivityForResult(intent, requestCode)
    }

    override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
        AppLock.noteOutsideLaunch()
        super.startActivityForResult(intent, requestCode, options)
    }

    private fun handleLink(intent: Intent?) {
        val url =
            when (intent?.action) {
                Intent.ACTION_VIEW -> intent.dataString
                Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)?.let { matchUrlFromSharedText(it) }
                else -> null
            }
        if (!url.isNullOrBlank()) com.mo3gza.downit.ui.page.downloadv2.PendingLink.url.value = url
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
