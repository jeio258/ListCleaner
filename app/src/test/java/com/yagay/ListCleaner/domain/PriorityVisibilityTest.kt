package com.yagay.ListCleaner.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PriorityVisibilityTest {
    private fun item(kind: IntentKind, pkg: String = "app", cls: String = "Activity") =
        ComponentCandidate(ComponentRule(kind, pkg, cls), pkg, cls)

    @Test fun savedPriorityOrderIsPreservedWhenSurvivingItemsMove() {
        val saved = listOf("com.example.a", "com.example.b")
        assertEquals(saved, moveVisiblePriority(saved, listOf("com.example.b"), "com.example.b", -1))
    }

    @Test fun visibleMovementSkipsHiddenSavedEntriesWithoutDeletingThem() {
        val saved = listOf("a", "hidden", "b", "missing", "c")
        val visible = listOf("a", "b", "c")
        assertEquals(listOf("b", "hidden", "a", "missing", "c"), moveVisiblePriority(saved, visible, "b", -1))
        assertEquals(saved, moveVisiblePriority(saved, visible, "a", -1))
        assertEquals(saved, moveVisiblePriority(saved, visible, "c", 1))
        assertEquals(saved, moveVisiblePriority(saved, visible, "hidden", 1))
        assertEquals(saved, moveVisiblePriority(saved, visible, "absent", 1))
        assertEquals(saved, moveVisiblePriority(saved, visible, "b", 2))
    }

    @Test fun dragInsertsAtDistantPositionWithoutChangingHiddenSlots() {
        val saved = listOf("a", "hidden", "b", "c", "missing", "d")
        val visible = listOf("a", "b", "c", "d")
        assertEquals(listOf("b", "hidden", "c", "d", "missing", "a"),
            moveVisiblePriorityTo(saved, visible, "a", "d"))
        assertEquals(listOf("d", "hidden", "a", "b", "missing", "c"),
            moveVisiblePriorityTo(saved, visible, "d", "a"))
        assertEquals(listOf("a", "hidden", "c", "b", "missing", "d"),
            moveVisiblePriorityTo(saved, visible, "b", "c"))
        assertEquals(listOf("d", "hidden", "b", "c", "missing", "a"),
            moveVisiblePriorityTo(saved, listOf("a", "d"), "d", "a"))
        assertEquals(saved, moveVisiblePriorityTo(saved, visible, "a", "a"))
        assertEquals(saved, moveVisiblePriorityTo(saved, visible, "hidden", "a"))
        assertEquals(saved, moveVisiblePriorityTo(saved, visible, "a", "unselected"))
        assertEquals(saved, moveVisiblePriorityTo(saved, emptyList(), "a", "b"))
    }
}
