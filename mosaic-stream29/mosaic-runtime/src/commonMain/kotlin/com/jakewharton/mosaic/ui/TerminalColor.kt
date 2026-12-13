package com.jakewharton.mosaic.ui

/**
 * Colors selected from the terminal palette. The terminal resolves these slots to its own colors.
 *
 * The named colors use slots 0 through 15. Use [indexed] for any of the 256 slots. When a
 * terminal only supports 16 colors, higher slots are approximated with the reference palette.
 */
public object TerminalColor {
	public val Black: Color = indexed(0)
	public val Red: Color = indexed(1)
	public val Green: Color = indexed(2)
	public val Yellow: Color = indexed(3)
	public val Blue: Color = indexed(4)
	public val Magenta: Color = indexed(5)
	public val Cyan: Color = indexed(6)
	public val White: Color = indexed(7)
	public val BrightBlack: Color = indexed(8)
	public val BrightRed: Color = indexed(9)
	public val BrightGreen: Color = indexed(10)
	public val BrightYellow: Color = indexed(11)
	public val BrightBlue: Color = indexed(12)
	public val BrightMagenta: Color = indexed(13)
	public val BrightCyan: Color = indexed(14)
	public val BrightWhite: Color = indexed(15)

	/** Selects a terminal palette slot in the range 0 through 255. */
	public fun indexed(index: Int): Color {
		require(index in 0..255) { "Terminal palette index must be between 0 and 255: $index" }
		return Color(TerminalPaletteStart + index)
	}
}

// RGB values occupy only the low 24 bits.
internal const val TerminalPaletteStart = 0x01000000

private val standardAnsiRgb = intArrayOf(
	0x000000, 0x800000, 0x008000, 0x808000, 0x000080, 0x800080, 0x008080, 0xC0C0C0,
	0x808080, 0xFF0000, 0x00FF00, 0xFFFF00, 0x0000FF, 0xFF00FF, 0x00FFFF, 0xFFFFFF,
)

internal fun terminalPaletteRgb(index: Int): Int = when {
	index < 16 -> standardAnsiRgb[index]
	index < 232 -> {
		val cube = index - 16
		val red = cubeComponent(cube / 36)
		val green = cubeComponent(cube / 6 % 6)
		val blue = cubeComponent(cube % 6)
		(red shl 16) or (green shl 8) or blue
	}
	else -> (8 + (index - 232) * 10) * 0x010101
}

private fun cubeComponent(index: Int): Int = if (index == 0) 0 else 55 + index * 40
