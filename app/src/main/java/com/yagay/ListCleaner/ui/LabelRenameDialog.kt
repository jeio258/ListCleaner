package com.yagay.ListCleaner.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R

/** Everything one rename dialog needs besides the value it edits. */
data class LabelRenameSpec(
    @StringRes val titleRes: Int,
    @StringRes val originalRes: Int,
    @StringRes val fieldRes: Int,
    @StringRes val countRes: Int,
    @StringRes val restoreRes: Int,
    val maxLength: Int,
    @StringRes val helpRes: Int? = null,
)

/** Share-menu entry label override for unidentified rows. */
internal val EntryRenameSpec = LabelRenameSpec(
    titleRes = R.string.v2b_entry_rename_title,
    originalRes = R.string.v2b_entry_rename_original,
    fieldRes = R.string.v2b_entry_rename_field,
    countRes = R.string.v2b_entry_rename_count,
    restoreRes = R.string.v2b_component_rename_restore,
    maxLength = 64,
)

/** The system tile label spec: SystemUI accepts up to 64 characters. */
internal val TileRenameSpec = LabelRenameSpec(
    titleRes = R.string.v2b_component_rename_title,
    originalRes = R.string.v2b_component_rename_original,
    fieldRes = R.string.v2b_component_rename_field,
    countRes = R.string.v2b_component_rename_count,
    restoreRes = R.string.v2b_component_rename_restore,
    helpRes = R.string.v2b_component_rename_help,
    maxLength = 64,
)

/** The text selection menu label spec: the hook trims titles to 20 characters. */
internal val TextRenameSpec = LabelRenameSpec(
    titleRes = R.string.v2q_text_rename_title,
    originalRes = R.string.v2q_text_rename_original,
    fieldRes = R.string.v2q_text_rename_field,
    countRes = R.string.v2q_text_rename_count,
    restoreRes = R.string.v2q_text_rename_restore,
    maxLength = 20,
)

/**
 * The single label-rename dialog shared by the tile page (SystemUI tile name override) and
 * the text-processing page (resolver menu entry title).
 *
 * [currentName] is the saved override and is pre-filled, so an existing name can be edited
 * or cleared instead of being lost. [onSave] receives the trimmed label, or null when the
 * field was cleared to restore the original. Cancelling never writes.
 */
@Composable
internal fun LabelRenameDialog(
    spec: LabelRenameSpec,
    itemLabel: String,
    componentName: String,
    currentName: String?,
    onSave: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember(componentName, currentName) { mutableStateOf(currentName.orEmpty()) }
    LaunchedEffect(componentName, currentName) { text = currentName.orEmpty() }
    val normalized = text.trim()
    val saved = currentName.orEmpty().trim()
    val colors = V2Theme.colors()
    AdaptiveAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            V2DialogHeader(
                icon = Icons.Rounded.NoteAdd,
                tone = V2DialogTone.ACCENT,
                title = stringResource(spec.titleRes),
                subtitle = stringResource(spec.originalRes, itemLabel),
            )
        },
        text = {
            Column {
                spec.helpRes?.let { helpRes ->
                    AdaptiveText(
                        stringResource(helpRes),
                        modifier = Modifier.padding(bottom = 6.dp),
                        fontSize = V2Theme.Type.micro,
                        color = colors.textSecondary,
                    )
                }
                if (componentName.isNotBlank()) {
                    AdaptiveText(
                        componentName,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontSize = V2Theme.Type.micro,
                        fontFamily = FontFamily.Monospace,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                AdaptiveOutlinedTextField(
                    value = text,
                    onValueChange = { next ->
                        if (next.length <= spec.maxLength && next.none(Char::isISOControl)) {
                            text = next
                        }
                    },
                    modifier = Modifier.padding(vertical = 4.dp),
                    label = { AdaptiveText(stringResource(spec.fieldRes)) },
                    supportingText = {
                        AdaptiveText(stringResource(spec.countRes, text.length))
                    },
                    singleLine = true,
                )
                if (saved.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        AdaptiveTextButton(onClick = { onSave(null) }) {
                            AdaptiveText(
                                text = stringResource(spec.restoreRes),
                                fontSize = V2Theme.Type.caption,
                                color = V2Theme.colors().accent,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            V2DialogFooter(
                dismissLabel = stringResource(R.string.common_cancel),
                onDismiss = onDismiss,
                confirmLabel = stringResource(R.string.common_save),
                onConfirm = { onSave(normalized.ifEmpty { null }) },
                confirmEnabled = normalized != saved,
            )
        },
    )
}
