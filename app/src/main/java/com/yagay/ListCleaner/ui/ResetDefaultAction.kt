package com.yagay.ListCleaner.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R

/**
 * The single reset-to-default action of a feature. Every feature keeps exactly one of these
 * in the same row as its filter chips, and every one of them is confirmed before it runs:
 * a reset writes through Root or clears user configuration, so a stray tap must never apply
 * it. The caller owns the actual reset through [onConfirm] and the confirmation wording
 * through [confirmRes]; this control owns the confirmation dialog, the options entry and the
 * disabled state so no feature re-implements a second dialog.
 */
@Composable
internal fun ResetDefaultAction(
    confirmRes: Int,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    inOptionsMenu: Boolean = false,
) {
    val colors = V2Theme.colors()
    var confirming by rememberSaveable { mutableStateOf(false) }
    if (inOptionsMenu) {
        var expanded by remember { mutableStateOf(false) }
        androidx.compose.foundation.layout.Box(modifier) {
            AdaptiveIconButton(onClick = { expanded = true }, enabled = enabled) {
                AdaptiveIcon(
                    Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.v2q_list_options),
                    modifier = Modifier.size(18.dp),
                    tint = colors.textSecondary,
                )
            }
            FlatPopupMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                AdaptiveDropdownMenuItem(
                    text = {
                        AdaptiveText(
                            text = stringResource(R.string.v2q_reset_default),
                            fontSize = V2Theme.Type.caption,
                            color = colors.down,
                            maxLines = 1,
                        )
                    },
                    onClick = {
                        expanded = false
                        confirming = true
                    },
                )
            }
        }
    } else {
        V2Chip(
            selected = false,
            onClick = { if (enabled) confirming = true },
            modifier = modifier,
        ) {
            AdaptiveText(
                text = stringResource(R.string.v2q_reset_default),
                fontSize = V2Theme.Type.micro,
                color = if (enabled) colors.textSecondary else colors.textSecondary,
                maxLines = 1,
            )
        }
    }
    if (confirming) {
        AdaptiveAlertDialog(
            onDismissRequest = { confirming = false },
            title = {
                AdaptiveText(
                    text = stringResource(R.string.v2q_reset_default),
                    fontSize = V2Theme.Type.body,
                    fontWeight = V2Theme.Type.emphasisWeight,
                    color = colors.textPrimary,
                )
            },
            text = {
                AdaptiveText(
                    text = stringResource(confirmRes),
                    fontSize = V2Theme.Type.caption,
                    color = colors.textSecondary,
                )
            },
            dismissButton = {
                AdaptiveTextButton(onClick = { confirming = false }) {
                    AdaptiveText(stringResource(R.string.common_cancel))
                }
            },
            confirmButton = {
                AdaptiveTextButton(
                    onClick = {
                        confirming = false
                        onConfirm()
                    },
                ) {
                    AdaptiveText(stringResource(R.string.common_ok))
                }
            },
        )
    }
}
