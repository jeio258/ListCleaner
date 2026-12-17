package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.data.SpaceBackupInspection

/**
 * Pre-selected source-to-target mapping for an inspected archive.
 *
 * A legacy single-space archive (any legacy `RuleBackup` version 1..14) carries one synthetic
 * source entry (user 0) that identifies no real Android user, so it is pre-mapped to the currently
 * selected space. The archive shape, not the version number, decides this: v13/v14 archives still
 * exist as legacy single-space files and would otherwise import nothing by default.
 */
internal fun defaultSpaceImportMapping(
    inspection: SpaceBackupInspection,
    selectedUserId: Int,
): Map<Int, Int> = if (
    (inspection.legacySingleSpace || inspection.version <= 12) &&
    inspection.spaces.any { it.sourceUserId == 0 }
) mapOf(0 to selectedUserId) else emptyMap()
