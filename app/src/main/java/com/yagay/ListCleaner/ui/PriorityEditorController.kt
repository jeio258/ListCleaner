package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.data.RuleRepository
import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.domain.supportsPriorityEditing
import com.yagay.ListCleaner.domain.moveVisiblePriority
import com.yagay.ListCleaner.domain.moveVisiblePriorityTo

internal class PriorityEditorController(
    private val rules: RuleRepository,
    private val bulkLocks: BulkLockStore,
    private val canEdit: () -> Boolean,
) {
    private class PriorityTarget(
        val read: () -> List<String>,
        val write: (List<String>) -> Unit,
    )

    private fun kindTarget(kind: IntentKind): PriorityTarget? = if (!kind.supportsPriorityEditing()) null else PriorityTarget(
        read = { rules.priorities.value.apps[kind].orEmpty() },
        write = { rules.setPriority(kind, it) },
    )

    private fun pin(target: PriorityTarget?, packageName: String) {
        if (!canEdit() || target == null) return
        val current = target.read()
        if (packageName !in current && current.size < MAX_PRIORITY_APPS) target.write(current + packageName)
    }

    private fun remove(target: PriorityTarget?, packageName: String) {
        if (!canEdit() || target == null) return
        val current = target.read()
        val next = current - packageName
        if (next != current) target.write(next)
    }

    private fun move(
        target: PriorityTarget?,
        packageName: String,
        offset: Int,
        visible: List<String>,
    ) {
        if (!canEdit() || target == null) return
        val current = target.read()
        val updated = moveVisiblePriority(current, visible, packageName, offset)
        if (updated != current) target.write(updated)
    }

    private fun moveTo(
        target: PriorityTarget?,
        packageName: String,
        destination: String,
        visible: List<String>,
        expected: List<String>,
    ) {
        if (!canEdit() || target == null) return
        val current = target.read()
        if (current != expected) return
        val updated = moveVisiblePriorityTo(current, visible, packageName, destination)
        if (updated != current) target.write(updated)
    }

    private fun applyDraft(
        target: PriorityTarget?,
        expected: List<String>,
        desired: List<String>,
        lockScope: String
    ): Boolean {
        if (!canEdit() || target == null) return false
        val current = target.read()
        if (current != expected) return false
        val next = desired.distinct().take(MAX_PRIORITY_APPS)
        val locked = (current + next).distinct().filter { bulkLocks.isAppLocked(lockScope, it) }
        if (locked.any { current.indexOf(it) != next.indexOf(it) }) return false
        if (next != current) target.write(next)
        return true
    }

    fun applyKindDraft(kind: IntentKind, expected: List<String>, desired: List<String>, scope: String): Boolean =
        applyDraft(kindTarget(kind), expected, desired, scope)

    fun pin(kind: IntentKind, packageName: String) = pin(kindTarget(kind), packageName)
    fun remove(kind: IntentKind, packageName: String) = remove(kindTarget(kind), packageName)
    fun move(kind: IntentKind, packageName: String, offset: Int, visible: List<String>) =
        move(kindTarget(kind), packageName, offset, visible)

    fun moveTo(kind: IntentKind, packageName: String, target: String, visible: List<String>, expected: List<String>) =
        moveTo(kindTarget(kind), packageName, target, visible, expected)

    private companion object {
        const val MAX_PRIORITY_APPS = 200
    }
}

