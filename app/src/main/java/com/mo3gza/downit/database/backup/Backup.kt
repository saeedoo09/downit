package com.mo3gza.downit.database.backup

import com.mo3gza.downit.database.objects.CommandTemplate
import com.mo3gza.downit.database.objects.DownloadedVideoInfo
import com.mo3gza.downit.database.objects.OptionShortcut
import kotlinx.serialization.Serializable

@Serializable
data class Backup(
    val templates: List<CommandTemplate>? = null,
    val shortcuts: List<OptionShortcut>? = null,
    val downloadHistory: List<DownloadedVideoInfo>? = null,
)
