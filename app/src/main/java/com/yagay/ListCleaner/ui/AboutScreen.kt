package com.yagay.ListCleaner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.BuildConfig
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.ChevronRight

private const val PROJECT_URL = "https://github.com/jeio258/ListCleaner"
private const val RELEASES_URL = "https://github.com/jeio258/ListCleaner/releases/latest"
private const val ISSUES_URL = "https://github.com/jeio258/ListCleaner/issues"

/** Version information and project links. Read-only; never changes rules or preferences. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        AdaptiveText(
                            stringResource(R.string.v2c_drawer_item_about_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        AdaptiveText(
                            stringResource(R.string.v2d_about_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = { AdaptiveBackButton(onClick = onBack) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(V2Theme.Spacing.md),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.sm),
        ) {
            V2cCard {
                V2cSectionTitle(stringResource(R.string.app_name))
                AdaptiveText(
                    text = stringResource(R.string.v2d_about_description),
                    modifier = Modifier.padding(bottom = V2Theme.Spacing.xs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                InfoRow(
                    label = stringResource(R.string.lc_about_version),
                    value = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                )
                InfoRow(
                    label = stringResource(R.string.lc_about_developer),
                    value = stringResource(R.string.v2d_about_developer_name),
                )
                InfoRow(
                    label = stringResource(R.string.v2d_about_package_label),
                    value = "com.yagay.ListCleaner",
                )
            }
            V2cCard {
                V2cSectionTitle(stringResource(R.string.lc_about_links))
                LinkRow(
                    label = stringResource(R.string.lc_about_source),
                    onClick = { runCatching { uriHandler.openUri(PROJECT_URL) } },
                )
                LinkRow(
                    label = stringResource(R.string.lc_about_releases),
                    onClick = { runCatching { uriHandler.openUri(RELEASES_URL) } },
                )
                LinkRow(
                    label = stringResource(R.string.lc_about_issues),
                    onClick = { runCatching { uriHandler.openUri(ISSUES_URL) } },
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = V2Theme.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
    ) {
        AdaptiveText(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AdaptiveText(
            value,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun LinkRow(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = V2Theme.Sizes.rowHeight),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = V2Theme.Sizes.rowHeight)
                .padding(vertical = V2Theme.Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            AdaptiveText(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
            )
            AdaptiveIcon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(V2Theme.Sizes.chevronSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
