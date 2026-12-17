package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import com.jakewharton.mosaic.layout.IntrinsicMeasurable
import com.jakewharton.mosaic.layout.LayoutModifier
import com.jakewharton.mosaic.layout.Measurable
import com.jakewharton.mosaic.layout.MeasureResult
import com.jakewharton.mosaic.layout.MeasureScope
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.layout
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.unit.Constraints
import com.jakewharton.mosaic.ui.unit.constrainWidth

internal data class TableColumn<T>(
    val header: @Composable () -> Unit,
    val cell: @Composable (T) -> Unit,
    val modifier: Modifier,
    val weight: Float,
    val fitContents: Boolean,
    val headerAlignment: Alignment,
    val cellAlignment: Alignment,
)

class TableScope<T> internal constructor() {
    internal val columns = mutableListOf<TableColumn<T>>()

    /**
     * With [fitContents], the widest header or body cell sets this column's width.
     * Other columns split the remaining width by [weight].
     */
    fun column(
        header: @Composable () -> Unit,
        cell: @Composable (item: T) -> Unit,
        modifier: Modifier = Modifier,
        weight: Float = 1f,
        alignment: Alignment = Alignment.TopStart,
        headerAlignment: Alignment = alignment,
        cellAlignment: Alignment = alignment,
        fitContents: Boolean = false,
    ) {
        if (!fitContents) require(weight.isFinite() && weight > 0f) { "Column weight must be positive and finite" }
        columns += TableColumn(header, cell, modifier, weight, fitContents, headerAlignment, cellAlignment)
    }
}

/**
 * [bodyModifier] applies below the header, so the body can scroll independently.
 * [spanAfterFirst] gives the second cell the remaining row width, skipping later cells.
 */
@Composable
fun <T> Table(
    items: List<T>,
    modifier: Modifier = Modifier,
    bodyModifier: Modifier = Modifier,
    rowModifier: @Composable (index: Int, item: T) -> Modifier = { _, _ -> Modifier },
    emptyContent: @Composable () -> Unit = {},
    rowKey: ((T) -> Any)? = null,
    spanAfterFirst: (T) -> Boolean = { false },
    content: TableScope<T>.() -> Unit,
) {
    val columns = TableScope<T>().apply(content).columns
    val fittedColumns = columns.map { it.fitContents }
    val widths = remember(fittedColumns) {
        if (fittedColumns.any { it }) FittedColumnWidths(fittedColumns) else null
    }
    val tableModifier = if (widths == null) modifier else modifier.layout { measurable, constraints ->
        widths.calculate(measurable, constraints.maxWidth)
        val table = measurable.measure(constraints)
        layout(table.width, table.height) { table.place(0, 0) }
    }
    Column(modifier = tableModifier) {
        TableRow(columns, widths, alignment = { it.headerAlignment }) { it.header() }

        Column(modifier = bodyModifier.fillMaxWidth()) {
            if (items.isEmpty()) {
                emptyContent()
            } else {
                items.forEachIndexed { index, item ->
                    key(rowKey?.invoke(item) ?: index) {
                        TableRow(
                            columns,
                            widths,
                            modifier = rowModifier(index, item),
                            spanAfterFirst = spanAfterFirst(item),
                            alignment = { it.cellAlignment },
                        ) { it.cell(item) }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> TableRow(
    columns: List<TableColumn<T>>,
    widths: FittedColumnWidths?,
    modifier: Modifier = Modifier,
    spanAfterFirst: Boolean = false,
    alignment: (TableColumn<T>) -> Alignment,
    cell: @Composable (TableColumn<T>) -> Unit,
) {
    Row(modifier.fillMaxWidth()) {
        val visibleColumns = if (spanAfterFirst) columns.take(2) else columns
        visibleColumns.forEachIndexed { index, column ->
            val cellModifier = if (spanAfterFirst && index == 1) {
                val remainingWeight = columns.drop(1).filterNot { it.fitContents }.sumOf { it.weight.toDouble() }.toFloat()
                Modifier.weight(remainingWeight.takeIf { it > 0f } ?: 1f)
            } else {
                val weight = if (column.fitContents) Modifier else Modifier.weight(column.weight)
                val sizing = if (widths == null) Modifier else TableCellWidth(widths, index, column.fitContents)
                weight.then(sizing)
            }
            Box(
                modifier = cellModifier.then(column.modifier),
                contentAlignment = alignment(column),
            ) {
                cell(column)
            }
        }
    }
}

/** Shares one intrinsic width pass between the header and the scrollable body. */
private class FittedColumnWidths(private val fittedColumns: List<Boolean>) {
    private val cells = IntArray(fittedColumns.size)
    var collecting = false
        private set

    operator fun get(column: Int): Int = cells[column]

    fun record(column: Int, width: Int) {
        cells[column] = maxOf(cells[column], width)
    }

    fun calculate(table: IntrinsicMeasurable, maxWidth: Int) {
        cells.fill(0)
        collecting = true
        try {
            table.maxIntrinsicWidth(Constraints.Infinity)
        } finally {
            collecting = false
        }

        // At a constrained width, keep at least one cell per weighted column when possible.
        var remaining = (maxWidth - fittedColumns.count { !it }).coerceAtLeast(0)
        for (index in cells.indices) {
            cells[index] = cells[index].coerceAtMost(remaining)
            remaining -= cells[index]
        }
    }
}

private data class TableCellWidth(
    val widths: FittedColumnWidths,
    val index: Int,
    val fitted: Boolean,
) : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val cellConstraints = if (fitted) {
            val width = constraints.constrainWidth(widths[index])
            constraints.copy(minWidth = width, maxWidth = width)
        } else {
            constraints
        }
        val cell = measurable.measure(cellConstraints)
        return layout(cell.width, cell.height) { cell.place(0, 0) }
    }

    override fun maxIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int): Int {
        if (!widths.collecting) return measurable.maxIntrinsicWidth(height)
        if (!fitted) return 0

        val width = measurable.maxIntrinsicWidth(Constraints.Infinity)
        widths.record(index, width)
        return width
    }

    override fun maxIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int): Int =
        if (widths.collecting) 0 else measurable.maxIntrinsicHeight(width)
}
