@file:JvmName("Text")

package com.jakewharton.mosaic.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.jakewharton.mosaic.layout.DrawScope
import com.jakewharton.mosaic.layout.drawBehind
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.text.AnnotatedString
import com.jakewharton.mosaic.text.AnnotatedStringTextLayout
import com.jakewharton.mosaic.text.StringTextLayout
import com.jakewharton.mosaic.text.firstFittingTerminalEndIndex
import com.jakewharton.mosaic.text.takeFirstFittingTerminalWidth
import com.jakewharton.mosaic.text.terminalCellWidth
import com.jakewharton.mosaic.ui.unit.IntOffset
import com.jakewharton.mosaic.ui.unit.IntSize
import com.jakewharton.mosaic.ui.unit.constrainHeight
import com.jakewharton.mosaic.ui.unit.constrainWidth
import kotlin.jvm.JvmName

/**
 * Wraps [Text] at the available terminal width, keeping grapheme clusters and explicit line breaks
 * intact. With no width constraint, text keeps its natural width.
 */
public fun Modifier.wrapped(): Modifier = this then WrappedText

private object WrappedText : Modifier.Element

/** Aligns each rendered line of [Text] horizontally within the measured text width. */
public fun Modifier.textAlign(alignment: Alignment.Horizontal): Modifier = this then TextAlignment(alignment)

private data class TextAlignment(val alignment: Alignment.Horizontal) : Modifier.Element

private fun Modifier.lineAlignment(): Alignment.Horizontal =
	foldIn(Alignment.Start) { alignment, element ->
		if (element is TextAlignment) element.alignment else alignment
	}

/**
 * Fills unused cells on either side of each rendered line of [Text], including wrapped and empty
 * lines. Use a width modifier before this modifier to reserve space beyond the text's natural width.
 * [char] must occupy one terminal cell.
 */
public fun Modifier.emptyCellPlaceholder(
	char: Char = '.',
	color: Color = Color.Unspecified,
	background: Color = Color.Unspecified,
	textStyle: TextStyle = TextStyle.Dim,
): Modifier {
	require(char.toString().terminalCellWidth() == 1) { "Fill character must occupy one terminal cell" }
	return this then TextFill(char, color, background, textStyle)
}

private data class TextFill(
	val char: Char,
	val color: Color,
	val background: Color,
	val textStyle: TextStyle,
) : Modifier.Element

private fun Modifier.textFill(): TextFill? =
	foldIn(null as TextFill?) { fill, element -> if (element is TextFill) element else fill }

private fun DrawScope.placeLine(
	row: Int,
	line: String,
	alignment: Alignment.Horizontal,
	fill: TextFill?,
): Int {
	if (fill == null && alignment == Alignment.Start) return 0

	val lineWidth = line.terminalCellWidth()
	val freeWidth = (width - lineWidth).coerceAtLeast(0)
	val column = alignment.align(lineWidth, width).coerceIn(0, freeWidth)
	if (fill != null) {
		drawLineFill(row, 0, column, fill)
		drawLineFill(row, column + lineWidth, freeWidth - column, fill)
	}
	return column
}

private fun DrawScope.drawLineFill(row: Int, column: Int, count: Int, fill: TextFill) {
	if (count <= 0) return

	drawRect(
		char = fill.char,
		foreground = fill.color,
		background = fill.background,
		textStyle = fill.textStyle,
		topLeft = IntOffset(column, row),
		size = IntSize(count, 1),
	)
}

@Composable
@MosaicComposable
public fun Text(
	value: String,
	modifier: Modifier = Modifier,
	color: Color = Color.Unspecified,
	background: Color = Color.Unspecified,
	textStyle: TextStyle = TextStyle.Unspecified,
	underlineStyle: UnderlineStyle = UnderlineStyle.Unspecified,
	underlineColor: Color = Color.Unspecified,
) {
	val layout = remember { StringTextLayout() }
	layout.value = value
	val wrap = modifier.any { it === WrappedText }
	val fill = modifier.textFill()
	val alignment = modifier.lineAlignment()

	Layout(
		debugInfo = {
			"""Text("$value")"""
		},
		measurePolicy = {
			layout.measure(constraints.maxWidth.takeIf { wrap && constraints.hasBoundedWidth })
			layout(
				constraints.constrainWidth(layout.width),
				constraints.constrainHeight(layout.height),
			)
		},
		modifier = modifier.drawBehind {
			layout.lines.take(height).forEachIndexed { row, line ->
				val visibleLine = line.takeFirstFittingTerminalWidth(width)
				val column = placeLine(row, visibleLine, alignment, fill)
				drawText(
					row,
					column,
					visibleLine,
					color,
					background,
					textStyle,
					underlineStyle,
					underlineColor,
				)
			}
		},
	)
}

@Composable
@MosaicComposable
public fun Text(
	value: AnnotatedString,
	modifier: Modifier = Modifier,
	color: Color = Color.Unspecified,
	background: Color = Color.Unspecified,
	textStyle: TextStyle = TextStyle.Unspecified,
	underlineStyle: UnderlineStyle = UnderlineStyle.Unspecified,
	underlineColor: Color = Color.Unspecified,
) {
	val layout = remember { AnnotatedStringTextLayout() }
	layout.value = value
	val wrap = modifier.any { it === WrappedText }
	val fill = modifier.textFill()
	val alignment = modifier.lineAlignment()

	Layout(
		debugInfo = {
			"""Text("$value")"""
		},
		measurePolicy = {
			layout.measure(constraints.maxWidth.takeIf { wrap && constraints.hasBoundedWidth })
			layout(
				constraints.constrainWidth(layout.width),
				constraints.constrainHeight(layout.height),
			)
		},
		modifier = modifier.drawBehind {
			layout.lines.take(height).forEachIndexed { row, line ->
				val end = line.text.firstFittingTerminalEndIndex(width)
				val visibleLine = line.subSequence(0, end)
				val column = placeLine(row, visibleLine.text, alignment, fill)
				drawText(
					row,
					column,
					visibleLine,
					color,
					background,
					textStyle,
					underlineStyle,
					underlineColor,
				)
			}
		},
	)
}
