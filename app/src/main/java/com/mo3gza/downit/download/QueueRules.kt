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

    /** Everything waiting, in the order it will start: highest priority first, then [Task.Meta.orderKey]. */
    fun <K> waitingOrder(states: Map<K, Task.State>): List<K> =
        states.entries
            .filter { isWaiting(it.value.downloadState) }
            .sortedWith(
                compareByDescending<Map.Entry<K, Task.State>> { it.value.meta.priority }
                    .thenBy { it.value.meta.orderKey }
            )
            .map { it.key }

    /** The task to start next; null when none waits. */
    fun <K> next(states: Map<K, Task.State>): K? = waitingOrder(states).firstOrNull()

    /**
     * Puts [task] right before [before] in the waiting order, or last when [before] is null.
     * A [before] that stopped waiting meanwhile has just started, so [task] goes first.
     *
     * Returns the new meta of every waiting task whose meta changes. Positions are dealt out
     * again from the smallest one in use, so a download added later still goes last. The moved
     * task takes the priority of its new neighbours when its own would pull it back.
     */
    fun <K> move(states: Map<K, Task.State>, task: K, before: K?): Map<K, Task.Meta> {
        val order = waitingOrder(states)
        if (task !in order || task == before) return emptyMap()
        val rest = order - task
        val index = if (before == null) rest.size else rest.indexOf(before).coerceAtLeast(0)
        val moved = rest.toMutableList().apply { add(index, task) }
        fun meta(k: K) = states.getValue(k).meta
        val lowest = rest.getOrNull(index)?.let { meta(it).priority } ?: -1
        val highest = rest.getOrNull(index - 1)?.let { meta(it).priority } ?: 1
        val base = order.minOf { meta(it).orderKey }
        return moved
            .mapIndexed { i, k ->
                val m = meta(k)
                k to m.copy(
                    position = base + i,
                    priority = if (k == task) m.priority.coerceIn(lowest, maxOf(lowest, highest)) else m.priority,
                )
            }
            .filter { (k, m) -> m != meta(k) }
            .toMap()
    }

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
