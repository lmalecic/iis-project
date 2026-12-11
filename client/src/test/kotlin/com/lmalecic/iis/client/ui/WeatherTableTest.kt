package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Box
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
        lateinit var navigation: FocusNavigation
        runMosaicTest {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        navigation = rememberFocusNavigation(FocusAxis.Vertical)
                        FocusNavigationGroup(navigation) {
                            Box(Modifier.width(160).height(9)) {
                                if (showWeather) WeatherGrpcScreen(viewModel) else Text("Home")
                            }
                        }
                    }
                }

                val loaded = awaitSnapshot()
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

                // Enter screen focus just as Down on the navbar does in App.
                assertTrue(navigation.requestFirst())
                awaitSnapshot()

                suspend fun awaitFocusedRow(number: Int): String {
                    val marker = "> City $number"
                    // Scroll relocation can draw before the focus marker recomposes.
                    val snapshot = awaitSnapshot()
                    if (marker in snapshot) return snapshot
                    return awaitSnapshot().also { assertTrue(marker in it, it) }
                }

                for (number in 1..9) {
                    sendKeyEvent(KeyboardEvent(KeyboardEvent.Down))
                    val snapshot = awaitFocusedRow(number)
                    assertTrue(header in snapshot)
                    if (number == 9) assertFalse("↓ ..." in snapshot)
                }

                val offset = viewModel.resultsScroll.value
                assertTrue(offset > 0)
                viewModel.updateQuery(TextInputValue("Draft query"))
                showWeather = false
                assertTrue("Home" in awaitSnapshot())

                showWeather = true
                val restored = awaitSnapshot()
                assertTrue("Draft query" in restored)
                assertTrue("City 9" in restored)
                assertEquals(offset, viewModel.resultsScroll.value)
                assertEquals(1, client.fetches)

                if ("> City 9" !in restored) {
                    assertTrue(navigation.requestFocus(9))
                    awaitFocusedRow(9)
                }

                for (number in 8 downTo 1) {
                    sendKeyEvent(KeyboardEvent(KeyboardEvent.Up))
                    assertTrue(header in awaitFocusedRow(number))
                }

                sendKeyEvent(KeyboardEvent(KeyboardEvent.Up))
                assertFalse("> City" in awaitSnapshot())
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
        return observations
    }
}
