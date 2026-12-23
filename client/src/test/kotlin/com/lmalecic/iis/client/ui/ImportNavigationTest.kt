package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.AnsiLevel
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.MosaicSnapshots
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
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.theme.AppTheme
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ImportNavigationTest {
    @Test
    fun `controls lead down to preview and errors open to the right and scroll independently`() = runTest {
        var selectedPath by mutableStateOf<String?>(null)
        var focusConfirm by mutableStateOf(false)
        var importStatus by mutableStateOf<Status?>(null)
        var frame by mutableIntStateOf(0)
        val preview = (1..20).joinToString("\n") { "Line ${it.toString().padStart(2, '0')}" }
        val previewScroll = ScrollState()
        var choices = 0

        runMosaicTest(MosaicSnapshots) {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        val navbarFocus = rememberFocusRequester()
                        val navigation = rememberFocusNavigation(
                            FocusAxis.Vertical,
                            onExit = { navbarFocus.requestFocus() },
                        )
                        Column(Modifier.width(84).height(14)) {
                            Text("$frame")
                            TextButton(
                                "Enter Import",
                                onClick = { navigation.requestFirst() },
                                autoFocus = true,
                                focusRequester = navbarFocus,
                            )
                            Box(Modifier.weight(1f)) {
                                FocusNavigationGroup(navigation) {
                                    ImportScreenContent(
                                        selectedPath = selectedPath,
                                        preview = if (selectedPath == null) "Nothing to preview." else preview,
                                        previewPlaceholder = selectedPath == null,
                                        pickerOpen = false,
                                        importStatus = importStatus,
                                        onChooseFile = { choices++ },
                                        onConfirm = { importStatus = Status.InProgress() },
                                        previewScroll = previewScroll,
                                        focusConfirm = focusConfirm,
                                        onConfirmFocused = { focusConfirm = false },
                                    )
                                }
                            }
                        }
                    }
                }

                suspend fun press(key: Int? = null): String {
                    if (key != null) sendKeyEvent(KeyboardEvent(key))
                    testScheduler.runCurrent()
                    frame++
                    var rendered: String
                    do {
                        rendered = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    } while (rendered.lineSequence().first().trimEnd() != "$frame")
                    return rendered
                }

                val fullWidth = press(13)
                assertFalse("Errors ◆" in fullWidth, fullWidth)
                assertEquals(1, fullWidth.lines().first { "Preview ◆" in it }.count { it == '╭' })
                press(13) // Choose a file.
                assertEquals(1, choices)
                selectedPath = "sample.json"
                focusConfirm = true
                press()
                press(KeyboardEvent.Down) // Controls → Preview.
                press(KeyboardEvent.Down) // Scroll Preview.
                assertEquals(1, previewScroll.value)
                press(KeyboardEvent.Right) // No Errors pane.
                press(KeyboardEvent.Down)
                assertEquals(2, previewScroll.value)
                repeat(3) { press(KeyboardEvent.Up) } // Return to the top, then to the controls.

                val importing = press(13) // Returning from Preview restores Confirm.
                assertTrue("In progress..." in importing, importing)
                assertFalse("[ Choose file ]" in importing || "[ Confirm ]" in importing, importing)
                importStatus = Status.Error("Invalid file.", (1..16).map { "Issue $it" })
                val split = press()
                assertFalse("Invalid file." in split.lines().first { "sample.json" in it }, split)
                assertTrue("Invalid file." in split, split)
                assertEquals(56, split.lines().first { "Errors ◆" in it }.lastIndexOf('╭'))

                press(KeyboardEvent.Down) // Controls → Preview.
                press(KeyboardEvent.Right) // Preview → Errors.
                val scrolled = press(KeyboardEvent.PageDown)
                assertTrue("↑ ..." in scrolled && "Issue 4" in scrolled, scrolled)
                assertEquals(0, previewScroll.value)
                press(KeyboardEvent.Left) // Errors → Preview.
                press(KeyboardEvent.Down)
                assertEquals(1, previewScroll.value)
                repeat(2) { press(KeyboardEvent.Up) } // Back to controls.

                press(KeyboardEvent.Down)
                press(KeyboardEvent.Right)
                press(KeyboardEvent.PageUp) // Return to the top of Errors.
                press(KeyboardEvent.Up) // Errors → Controls.
                press(13)
                assertEquals(2, choices)

                focusConfirm = true // The picker returned the same path again.
                press()
                assertTrue("In progress..." in press(13))
                selectedPath = null
                importStatus = Status.Success("Import complete.")
                val imported = press()
                assertTrue("Import complete." in imported && "[ Choose file ]" in imported, imported)
                assertFalse("[ Confirm ]" in imported || "Errors ◆" in imported || "sample.json" in imported, imported)
                assertFalse("Please select" in imported, imported)
                importStatus = null
                val idle = press()
                assertTrue("Please select a .json or .xml file." in idle, idle)
                press(13) // Choose remains reachable after the progress control is removed.
                assertEquals(3, choices)
            } finally {
                cancel()
            }
        }
    }
}
