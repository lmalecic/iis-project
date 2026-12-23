package com.lmalecic.iis.client.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.TerminalColor

data class AppColorScheme(
    val primary: Color = Color.Unspecified,
    val error: Color = Color.Unspecified,
    val focused: Color = Color.Unspecified,
    val danger: Color = Color.Unspecified,
)

private val LocalAppColorScheme = staticCompositionLocalOf {
    AppColorScheme()
}

private val DefaultColorScheme = AppColorScheme(
    primary = Color(0xFF,0x02,0x6B),
    error = Color.Red,
    focused = Color(0xFF,0x02,0x6B),
    danger = Color.Red,
)

data class BooleanSymbols(
    val falseSymbol: String = "❌",
    val trueSymbol: String = "✅",
) {
    fun symbolFor(value: Boolean) = when (value) {
        true -> this.trueSymbol
        false -> this.falseSymbol
    }
}

@Composable
fun Boolean.asSymbol() = AppTheme.symbols.boolean.symbolFor(this)

data class AppSymbols(
    val cursor: String = "",
    val boolean: BooleanSymbols = BooleanSymbols(),
)

private val LocalAppSymbols = staticCompositionLocalOf {
    AppSymbols()
}

private val DefaultAppSymbols = AppSymbols(
    cursor = "█"
)

object AppTheme {
    val colorScheme: AppColorScheme
        @Composable @ReadOnlyComposable
        get() = LocalAppColorScheme.current
    val symbols: AppSymbols
        @Composable @ReadOnlyComposable
        get() = LocalAppSymbols.current
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAppColorScheme provides DefaultColorScheme,
        LocalAppSymbols provides DefaultAppSymbols,
        content = content,
    )
}