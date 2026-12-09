package com.lmalecic.iis.client.ui

import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.AnsiLevel
import com.jakewharton.mosaic.testing.MosaicSnapshots
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.text.buildAnnotatedString
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.wrapped
import com.jakewharton.mosaic.ui.emptyCellPlaceholder
import com.jakewharton.mosaic.ui.textAlign
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FillEmptySpaceTest {
    @Test
    fun `wrapped text fills each row without styling the label`() = runTest {
        runMosaicTest(MosaicSnapshots) {
            val value = "Hello界 \n\nHi"
            val modifier = Modifier.width(5).wrapped().emptyCellPlaceholder(
                color = Color.Green,
                background = Color.Blue,
            )
            val mosaic = setContentAndSnapshot {
                Column {
                    Text(value, modifier)
                    Text(buildAnnotatedString { append(value) }, modifier)
                }
            }

            val expected = listOf("Hello", "界 ..", ".....", "Hi...")
            assertEquals(expected + expected, mosaic.draw().render(AnsiLevel.NONE, false).lines())

            val styled = mosaic.draw().render(AnsiLevel.TRUECOLOR, false).lines()
            for (offset in listOf(0, 4)) {
                assertEquals("Hello", styled[offset])
                assertTrue(styled[offset + 1].startsWith("界 \u001b["))
                assertTrue(styled[offset + 3].startsWith("Hi\u001b["))
                assertTrue(styled[offset + 3].contains("..."))
            }
        }
    }

    @Test
    fun `alignment positions each wrapped line and fills both gaps`() = runTest {
        runMosaicTest {
            val modifier = Modifier.width(6).wrapped().emptyCellPlaceholder()
            val snapshot = setContentAndSnapshot {
                Column {
                    Text("Hello!界", modifier.textAlign(Alignment.CenterHorizontally))
                    Text(
                        buildAnnotatedString { append("Hi") },
                        modifier.textAlign(Alignment.End),
                    )
                }
            }

            assertEquals(listOf("Hello!", "..界..", "....Hi"), snapshot.lines())
        }
    }
}
