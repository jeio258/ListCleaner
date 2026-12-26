package com.yagay.ListCleaner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.AdaptiveHorizontalDivider
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.ChevronRight
import com.yagay.ListCleaner.ui.MonitorHeart
import com.yagay.ListCleaner.ui.Palette
import com.yagay.ListCleaner.ui.People
import com.yagay.ListCleaner.ui.Save
import com.yagay.ListCleaner.ui.Security
import com.yagay.ListCleaner.ui.Tune
import com.yagay.ListCleaner.ui.Sort

/** One bordered card for every group C surface; borders replace elevation. */
@Composable
internal fun V2cCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.panel),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(V2Theme.Spacing.md),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
            content = content
        )
    }
}

@Composable
internal fun V2cSectionTitle(title: String) {
    AdaptiveText(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun V2cStatusDot(color: Color) {
    Surface(
        modifier = Modifier.size(V2Theme.Sizes.statusDotSize),
        shape = RoundedCornerShape(percent = 50),
        color = color
    ) {}
}

/** Stable ids so the router and the drawer agree on every global destination. */
object DrawerItemId {
    const val PRIORITY = "priority"
    const val SPACES = "spaces"
    const val BACKUP = "backup"
    const val APPEARANCE = "appearance"
    const val DIAGNOSTIC = "diagnostic"
    const val ABOUT = "about"
    const val SCOPE = "scope"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
}

data class DrawerItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector
)

/**
 * The eight cross-object capabilities. They live only here: the drawer is the single
 * entry point for global work, so no bottom tab and no page duplicates them.
 */
@Composable
fun rememberGlobalDrawerItems(): List<DrawerItem> = listOf(
    DrawerItem(
        DrawerItemId.PRIORITY,
        stringResource(R.string.v2c_drawer_item_priority_title),
        stringResource(R.string.v2c_drawer_item_priority_desc),
        Icons.AutoMirrored.Rounded.Sort
    ),
    DrawerItem(
        DrawerItemId.SPACES,
        stringResource(R.string.v2c_drawer_item_spaces_title),
        stringResource(R.string.v2c_drawer_item_spaces_desc),
        Icons.Rounded.People
    ),
    DrawerItem(
        DrawerItemId.BACKUP,
        stringResource(R.string.v2c_drawer_item_backup_title),
        stringResource(R.string.v2c_drawer_item_backup_desc),
        Icons.Rounded.Save
    ),
    DrawerItem(
        DrawerItemId.SETTINGS,
        stringResource(R.string.v2c_drawer_item_settings_title),
        stringResource(R.string.v2d_settings_subtitle),
        Icons.Rounded.Tune
    ),
    DrawerItem(
        DrawerItemId.APPEARANCE,
        stringResource(R.string.v2c_drawer_item_appearance_title),
        stringResource(R.string.v2c_drawer_item_appearance_desc),
        Icons.Rounded.Palette
    ),
    DrawerItem(
        DrawerItemId.DIAGNOSTIC,
        stringResource(R.string.v2c_drawer_item_diagnostic_title),
        stringResource(R.string.v2c_drawer_item_diagnostic_desc),
        Icons.Rounded.MonitorHeart
    ),
    DrawerItem(
        DrawerItemId.NOTIFICATIONS,
        stringResource(R.string.v2c_drawer_item_notifications_title),
        stringResource(R.string.v2c_drawer_item_notifications_desc),
        Icons.Rounded.Notifications
    ),
    DrawerItem(
        DrawerItemId.SCOPE,
        stringResource(R.string.v2c_drawer_item_scope_title),
        stringResource(R.string.v2c_drawer_item_scope_desc),
        Icons.Rounded.Security
    ),
    DrawerItem(
        DrawerItemId.ABOUT,
        stringResource(R.string.v2c_drawer_item_about_title),
        stringResource(R.string.v2c_drawer_item_about_desc),
        Icons.Rounded.Info
    )
)

/**
 * Drawer content only: the hosting scaffold owns the scrim, the open/close gesture and
 * the navigation callback. [currentSpace] is the active Android user space, and
 * switching it changes the data source of the whole object tree rather than filtering
 * one screen.
 */
@Composable
fun GlobalDrawer(
    currentSpace: String,
    items: List<DrawerItem>,
    onSelect: (DrawerItem) -> Unit
) {
    Surface(
        modifier = Modifier.width(V2Theme.Sizes.drawerWidth).fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(Modifier.fillMaxHeight()) {
            Column(
                modifier = Modifier.padding(
                    start = V2Theme.Spacing.md,
                    end = V2Theme.Spacing.md,
                    top = V2Theme.Spacing.md,
                    bottom = V2Theme.Spacing.xs
                ),
                verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
            ) {
                AdaptiveText(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = V2Theme.Spacing.xs),
                    shape = RoundedCornerShape(V2Theme.Radius.control),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(V2Theme.Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xxs),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
                        ) {
                            AdaptiveIcon(
                                Icons.Rounded.People,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            AdaptiveText(
                                stringResource(R.string.v2c_drawer_current_space),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AdaptiveText(currentSpace, style = MaterialTheme.typography.bodyLarge)
                        AdaptiveText(
                            stringResource(R.string.v2c_drawer_space_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            AdaptiveHorizontalDivider()
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items.forEach { item ->
                    DrawerRow(item = item, onClick = { onSelect(item) })
                }
            }
            AdaptiveHorizontalDivider()
            AdaptiveText(
                stringResource(R.string.v2c_drawer_footer),
                modifier = Modifier.padding(V2Theme.Spacing.md),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DrawerRow(item: DrawerItem, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = V2Theme.Sizes.rowHeight)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(V2Theme.Radius.small))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                AdaptiveIcon(
                    item.icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                AdaptiveText(item.title, style = MaterialTheme.typography.bodyLarge)
                AdaptiveText(
                    item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AdaptiveIcon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(V2Theme.Sizes.chevronSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
