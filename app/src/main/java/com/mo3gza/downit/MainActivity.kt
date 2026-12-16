package com.mo3gza.downit

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.mo3gza.downit.App.Companion.context
import com.mo3gza.downit.ui.common.LocalDarkTheme
import com.mo3gza.downit.ui.common.SettingsProvider
import com.mo3gza.downit.ui.page.AppEntry
import com.mo3gza.downit.ui.page.downloadv2.configure.DownloadDialogViewModel
import com.mo3gza.downit.ui.theme.DownitTheme
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.matchUrlFromSharedText
import com.mo3gza.downit.util.setLanguage
import kotlinx.coroutines.runBlocking
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.compose.KoinContext

class MainActivity : AppCompatActivity() {
    private val dialogViewModel: DownloadDialogViewModel by viewModel()

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT < 33) {
            runBlocking { setLanguage(PreferenceUtil.getLocaleFromPreference()) }
        }
        enableEdgeToEdge()

        context = this.baseContext
        if (savedInstanceState == null) handleLink(intent)
        setContent {
            KoinContext {
                val windowSizeClass = calculateWindowSizeClass(this)
                SettingsProvider(windowWidthSizeClass = windowSizeClass.widthSizeClass) {
                    DownitTheme(
                        darkTheme = LocalDarkTheme.current.isDarkTheme(),
                        isHighContrastModeEnabled = LocalDarkTheme.current.isHighContrastModeEnabled,
                    ) {
                        AppEntry(dialogViewModel = dialogViewModel)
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
