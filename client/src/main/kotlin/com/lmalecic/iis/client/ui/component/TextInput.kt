package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.KeyEvent
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

data class TextInputValue(
    val text: String = "",
    val cursor: Int = text.length
)

@Composable
fun TextInput(
    value: TextInputValue,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    maxLength: Int = Int.MAX_VALUE,
    focusOrder: Int = 0,
    showPrefix: Boolean = true,
    onValueChange: (TextInputValue) -> Unit,
    onSubmit: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }

    TextInputField(
        value = value,
        placeholder = placeholder,
        active = focused,
        showPrefix = showPrefix,
        modifier = modifier.navigationFocusable(
            order = focusOrder,
            onFocusChanged = { focused = it.isFocused },
            onKeyEvent = { event ->
                focused && value.handleTextInput(event, onValueChange, onSubmit, maxLength)
            },
        ),
    )
}

internal fun TextInputValue.handleTextInput(
    event: KeyEvent,
    onValueChange: (TextInputValue) -> Unit,
    onSubmit: () -> Unit,
    maxLength: Int = Int.MAX_VALUE,
): Boolean {
    if (event.ctrl || event.alt) return false
    val position = cursor.coerceIn(0, text.length)
    val updated = when (event.key) {
        "ArrowLeft" -> copy(cursor = (position - 1).coerceAtLeast(0))
        "ArrowRight" -> copy(cursor = (position + 1).coerceAtMost(text.length))
        "Home" -> copy(cursor = 0)
        "End" -> copy(cursor = text.length)
        "Backspace" -> if (position > 0) {
            TextInputValue(text.removeRange(position - 1, position), position - 1)
        } else this
        "Delete" -> if (position < text.length) {
            TextInputValue(text.removeRange(position, position + 1), position)
        } else this
        "Enter" -> {
            onSubmit()
            return true
        }
        else -> {
            val character = event.key.singleOrNull() ?: return false
            if (character !in ' '..'~') return false
            if (text.length >= maxLength) return true
            TextInputValue(text.take(position) + character + text.drop(position), position + 1)
        }
    }

    onValueChange(updated)
    return true
}

@Composable
internal fun TextInputField(
    value: TextInputValue,
    placeholder: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    showPrefix: Boolean = true,
    color: Color = Color.Unspecified,
) {
    val text = value.text
    val cursor = value.cursor.coerceIn(0, text.length)

    val cursorVisible = rememberInputCursorVisible(value, active)

    Row(modifier) {
        val showingPlaceholder = text.isEmpty()
        val displayText = if (showingPlaceholder) placeholder else text
        val textStyle = if (showingPlaceholder) TextStyle.Dim + TextStyle.Italic else TextStyle.Unspecified

        if (showPrefix) {
            Text("> ", textStyle = TextStyle.Dim)
        }

        if (active) {
            Text(
                value = displayText.take(cursor),
                color = color,
                textStyle = textStyle,
            )

            val highlightCursor = cursorVisible

            Text(
                value = displayText.getOrNull(cursor)?.toString() ?: " ",
                color = if (highlightCursor) Color.Black else color,
                background = if (highlightCursor) Color.White else Color.Unspecified,
                textStyle = textStyle,
            )

            Text(
                value = displayText.drop(cursor + 1),
                color = color,
                textStyle = textStyle,
            )
        } else {
            Text(displayText, color = color, textStyle = textStyle)
        }
    }
}

@Composable
internal fun rememberInputCursorVisible(value: TextInputValue, active: Boolean): Boolean {
    var cursorVisible by remember(active, value) { mutableStateOf(true) }
    LaunchedEffect(active, value) {
        if (active) {
            while (true) {
                delay(500.milliseconds)
                cursorVisible = !cursorVisible
            }
        }
    }

    return cursorVisible
}
