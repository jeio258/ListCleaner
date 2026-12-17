package com.yagay.ListCleaner.data

import com.yagay.ListCleaner.domain.AppType
import com.yagay.ListCleaner.domain.ComponentCandidate
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.IntentKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Probe-definition and catalog-merge contracts that guard the scan performance work: the
 * declarative probe table keeps every category and stays deduplicated, the catalog merge keeps its
 * evidence/restricted/broad semantics, and ordering stays deterministic for every publication.
 *
 * Only pure data is asserted here; constructing an Android Intent requires a device runtime.
 */
class IntentCatalogProbeContractTest {
    private val sendToAction = "android.intent.action.SENDTO"
    private val dialAction = "android.intent.action.DIAL"
    private val editAction = "android.intent.action.EDIT"
    private val pickAction = "android.intent.action.PICK"
    private val getContentAction = "android.intent.action.GET_CONTENT"
    private val openDocumentAction = "android.intent.action.OPEN_DOCUMENT"
    private val createDocumentAction = "android.intent.action.CREATE_DOCUMENT"
    private val openableCategory = "android.intent.category.OPENABLE"
    private val titleExtra = "android.intent.extra.TITLE"

    @Test
    fun entryProbeDefinitionsAreUnique() {
        val definitions = ENTRY_PROBE_DEFINITIONS
        assertTrue(definitions.isNotEmpty())
        assertEquals(definitions.size, definitions.map { it.key }.distinct().size)
    }

    @Test
    fun everyResolverCategoryRemainsProbed() {
        val actions = ENTRY_PROBE_DEFINITIONS.map { it.action }.toSet()
        assertEquals(
            setOf(
                sendToAction,
                dialAction,
                editAction,
                pickAction,
                getContentAction,
                openDocumentAction,
                createDocumentAction,
                "android.media.action.IMAGE_CAPTURE",
                "android.media.action.VIDEO_CAPTURE",
                "android.provider.MediaStore.RECORD_SOUND",
            ),
            actions,
        )
    }

    @Test
    fun sendToAndDialProbesKeepTheirOwnSchemes() {
        val sendTo = ENTRY_PROBE_DEFINITIONS.filter { it.action == sendToAction }
        assertEquals(
            listOf("mailto", "sms", "smsto", "mms", "mmsto"),
            sendTo.map { it.data?.substringBefore(':') },
        )
        assertTrue(sendTo.all { it.type == null && !it.broad })
        val dial = ENTRY_PROBE_DEFINITIONS.single { it.action == dialAction }
        assertEquals("tel:123456789", dial.data)
    }

    @Test
    fun editProbesKeepBothUriAndMimeType() {
        val edits = ENTRY_PROBE_DEFINITIONS.filter { it.action == editAction }
        assertTrue(edits.isNotEmpty())
        edits.forEach { definition ->
            assertTrue(definition.data?.startsWith("content://") == true)
            assertTrue(!definition.type.isNullOrBlank())
            assertFalse(definition.broad)
        }
    }

    @Test
    fun documentProbesRemainOpenableAndOnlyWildcardIsBroad() {
        val documents = ENTRY_PROBE_DEFINITIONS.filter {
            it.action in setOf(getContentAction, openDocumentAction, createDocumentAction)
        }
        assertTrue(documents.isNotEmpty())
        documents.forEach { definition ->
            assertEquals(listOf(openableCategory), definition.categories)
            assertEquals(definition.type == "*/*", definition.broad)
            // Document probes address the picker by MIME type only; a data URI would narrow them.
            assertNull(definition.data)
        }
        val create = documents.filter { it.action == createDocumentAction }
        assertTrue(create.isNotEmpty())
        assertTrue(create.all { it.extras[titleExtra] == "ListCleaner-probe" })
        assertTrue(
            documents.filter { it.action != createDocumentAction }
                .all { it.extras.isEmpty() }
        )
    }

    @Test
    fun mergeKeepsEvidenceAndRequiresEveryMatchToBeBroad() {
        val rule = ComponentRule(IntentKind.OPEN, "com.example.app", "com.example.app.OpenActivity")
        val plain = ComponentCandidate(rule, "Example", "OpenActivity", evidence = listOf("VIEW"))
        val broad = plain.copy(broadMatch = true, evidence = listOf("BROAD VIEW"))
        // A component also matched by a specific probe is a normal (non-broad) match.
        val mixed = IntentCatalog.merge(listOf(broad, plain)).single()
        assertFalse(mixed.broadMatch)
        assertEquals(listOf("BROAD VIEW", "VIEW"), mixed.evidence)
        assertTrue(
            IntentCatalog.merge(listOf(broad, broad.copy(evidence = listOf("BROAD VIEW 2"))))
                .single().broadMatch
        )

        val unrestricted = plain.copy(evidence = listOf("ORDINARY"))
        val restricted = plain.copy(evidence = listOf("RESTRICTED"), restricted = true)
        val combined = IntentCatalog.merge(listOf(unrestricted, restricted)).single()
        assertFalse(combined.restricted)
        assertEquals(listOf("ORDINARY", "RESTRICTED"), combined.evidence)
    }

    @Test
    fun mergeOrdersByKindThenAppLabelThenRuleId() {
        val share = ComponentRule(IntentKind.SHARE, "com.b", "com.b.Share")
        val open = ComponentRule(IntentKind.OPEN, "com.a", "com.a.Open")
        val openSameApp = ComponentRule(IntentKind.OPEN, "com.a", "com.a.Second")
        val openLaterApp = ComponentRule(IntentKind.OPEN, "com.z", "com.z.Open")
        val ordered = IntentCatalog.merge(
            listOf(
                ComponentCandidate(openLaterApp, "Zed", "Open"),
                ComponentCandidate(share, "Bee", "Share"),
                ComponentCandidate(openSameApp, "Ay", "Second"),
                ComponentCandidate(open, "Ay", "Open"),
            )
        )
        // Kind order first (SHARE < OPEN), then app label, then the rule id as final tie-break.
        assertEquals(
            listOf(share.id, open.id, openSameApp.id, openLaterApp.id),
            ordered.map { it.rule.id },
        )
    }

    @Test
    fun appTypeAndLabelsSurviveMergeOfDuplicateRecords() {
        val rule = ComponentRule(IntentKind.SEND_TO, "com.example.mail", "com.example.mail.SendTo")
        val first = ComponentCandidate(
            rule, "Mail", "SendTo", appType = AppType.SYSTEM, evidence = listOf("SENDTO scheme=mailto"),
        )
        val second = first.copy(evidence = listOf("SENDTO scheme=sms"))
        val merged = IntentCatalog.merge(listOf(first, second)).single()
        assertEquals("Mail", merged.appLabel)
        assertEquals("SendTo", merged.activityLabel)
        assertEquals(AppType.SYSTEM, merged.appType)
        assertEquals(2, merged.evidence.size)
    }

    @Test
    fun queryFlagsSeparateDiscoveryFromMenuAndIgnoreResolvedFilterForProcessText() {
        val openDiscovery = IntentCatalog.queryFlags(IntentKind.OPEN, discovery = true)
        val openMenu = IntentCatalog.queryFlags(IntentKind.OPEN, discovery = false)
        assertNotEquals(openDiscovery, openMenu)
        assertEquals(
            IntentCatalog.queryFlags(IntentKind.BROWSER, discovery = true),
            IntentCatalog.queryFlags(IntentKind.DEEP_LINK, discovery = true),
        )
        assertEquals(0, IntentCatalog.queryFlags(IntentKind.PROCESS_TEXT, discovery = false))
    }
}
