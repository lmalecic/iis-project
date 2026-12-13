package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import com.jakewharton.mosaic.layout.drawBehind
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Row

internal data class TableColumn<T>(
    val header: @Composable () -> Unit,
    val cell: @Composable (T) -> Unit,
    val modifier: Modifier,
    val weight: Float,
    val headerAlignment: Alignment,
    val cellAlignment: Alignment,
)

class TableScope<T> internal constructor() {
    internal val columns = mutableListOf<TableColumn<T>>()

    fun column(
        header: @Composable () -> Unit,
        cell: @Composable (item: T) -> Unit,
        modifier: Modifier = Modifier,
        weight: Float = 1f,
        alignment: Alignment = Alignment.TopStart,
        headerAlignment: Alignment = alignment,
        cellAlignment: Alignment = alignment,
    ) {
        require(weight.isFinite() && weight > 0f) { "Column weight must be positive and finite" }
        columns += TableColumn(header, cell, modifier, weight, headerAlignment, cellAlignment)
    }
}

/** [bodyModifier] applies below the header, so the body can scroll independently. */
@Composable
fun <T> Table(
    items: List<T>,
    modifier: Modifier = Modifier,
    bodyModifier: Modifier = Modifier,
    rowModifier: @Composable (index: Int, item: T) -> Modifier = { _, _ -> Modifier },
    emptyContent: @Composable () -> Unit = {},
    content: TableScope<T>.() -> Unit,
) {
    val columns = TableScope<T>().apply(content).columns
    Column(modifier = modifier) {
        TableRow(columns, alignment = { it.headerAlignment }) { it.header() }

        Column(modifier = bodyModifier.fillMaxWidth()) {
            if (items.isEmpty()) {
                emptyContent()
            } else {
                items.forEachIndexed { index, item ->
                    TableRow(
                        columns,
                        modifier = rowModifier(index, item),
                        alignment = { it.cellAlignment },
                    ) { it.cell(item) }
                }
            }
        }
    }
}

@Composable
private fun <T> TableRow(
    columns: List<TableColumn<T>>,
    modifier: Modifier = Modifier,
    alignment: (TableColumn<T>) -> Alignment,
    cell: @Composable (TableColumn<T>) -> Unit,
) {
    Row(modifier.fillMaxWidth()) {
        columns.forEach { column ->
            Box(
                modifier = Modifier.weight(column.weight).then(column.modifier),
                contentAlignment = alignment(column),
            ) {
                cell(column)
            }
        }
    }
}
