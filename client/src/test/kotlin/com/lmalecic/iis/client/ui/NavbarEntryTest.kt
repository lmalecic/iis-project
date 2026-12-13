package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.navigation.Destination
import com.lmalecic.iis.client.ui.theme.AppTheme
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NavbarEntryTest {
    @Test
    fun `Enter waits for screen rows and restores the last focused row on return`() = runTest {
        var homeReady by mutableStateOf(false)
        var focused by mutableStateOf<String?>(null)
        var frame by mutableIntStateOf(0)

        runMosaicTest {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        AppContent { destination ->
                            val rows = when (destination) {
                                Destination.Home -> listOf("First", "Second")
                                Destination.Import -> listOf("Choose file")
                                Destination.WeatherGrpc -> emptyList()
                            }
                            val navigation = rememberFocusNavigation(FocusAxis.Vertical)
                            FocusNavigationGroup(navigation, orderInParent = 0) {
                                Column {
                                    rows.forEachIndexed { index, label ->
                                        Text(
                                            value = label,
                                            modifier = Modifier
                                                .height(if (destination == Destination.Home && !homeReady) 0 else 1)
                                                .navigationFocusable(
                                                    order = index,
                                                    onFocusChanged = {
                                                        if (it.isFocused) focused = label
                                                        else if (focused == label) focused = null
                                                    },
                                                ),
                                        )
                                    }
                                    Text("Focus: ${focused ?: "navbar"} [$frame]")
                                }
                            }
                        }
                    }
                }

                suspend fun press(key: Int): String {
                    sendKeyEvent(KeyboardEvent(key))
                    frame++
                    return awaitSnapshot()
                }

                suspend fun awaitFocus(label: String) {
                    repeat(5) {
                        val snapshot = awaitSnapshot()
                        if ("Focus: $label [" in snapshot) return
                        assertTrue(it < 4, "Expected focus on $label:\n$snapshot")
                    }
                }

                press(13)
                repeat(3) {
                    frame++
                    assertTrue("Focus: navbar [" in awaitSnapshot())
                }
                homeReady = true
                awaitFocus("First")
                assertTrue("Focus: First [" in press(KeyboardEvent.Up))

                sendKeyEvent(KeyboardEvent(KeyboardEvent.Down))
                awaitFocus("Second")
                sendKeyEvent(KeyboardEvent(27))
                awaitFocus("navbar")
                assertTrue("Focus: navbar [" in press(KeyboardEvent.Down))

                press(KeyboardEvent.Right)
                sendKeyEvent(KeyboardEvent(13))
                awaitFocus("Choose file")
                sendKeyEvent(KeyboardEvent(27))
                awaitFocus("navbar")

                press(KeyboardEvent.Left)
                sendKeyEvent(KeyboardEvent(13))
                awaitFocus("Second")
            } finally {
                cancel()
            }
        }
    }
}
