package com.lmalecic.iis.client.ui

import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.ui.component.Table
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TableAlignmentTest {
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
