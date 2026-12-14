package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.AnsiLevel
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.MosaicSnapshots
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.component.fillButtonWidth
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.theme.AppTheme
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class TextButtonTest {
    @Test
    fun `filled buttons center labels in terminal cells`() = runTest {
        runMosaicTest(MosaicSnapshots) {
            try {
                val snapshot = setContentAndSnapshot {
                    AppTheme {
                        Column {
                            TextButton("Save", modifier = Modifier.width(10).fillButtonWidth(), onClick = {})
                            TextButton("保存", modifier = Modifier.width(11).fillButtonWidth(), onClick = {})
                            TextButton("Save", modifier = Modifier.width(6).fillButtonWidth(), onClick = {})
                            TextButton("Save", onClick = {})
                        }
                    }
                }.draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)

                assertEquals(
                    listOf("[  Save  ]", "[  保存   ]", "[Save]", "[ Save ]"),
                    snapshot.lines().take(4).map { it.trimEnd() },
                )
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `navigation skips disabled buttons and activation uses the latest callback`() = runTest {
        var count by mutableStateOf(0)
        var step by mutableStateOf(1)
        var exited by mutableStateOf(false)
        runMosaicTest {
            setContentAndSnapshot {
                AppTheme {
                    val navigation = rememberFocusNavigation(
                        axis = FocusAxis.Vertical,
                        onExit = { exited = true },
                    )
                    FocusNavigationGroup(navigation) {
                        Column {
                            val currentStep = step
                            TextButton("First", onClick = { count += currentStep }, focusOrder = 0, autoFocus = true)
                            TextButton("Disabled", onClick = { error("Disabled button activated") }, enabled = false, focusOrder = 1)
                            TextButton("Last", onClick = { count += 10 }, focusOrder = 2)
                            Text("$count/$step/$exited")
                        }
                    }
                }
            }
            sendKeyEvent(KeyboardEvent(13))
            awaitSnapshot()
            assertEquals(1, count)

            step = 2
            awaitSnapshot()
            sendKeyEvent(KeyboardEvent(' '.code))
            awaitSnapshot()
            assertEquals(3, count)

            sendKeyEvent(KeyboardEvent(KeyboardEvent.Down))
            assertTrue(awaitSnapshot().contains("> Last"))
            sendKeyEvent(KeyboardEvent(KeyboardEvent.Down))
            runCurrent()
            sendKeyEvent(KeyboardEvent(13))
            awaitSnapshot()
            assertEquals(13, count)

            sendKeyEvent(KeyboardEvent(KeyboardEvent.Up))
            assertTrue(awaitSnapshot().contains("> First"))
            sendKeyEvent(KeyboardEvent(9))
            assertTrue(awaitSnapshot().contains("> Last"))
            sendKeyEvent(KeyboardEvent(27))
            awaitSnapshot()
            assertTrue(exited)
        }
    }
}
