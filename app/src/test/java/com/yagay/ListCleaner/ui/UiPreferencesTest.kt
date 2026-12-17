package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.domain.AppTypeFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Assert.assertTrue
import org.junit.Test

class UiPreferencesTest {
    @Test fun oldNavigationModesBothResolveToListFirst() {
        assertEquals(UiHomeLayout.CLASSIC_LIST, UiPreferences().homeLayout)
        assertEquals(UiHomeLayout.CLASSIC_LIST,
            UiPreferencesStore.upgradedListLayout(UiHomeLayout.CATEGORY_CARDS, false))
        assertEquals(UiHomeLayout.CLASSIC_LIST,
            UiPreferencesStore.upgradedListLayout(UiHomeLayout.CATEGORY_CARDS, true))
        assertEquals(UiHomeLayout.CLASSIC_LIST,
            UiPreferencesStore.upgradedListLayout(UiHomeLayout.CLASSIC_LIST, false))
    }

    @Test fun oldGroupedLayoutMigratesToSingleContinuousList() {
        val preferences = UiPreferences(listStyle = UiListStyle.GROUPED).normalized()
        assertEquals(UiListStyle.ORIGINAL, preferences.listStyle)
        assertEquals(UiListStyle.ORIGINAL, UiPreferences().normalized().listStyle)
    }

    @Test fun defaultAppTypeShowsAllWithoutFiltering() {
        assertEquals(UiFilter.ALL, UiPreferences().defaultFilter)
        assertEquals(AppTypeFilter.ALL, UiPreferences().defaultAppType)
        assertEquals("ALL", UiPreferencesStore.upgradedDefaultAppType("USER"))
        assertEquals("ALL", UiPreferencesStore.upgradedDefaultAppType("ALL"))
        // A user-selected System-only default is not silently changed.
        assertEquals("SYSTEM", UiPreferencesStore.upgradedDefaultAppType("SYSTEM"))
        assertEquals(null, UiPreferencesStore.upgradedDefaultAppType(null))
    }

    @Test fun entryCleanupAndPriorityShareOneAppTypePreferenceScope() {
        assertEquals("rules", UiPreferencesStore.appTypePreferencePage("rules"))
        assertEquals("rules", UiPreferencesStore.appTypePreferencePage("priority"))
        assertEquals("components", UiPreferencesStore.appTypePreferencePage("components"))
        assertEquals("lists_browser", UiPreferencesStore.appTypePreferencePage("lists_browser"))
    }

    @Test fun geometryIsBoundedBeforePersistence() {
        val preferences = UiPreferences(
            cardRadius = -4, buttonHeight = 4, appIconSize = 999,
            listRowHeight = 12, scanCacheMinutes = 1000, homeColumns = 100
        ).normalized()
        assertEquals(0, preferences.cardRadius)
        assertEquals(36, preferences.buttonHeight)
        assertEquals(56, preferences.appIconSize)
        assertEquals(48, preferences.listRowHeight)
        assertEquals(60, preferences.scanCacheMinutes)
        assertEquals(2, preferences.homeColumns)
    }

    @Test fun extendedDisplayAndRetrySettingsAreClamped() {
        val preferences = UiPreferences(
            fontScalePercent = 300,
            appTitleLines = -1,
            appSubtitleLines = 20,
            scanRetrySeconds = 500,
            layoutSpacingPercent = 10
        ).normalized()
        assertEquals(140, preferences.fontScalePercent)
        assertEquals(1, preferences.appTitleLines)
        assertEquals(3, preferences.appSubtitleLines)
        assertEquals(180, preferences.scanRetrySeconds)
        assertEquals(70, preferences.layoutSpacingPercent)
        assertEquals(150, UiPreferences(layoutSpacingPercent = 500).normalized().layoutSpacingPercent)
    }

    @Test fun configurableFailureCooldownDoesNotChangeManualScanSafety() {
        assertFalse(ComponentScanRefreshPolicy.shouldRefresh(
            nowElapsedMs = 35_000L,
            lastFullScanElapsedMs = -1L,
            lastAttemptElapsedMs = 20_000L,
            busy = false,
            retryAfterFailureMs = 20_000L
        ))
        assertTrue(ComponentScanRefreshPolicy.shouldRefresh(
            nowElapsedMs = 41_000L,
            lastFullScanElapsedMs = -1L,
            lastAttemptElapsedMs = 20_000L,
            busy = false,
            retryAfterFailureMs = 20_000L
        ))
    }

