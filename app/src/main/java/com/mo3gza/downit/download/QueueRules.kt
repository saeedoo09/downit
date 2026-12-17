package com.mo3gza.downit.download

import com.mo3gza.downit.download.Task.DownloadState
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.FetchingInfo
import com.mo3gza.downit.download.Task.DownloadState.Idle
import com.mo3gza.downit.download.Task.DownloadState.Paused
import com.mo3gza.downit.download.Task.DownloadState.ReadyWithInfo
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.download.Task.RestartableAction
import com.mo3gza.downit.download.Task.RestartableAction.Download
import com.mo3gza.downit.download.Task.RestartableAction.FetchInfo
import kotlin.math.min

/**
 * The queue's decisions, kept apart from Android and yt-dlp so they can be tested on
 * their own. [DownloaderV2Impl] asks these and does the work.
 */
internal object QueueRules {

    /** Holds a download slot: fetching the page or downloading. */
    fun holdsSlot(state: DownloadState): Boolean = state is Running || state is FetchingInfo

    /** Waiting for a slot. */
    fun isWaiting(state: DownloadState): Boolean = state == Idle || state == ReadyWithInfo

    /** The task to start next: highest priority first, then the oldest; null when none waits. */
    fun <K> next(states: Map<K, Task.State>): K? =
        states.entries
            .filter { isWaiting(it.value.downloadState) }
            .sortedWith(
                compareByDescending<Map.Entry<K, Task.State>> { it.value.meta.priority }
                    .thenBy { it.value.meta.addedAt }
            )
            .firstOrNull()
            ?.key

    /** Room for one more, within the user's limit (always 1 to 5). */
    fun hasFreeSlot(states: Collection<Task.State>, limit: Int): Boolean =
        states.count { holdsSlot(it.downloadState) } < limit.coerceIn(1, 5)

    /** A pause, a cancel or a finish already decided the outcome: a late failure is ignored. */
    fun acceptsFailure(state: DownloadState): Boolean =
        state !is Paused && state !is Canceled && state !is Completed

    /** Only the HTTP answers mean a stale link: "certificate has expired" and the like don't. */
    fun isExpiredLinkMessage(message: String?): Boolean {
        val m = message.orEmpty()
        return m.contains("HTTP Error 403") || m.contains("HTTP Error 410")
    }

    /** Wait before retry [attempt] (0-based): base, 2×, 4×… up to [capSeconds], times [jitter]. */
    fun retryDelayMs(attempt: Int, baseSeconds: Long, capSeconds: Long, jitter: Double): Long =
        (min(baseSeconds shl attempt.coerceIn(0, 16), capSeconds) * 1000 * jitter).toLong()

    /** The action a task stopped while waiting would redo: fetch the page, or download. */
    fun actionFor(state: DownloadState): RestartableAction? =
        when (state) {
            Idle -> FetchInfo
            ReadyWithInfo -> Download
            is Error -> state.action
            else -> null
        }

    /**
     * Where pause ([paused] = true) or cancel takes a task that isn't running. Null: nothing
     * to do (already paused, finished, or canceled).
     */
    fun stoppedFromWaiting(state: DownloadState, paused: Boolean): DownloadState? =
        when (state) {
            is Paused -> if (paused) null else Canceled(state.action, state.progress)
            else -> actionFor(state)?.let { if (paused) Paused(it) else Canceled(it) }
        }
}
