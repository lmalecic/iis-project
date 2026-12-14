package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.theme.asSymbol

/** A controlled checkbox that toggles on Enter or Space. */
@Composable
fun Checkbox(
    label: @Composable (focused: Boolean) -> Unit,
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    focusOrder: Int = 0,
    onCheckedChange: (Boolean) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.navigationFocusable(
            order = focusOrder,
            enabled = enabled,
            onFocusChanged = { focused = it.isFocused },
            onKeyEvent = { event ->
                if (enabled && focused && !event.ctrl && !event.alt && !event.shift &&
                    (event.key == "Enter" || event.key == " ")
                ) {
                    onCheckedChange(!checked)
                    true
                } else {
                    false
                }
            },
        ),
    ) {
        label(enabled && focused)
        Text(
            value = checked.asSymbol(),
            textStyle = when {
                !enabled -> TextStyle.Dim
                else -> TextStyle.Unspecified
            },
        )
    }
}
