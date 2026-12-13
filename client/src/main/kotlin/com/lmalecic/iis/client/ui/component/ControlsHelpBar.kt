package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.ui.navigation.ControlHelp

/** Displays the supplied hints and wraps when the available width is narrow. */
@Composable
fun ControlsHelpBar(
    controls: List<ControlHelp>,
    modifier: Modifier = Modifier,
    separator: String = " | ",
) {
    if (controls.isEmpty()) return

    Text(
        value = controls.joinToString(separator) { "${it.keybind} ${it.label}" },
        modifier = modifier.wrapped(),
        textStyle = TextStyle.Dim,
    )
}
