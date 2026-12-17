package com.yagay.ListCleaner.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** All full-screen picker and scope dialogs share one Material header and insets. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialFullScreenDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        // decorFitsSystemWindows = false means this dialog also owns the IME inset. Without
        // it a full-screen picker's bottom confirm bar sits underneath the soft keyboard and
        // cannot be tapped at all while the search field has focus.
        Scaffold(
            modifier = Modifier.fillMaxSize().imePadding(),
            topBar = {
                TopAppBar(
                    title = title,
                    navigationIcon = { AdaptiveBackButton(onClick = onDismissRequest) }
                )
            },
            bottomBar = bottomBar,
            content = content
        )
    }
}
