package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.data.CleanupKind
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.IntentKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Full registry & provenance regression; device-specific hook behaviour is tested separately. */
class PreviewContractTest {
    private val now = 300_000L

    @Test fun allEntryAndRootKindsHaveExactlyOneExplicitPreviewContract() {
        IntentKind.entries.forEach { kind ->
            val contract = PreviewContracts.forEntry(kind)
            assertEquals(kind.name, kind.isPackageScopedEntryForTest(), contract.packageScoped)
            assertTrue(kind.name, contract.adapter in PreviewAdapter.entries)
            assertTrue(kind.name, contract.nativeAction in PreviewNativeAction.entries)
        }
        CleanupKind.entries.forEach { kind ->
            val contract = PreviewContracts.forRoot(kind)
            assertEquals(PreviewAdapter.ROOT_COMPONENT_STATE, contract.adapter)
            assertFalse(contract.supportsLiveSystemList)
        }
        assertEquals(35, IntentKind.entries.size)
        assertEquals(6, CleanupKind.entries.size)
    }

    @Test fun wrongPickerForRegistryAndPrivateServicesIsNotExposed() {
        listOf(IntentKind.DOCUMENT_PROVIDER, IntentKind.PROCESS_TEXT,
            IntentKind.SHORTCUT_ITEM, IntentKind.CREDENTIAL_PROVIDER).forEach {
            assertEquals(it.name, PreviewNativeAction.NONE,
                PreviewContracts.forEntry(it).nativeAction)
        }
        assertEquals(PreviewNativeAction.CHOOSER_TEST,
            PreviewContracts.forEntry(IntentKind.DIRECT_SHARE).nativeAction)
        assertEquals(PreviewNativeAction.INTENT_TEST,
            PreviewContracts.forEntry(IntentKind.WALLPAPER).nativeAction)
        listOf(IntentKind.HOME, IntentKind.BROWSER, IntentKind.ASSISTANT,
            IntentKind.CALL_SCREENING).forEach { kind ->
            assertEquals(kind.name, PreviewAdapter.ROLE_CONTROLLER,
                PreviewContracts.forEntry(kind).adapter)
            assertEquals(kind.name, PreviewNativeAction.SYSTEM_SETTINGS,
                PreviewContracts.forEntry(kind).nativeAction)
        }
    }

    private fun IntentKind.isPackageScopedEntryForTest(): Boolean =
        com.yagay.ListCleaner.domain.ENTRY_SURFACE_DEFINITIONS[this]?.identity ==
            com.yagay.ListCleaner.domain.EntryIdentityScope.PACKAGE
}
