package com.yagay.ListCleaner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.data.SpacePackageScanState
import com.yagay.ListCleaner.data.UserSpace
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveLinearProgressIndicator
import com.yagay.ListCleaner.ui.AdaptiveText

private fun scanStateTextRes(state: SpacePackageScanState): Int = when (state) {
    SpacePackageScanState.LOCAL -> R.string.v2d_space_scan_local
    SpacePackageScanState.LOADING -> R.string.v2d_space_scan_loading
    SpacePackageScanState.READY -> R.string.v2d_space_scan_ready
    SpacePackageScanState.FAILED -> R.string.space_package_scan_failed
}

/**
 * Android user space list. Selecting a space switches the data source of every editor;
 * [scanState] reports the package scan of the currently selected space.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceScreen(
    currentUserId: Int,
    spaces: List<UserSpace>,
    scanState: SpacePackageScanState,
    onSelect: (Int) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        AdaptiveText(
                            stringResource(R.string.v2c_drawer_item_spaces_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        AdaptiveText(
                            stringResource(R.string.v2d_space_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = { AdaptiveBackButton(onClick = onBack) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(V2Theme.Spacing.md),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.sm),
        ) {
            item(key = "scan_state") {
                ScanStateCard(scanState)
            }
            items(spaces, key = { it.userId }) { space ->
                SpaceCard(
                    space = space,
                    current = space.userId == currentUserId,
                    onSelect = { onSelect(space.userId) },
                )
            }
        }
    }
}

@Composable
private fun ScanStateCard(scanState: SpacePackageScanState) {
    val isError = scanState == SpacePackageScanState.FAILED
    val dotColor = when (scanState) {
        SpacePackageScanState.FAILED -> MaterialTheme.colorScheme.error
        SpacePackageScanState.LOADING -> MaterialTheme.colorScheme.primary
        SpacePackageScanState.LOCAL, SpacePackageScanState.READY -> V2Theme.colors().statusOk
    }
    V2cCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            V2cStatusDot(dotColor)
            AdaptiveText(
                stringResource(scanStateTextRes(scanState)),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface,
            )
        }
        if (scanState == SpacePackageScanState.LOADING) {
            AdaptiveLinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SpaceCard(
    space: UserSpace,
    current: Boolean,
    onSelect: () -> Unit,
) {
    Surface(
        onClick = { if (!current) onSelect() },
        modifier = Modifier.fillMaxWidth().heightIn(min = V2Theme.Sizes.rowHeight),
        shape = RoundedCornerShape(V2Theme.Radius.panel),
        color = if (current) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        contentColor = if (current) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            if (current) 2.dp else 1.dp,
            if (current) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = V2Theme.Sizes.rowHeight)
                .padding(horizontal = V2Theme.Spacing.md, vertical = V2Theme.Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            Column(Modifier.weight(1f)) {
                AdaptiveText(
                    stringResource(R.string.space_menu_item, space.title, space.userId),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (current) {
                AdaptiveText(
                    stringResource(R.string.v2d_space_current),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
