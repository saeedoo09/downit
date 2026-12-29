package com.mo3gza.downit.util

import android.app.KeyguardManager
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mo3gza.downit.util.PreferenceUtil.getBoolean

/**
 * Optional app lock. When it is on, Downit asks for the phone's screen lock
 * (PIN, pattern, password or biometrics) when the app opens and when it comes
 * back from the background. It is off by default.
 */
object AppLock {
    const val KEY = "app_lock"

    var isLocked by mutableStateOf(false)
        private set

    /** True after the app opened another screen (file picker, share sheet, prompt). */
    private var launchedOutside = false

    fun isEnabled(): Boolean = KEY.getBoolean()

    fun canLock(context: Context): Boolean =
        (context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager)?.isDeviceSecure == true

    /** Called once when the app process starts. */
    fun start() {
        isLocked = isEnabled()
    }

    /** Called before MainActivity opens a picker or any other outside screen. */
    fun noteOutsideLaunch() {
        launchedOutside = true
    }

    /** Called when MainActivity is back in front. */
    fun onResume() {
        launchedOutside = false
    }

    /**
     * Called when MainActivity goes to the background. Opening a file picker
     * or the share sheet also stops the activity, but that is not leaving the
     * app, so it must not lock.
     */
    fun onStop() {
        if (launchedOutside) {
            launchedOutside = false
            return
        }
        if (isEnabled()) isLocked = true
    }

    fun unlock() {
        isLocked = false
    }
}
