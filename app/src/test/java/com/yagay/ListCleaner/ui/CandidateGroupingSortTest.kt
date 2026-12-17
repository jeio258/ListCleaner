package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.domain.ComponentCandidate
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.IntentKind
import org.junit.Assert.assertEquals
import org.junit.Test

/** Guards the fixed app ordering: pinned order first, then display name A to Z. */
class CandidateGroupingSortTest {
    private fun entry(pkg: String, name: String, suffix: String): ComponentCandidate =
        ComponentCandidate(
            rule = ComponentRule(IntentKind.SHARE, pkg, "$pkg.$suffix"),
            appLabel = name,
            activityLabel = suffix,
        )

    @Test fun pinnedAppsComeFirstInPinnedOrderThenUnpinnedByName() {
        val groups = baseAppGroups(
            listOf(
                entry("com.example.alpha", "Alpha", "Share"),
                entry("com.example.beta", "Beta", "Share"),
                entry("com.example.gamma", "Gamma", "Share"),
                entry("com.example.delta", "delta", "Share"),
            )
        )

        val ordered = orderAppsByPinThenName(
            groups,
            listOf("com.example.gamma", "com.example.alpha"),
            { it.packageName },
            { it.appLabel },
        )
        assertEquals(
            listOf(
                "com.example.gamma",
                "com.example.alpha",
                "com.example.beta",
                "com.example.delta",
            ),
            ordered.map { it.packageName },
        )
        assertEquals(
            listOf("com.example.alpha", "com.example.beta", "com.example.delta", "com.example.gamma"),
            orderAppsByPinThenName(groups, emptyList(), { it.packageName }, { it.appLabel })
                .map { it.packageName },
        )
    }

    @Test fun equalDisplayNamesTieBreakByPackageName() {
        val groups = baseAppGroups(
            listOf(
                entry("com.example.zeta", "Zeta", "Share"),
                entry("com.example.alpha", "Zeta", "Share"),
            )
        )
        assertEquals(
            listOf("com.example.alpha", "com.example.zeta"),
            orderAppsByPinThenName(groups, emptyList(), { it.packageName }, { it.appLabel })
                .map { it.packageName },
        )
    }

    @Test fun selectionAndRuleCountDoNotChangeOrder() {
        val full = entry("com.example.zulu", "Zulu", "Single")
        val partialA = entry("com.example.beta", "Beta", "First")
        val partialB = entry("com.example.beta", "Beta", "Second")
        val none = entry("com.example.alpha", "Alpha", "Single")
        val base = baseAppGroups(listOf(none, partialB, full, partialA))
        val preferences = UiPreferences()

        val withoutSelection = filterAppGroups(
            base, emptySet(), IntentKind.SHARE, "", UiFilter.ALL, preferences,
        )
        val allSelected = filterAppGroups(
            base, setOf(full.rule, partialA.rule, partialB.rule, none.rule),
            IntentKind.SHARE, "", UiFilter.ALL, preferences,
        )
        val partialSelected = filterAppGroups(
            base, setOf(full.rule, partialA.rule),
            IntentKind.SHARE, "", UiFilter.ALL, preferences,
        )
        val expected = listOf("com.example.alpha", "com.example.beta", "com.example.zulu")
        assertEquals(expected, withoutSelection.map { it.packageName })
        assertEquals(expected, allSelected.map { it.packageName })
        assertEquals(expected, partialSelected.map { it.packageName })
        assertEquals(listOf(1, 2, 1), withoutSelection.map { it.components.size })
    }

    @Test fun filterAppGroupsRespectsPinnedOrderAndFilter() {
        val alphaA = entry("com.example.alpha", "Alpha", "First")
        val alphaB = entry("com.example.alpha", "Alpha", "Second")
        val beta = entry("com.example.beta", "Beta", "Share")
        val gamma = entry("com.example.gamma", "Gamma", "Share")
        val delta = entry("com.example.delta", "Delta", "Share")
        val openOnly = ComponentCandidate(
            rule = ComponentRule(IntentKind.OPEN, "com.example.open", "com.example.open.Open"),
            appLabel = "Open",
            activityLabel = "Open",
        )
        val base = baseAppGroups(listOf(beta, alphaA, delta, alphaB, gamma, openOnly))
        val preferences = UiPreferences(
            pinnedApps = listOf("com.example.gamma", "com.example.alpha"),
        )

        val visible = filterAppGroups(
            base, setOf(gamma.rule), IntentKind.SHARE, "", UiFilter.ALL, preferences,
        )
        assertEquals(
            listOf("com.example.gamma", "com.example.alpha", "com.example.beta", "com.example.delta"),
            visible.map { it.packageName },
        )
        assertEquals(listOf(2), visible.filter { it.packageName == "com.example.alpha" }
            .map { it.components.size })

        val unselected = filterAppGroups(
            base, setOf(gamma.rule), IntentKind.SHARE, "", UiFilter.HIDE_SELECTED, preferences,
        )
        assertEquals(
            listOf("com.example.alpha", "com.example.beta", "com.example.delta"),
            unselected.map { it.packageName },
        )
    }

    @Test fun changingSearchDoesNotMutateTheCachedBaseGroups() {
        val alpha = entry("com.example.alpha", "Alpha", "Share")
        val beta = entry("com.example.beta", "Beta", "Share")
        val base = baseAppGroups(listOf(beta, alpha))
        val matching = filterAppGroups(
            base, setOf(beta.rule), IntentKind.SHARE, "Alpha",
            UiFilter.ALL, UiPreferences(),
        )
        assertEquals(listOf("com.example.alpha"), matching.map { it.packageName })

        val alphabetical = filterAppGroups(
            base, setOf(beta.rule), IntentKind.SHARE, "",
            UiFilter.ALL, UiPreferences(),
        )
        assertEquals(listOf("com.example.alpha", "com.example.beta"), alphabetical.map { it.packageName })
        assertEquals(2, base.size)
        assertEquals(2, base.sumOf { it.components.size })
    }

    @Test fun filteringNormalizesSearchNeedleOnceWithoutChangingResults() {
        val github = entry("com.example.github", "GitHub", "DeepLinkActivity")
        val gmail = entry("com.example.gmail", "Gmail", "MailActivity")
        val base = baseAppGroups(listOf(github, gmail))

        val result = filterAppGroups(
            base, emptySet(), IntentKind.SHARE, "  gItHuB  ",
            UiFilter.ALL, UiPreferences(),
        )
        assertEquals(listOf("com.example.github"), result.map { it.packageName })
        assertEquals(
            listOf("com.example.github", "com.example.gmail"),
            filterAppGroups(
                base, emptySet(), IntentKind.SHARE, " ",
                UiFilter.ALL, UiPreferences(),
            ).map { it.packageName },
        )
    }
}
