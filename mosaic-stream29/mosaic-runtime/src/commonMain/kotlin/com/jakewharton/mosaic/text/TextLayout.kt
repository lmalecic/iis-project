package com.jakewharton.mosaic.text

internal abstract class TextLayout<T : CharSequence>(initialValue: T) {

	var value: T = initialValue
		set(value) {
			if (value != field) {
				dirty = true
				field = value
			}
		}

	var width: Int = -1
		private set
		get() {
			check(!dirty) { "Missing call to measure()" }
			return field
		}

	var height: Int = -1
		private set
		get() {
			check(!dirty) { "Missing call to measure()" }
			return field
		}

	var lines: List<T> = emptyList()
		private set
		get() {
			check(!dirty) { "Missing call to measure()" }
			return field
		}

	private var dirty = true
	private var measuredWrapWidth: Int? = null

	fun measure(wrapWidth: Int? = null) {
		if (!dirty && wrapWidth == measuredWrapWidth) return

		val sourceLines = value.splitByLines()
		val lines = if (wrapWidth != null && wrapWidth > 0) {
			sourceLines.flatMap { line ->
				val ranges = line.plainText().terminalWrapRanges(wrapWidth)
				if (ranges.size == 1) listOf(line)
				else ranges.map { line.slice(it.first, it.last + 1) }
			}
		} else {
			sourceLines
		}
		width = lines.maxOf { it.plainText().terminalCellWidth() }
		height = lines.size
		this.lines = lines
		measuredWrapWidth = wrapWidth
		dirty = false
	}

	protected abstract fun T.splitByLines(): List<T>
	protected abstract fun T.plainText(): String
	protected abstract fun T.slice(start: Int, end: Int): T
}

internal class StringTextLayout : TextLayout<String>(initialValue = "") {

	override fun String.splitByLines(): List<String> {
		return this.split("\n")
	}

	override fun String.plainText(): String = this

	override fun String.slice(start: Int, end: Int): String = substring(start, end)
}

internal class AnnotatedStringTextLayout :
	TextLayout<AnnotatedString>(
		initialValue = emptyAnnotatedString(),
	) {

	override fun AnnotatedString.splitByLines(): List<AnnotatedString> {
		return this.split("\n")
	}

	override fun AnnotatedString.plainText(): String = text

	override fun AnnotatedString.slice(start: Int, end: Int): AnnotatedString = subSequence(start, end)
}
