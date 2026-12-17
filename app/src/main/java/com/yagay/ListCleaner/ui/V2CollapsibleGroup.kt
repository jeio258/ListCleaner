package com.yagay.ListCleaner.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.ChevronRight
import com.yagay.ListCleaner.ui.ExpandMore

/**
 * One collapsible group: a header that always shows the group's title and row count, and the
 * rows only while the group is open.
 *
 * The UI previously rendered every group's rows inline, so a device with 60 packages and 40
 * notification channels presented one flat wall of controls. The header carries the count so a
 * collapsed group still tells the user how much it holds instead of hiding the information.
 *
 * [initiallyExpanded] is only the first-frame default; the open/closed state is saved per
 * [key] so a configuration change does not silently reopen everything.
 */
@Composable
internal fun V2CollapsibleGroup(
    key: String,
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    initiallyExpanded: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = V2Theme.colors()
    var expanded by rememberSaveable(key) { mutableStateOf(initiallyExpanded) }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = V2Theme.minTouchTarget)
                .clickable { expanded = !expanded }
                .padding(vertical = V2Theme.Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            AdaptiveIcon(
                if (expanded) Icons.Rounded.ExpandMore else Icons.Rounded.ChevronRight,
                contentDescription = stringResource(
                    if (expanded) R.string.v2b_group_collapse else R.string.v2b_group_expand
                ),
                modifier = Modifier.size(18.dp),
                tint = colors.textSecondary,
            )
            Column(Modifier.weight(1f)) {
                AdaptiveText(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    AdaptiveText(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AdaptiveText(
                text = stringResource(R.string.v2o_group_count, count),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            trailing?.invoke()
        }
        if (expanded) content()
    }
}
