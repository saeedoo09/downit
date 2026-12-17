package com.mo3gza.downit.download

import com.mo3gza.downit.download.Task.DownloadState
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.Idle
import com.mo3gza.downit.download.Task.DownloadState.Paused
import com.mo3gza.downit.download.Task.DownloadState.ReadyWithInfo
import com.mo3gza.downit.download.Task.RestartableAction.Download
import com.mo3gza.downit.download.Task.RestartableAction.FetchInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QueueRulesTest {
    private fun st(state: DownloadState, priority: Int = 0, addedAt: Long = 0) =
        Task.State(state, null, Task.ViewState(), Task.Meta(addedAt = addedAt, priority = priority))

    @Test
    fun nextPicksHighestPriorityThenOldest() {
        val states =
            mapOf(
                "old-normal" to st(Idle, priority = 0, addedAt = 1),
                "new-high" to st(ReadyWithInfo, priority = 1, addedAt = 9),
                "old-high" to st(Idle, priority = 1, addedAt = 5),
                "low" to st(Idle, priority = -1, addedAt = 0),
            )
        assertEquals("old-high", QueueRules.next(states))
    }

    @Test
    fun nextSkipsWhatIsNotWaiting() {
        val states =
            mapOf(
                "paused" to st(Paused(Download), priority = 1),
                "error" to st(Error(action = Download), priority = 1),
                "done" to st(Completed(null), priority = 1),
                "canceled" to st(Canceled(FetchInfo), priority = 1),
            )
        assertNull(QueueRules.next(states))
        assertEquals("idle", QueueRules.next(states + ("idle" to st(Idle, priority = -1))))
    }

    @Test
    fun slotLimitIsClampedAndCountsOnlyActiveTasks() {
        val waiting = listOf(st(Idle), st(Paused(Download)), st(Error(action = FetchInfo)))
        assertTrue(QueueRules.hasFreeSlot(waiting, limit = 1))
        // A limit of 0 or less still lets one run; above 5 is capped.
        assertTrue(QueueRules.hasFreeSlot(emptyList(), limit = 0))
        assertTrue(QueueRules.hasFreeSlot(emptyList(), limit = 99))
    }

    @Test
    fun lateFailureNeverOverridesUserOrFinish() {
        assertFalse(QueueRules.acceptsFailure(Paused(Download)))
        assertFalse(QueueRules.acceptsFailure(Canceled(Download)))
        assertFalse(QueueRules.acceptsFailure(Completed("/x.mp4")))
        assertTrue(QueueRules.acceptsFailure(Idle))
        assertTrue(QueueRules.acceptsFailure(ReadyWithInfo))
    }

    @Test
    fun onlyHttp403And410AreExpiredLinks() {
        assertTrue(QueueRules.isExpiredLinkMessage("ERROR: unable to download: HTTP Error 403: Forbidden"))
        assertTrue(QueueRules.isExpiredLinkMessage("HTTP Error 410: Gone"))
        assertFalse(QueueRules.isExpiredLinkMessage("certificate has expired (_ssl.c:1006)"))
        assertFalse(QueueRules.isExpiredLinkMessage("HTTP Error 404: Not Found"))
        assertFalse(QueueRules.isExpiredLinkMessage(null))
    }

    @Test
    fun retryDelayDoublesUpToTheCap() {
        assertEquals(10_000, QueueRules.retryDelayMs(0, baseSeconds = 10, capSeconds = 300, jitter = 1.0))
        assertEquals(20_000, QueueRules.retryDelayMs(1, baseSeconds = 10, capSeconds = 300, jitter = 1.0))
        assertEquals(40_000, QueueRules.retryDelayMs(2, baseSeconds = 10, capSeconds = 300, jitter = 1.0))
        assertEquals(300_000, QueueRules.retryDelayMs(10, baseSeconds = 10, capSeconds = 300, jitter = 1.0))
        // A huge attempt count must not overflow the shift.
        assertEquals(300_000, QueueRules.retryDelayMs(1000, baseSeconds = 10, capSeconds = 300, jitter = 1.0))
        assertEquals(12_000, QueueRules.retryDelayMs(0, baseSeconds = 10, capSeconds = 300, jitter = 1.2))
    }

    @Test
    fun stoppingAWaitingTaskKeepsWhatItWouldRedo() {
        assertEquals(Paused(FetchInfo), QueueRules.stoppedFromWaiting(Idle, paused = true))
        assertEquals(Canceled(Download), QueueRules.stoppedFromWaiting(ReadyWithInfo, paused = false))
        assertEquals(Paused(Download), QueueRules.stoppedFromWaiting(Error(action = Download), paused = true))
        // Cancel a paused task: keeps its progress. Pause it again: nothing to do.
        assertEquals(Canceled(Download, 0.4f), QueueRules.stoppedFromWaiting(Paused(Download, 0.4f), paused = false))
        assertNull(QueueRules.stoppedFromWaiting(Paused(Download, 0.4f), paused = true))
        assertNull(QueueRules.stoppedFromWaiting(Completed(null), paused = true))
    }
}
