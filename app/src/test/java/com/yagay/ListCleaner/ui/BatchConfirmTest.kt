package com.yagay.ListCleaner.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BatchConfirmTest {
    private fun target(
        key: String,
        available: Boolean = true,
        locked: Boolean = false,
        system: Boolean = false,
        packageName: String = "com.example.app",
        stagedDisabled: Boolean = false,
    ) = BatchTarget(
        key = key,
        available = available,
        locked = locked,
        systemApp = system,
        packageName = packageName,
        stagedDisabled = stagedDisabled,
    )

    @Test fun onlyAvailableUnlockedRowsThatChangeAreEligible() {
        val plan = planBatch(
            action = true,
            targets = listOf(
                target("a"),
                target("b", stagedDisabled = true),
                target("c", locked = true),
                target("d", available = false),
            ),
        )
        assertEquals(listOf("a"), plan.eligibleKeys)
        assertEquals(1, plan.ui.count)
        assertEquals(3, plan.ui.skipped)
        assertTrue(plan.ui.action)
        assertEquals(0, plan.ui.systemAppCount)
    }

    @Test fun disableCountsDistinctSystemAppsOnlyWhenStagingDisable() {
        val targets = listOf(
            target("a", system = true, packageName = "com.sys.one"),
            target("b", system = true, packageName = "com.sys.one"),
            target("c", system = true, packageName = "com.sys.two"),
            target("d", system = false, packageName = "com.user"),
        )
        assertEquals(2, planBatch(action = true, targets = targets).ui.systemAppCount)
        assertEquals(0, planBatch(action = false, targets = targets).ui.systemAppCount)
    }

    @Test fun deselectOnlyTargetsCurrentlyStagedRows() {
        val plan = planBatch(
            action = false,
            targets = listOf(
                target("a", stagedDisabled = true),
                target("b", stagedDisabled = false),
            ),
        )
        assertEquals(listOf("a"), plan.eligibleKeys)
        assertEquals(1, plan.ui.count)
        assertEquals(1, plan.ui.skipped)
        assertFalse(plan.ui.action)
    }

    @Test fun allEligibleSelectedRequiresAtLeastOneRow() {
        assertFalse(allEligibleSelected(eligibleCount = 0, selectedCount = 0))
        assertFalse(allEligibleSelected(eligibleCount = 2, selectedCount = 1))
        assertTrue(allEligibleSelected(eligibleCount = 2, selectedCount = 2))
    }
}
