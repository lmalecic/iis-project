package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Arrangement
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.lmalecic.iis.client.ui.focus.FocusNavigation
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.navigation.ControlsHelp
import com.lmalecic.iis.client.ui.navigation.Destination
import com.lmalecic.iis.client.ui.navigation.focusControls
import com.lmalecic.iis.client.ui.theme.AppTheme

@Composable
fun Navbar(
    selected: Destination,
    onSelect: (Destination) -> Unit,
    navigation: FocusNavigation,
    modifier: Modifier = Modifier,
    onTabBlur: (Destination) -> Unit = {},
    onCancelEntry: () -> Unit = {},
) {
    FocusNavigationGroup(navigation) {
        Row(
            modifier = modifier.fillMaxWidth().focusControls(ControlsHelp.navbar),
            horizontalArrangement = Arrangement.Center,
        ) {
            Destination.entries.forEach { destination ->
                var focused by remember(destination) { mutableStateOf(false) }
                Text(
                    value = "[ ${destination.label} ]",
                    background = if (focused) AppTheme.colorScheme.focused else Color.Unspecified,
                    textStyle = when {
                        focused -> TextStyle.Bold
                        destination == selected -> TextStyle.Bold
                        else -> TextStyle.Dim
                    },
                    modifier = Modifier.padding(horizontal = 1).navigationFocusable(
                        order = destination.ordinal,
                        autoFocus = destination == Destination.entries.first(),
                        onFocusChanged = {
                            val wasFocused = focused
                            focused = it.isFocused
                            if (wasFocused && !focused) onTabBlur(destination)
                        },
                        onKeyEvent = { event ->
                            if (event.ctrl || event.alt || event.shift) false else when (event.key) {
                                "Enter" -> { onSelect(destination); true }
                                "Escape" -> {
                                    onCancelEntry()
                                    navigation.requestFocus(selected.ordinal)
                                    true
                                }
                                else -> false
                            }
                        },
                    ),
                )
            }
        }
    }
}
