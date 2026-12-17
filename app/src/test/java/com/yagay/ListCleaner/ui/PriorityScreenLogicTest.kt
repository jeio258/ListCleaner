package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.domain.PriorityCapability
import com.yagay.ListCleaner.domain.priorityCapability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PriorityScreenLogicTest {
    @Test fun supportedPriorityKindsOnlyKeepsEditableKinds() {
        val kinds = supportedPriorityKinds()
        assertTrue(kinds.isNotEmpty())
        assertEquals(kinds.size, kinds.toSet().size)
        assertTrue(kinds.all { it.priorityCapability() != PriorityCapability.UNSUPPORTED })
        assertTrue(IntentKind.SHARE in kinds)
        assertTrue(IntentKind.BROWSER in kinds)
        assertFalse(IntentKind.PHOTO_SOURCE in kinds)
        assertFalse(IntentKind.WALLPAPER in kinds)
    }

    @Test fun priorityMoveTargetMovesOneStepWithinBounds() {
        assertEquals(0, priorityMoveTarget(1, 3, -1))
        assertEquals(2, priorityMoveTarget(1, 3, 1))
    }

    @Test fun priorityMoveTargetRejectsTheEdges() {
        assertNull(priorityMoveTarget(0, 3, -1))
        assertNull(priorityMoveTarget(2, 3, 1))
    }

    @Test fun priorityMoveTargetRejectsEmptyOrOutOfRangeIndexes() {
        assertNull(priorityMoveTarget(0, 0, 1))
        assertNull(priorityMoveTarget(-1, 2, 1))
        assertNull(priorityMoveTarget(2, 2, -1))
    }
}
