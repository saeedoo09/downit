package com.mo3gza.downit.ui.page.settings.appearance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.LocalDarkTheme
import com.mo3gza.downit.ui.common.Route
import com.mo3gza.downit.ui.component.DownitBackButton
import com.mo3gza.downit.ui.component.DownitNavRow
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.util.toDisplayName
import java.util.Locale

/** Look and feel: theme and language. The colours themselves are fixed by the Downit identity. */
@Composable
fun AppearancePreferences(onNavigateBack: () -> Unit, onNavigateTo: (String) -> Unit) {
    val isDarkTheme = LocalDarkTheme.current.isDarkTheme()
    DownitPage(title = stringResource(id = R.string.look_and_feel), onNavigateBack = onNavigateBack) {
        item {
            DownitSection(title = null) {
                DownitNavRow(
                    title = stringResource(id = R.string.dark_theme),
                    description = LocalDarkTheme.current.getDarkThemeDesc(),
                    icon = if (isDarkTheme) DownitIcons.DarkMode else DownitIcons.LightMode,
                    onClick = { onNavigateTo(Route.DARK_THEME) },
                )
                com.mo3gza.downit.ui.component.DownitRowDivider()
                DownitNavRow(
                    title = stringResource(R.string.language),
                    description = Locale.getDefault().toDisplayName(),
                    icon = DownitIcons.Language,
                    onClick = { onNavigateTo(Route.LANGUAGES) },
                )
            }
        }
        item {
            val mode = com.mo3gza.downit.ui.component.NavStyle.mode
            DownitSection(title = stringResource(R.string.nav_style)) {
                listOf(
                    com.mo3gza.downit.ui.component.NavStyle.FULL to R.string.nav_style_full,
                    com.mo3gza.downit.ui.component.NavStyle.BLUR to R.string.nav_style_blur,
                    com.mo3gza.downit.ui.component.NavStyle.SIMPLE to R.string.nav_style_simple,
                ).forEachIndexed { i, (value, label) ->
                    if (i > 0) com.mo3gza.downit.ui.component.DownitRowDivider()
                    com.mo3gza.downit.ui.component.DownitRow(
                        title = stringResource(label),
                        onClick = { com.mo3gza.downit.ui.component.NavStyle.set(value) },
                    ) {
                        if (mode == value)
                            androidx.compose.material3.Icon(
                                imageVector = DownitIcons.Check,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            )
                    }
                }
            }
        }
    }
}
