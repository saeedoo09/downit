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

    private fun queue(vararg tasks: Pair<String, Task.State>) = linkedMapOf(*tasks)

    private fun Map<String, Task.State>.moved(task: String, before: String?): Map<String, Task.State> {
        val metas = QueueRules.move(this, task, before)
        return mapValues { (k, st) -> metas[k]?.let { st.copy(meta = it) } ?: st }
    }

    private val five =
        queue(
            "running" to st(Task.DownloadState.Running(taskId = "r"), addedAt = 100),
            "a" to st(Idle, addedAt = 101),
            "b" to st(ReadyWithInfo, addedAt = 102),
            "c" to st(Idle, addedAt = 103),
            "d" to st(Idle, addedAt = 104),
        )

    @Test
    fun moveChangesOnlyWhereTheTaskSits() {
        assertEquals(listOf("a", "b", "c", "d"), QueueRules.waitingOrder(five))
        assertEquals(listOf("c", "a", "b", "d"), QueueRules.waitingOrder(five.moved("c", "a")))
        assertEquals(listOf("b", "c", "a", "d"), QueueRules.waitingOrder(five.moved("a", "d")))
        assertEquals(listOf("a", "c", "d", "b"), QueueRules.waitingOrder(five.moved("b", null)))
        // The one before it already: nothing changes.
        assertEquals(listOf("a", "b", "c", "d"), QueueRules.waitingOrder(five.moved("a", "b")))
        assertTrue(QueueRules.move(five, "a", "a").isEmpty())
        // Not waiting any more: left alone.
        assertTrue(QueueRules.move(five, "running", "a").isEmpty())
    }

    @Test
    fun moveBeforeATaskThatJustStartedGoesFirst() {
        assertEquals(listOf("d", "a", "b", "c"), QueueRules.waitingOrder(five.moved("d", "running")))
    }

    @Test
    fun aLaterDownloadStillGoesLastAfterMoves() {
        var q: Map<String, Task.State> = five
        repeat(50) { q = q.moved("d", "a").moved("a", null) }
        q = q + ("new" to st(Idle, addedAt = 105))
        assertEquals("new", QueueRules.waitingOrder(q).last())
    }

    @Test
    fun moveAcrossPrioritiesTakesTheNeighboursPriority() {
        val q =
            queue(
                "high" to st(Idle, priority = 1, addedAt = 5),
                "normal" to st(Idle, priority = 0, addedAt = 3),
                "low" to st(Idle, priority = -1, addedAt = 1),
            )
        val first = q.moved("low", "high")
        assertEquals(listOf("low", "high", "normal"), QueueRules.waitingOrder(first))
        assertEquals(1, first.getValue("low").meta.priority)
        val last = q.moved("high", null)
        assertEquals(listOf("normal", "low", "high"), QueueRules.waitingOrder(last))
        // Its neighbours keep theirs.
        assertEquals(0, last.getValue("normal").meta.priority)
        val middle = q.moved("low", "normal")
        assertEquals(listOf("high", "low", "normal"), QueueRules.waitingOrder(middle))
    }

    @Test
    fun theOrderSurvivesSavingTheQueue() {
        val moved = five.moved("c", "a").getValue("c").meta
        val json = kotlinx.serialization.json.Json
        val back = json.decodeFromString(Task.Meta.serializer(), json.encodeToString(Task.Meta.serializer(), moved))
        assertEquals(moved.orderKey, back.orderKey)
        // A queue saved by an older version has no place: its age decides.
        assertEquals(7, json.decodeFromString(Task.Meta.serializer(), """{"addedAt":7}""").orderKey)
    }

    @Test
    fun draggingPassesARowAtHalfItsHeight() {
        val ids = listOf("a", "b", "c")
        val step = { id: String -> if (id == "b") 200f else 100f }
        fun drag(id: String, by: Float) = com.mo3gza.downit.ui.component.dragStep(ids, id, by, step)
        assertEquals(ids, drag("a", 99f).ids)
        assertEquals(listOf("b", "a", "c"), drag("a", 101f).ids)
        assertEquals(-99f, drag("a", 101f).offset)
        assertEquals(listOf("b", "c", "a"), drag("a", 280f).ids)
        assertEquals(listOf("c", "a", "b"), drag("c", -290f).ids)
        // Past the edge: stays at the edge.
        assertEquals(ids, drag("a", -500f).ids)
    }
}
