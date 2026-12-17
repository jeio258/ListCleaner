package com.yagay.ListCleaner.domain

import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class SystemUiConfigTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test fun defaultStateHidesNothing() {
        val config = SystemUiConfig().validated()
        assertTrue(config.hiddenNotificationApps.isEmpty())
        assertTrue(config.notificationFilterEnabled)
        assertTrue(config.hiddenNotificationChannels.isEmpty())
        assertTrue(config.hiddenNotificationCategories.isEmpty())
        assertTrue(config.tileLabels.isEmpty())
        assertTrue(config.tileOrder.isEmpty())
    }

    @Test fun notificationFilterSwitchRoundTrips() {
        val saved = SystemUiConfig().withNotificationApps(setOf("com.example.one"))
            .withNotificationFilterEnabled(false)
        val restored = json.decodeFromString(SystemUiConfig.serializer(),
            json.encodeToString(SystemUiConfig.serializer(), saved)).validated()
        assertEquals(setOf("com.example.one"), restored.hiddenNotificationApps)
        assertFalse(restored.notificationFilterEnabled)
        assertTrue(restored.withNotificationFilterEnabled(true).notificationFilterEnabled)
    }

    @Test fun hiddenAppsAndChannelsStayIndependent() {
        val pkg = "com.example.chat"
        val channel = "messages"
        val initial = SystemUiConfig().withChannelHidden(pkg, channel, true)
        val wholeApp = initial.withNotificationApps(setOf(pkg))
        assertTrue(pkg in wholeApp.hiddenNotificationApps)
        assertTrue(wholeApp.isChannelHidden(pkg, channel))
        val restoredApp = wholeApp.withNotificationApps(emptySet())
        assertFalse(pkg in restoredApp.hiddenNotificationApps)
        assertTrue("The channel rule must survive toggling whole-app hiding",
            restoredApp.isChannelHidden(pkg, channel))
        assertFalse(restoredApp.isChannelHidden(pkg, "calls"))
    }

    @Test fun categoryRulesSurviveCombinedNotificationChangesAndRoundTrip() {
        val pkg = "com.example.chat"
        val initial = SystemUiConfig().withNotificationCategoryHidden("promo", true)
            .withChannelHidden(pkg, "messages", true)
        val merged = initial.withNotificationApps(setOf(pkg))
        val decoded = json.decodeFromString(SystemUiConfig.serializer(),
            json.encodeToString(SystemUiConfig.serializer(), merged)).validated()
        assertEquals(setOf("promo"), decoded.hiddenNotificationCategories)
        assertEquals(setOf(pkg), decoded.hiddenNotificationApps)
        assertTrue(decoded.isChannelHidden(pkg, "messages"))
        val removedLegacy = decoded.copy(hiddenNotificationCategories = emptySet()).validated()
        assertTrue(removedLegacy.hiddenNotificationCategories.isEmpty())
        assertEquals(setOf(pkg), removedLegacy.hiddenNotificationApps)
        assertTrue(removedLegacy.isChannelHidden(pkg, "messages"))
    }

    @Test fun lockedChannelsIgnoreHiddenEdits() {
        val pkg = "com.example.chat"
        val locked = SystemUiConfig()
            .withChannelLocked(pkg, "messages", true)
        assertTrue(locked.isChannelLocked(pkg, "messages"))
        assertFalse(locked.withChannelHidden(pkg, "messages", true)
            .isChannelHidden(pkg, "messages"))
        assertFalse(locked.withChannelLocked(pkg, "messages", false)
            .isChannelLocked(pkg, "messages"))
    }

    @Test fun invalidNotificationAppsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            SystemUiConfig().withNotificationApps(setOf("bad package name"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            SystemUiConfig().withChannelHidden("bad package name", "id", true)
        }
        assertThrows(IllegalArgumentException::class.java) {
            SystemUiConfig().withChannelHidden("com.example.ok", "", true)
        }
    }

    @Test fun tileOrderRoundTripsAndRejectsInvalidComponents() {
        val a = "com.example.tiles/com.example.tiles.One"
        val b = "com.example.tiles/com.example.tiles.Two"
        val policy = SystemUiConfig().withTileOrder(listOf(b, a))
        assertEquals(listOf(b, a), policy.tileOrder)
        val decoded = json.decodeFromString(SystemUiConfig.serializer(),
            json.encodeToString(SystemUiConfig.serializer(), policy))
        assertEquals(listOf(b, a), decoded.validated().tileOrder)
        assertTrue(decoded.withTileOrder(emptyList()).tileOrder.isEmpty())
        assertThrows(IllegalArgumentException::class.java) {
            SystemUiConfig().withTileOrder(listOf("invalid"))
        }
    }

    @Test fun tileLabelsArePerComponentAndCanRestoreOriginal() {
        val one = "com.example.tiles/com.example.tiles.FirstTile"
        val two = "com.example.tiles/com.example.tiles.SecondTile"
        val policy = SystemUiConfig()
            .withTileLabel(one, "Office VPN")
            .withTileLabel(two, "Workspace")
        assertEquals("Office VPN", policy.tileLabels[one])
        assertEquals("Workspace", policy.tileLabels[two])
        val roundTrip = json.decodeFromString(SystemUiConfig.serializer(),
            json.encodeToString(SystemUiConfig.serializer(), policy)).validated()
        assertEquals(policy, roundTrip)
        val restored = roundTrip.withTileLabel(one, null)
        assertFalse(one in restored.tileLabels)
        assertEquals("Workspace", restored.tileLabels[two])
    }

    @Test fun tileLabelsRejectInvalidComponentsAndControlCharacters() {
        assertThrows(IllegalArgumentException::class.java) {
            SystemUiConfig().withTileLabel("not-a-component", "Test")
        }
        assertThrows(IllegalArgumentException::class.java) {
            SystemUiConfig().withTileLabel(
                "com.example.tiles/com.example.tiles.One", "Hello\nworld")
        }
    }

    @Test fun tileRulesStaySeparateAcrossAndroidProfiles() {
        val tile = "com.example.tiles/com.example.tiles.VpnTile"
        val personal = SystemUiConfig().withTileLabel(tile, "Personal VPN")
        val work = SystemUiConfig().withTileLabel(tile, "Work VPN")
        val config = ModuleConfig(
            rules = emptySet(), mode = DisplayMode.HIDE_SELECTED,
            priorities = PriorityConfig(), diagnostic = false,
            systemUi = personal,
            userSpaces = mapOf(10 to UserSpaceRules(systemUi = work))
        ).validated()
        val decoded = json.decodeFromString(ModuleConfig.serializer(),
            json.encodeToString(ModuleConfig.serializer(), config)).validated()
        assertEquals("Personal VPN", decoded.systemUi.tileLabels[tile])
        assertEquals("Work VPN", decoded.userSpaces.getValue(10).systemUi.tileLabels[tile])
    }

    @Test fun tileOrderStaysSeparateAcrossAndroidProfiles() {
        val component = "com.example.tiles/com.example.tiles.One"
        val work = SystemUiConfig().withTileOrder(listOf(component))
        val stored = ModuleConfig(
            rules = emptySet(), mode = DisplayMode.HIDE_SELECTED,
            priorities = PriorityConfig(), diagnostic = false,
            userSpaces = mapOf(10 to UserSpaceRules(systemUi = work))
        ).validated()
        val decoded = json.decodeFromString(ModuleConfig.serializer(),
            json.encodeToString(ModuleConfig.serializer(), stored))
        assertTrue(decoded.systemUi.tileOrder.isEmpty())
        assertEquals(listOf(component), decoded.userSpaces.getValue(10).systemUi.tileOrder)
    }

    @Test fun oldConfigurationWithoutSystemUiRulesStillLoadsSafely() {
        val old = """{"rules":[],"mode":"HIDE_SELECTED","priorities":{},"diagnostic":false}"""
        val config = json.decodeFromString(ModuleConfig.serializer(), old).validated()
        assertTrue(config.systemUi.hiddenNotificationApps.isEmpty())
        assertTrue(config.userSpaces.isEmpty())
    }

    @Test fun legacySurfaceFieldsAreIgnoredWithoutLosingNotificationRules() {
        val legacy = """
            {"rules":[],"mode":"HIDE_SELECTED","priorities":{},"diagnostic":false,
             "surfaceFilters":{"packages":{"NOTIFICATION_SHADE":["com.example.legacy"]},
                "hiddenNotificationChannels":["com.example.keep|messages"],
                "tileOrder":["com.example.tiles/com.example.tiles.One"]}}
        """.trimIndent()
        val config = json.decodeFromString(ModuleConfig.serializer(), legacy).validated()
        assertTrue(config.systemUi.hiddenNotificationChannels.contains("com.example.keep|messages"))
        assertEquals(listOf("com.example.tiles/com.example.tiles.One"), config.systemUi.tileOrder)
        // The retired surface hide data is dropped, not interpreted as a notification rule.
        assertTrue(config.systemUi.hiddenNotificationApps.isEmpty())
    }
}
