package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.contenttype.ContentTypeImportClient
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.screen.ImportPreview
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.client.ui.viewmodel.ImportViewModel
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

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
    fun `one focused preview scrolls by row and page and restores its position`(@TempDir tempDir: Path) = runTest {
        val preview = (1..20).joinToString("\n") { "Line ${it.toString().padStart(2, '0')}" }
        val file = tempDir.resolve("sample.json").toFile().apply { writeText(preview) }
        val client = object : ContentTypeImportClient {
            override suspend fun importFile(file: File): ContentTypeDto =
                error("Preview should not submit an import")
        }
        val viewModel = ImportViewModel(this, client, StandardTestDispatcher(testScheduler))
        viewModel.selectFile(file)
        testScheduler.runCurrent()
        assertEquals(preview, viewModel.previewText)
        var showPreview by mutableStateOf(true)

        runMosaicTest {
            try {
                val initial = setContentAndSnapshot {
                    AppTheme {
                        FocusNavigationGroup(rememberFocusNavigation(FocusAxis.Vertical)) {
                            Column(Modifier.height(8)) {
                                TextButton("Choose a file", onClick = {}, autoFocus = true)
                                if (showPreview) {
                                    ImportPreview(
                                        value = viewModel.preview,
                                        scroll = viewModel.previewScroll,
                                        modifier = Modifier.weight(1f),
                                    )
                                } else {
                                    Text("Home")
                                }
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

                sendKeyEvent(KeyboardEvent(KeyboardEvent.PageDown))
                val beforeSwitch = awaitSnapshot()
                val position = viewModel.previewScroll.value
                assertTrue(position > 0)

                showPreview = false
                assertTrue("Home" in awaitSnapshot())
                showPreview = true
                val restored = awaitSnapshot()
                assertFalse("Line 01" in restored)
                assertEquals(beforeSwitch.lines().filter { "Line " in it }, restored.lines().filter { "Line " in it })
                assertEquals(file, viewModel.selectedFile)
                assertEquals(position, viewModel.previewScroll.value)
            } finally {
                cancel()
            }
        }
    }
}
