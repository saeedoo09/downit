package com.mo3gza.downit.ui.page

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitBrandMark
import com.mo3gza.downit.ui.component.DownitPillButton
import com.mo3gza.downit.util.AppLock
import com.mo3gza.downit.util.findActivity

/** Shown over the app while the optional app lock is on. */
@Composable
fun LockScreen() {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    val credentialLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) AppLock.unlock()
        }

    fun prompt() {
        val act = activity
        val keyguard = act?.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        // No screen lock on the phone: nothing to ask, and locking would trap the user.
        if (act == null || keyguard == null || !keyguard.isDeviceSecure) {
            AppLock.unlock()
            return
        }
        if (Build.VERSION.SDK_INT >= 30) {
            val shown =
                runCatching {
                    BiometricPrompt.Builder(act)
                        .setTitle(act.getString(R.string.app_lock_title))
                        .setSubtitle(act.getString(R.string.app_lock_desc))
                        .setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                BiometricManager.Authenticators.DEVICE_CREDENTIAL
                        )
                        .build()
                        .authenticate(
                            CancellationSignal(),
                            act.mainExecutor,
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                                    AppLock.unlock()
                                }
                            },
                        )
                }.isSuccess
            if (!shown) AppLock.unlock()
        } else {
            @Suppress("DEPRECATION")
            val intent =
                keyguard.createConfirmDeviceCredentialIntent(
                    act.getString(R.string.app_lock_title),
                    act.getString(R.string.app_lock_desc),
                )
            if (intent == null) AppLock.unlock() else credentialLauncher.launch(intent)
        }
    }

    LaunchedEffect(Unit) { prompt() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DownitBrandMark(size = 64.dp)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.app_locked_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.app_locked_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            DownitPillButton(text = stringResource(R.string.unlock), filled = true) { prompt() }
        }
    }
}
