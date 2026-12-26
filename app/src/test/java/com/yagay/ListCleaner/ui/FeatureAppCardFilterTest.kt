package com.yagay.ListCleaner.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureAppCardFilterTest {
    private val tileCard = FeatureAppCardUi(
        packageName = "com.example.tools",
        appLabel = "系统工具",
        appIcon = null,
        primaryStat = "3 tiles",
        secondaryStat = "1 disabled",
        secondaryTone = V2AppStatTone.WARN,
        disabledCount = 1,
        locked = false,
    )
    private val textCard = FeatureAppCardUi(
        packageName = "com.example.reader",
        appLabel = "阅读",
        appIcon = null,
        primaryStat = "2 text entries",
        secondaryStat = "1 hidden",
        secondaryTone = V2AppStatTone.ACCENT,
        hiddenCount = 1,
        locked = true,
    )

    @Test fun tileFilterUsesDisabledCount() {
        assertTrue(featureCardMatches(UiFilter.ALL, tileCard, byDisabled = true))
        assertTrue(featureCardMatches(UiFilter.SHOW_SELECTED, tileCard, byDisabled = true))
        assertFalse(featureCardMatches(UiFilter.HIDE_SELECTED, tileCard, byDisabled = true))
        assertFalse(featureCardMatches(UiFilter.LOCKED, tileCard, byDisabled = true))
    }

    @Test fun textFilterUsesHiddenCount() {
        assertTrue(featureCardMatches(UiFilter.SHOW_SELECTED, textCard, byDisabled = false))
        assertFalse(featureCardMatches(UiFilter.HIDE_SELECTED, textCard, byDisabled = false))
        assertTrue(featureCardMatches(UiFilter.LOCKED, textCard, byDisabled = false))
        assertFalse(featureCardMatches(UiFilter.LOCKED, tileCard, byDisabled = true))
    }
}
