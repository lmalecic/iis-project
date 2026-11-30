package com.lmalecic.iis.client.ui

import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Column
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.screen.ImportPreview
import com.lmalecic.iis.client.ui.theme.AppTheme
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ImportPreviewTest {
    @Test
    fun `preview displays the continuation of a line wider than its viewport`() = runTest {
        runMosaicTest {
            try {
                val snapshot = setContentAndSnapshot {
                    AppTheme {
                        ImportPreview(
                            "first12345678901234567890last",
                            modifier = Modifier.width(16).height(7),
                        )
                    }
                }
                assertTrue("first" in snapshot)
                assertTrue("last" in snapshot)
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `one focused preview scrolls a multiline text by row and page`() = runTest {
        val preview = (1..20).joinToString("\n") { "Line ${it.toString().padStart(2, '0')}" }

        runMosaicTest {
            try {
                val initial = setContentAndSnapshot {
                    AppTheme {
                        FocusNavigationGroup(rememberFocusNavigation(FocusAxis.Vertical)) {
                            Column(Modifier.height(8)) {
                                TextButton("Choose a file", onClick = {}, autoFocus = true)
                                ImportPreview(preview, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                assertTrue("Line 01" in initial)
                assertFalse("Line 08" in initial)

                sendKeyEvent(KeyboardEvent(KeyboardEvent.Down))
                awaitSnapshot()
                sendKeyEvent(KeyboardEvent(KeyboardEvent.Down))
                val scrolled = awaitSnapshot()
                assertFalse("Line 01" in scrolled)
                assertTrue("Line 05" in scrolled)

                sendKeyEvent(KeyboardEvent(KeyboardEvent.PageDown))
                assertTrue("Line 08" in awaitSnapshot())

                sendKeyEvent(KeyboardEvent(KeyboardEvent.PageUp))
                assertTrue("Line 05" in awaitSnapshot())

                sendKeyEvent(KeyboardEvent(KeyboardEvent.Up))
                assertTrue("Line 01" in awaitSnapshot())
            } finally {
                cancel()
            }
        }
    }
}
