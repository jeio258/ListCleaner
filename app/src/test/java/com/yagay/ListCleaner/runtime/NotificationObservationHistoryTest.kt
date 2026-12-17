package com.yagay.ListCleaner.runtime

import org.junit.Assert.*
import org.junit.Test

/**
 * Pure in-memory contract of the observation history: bounded size, stable
 * identity per user/package/channel/category, and change reporting that drives
 * the debounced persistence writer.
 */
class NotificationObservationHistoryTest {
    private fun row(
        pkg: String = "com.example.chat",
        channel: String = "messages",
        user: Int = 0,
        protected: Boolean = false,
        category: String? = null,
        key: String = "$pkg|$channel",
    ) = ActiveNotificationRow(key, pkg, channel, user, protected, category)

    @Test fun recordsDistinctObservations() {
        val history = NotificationObservationHistory(limit = 4)
        assertTrue(history.record(listOf(row(), row(channel = "calls"))))
        assertEquals(listOf("messages", "calls"), history.snapshot().map { it.channelId })
    }

    @Test fun identicalObservationDoesNotCountAsChange() {
        val history = NotificationObservationHistory(limit = 4)
        history.record(listOf(row()))
        assertFalse(history.record(listOf(row())))
    }

    @Test fun updatedObservationCountsAsChange() {
        val history = NotificationObservationHistory(limit = 4)
        history.record(listOf(row()))
        assertTrue(history.record(listOf(row(protected = true))))
        assertTrue(history.snapshot().single().protected)
    }

    @Test fun historyIsBoundedAndDropsOldestFirst() {
        val history = NotificationObservationHistory(limit = 2)
        history.record(listOf(row(channel = "a")))
        history.record(listOf(row(channel = "b")))
        assertTrue(history.record(listOf(row(channel = "c"))))
        assertEquals(listOf("b", "c"), history.snapshot().map { it.channelId })
    }

    @Test fun restoreNeverOverwritesLiveObservation() {
        val history = NotificationObservationHistory(limit = 4)
        history.record(listOf(row(protected = true)))
        history.restore(listOf(row(protected = false), row(channel = "calls")))
        val restored = history.snapshot()
        assertEquals(listOf("messages", "calls"), restored.map { it.channelId })
        assertTrue(restored.first().protected)
    }

    @Test fun restoreKeepsHistoryBounded() {
        val history = NotificationObservationHistory(limit = 2)
        history.restore(listOf(row(channel = "a"), row(channel = "b"), row(channel = "c")))
        assertEquals(listOf("b", "c"), history.snapshot().map { it.channelId })
    }

    @Test fun identityIgnoresUnstablePostedKeys() {
        val history = NotificationObservationHistory(limit = 4)
        history.record(listOf(row(key = "0|com.example.chat|1|messages|null|10001")))
        assertFalse(history.record(listOf(row(key = "0|com.example.chat|2|messages|null|10002"))))
        assertEquals(1, history.snapshot().size)
    }

    @Test fun identitySeparatesUsersAndCategories() {
        val history = NotificationObservationHistory(limit = 8)
        history.record(listOf(row(), row(user = 10), row(category = "msg")))
        assertEquals(3, history.snapshot().size)
    }
}
