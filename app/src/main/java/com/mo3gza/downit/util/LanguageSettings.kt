package com.mo3gza.downit.util

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import com.mo3gza.downit.R
import java.util.Locale

// Do not modify (stored values)
private const val ENGLISH = 2
private const val ARABIC = 12

/** Downit speaks Arabic and English. */
val LocaleLanguageCodeMap =
    mapOf(
        Locale("ar") to ARABIC,
        Locale("en", "US") to ENGLISH,
    )

@Composable
fun Locale?.toDisplayName(): String =
    this?.getDisplayName(this) ?: stringResource(id = R.string.follow_system)

fun setLanguage(locale: Locale?) {
    val localeList =
        locale?.let { LocaleListCompat.create(it) } ?: LocaleListCompat.getEmptyLocaleList()
    AppCompatDelegate.setApplicationLocales(localeList)
}
