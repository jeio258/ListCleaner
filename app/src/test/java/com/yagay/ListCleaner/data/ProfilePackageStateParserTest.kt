package com.yagay.ListCleaner.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Batched `dumpsys package` parsing used by cross-user component scans. */
class ProfilePackageStateParserTest {
    /** One package with a wanted-user block followed by a different user's block. */
    private fun dumpsys(
        userId: Int,
        appState: Int,
        enabled: List<String> = emptyList(),
        disabled: List<String> = emptyList(),
        installed: Boolean = true,
    ): String = buildString {
        appendLine("  Packages:")
        appendLine("    Package [com.example.tiles] (abc):")
        appendLine("      userId=$userId")
        appendLine("      User $userId: ")
        appendLine("        installed=$installed")
        appendLine("        enabled=$appState")
        appendLine("        enabledComponents:")
        enabled.forEach { appendLine("          $it") }
        appendLine("        disabledComponents:")
        disabled.forEach { appendLine("          $it") }
        appendLine("      User ${userId + 5}: ")
        appendLine("        installed=true")
        appendLine("        enabled=0")
        appendLine("        enabledComponents:")
        appendLine("          com.other/Other")
    }

    @Test fun parsesOnlyTheWantedUserBlock() {
        val state = requireNotNull(ProfilePackageStateParser.parse(
            dumpsys(
                userId = 10,
                appState = 3,
                enabled = listOf("com.example.tiles/com.example.tiles.On"),
                disabled = listOf("com.example.tiles/.Off"),
            ),
            userId = 10,
        ))
        assertEquals(3, state.appState)
        assertEquals(setOf("com.example.tiles/com.example.tiles.On"), state.enabled)
        assertEquals(setOf("com.example.tiles/.Off"), state.disabled)
        // The neighbouring user's block is excluded, so its entries never leak in.
        assertTrue((state.enabled + state.disabled).none { it.startsWith("com.other/") })
    }

    @Test fun missingUserBlockIsUnknownRatherThanDefault() {
        assertNull(ProfilePackageStateParser.parse(dumpsys(userId = 10, appState = 0), userId = 11))
        // The neighbouring block exists but is a different user; it must not answer for 20.
        assertNull(ProfilePackageStateParser.parse(dumpsys(userId = 10, appState = 0), userId = 20))
    }

    @Test fun uninstalledOrUnreadablePackageIsRejected() {
        assertNull(ProfilePackageStateParser.parse(
            dumpsys(userId = 10, appState = 0, installed = false), userId = 10))
        assertNull(ProfilePackageStateParser.parse("Package [com.example]:", userId = 10))
    }

    @Test fun componentEntriesOutsideAnIndentedBlockAreIgnored() {
        val output = dumpsys(userId = 10, appState = 0)
            .replace("        enabled=0\n", "        enabled=0\ncom.example.tiles/.Unindented\n")
        val state = requireNotNull(ProfilePackageStateParser.parse(output, userId = 10))
        assertTrue(state.enabled.isEmpty())
        assertTrue(state.disabled.isEmpty())
    }

    @Test fun batchedSectionsSplitByMarkers() {
        val (start0, end0) = ProfilePackageStateParser.markers(0)
        val (start1, _) = ProfilePackageStateParser.markers(1)
        val output = buildString {
            appendLine(start0)
            appendLine(dumpsys(userId = 10, appState = 1))
            appendLine(end0)
            // A truncated batch drops the trailing markers of the second package.
            appendLine(start1)
            appendLine(dumpsys(userId = 10, appState = 2))
        }
        val sections = ProfilePackageStateParser.splitBatch(output, 2)
        assertEquals(1, requireNotNull(
            ProfilePackageStateParser.parse(requireNotNull(sections[0]), userId = 10)).appState)
        // A missing marker must fall back to a single-package read instead of "no override".
        assertNull(sections[1])
        assertTrue(ProfilePackageStateParser.splitBatch(output, 4).drop(1).all { it == null })
    }
}
