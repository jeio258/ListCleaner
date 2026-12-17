package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.data.SpaceBackupInspection
import com.yagay.ListCleaner.data.SpaceBackupPreview
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A legacy single-space archive always exposes one synthetic source (user 0), whatever its
 * version. Multi-space archives must never be pre-mapped: every target is an explicit choice.
 */
class SpaceBackupImportMappingTest {
    private fun inspection(version: Int, legacy: Boolean, sourceUserIds: List<Int>) =
        SpaceBackupInspection(
            version = version,
            spaces = sourceUserIds.map { id ->
                SpaceBackupPreview(id, "User $id", rules = 1, rootDisabledRecords = 0)
            },
            legacySingleSpace = legacy,
        )

    @Test fun legacyArchivesOfEverySupportedVersionMapTheirSingleSourceToTheSelectedSpace() {
        for (version in 1..14) {
            assertEquals(
                "version $version",
                mapOf(0 to 10),
                defaultSpaceImportMapping(inspection(version, legacy = true, sourceUserIds = listOf(0)), 10),
            )
        }
    }

    @Test fun olderLegacyArchivesWithoutTheShapeFlagStillMap() {
        assertEquals(
            mapOf(0 to 7),
            defaultSpaceImportMapping(inspection(11, legacy = false, sourceUserIds = listOf(0)), 7),
        )
        assertEquals(
            mapOf(0 to 7),
            defaultSpaceImportMapping(inspection(12, legacy = false, sourceUserIds = listOf(0)), 7),
        )
    }

    @Test fun version13And14MultiSpaceArchivesAreNeverPreMapped() {
        val multi = inspection(
            13, legacy = false, sourceUserIds = listOf(0, 10, 11),
        )
        assertTrue(defaultSpaceImportMapping(multi, 10).isEmpty())
    }

    @Test fun legacyArchiveWithoutTheSyntheticSourceIsNotPreMapped() {
        assertTrue(
            defaultSpaceImportMapping(
                inspection(13, legacy = true, sourceUserIds = listOf(5)), 5,
            ).isEmpty()
        )
    }

    @Test fun defaultMappingAlwaysTargetsTheCurrentlySelectedSpace() {
        val legacy = inspection(14, legacy = true, sourceUserIds = listOf(0))
        assertEquals(mapOf(0 to 0), defaultSpaceImportMapping(legacy, 0))
        assertEquals(mapOf(0 to 99), defaultSpaceImportMapping(legacy, 99))
    }
}
