package com.mo3gza.downit.util

import java.text.DateFormat
import java.util.Date
import java.util.Locale

/** The phone's language with Western digits, like every other number in the app. */
fun displayLocale(locale: Locale = Locale.getDefault()): Locale =
    Locale.Builder().setLocale(locale).setUnicodeLocaleKeyword("nu", "latn").build()

fun Long.toLocalizedString(locale: Locale = Locale.getDefault()): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, displayLocale(locale)).format(Date(this))
