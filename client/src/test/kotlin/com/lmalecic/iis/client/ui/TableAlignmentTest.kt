package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.AnsiLevel
import com.jakewharton.mosaic.testing.MosaicSnapshots
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.ui.component.Table
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.state.ScrollState
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TableAlignmentTest {
    @Test
    fun `fitted column counts terminal cells and uses rows outside the viewport`() = runTest {
        var items by mutableStateOf(listOf("1", "9", "保存"))
        val scroll = ScrollState()

        runMosaicTest(MosaicSnapshots) {
            try {
                val initial = setContentAndSnapshot {
                    Table(
                        items = items,
                        modifier = Modifier.width(20).height(3),
                        bodyModifier = Modifier.verticalScroll(scroll, showOverflow = false),
                    ) {
                        val padded = Modifier.fillMaxWidth().padding(right = 1).wrapped()
                        column(
                            fitContents = true,
                            header = { Text("#", modifier = padded) },
                            cell = { Text(it, modifier = padded) },
                        )
                        column(
                            header = { Text("Name") },
                            cell = { Text("Field") },
                        )
                    }
                }
                fun check(snapshot: String, expected: List<String>) {
                    assertEquals(expected, snapshot.lines().take(3).map(String::trimEnd))
                }

                check(
                    initial.draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false),
                    listOf("#    Name", "1    Field", "9    Field"),
                )

                scroll.scrollTo(1)
                check(
                    awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false),
                    listOf("#    Name", "9    Field", "保存 Field"),
                )

                items = listOf("1", "9")
                check(
                    awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false),
                    listOf("# Name", "1 Field", "9 Field"),
                )
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `header override and shared body alignment position content independently`() = runTest {
        runMosaicTest {
            val snapshot = setContentAndSnapshot {
                Table(items = listOf("Value"), modifier = Modifier.width(12)) {
                    column(
                        alignment = Alignment.TopEnd,
                        headerAlignment = Alignment.TopCenter,
                        header = { Text("Head") },
                        cell = { Text(it) },
                    )
                }
            }
            assertEquals(listOf("    Head", "       Value"), snapshot.lines().map(String::trimEnd))
        }
    }
}