    @Test fun proactiveScanSettingsHaveSafeDefaultsAndBoundedCache() {
        val defaults = UiPreferences()
        assertEquals(UiProactiveScanMode.ON_SCAN, defaults.proactiveScanMode)
        assertTrue(defaults.proactiveDirectShare)
        assertFalse(defaults.proactiveShortcutItems)
        assertEquals(1, UiPreferences(proactiveCacheMinutes = -5).normalized().proactiveCacheMinutes)
        assertEquals(60, UiPreferences(proactiveCacheMinutes = 1000).normalized().proactiveCacheMinutes)
    }

    @Test fun newPreferencesDefaultToNonDestructiveAndPrivacyPreserving() {
        val value = UiPreferences()
        assertEquals(UiCandidateSource.ALL, value.candidateSource)
        assertTrue(value.showShortcutHistory)
        assertEquals(0, value.historyVisibilityDays)
        assertEquals(UiPreviewDefault.CURRENT, value.previewDefault)
        assertEquals(UiProbeDefaultScenario.SYSTEM, value.probeDefaultScenario)
        assertEquals(UiDiagnosticsLevel.SUMMARY, value.diagnosticsLevel)
        assertEquals(UiComponentRefresh.CHANGED_ONLY, value.componentRefresh)
        assertEquals(0, UiPreferences(historyVisibilityDays = -1).normalized().historyVisibilityDays)
        assertEquals(90, UiPreferences(historyVisibilityDays = 90).normalized().historyVisibilityDays)
        assertEquals(0, UiPreferences(historyVisibilityDays = 3).normalized().historyVisibilityDays)
    }

    @Test fun manualScanningDoesNotStartEvenWhenCacheMissing() {
        assertFalse(ComponentScanRefreshPolicy.shouldRefresh(
            nowElapsedMs = 100_000L, lastFullScanElapsedMs = -1L,
            lastAttemptElapsedMs = -1L, busy = false, scanMode = UiScanMode.MANUAL
        ))
    }

    @Test fun customFreshnessAndEveryEntryOnlyCooldownFailures() {
        assertFalse(ComponentScanRefreshPolicy.shouldRefresh(
            nowElapsedMs = 200_000L, lastFullScanElapsedMs = 170_000L,
            lastAttemptElapsedMs = 170_000L, busy = false,
            freshnessMs = 60_000L
        ))
        assertTrue(ComponentScanRefreshPolicy.shouldRefresh(
            nowElapsedMs = 220_000L, lastFullScanElapsedMs = 170_000L,
            lastAttemptElapsedMs = 170_000L, busy = false,
            scanMode = UiScanMode.EVERY_ENTRY
        ))
        assertTrue(ComponentScanRefreshPolicy.shouldRefresh(
            nowElapsedMs = 190_000L, lastFullScanElapsedMs = 170_000L,
            lastAttemptElapsedMs = 170_000L, busy = false,
            scanMode = UiScanMode.EVERY_ENTRY
        ))
        assertFalse(ComponentScanRefreshPolicy.shouldRefresh(
            nowElapsedMs = 190_000L, lastFullScanElapsedMs = -1L,
            lastAttemptElapsedMs = 170_000L, busy = false,
            scanMode = UiScanMode.EVERY_ENTRY
        ))
    }

    @Test fun customAccentAndRoleOverridesNormalizeToValidRolesAndHex() {
        val preferences = UiPreferences(
            customAccentHex = "2859AB",
            colorOverrides = mapOf(
                "buttonBackground" to "#123456",
                "dark_navigationText" to "#abcdef",
                "unknownRole" to "#123456",
                "dark_unknownRole" to "#123456",
                "buttonText" to "#12345",
                "buttonOutline" to "#GGGGGG",
            )
        ).normalized()
        assertEquals(UiColorOverrides.DEFAULT_ACCENT_HEX, preferences.customAccentHex)
        assertEquals(
            mapOf("buttonBackground" to "#123456", "dark_navigationText" to "#abcdef"),
            preferences.colorOverrides,
        )
        assertEquals("#2859AB", UiPreferences(customAccentHex = "#2859AB").normalized().customAccentHex)
        assertEquals("#0A1B2C", UiPreferences(customAccentHex = "#0A1B2C").normalized().customAccentHex)
    }

