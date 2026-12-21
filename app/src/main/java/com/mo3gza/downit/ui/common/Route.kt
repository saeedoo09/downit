package com.mo3gza.downit.ui.common

object Route {

    const val HOME = "home"
    const val DOWNLOADS = "download_history"
    const val SETTINGS = "settings"

    const val SETTINGS_PAGE = "settings_page"

    const val APPEARANCE = "appearance"
    const val ABOUT = "about"
    const val DOWNLOAD_DIRECTORY = "download_directory"
    const val DOWNLOAD_BEHAVIOUR = "download_behaviour"
    const val CREDITS = "credits"
    const val LANGUAGES = "languages"
    const val DARK_THEME = "dark_theme"
    const val COOKIE_PROFILE = "cookie_profile"
    const val COOKIE_GENERATOR_WEBVIEW = "cookie_webview"
    const val BACKUP = "backup"
    const val SITES = "sites"
    const val BROWSER = "browser"

}

infix fun String.arg(arg: String) = "$this/{$arg}"

infix fun String.id(id: Int) = "$this/$id"
