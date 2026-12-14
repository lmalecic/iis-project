package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.focus.FocusRequester
import com.jakewharton.mosaic.layout.drawBehind
import com.jakewharton.mosaic.layout.layout
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.unit.constrainWidth
import com.jakewharton.mosaic.ui.unit.offset
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusRequester
import com.lmalecic.iis.client.ui.theme.AppTheme

/**
 * Centers a [TextButton] label between brackets at the edges of its measured width.
 * Pair it with a width modifier to make the button wider than its label.
 */
fun Modifier.fillButtonWidth(): Modifier = this then FillButtonWidth

private object FillButtonWidth : Modifier.Element

/**
 * Enter or Space activates the focused button. Arrow keys and Escape belong to the
 * surrounding FocusNavigationGroup; use a unique focusOrder within that group.
 * Disabled buttons remain visible but are excluded from arrow and Tab navigation.
 */
@Composable
fun TextButton(
    text: String,
    color: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = TextStyle.Unspecified,
    disabledTextStyle: TextStyle = TextStyle.Dim,
    focusedTextStyle: TextStyle = TextStyle.Bold,
    enabled: Boolean = true,
    focusOrder: Int = 0,
    autoFocus: Boolean = false,
    focusRequester: FocusRequester = rememberFocusRequester(),
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val showFocus = enabled && focused

    val foreground = if (showFocus) Color.Unspecified else color
    val background = if (showFocus) AppTheme.colorScheme.focused else Color.Unspecified
    val style = when {
        !enabled -> disabledTextStyle
        showFocus -> focusedTextStyle
        else -> textStyle
    }
    val fillWidth = modifier.any { it === FillButtonWidth }
    val buttonModifier = modifier.navigationFocusable(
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
    )
    Text(
        value = if (fillWidth) text else "[ $text ]",
        color = foreground,
        background = background,
        textStyle = style,
        modifier = if (fillWidth) buttonModifier.buttonFrame(foreground, background, style) else buttonModifier,
    )
}

private fun Modifier.buttonFrame(
    foreground: Color,
    background: Color,
    textStyle: TextStyle,
): Modifier =
    drawBehind {
        if (width > 0 && height > 0) {
            drawRect(' ', foreground, background, textStyle)
            drawText(0, 0, "[", foreground, background, textStyle)
            if (width > 1) drawText(0, width - 1, "]", foreground, background, textStyle)
        }
    }.layout { measurable, constraints ->
        val label = measurable.measure(constraints.offset(horizontal = -2).copy(minWidth = 0))
        val width = constraints.constrainWidth(label.width + 4)
        layout(width, label.height) {
            label.place((width - label.width) / 2, 0)
        }
    }
