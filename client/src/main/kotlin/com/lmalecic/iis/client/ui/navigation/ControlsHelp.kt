package com.lmalecic.iis.client.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.jakewharton.mosaic.focus.focusGroup
import com.jakewharton.mosaic.focus.onFocusChanged
import com.jakewharton.mosaic.modifier.Modifier

/** A displayed shortcut and its action. */
data class ControlHelp(val keybind: String, val label: String)

object ControlsHelp {
    val application: List<ControlHelp> = listOf(ControlHelp("Ctrl+C", "Exit"))

    val navbar: List<ControlHelp> = listOf(
        ControlHelp("←/→", "Focus tab"),
        ControlHelp("↵", "Open tab"),
        ControlHelp("Esc", "Cancel tab selection"),
    )
}

internal class FocusedControlsHelp {
    private class Entry(val owner: Any, val controls: List<ControlHelp>)

    private val current = mutableStateOf<Entry?>(null)
    val controls: List<ControlHelp>
        get() = current.value?.controls.orEmpty()

    fun publish(owner: Any, controls: List<ControlHelp>) {
        val entry = current.value
        if (entry?.owner !== owner || entry.controls != controls) {
            current.value = Entry(owner, controls)
        }
    }

    fun clear(owner: Any) {
        if (current.value?.owner === owner) current.value = null
    }
}

internal val LocalFocusedControlsHelp = staticCompositionLocalOf<FocusedControlsHelp?> { null }

/** Publishes these hints while this focus group or one of its descendants has focus. */
@Composable
internal fun Modifier.focusControls(controls: List<ControlHelp>): Modifier {
    val help = LocalFocusedControlsHelp.current ?: return focusGroup()
    val owner = remember { Any() }
    val focused = remember { mutableStateOf(false) }
    DisposableEffect(help, owner) {
        onDispose { help.clear(owner) }
    }
    SideEffect {
        if (focused.value) help.publish(owner, controls)
    }
    return onFocusChanged { state ->
        focused.value = state.hasFocus
        if (state.hasFocus) help.publish(owner, controls) else help.clear(owner)
    }.focusGroup()
}
