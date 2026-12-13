package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.lmalecic.iis.client.ui.screen.HomePanes
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HomeNavigationTest {
    @Test
    fun `home uses Enter and Escape to move between focus levels`() = runTest {
        val rows = listOf(
            ContentTypeDto(id = "article"),
            ContentTypeDto(
                id = "person",
                fields = mutableListOf(SymbolFieldDto(id = "firstName"), SymbolFieldDto(id = "lastName")),
            ),
        )
        var selected by mutableStateOf<ContentTypeDto?>(null)
        var frame by mutableIntStateOf(0)

        runMosaicTest(MosaicSnapshots) {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        val navbar = rememberFocusRequester()
                        val navigation = rememberFocusNavigation(
                            FocusAxis.Vertical,
                            onExit = { navbar.requestFocus() },
                        )
                        Column(Modifier.width(100).height(12)) {
                            Text("$frame")
                            TextButton(
                                text = "Home tab",
                                onClick = { navigation.requestFirst() },
                                autoFocus = true,
                                focusRequester = navbar,
                            )
                            Box(Modifier.weight(1f)) {
                                FocusNavigationGroup(navigation) {
                                    HomePanes(
                                        results = rows,
                                        selectedRow = selected,
                                        status = Status.Success(),
                                        resultsScroll = remember { ScrollState() },
                                        fieldsScroll = remember { ScrollState() },
                                        onRowSelected = { selected = it },
                                    )
                                }
                            }
                        }
                    }
                }

                fun highlighted(snapshot: String, label: String): Boolean =
                    Regex("\\u001B\\[[0-9;]*48;[0-9;]*m${Regex.escape(label)}").containsMatchIn(snapshot)

                suspend fun press(key: Int, atBoundary: Boolean = false): String {
                    sendKeyEvent(KeyboardEvent(key))
                    if (atBoundary) {
                        testScheduler.runCurrent()
                        frame++
                    }
                    return awaitSnapshot().draw().render(AnsiLevel.TRUECOLOR, supportsKittyUnderlines = false)
                }

                assertTrue(highlighted(press(13), "article"))
                assertTrue(highlighted(press(KeyboardEvent.Right, atBoundary = true), "article"))
                assertTrue(highlighted(press(KeyboardEvent.Down), "person"))
                assertTrue(highlighted(press(KeyboardEvent.Down, atBoundary = true), "person"))

                val stillOnContentTypes = press(KeyboardEvent.Right, atBoundary = true)
                assertTrue(highlighted(stillOnContentTypes, "person"), stillOnContentTypes)
                assertFalse(highlighted(stillOnContentTypes, "firstName"), stillOnContentTypes)

                val enteredFields = press(13)
                assertTrue(highlighted(enteredFields, "person"), enteredFields)
                assertTrue(highlighted(enteredFields, "firstName"), enteredFields)

                val lastField = press(KeyboardEvent.Down)
                assertTrue(highlighted(lastField, "person"), lastField)
                assertTrue(highlighted(lastField, "lastName"), lastField)
                assertTrue(highlighted(press(KeyboardEvent.Down, atBoundary = true), "lastName"))
                assertTrue(highlighted(press(KeyboardEvent.Left, atBoundary = true), "lastName"))
                press(27).let {
                    assertTrue(highlighted(it, "person"), it)
                    assertFalse(highlighted(it, "lastName"), it)
                    assertTrue("lastName" in it, it)
                }
                assertTrue(highlighted(press(13), "lastName"))
                assertTrue(highlighted(press(27), "person"))
                press(27).let {
                    assertTrue(highlighted(it, "[ Home tab ]"), it)
                    assertFalse(highlighted(it, "person"), it)
                }
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `footer follows Home focus and keeps the global shortcut last`() = runTest {
        val contentType = ContentTypeDto(
            id = "person",
            fields = mutableListOf(SymbolFieldDto(id = "name")),
        )
        var selected by mutableStateOf<ContentTypeDto?>(null)
        val resultsScroll = ScrollState()
        val fieldsScroll = ScrollState()

        runMosaicTest {
            try {
                val initial = setContentAndSnapshot {
                    AppTheme {
                        AppContent {
                            HomePanes(
                                results = listOf(contentType),
                                selectedRow = selected,
                                status = Status.Success(),
                                resultsScroll = resultsScroll,
                                fieldsScroll = fieldsScroll,
                                onRowSelected = { selected = it },
                            )
                        }
                    }
                }

                fun checkFooter(snapshot: String, expected: String, absent: String) {
                    assertTrue(snapshot.trimEnd().endsWith("Ctrl+C Exit"), snapshot)
                    assertTrue(expected in snapshot, snapshot)
                    assertFalse(absent in snapshot, snapshot)
                }

                suspend fun press(key: Int, expected: String, absent: String) {
                    sendKeyEvent(KeyboardEvent(key))
                    var snapshot = awaitSnapshot()
                    repeat(4) {
                        if (expected !in snapshot || absent in snapshot) {
                            snapshot = try {
                                awaitSnapshot()
                            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                                throw AssertionError("Expected $expected in:\n$snapshot", e)
                            }
                        }
                    }
                    checkFooter(snapshot, expected, absent)
                }

                checkFooter(if ("Focus tab" in initial) initial else awaitSnapshot(), "Focus tab", "Browse content types")
                press(13, "Enter fields", "Focus tab")
                press(13, "Browse fields", "Enter fields")
                press(27, "Enter fields", "Browse fields")
                press(27, "Focus tab", "Browse content types")
            } finally {
                cancel()
            }
        }
    }
}
