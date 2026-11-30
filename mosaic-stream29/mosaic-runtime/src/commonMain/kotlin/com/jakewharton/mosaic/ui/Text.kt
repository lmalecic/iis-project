@file:JvmName("Text")

package com.jakewharton.mosaic.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.jakewharton.mosaic.layout.drawBehind
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.text.AnnotatedString
import com.jakewharton.mosaic.text.AnnotatedStringTextLayout
import com.jakewharton.mosaic.text.StringTextLayout
import com.jakewharton.mosaic.text.firstFittingTerminalEndIndex
import com.jakewharton.mosaic.text.takeFirstFittingTerminalWidth
import com.jakewharton.mosaic.ui.unit.constrainHeight
import com.jakewharton.mosaic.ui.unit.constrainWidth
import kotlin.jvm.JvmName

/**
 * Wraps [Text] at the available terminal width, keeping grapheme clusters and explicit line breaks
 * intact. With no width constraint, text keeps its natural width.
 */
public fun Modifier.wrapped(): Modifier = this then WrappedText

private object WrappedText : Modifier.Element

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
				drawText(
					row,
					0,
					line.takeFirstFittingTerminalWidth(width),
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
				drawText(
					row,
					0,
					line.subSequence(0, end),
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
