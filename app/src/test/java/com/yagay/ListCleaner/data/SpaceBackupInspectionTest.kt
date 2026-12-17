package com.yagay.ListCleaner.data

import com.yagay.ListCleaner.domain.MultiSpaceBackup
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The import dialog distinguishes a legacy single-space archive from a multi-space backup. */
class SpaceBackupInspectionTest {
    private fun legacy(content: String): Boolean =
        isLegacySingleSpaceArchive(Json.parseToJsonElement(content).jsonObject)

    @Test
    fun multiSpaceBackupIsNotLegacy() {
        val content = """{"version":${MultiSpaceBackup.VERSION},"format":"${MultiSpaceBackup.FORMAT}","spaces":[]}"""
        assertFalse(legacy(content))
    }

    @Test
    fun legacyRuleBackupWithoutFormatIsSingleSpace() {
        assertTrue(legacy("""{"version":14,"rules":[],"blacklist":false}"""))
        assertTrue(legacy("""{"version":1,"rules":[]}"""))
    }

    @Test
    fun missingVersionStillCountsAsLegacySingleSpace() {
        assertTrue(legacy("""{"rules":[]}"""))
    }

    @Test
    fun unknownOrNonStringFormatIsTreatedAsLegacy() {
        assertTrue(legacy("""{"version":13,"format":"other-archive","spaces":[]}"""))
        assertTrue(legacy("""{"version":13,"format":42,"spaces":[]}"""))
    }
}
