package com.mo3gza.downit.ui.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.QueueRules
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getLong
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.UpdateUtil
import com.mo3gza.downit.util.YT_DLP_AUTO_UPDATE
import com.mo3gza.downit.util.YT_DLP_UPDATE_INTERVAL
import com.mo3gza.downit.util.YT_DLP_UPDATE_TIME
import com.mo3gza.downit.util.YT_DLP_VERSION
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

@Composable
fun YtdlpUpdater(downloader: DownloaderV2 = koinInject()) {
    LaunchedEffect(Unit) {
        // Never swap yt-dlp out from under a running download.
        val busy = downloader.getTaskStateMap().values.any { QueueRules.holdsSlot(it.downloadState) }
        if (busy) return@LaunchedEffect

        if (!YT_DLP_AUTO_UPDATE.getBoolean() && YT_DLP_VERSION.getString().isNotEmpty())
            return@LaunchedEffect

        if (!PreferenceUtil.isNetworkAvailableForDownload()) {
            return@LaunchedEffect
        }

        val lastUpdateTime = YT_DLP_UPDATE_TIME.getLong()
        val currentTime = System.currentTimeMillis()

        if (currentTime < lastUpdateTime + YT_DLP_UPDATE_INTERVAL.getLong()) {
            return@LaunchedEffect
        }

        runCatching { withContext(Dispatchers.IO) { UpdateUtil.updateYtDlp() } }
            .onFailure { android.util.Log.w("YtdlpUpdater", "yt-dlp update failed", it) }
    }
}
