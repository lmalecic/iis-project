package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.focus.rememberFocusRequester
import com.lmalecic.iis.client.ui.screen.ImportScreenContent
import com.lmalecic.iis.client.ui.theme.AppTheme
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ImportNavigationTest {
    @Test
    fun `arrows stay within their pane or switch panes at the shared edge`() = runTest {
        var selectedPath by mutableStateOf<String?>(null)
        var frame by mutableIntStateOf(0)
        val preview = (1..20).joinToString("\n") { "Line ${it.toString().padStart(2, '0')}" }

        runMosaicTest {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        val navbarFocus = rememberFocusRequester()
                        val navigation = rememberFocusNavigation(
                            FocusAxis.Vertical,
                            exitAtStart = true,
                            onExit = { navbarFocus.requestFocus() },
                        )
                        Column(Modifier.width(72).height(12)) {
                            Text("$frame")
                            TextButton(
                                "Enter Import",
                                { navigation.requestFirst() },
                                autoFocus = true,
                                focusRequester = navbarFocus,
                            )
                            Box(Modifier.weight(1f)) {
                                FocusNavigationGroup(navigation) {
                                    ImportScreenContent(
                                        selectedPath = selectedPath,
                                        preview = preview,
                                        previewPlaceholder = false,
                                        pickerOpen = false,
                                        importStatus = null,
                                        onChooseFile = {},
                                        onConfirm = {},
                                    )
                                }
                            }
                        }
                    }
                }

                suspend fun press(key: Int, changesFocusOrScroll: Boolean = true): String {
                    sendKeyEvent(KeyboardEvent(key))
                    if (!changesFocusOrScroll) {
                        frame++
                        awaitSnapshot()
                        frame++
                    }
                    return awaitSnapshot()
                }

                assertTrue("> Choose File..." in press(13))
                assertTrue("> Choose File..." in press(KeyboardEvent.Left, changesFocusOrScroll = false))
                assertTrue("> Choose File..." in press(KeyboardEvent.Down, changesFocusOrScroll = false))

                selectedPath = "sample.json"
                awaitSnapshot()
                assertTrue("> Choose File..." in press(KeyboardEvent.Up, changesFocusOrScroll = false))
                assertTrue("> Confirm" in press(KeyboardEvent.Down))
                assertTrue("> Confirm" in press(KeyboardEvent.Down, changesFocusOrScroll = false))

                assertFalse("> Confirm" in press(KeyboardEvent.Right))
                assertFalse("> Confirm" in press(KeyboardEvent.Right, changesFocusOrScroll = false))
                assertFalse("> Confirm" in press(KeyboardEvent.Up, changesFocusOrScroll = false))
                assertFalse("Line 01" in press(KeyboardEvent.Down))

                assertTrue("> Confirm" in press(KeyboardEvent.Left))
                assertTrue("> Choose File..." in press(KeyboardEvent.Up))
                assertTrue("> Choose File..." in press(KeyboardEvent.Left, changesFocusOrScroll = false))

                assertTrue("> Enter Import" in press(27))
                assertTrue("> Choose File..." in press(13))
                assertFalse("> Choose File..." in press(KeyboardEvent.Right))
                assertTrue("> Enter Import" in press(27))
            } finally {
                cancel()
            }
        }
    }
}
