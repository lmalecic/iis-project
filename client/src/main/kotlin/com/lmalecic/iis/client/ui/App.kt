package com.lmalecic.iis.client.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import com.jakewharton.mosaic.LocalTerminalState
import com.jakewharton.mosaic.focus.focusGroup
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Arrangement
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Column
import com.lmalecic.iis.client.ui.component.ControlsHelpBar
import com.lmalecic.iis.client.ui.component.Header
import com.lmalecic.iis.client.ui.component.Navbar
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigation
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.navigation.ControlsHelp
import com.lmalecic.iis.client.ui.navigation.Destination
import com.lmalecic.iis.client.ui.navigation.FocusedControlsHelp
import com.lmalecic.iis.client.ui.navigation.LocalFocusedControlsHelp
import com.lmalecic.iis.client.ui.viewmodel.ScreenViewModels
import kotlinx.coroutines.flow.first

@Composable
fun App() {
    val scope = rememberCoroutineScope()
    val viewModels = remember(scope) { ScreenViewModels(scope) }
    DisposableEffect(viewModels) {
        onDispose { viewModels.close() }
    }

    AppContent { destination -> destination.content(viewModels) }
}

@Composable
internal fun AppContent(screen: @Composable (Destination) -> Unit) {
    var destination by remember { mutableStateOf(Destination.entries.first()) }
    var screenNavigation by remember { mutableStateOf<FocusNavigation?>(null) }
    var pendingEntry by remember { mutableStateOf<Destination?>(null) }
    val lastFocus = remember { mutableMapOf<Destination, List<Int>>() }
    val navbarNavigation = rememberFocusNavigation(FocusAxis.Horizontal)
    val terminal = LocalTerminalState.current
    val help = remember { FocusedControlsHelp() }

    CompositionLocalProvider(LocalFocusedControlsHelp provides help) {
        Column(
            modifier = Modifier.width(terminal.size.columns)
                .height((terminal.size.rows - 1).coerceAtLeast(0))
                .padding(horizontal = 2),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(1),
            ) {
                Header()
                Navbar(
                    selected = destination,
                    onSelect = { next ->
                        screenNavigation?.currentPath()?.takeIf { it.isNotEmpty() }?.let {
                            lastFocus[destination] = it
                        }
                        destination = next
                        pendingEntry = next
                    },
                    onTabBlur = { if (pendingEntry == it) pendingEntry = null },
                    onCancelEntry = { pendingEntry = null },
                    navigation = navbarNavigation,
                )
                key(destination) {
                    val navigation = rememberFocusNavigation(
                        axis = FocusAxis.Vertical,
                        onExit = { navbarNavigation.requestFocus(destination.ordinal) },
                    )
                    SideEffect { screenNavigation = navigation }
                    LaunchedEffect(pendingEntry, navigation) {
                        if (pendingEntry != destination) return@LaunchedEffect
                        while (pendingEntry == destination) {
                            snapshotFlow { navigation.hasTargets() }.first { it }
                            // A registered row can take another layout pass to become focusable.
                            withFrameNanos { }
                            if (pendingEntry == destination && navigation.requestPath(lastFocus[destination].orEmpty())) {
                                pendingEntry = null
                            }
                        }
                    }
                    FocusNavigationGroup(navigation) {
                        Box(Modifier.fillMaxWidth().weight(1f).focusGroup()) {
                            screen(destination)
                        }
                    }
                }
            }
            ControlsHelpBar(
                controls = help.controls + ControlsHelp.application,
                modifier = Modifier.padding(left = 1),
            )
        }
    }
}