    @Test fun pinnedAppsAreFilteredDeduplicatedAndCappedInOrder() {
        val normalized = UiPreferences(
            pinnedApps = listOf(
                "com.example.b", " ", "", "com.example.b", "bad,package",
                "x".repeat(256), "com.example.a",
            )
        ).normalized().pinnedApps
        assertEquals(listOf("com.example.b", "com.example.a"), normalized)

        val capped = UiPreferences(
            pinnedApps = (1..250).map { "com.example.app$it" }
        ).normalized().pinnedApps
        assertEquals(200, capped.size)
        assertEquals("com.example.app1", capped.first())
        assertEquals("com.example.app200", capped.last())

        // Pinned apps travel through backups; the retired app_sort key still validates old archives.
        assertTrue("pinned_apps" in UiPreferencesStore.backupKeys)
        assertTrue("app_sort" in UiPreferencesStore.backupKeys)
        // The retired pinned-category keys still validate old archives after the page removal.
        assertTrue("pinned_entry_kinds" in UiPreferencesStore.backupKeys)
        assertTrue("pinned_root_kinds" in UiPreferencesStore.backupKeys)
        assertTrue("home_pinned_category_order" in UiPreferencesStore.backupKeys)
    }

    @Test fun backupEnvelopeDeclaresTheCustomAccentAndOverrideKeys() {
        // The whole-preferences backup must carry both colour settings, or restoring an
        // archive silently drops the custom accent and every per-role light/dark override.
        assertTrue(UiColorOverrides.CUSTOM_ACCENT_KEY in UiPreferencesStore.backupKeys)
        assertTrue(UiColorOverrides.OVERRIDES_KEY in UiPreferencesStore.backupKeys)
        assertEquals("custom_accent_hex", UiColorOverrides.CUSTOM_ACCENT_KEY)
        assertEquals("color_overrides", UiColorOverrides.OVERRIDES_KEY)
    }

    @Test fun everyRoleRoundTripsThroughTheSharedColourOverrideContract() {
        val overrides = UiColorRoles.keys.flatMap { role ->
            listOf(role to "#102030", "dark_$role" to "#405060")
        }.toMap()
        UiColorOverrides.requireValid(overrides)
        // Persisted, exported and re-imported values must survive unchanged.
        val restored = UiPreferences(colorOverrides = overrides).normalized().colorOverrides
        assertEquals(overrides, restored)
        assertEquals(UiColorRoles.keys.size * 2, restored.size)
        assertEquals("#405060", restored["dark_navigationText"])
    }

    @Test fun malformedColourEntriesAreRejectedOnImportAndFilteredOnLoad() {
        fun rejected(entries: Map<String, String>) = try {
            UiColorOverrides.requireValid(entries); false
        } catch (_: IllegalArgumentException) {
            true
        }
        assertTrue(rejected(mapOf("buttonText" to "#12345")))
        assertTrue(rejected(mapOf("buttonText" to "red")))
        assertTrue(rejected(mapOf("notARole" to "#123456")))
        assertTrue(rejected(mapOf("dark_notARole" to "#123456")))
        assertFalse(rejected(mapOf("dark_buttonText" to "#00FF7F")))
        assertFalse(rejected(emptyMap()))
        assertFalse(rejected(UiColorRoles.keys.associateWith { "#123456" }))

        // Loading an older or hand-edited file drops the bad entries instead of failing.
        val loaded = UiPreferences(
            colorOverrides = mapOf(
                "buttonText" to "#123456",
                "notARole" to "#123456",
                "buttonOutline" to "not-a-colour",
            )
        ).normalized()
        assertEquals(mapOf("buttonText" to "#123456"), loaded.colorOverrides)
    }

    @Test fun colourOverrideCapacityBoundStopsMalformedArchives() {
        val oversized = (0..UiColorOverrides.MAX_ENTRIES).associate { index ->
            "dark_buttonText$index" to "#123456"
        }
        try {
            UiColorOverrides.requireValid(oversized)
            fail("oversized colour override set must be rejected")
        } catch (_: IllegalArgumentException) {
            // expected
        }
        assertEquals(0, UiColorOverrides.normalized(oversized).size)
    }

    @Test fun legacySearchHistoryKeyStaysBackupCompatible() {
        // The search overlay is gone; an old snapshot carrying its history still validates.
        assertTrue("search_history" in UiPreferencesStore.backupKeys)
    }
}
