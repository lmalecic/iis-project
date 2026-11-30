package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.focus.FocusRequester
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusRequester
import com.lmalecic.iis.client.ui.theme.AppTheme

/**
 * Enter or Space activates the focused button. Arrow keys and Escape belong to the
 * surrounding FocusNavigationGroup; use a unique focusOrder within that group.
 * Disabled buttons remain visible but are excluded from arrow and Tab navigation.
 */
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = TextStyle.Unspecified,
    disabledTextStyle: TextStyle = TextStyle.Dim,
    focusedTextStyle: TextStyle = TextStyle.Bold,
    focusedPrefix: String = "> ",
    enabled: Boolean = true,
    focusOrder: Int = 0,
    autoFocus: Boolean = false,
    focusRequester: FocusRequester = rememberFocusRequester(),
) {
    var focused by remember { mutableStateOf(false) }
    val showFocus = enabled && focused

    Text(
        value = if (showFocus) "$focusedPrefix$text" else text,
        color = if (showFocus) AppTheme.colorScheme.primary else Color.Unspecified,
        textStyle = when {
            !enabled -> disabledTextStyle
            showFocus -> focusedTextStyle
            else -> textStyle
        },
        modifier = modifier.navigationFocusable(
            order = focusOrder,
            enabled = enabled,
            autoFocus = autoFocus,
            requester = focusRequester,
            onFocusChanged = { focused = it.isFocused },
            onKeyEvent = { event ->
                if (enabled && focused && !event.ctrl && !event.alt && !event.shift &&
                    (event.key == "Enter" || event.key == " ")
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            },
        ),
    )
}
