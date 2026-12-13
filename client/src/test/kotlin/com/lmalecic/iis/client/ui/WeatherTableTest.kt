package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.Mosaic
import com.jakewharton.mosaic.focus.FocusRequester
import com.jakewharton.mosaic.focus.focusRequester
import com.jakewharton.mosaic.focus.focusable
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.AnsiLevel
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.MosaicSnapshots
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.ui.component.TextInputValue
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigation
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.screen.WeatherGrpcScreen
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.client.ui.viewmodel.WeatherViewModel
import com.lmalecic.iis.client.weather.WeatherDataClient
import com.lmalecic.iis.client.weather.WeatherRow
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WeatherTableTest {
    @Test
    fun `focused weather rows scroll below the fixed seven-column header`() = runTest {
        val observations = (1..9).map { number ->
            WeatherRow("City $number", 18.0, 60, 1013.0, "variable", 3.5, "Clear")
        }

        val client = FakeWeatherClient(observations)
        val viewModel = WeatherViewModel(this, client)
        var showWeather by mutableStateOf(true)
        val navbar = FocusRequester()
        lateinit var navigation: FocusNavigation
        runMosaicTest(MosaicSnapshots) {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        navigation = rememberFocusNavigation(FocusAxis.Vertical, onExit = { navbar.requestFocus() })
                        Column {
                            Text("Tabs", Modifier.focusRequester(navbar).focusable(autoFocus = true))
                            FocusNavigationGroup(navigation) {
                                Box(Modifier.width(160).height(9)) {
                                    if (showWeather) WeatherGrpcScreen(viewModel) else Text("Home")
                                }
                            }
                        }
                    }
                }

                fun Mosaic.plainText(): String = draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)

                fun Mosaic.hasFocusedRow(number: Int): Boolean {
                    val rendered = draw().render(AnsiLevel.TRUECOLOR, supportsKittyUnderlines = false)
                    return Regex("\\u001B\\[[0-9;]*48;[0-9;]*mCity $number(?![0-9])").containsMatchIn(rendered)
                }

                val loaded = awaitSnapshot().plainText()
                assertFalse(Status.Success().message in loaded)
                val headings = listOf(
                    "City", "Temperature", "Humidity", "Air pressure (hPa)",
                    "Wind direction", "Wind speed (m/s)", "Weather",
                )
                val header = loaded.lineSequence().first { "Temperature" in it }
                headings.forEach { assertTrue(it in header, "Missing heading: $it") }
                val firstRow = loaded.lineSequence().first { "City 1" in it }
                listOf("18.0°C", "60%", "1013.0", "variable", "3.5", "Clear").forEach {
                    assertTrue(it in firstRow, "Missing cell: $it")
                }
                assertFalse("City 9" in loaded)

                suspend fun awaitFocusedRow(number: Int): String {
                    repeat(5) {
                        val snapshot = awaitSnapshot()
                        if (snapshot.hasFocusedRow(number)) return snapshot.plainText()
                        assertTrue(it < 4, "Expected focus on City $number")
                    }
                    error("No focused row")
                }

                assertTrue(navigation.requestFirst())
                awaitFocusedRow(1)

                for (number in 2..9) {
                    sendKeyEvent(KeyboardEvent(KeyboardEvent.Down))
                    val snapshot = awaitFocusedRow(number)
                    assertTrue(header in snapshot)
                    if (number == 9) assertFalse("↓ ..." in snapshot)
                }

                val offset = viewModel.resultsScroll.value
                assertTrue(offset > 0)
                viewModel.updateQuery(TextInputValue("Draft query"))
                showWeather = false
                assertTrue("Home" in awaitSnapshot().plainText())

                showWeather = true
                val restoredFrame = awaitSnapshot()
                val restored = restoredFrame.plainText()
                assertTrue("Draft query" in restored)
                assertTrue("City 9" in restored)
                assertEquals(offset, viewModel.resultsScroll.value)
                assertEquals(1, client.fetches)

                if (!restoredFrame.hasFocusedRow(9)) {
                    assertTrue(navigation.requestFocus(9))
                    awaitFocusedRow(9)
                }

                // Typing edits the search while the last row remains focused.
                viewModel.updateQuery(TextInputValue())
                sendKeyEvent(KeyboardEvent('z'.code))
                assertTrue("> z" in awaitFocusedRow(9))
                assertEquals("z", viewModel.queryInput.text)
                assertTrue("48;2;255;255;255" in draw().render(AnsiLevel.TRUECOLOR, supportsKittyUnderlines = false))
                sendKeyEvent(KeyboardEvent(13))

                var empty = awaitSnapshot().plainText()
                repeat(4) {
                    if ("No matching observations found." !in empty) empty = awaitSnapshot().plainText()
                }
                assertTrue("No matching observations found." in empty, empty)
                assertEquals("z", viewModel.submittedQuery)
                assertEquals(0, viewModel.resultsScroll.value)
                assertTrue(viewModel.results.isEmpty())

                // Escape still leaves Weather even though no result row can hold focus.
                sendKeyEvent(KeyboardEvent(27))
                sendKeyEvent(KeyboardEvent('x'.code))
                awaitSnapshot()
                assertEquals("z", viewModel.queryInput.text)

                // Reentering an empty result screen allows another search.
                assertTrue(navigation.requestFirst())
                sendKeyEvent(KeyboardEvent(127))
                sendKeyEvent(KeyboardEvent(13))
                assertTrue(header in awaitFocusedRow(1))
                assertEquals("", viewModel.submittedQuery)
                assertEquals(0, viewModel.resultsScroll.value)
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `weather screen shows request progress and a gRPC error`() = runTest {
        val response = CompletableDeferred<List<WeatherRow>>()
        val client = object : WeatherDataClient {
            override suspend fun fetchTemperatures(query: String): List<WeatherRow> = response.await()
        }
        val model = WeatherViewModel(this, client)

        runMosaicTest {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        Box(Modifier.width(160).height(9)) { WeatherGrpcScreen(model) }
                    }
                }
                assertTrue("Loading..." in awaitSnapshot())

                response.completeExceptionally(io.grpc.Status.UNAVAILABLE.withDescription("Weather unavailable").asRuntimeException())
                assertTrue("Error: Weather unavailable" in awaitSnapshot())
                assertEquals(Status.Error("Weather unavailable"), model.status)
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `wrapped weather text keeps both lines aligned to the heading's right edge`() = runTest {
        val condition = "ABCDEFGHIJKLMNOPQRSTUVWXY"
        val observation = WeatherRow("City", 18.0, 60, 1013.0, "variable", 3.5, condition)

        val viewModel = WeatherViewModel(this, FakeWeatherClient(listOf(observation)))
        runMosaicTest {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        Box(Modifier.width(160).height(9)) {
                            WeatherGrpcScreen(viewModel)
                        }
                    }
                }

                val lines = awaitSnapshot().lines()
                val headerIndex = lines.indexOfFirst { "Temperature" in it }
                val header = lines[headerIndex]
                val rightEdge = header.indexOf("Weather") + "Weather".lastIndex
                val first = lines[headerIndex + 1]
                val second = lines[headerIndex + 2]
                val firstPart = first.take(rightEdge + 1).substringAfter("ABC", "").let { tail ->
                    assertTrue(tail.isNotEmpty(), first)
                    "ABC" + tail
                }
                val secondPart = second.take(rightEdge + 1).trim().removePrefix("│").trimStart()

                assertTrue(secondPart.isNotEmpty())
                assertEquals(condition, firstPart + secondPart)
                assertEquals('Y', second[rightEdge])
            } finally {
                cancel()
            }
        }
    }
}

private class FakeWeatherClient(private val observations: List<WeatherRow>) : WeatherDataClient {
    var fetches = 0
        private set

    override suspend fun fetchTemperatures(query: String): List<WeatherRow> {
        fetches++
        return observations.filter { it.cityName.contains(query, ignoreCase = true) }
    }
}
