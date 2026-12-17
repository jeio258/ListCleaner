package com.yagay.ListCleaner.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ScopeTargetStatusTest {
    private val requiredHookVersion = 72L
    private val installedVersion = 72L

    private fun status(
        state: String,
        loadedVersion: Long = installedVersion
    ) = targetRuntimeStatus(state, loadedVersion, requiredHookVersion, installedVersion)

    @Test
    fun staleWithinCompatibleRangeIsUsable() {
        assertEquals(TargetRuntimeStatus.COMPATIBLE, status("STALE", 72L))
    }

    @Test
    fun staleBelowHookGenerationNeedsReload() {
        assertEquals(TargetRuntimeStatus.OUTDATED, status("STALE", 70L))
    }

    @Test
    fun staleAboveInstalledVersionNeedsReload() {
        assertEquals(TargetRuntimeStatus.OUTDATED, status("STALE", 73L))
    }

    @Test
    fun upToDateWithinCompatibleRangeIsUsable() {
        assertEquals(TargetRuntimeStatus.COMPATIBLE, status("UP_TO_DATE", 72L))
    }

    @Test
    fun upToDateOutsideCompatibleRangeNeedsReload() {
        assertEquals(TargetRuntimeStatus.OUTDATED, status("UP_TO_DATE", 70L))
    }

    @Test
    fun reloadingKeepsItsOwnState() {
        assertEquals(TargetRuntimeStatus.RELOADING, status("RELOADING", 0L))
    }

    @Test
    fun failedKeepsItsOwnState() {
        assertEquals(TargetRuntimeStatus.FAILED, status("FAILED", 0L))
    }

    @Test
    fun unknownStateIsNotReportedAsCompatible() {
        assertEquals(TargetRuntimeStatus.UNKNOWN, status("", 72L))
        assertEquals(TargetRuntimeStatus.UNKNOWN, status("SOMETHING_NEW", 72L))
    }

    @Test
    fun emptyVersionIsNotReportedAsCompatible() {
        assertEquals(TargetRuntimeStatus.OUTDATED, status("UP_TO_DATE", 0L))
        assertEquals(TargetRuntimeStatus.OUTDATED, status("STALE", 0L))
    }
}
