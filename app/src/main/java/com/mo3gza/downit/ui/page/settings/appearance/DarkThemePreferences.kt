package com.mo3gza.downit.ui.page.settings.appearance

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.LocalDarkTheme
import com.mo3gza.downit.ui.component.DownitChoiceRow
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.util.DarkThemePreference.Companion.FOLLOW_SYSTEM
import com.mo3gza.downit.util.DarkThemePreference.Companion.OFF
import com.mo3gza.downit.util.DarkThemePreference.Companion.ON
import com.mo3gza.downit.util.PreferenceUtil

@Composable
fun DarkThemePreferences(onNavigateBack: () -> Unit) {
    val pref = LocalDarkTheme.current
    val highContrast = pref.isHighContrastModeEnabled
    DownitPage(title = stringResource(R.string.dark_theme), onNavigateBack = onNavigateBack) {
        item {
            DownitSection(title = null) {
                if (Build.VERSION.SDK_INT >= 29) {
                    DownitChoiceRow(
                        title = stringResource(R.string.follow_system),
                        icon = DownitIcons.Smartphone,
                        selected = pref.darkThemeValue == FOLLOW_SYSTEM,
                        onClick = { PreferenceUtil.modifyDarkThemePreference(FOLLOW_SYSTEM) },
                    )
                    DownitRowDivider()
                }
                DownitChoiceRow(
                    title = stringResource(R.string.on),
                    icon = DownitIcons.DarkMode,
                    selected = pref.darkThemeValue == ON,
                    onClick = { PreferenceUtil.modifyDarkThemePreference(ON) },
                )
                DownitRowDivider()
                DownitChoiceRow(
                    title = stringResource(R.string.off),
                    icon = DownitIcons.LightMode,
                    selected = pref.darkThemeValue == OFF,
                    onClick = { PreferenceUtil.modifyDarkThemePreference(OFF) },
                )
            }
        }
        item {
            DownitSection(title = stringResource(R.string.additional_settings)) {
                DownitSwitchRow(
                    title = stringResource(R.string.high_contrast),
                    icon = DownitIcons.Contrast,
                    checked = highContrast,
                    onCheckedChange = { PreferenceUtil.modifyDarkThemePreference(isHighContrastModeEnabled = it) },
                )
            }
        }
    }
}
