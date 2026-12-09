package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.textAlign
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.ui.component.BorderedTitledBox
import com.lmalecic.iis.client.ui.component.Table
import com.lmalecic.iis.client.ui.component.TextInput
import com.lmalecic.iis.client.ui.component.TextInputValue
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.rememberScrollState
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.client.ui.util.colorAt
import com.lmalecic.iis.client.ui.util.pluralizeWithCount
import com.lmalecic.iis.client.weather.WeatherClient
import com.lmalecic.iis.client.weather.WeatherRow
import io.grpc.StatusRuntimeException
import kotlinx.coroutines.CancellationException

private val TEMPERATURE_COLOR_MAPPING = listOf(
    Color.Blue,
    Color.Cyan,
    Color.Green,
    Color.Yellow,
    Color.Red
)

private const val MIN_TEMPERATURE = 0f
private const val MAX_TEMPERATURE = 40f

private val WIND_DIRECTION_MAPPING: Map<String, String> = mapOf(
    "N" to "⬆️",
    "NE" to "↗️",
    "E" to "➡️",
    "SE" to "↘️",
    "S" to "⬇️",
    "SW" to "↙️",
    "W" to "⬅️",
    "NW" to "↖️",
    "C" to "⏺️",
    "-" to "N/A"
)

@Composable
fun WeatherGrpcScreen() {
    val weatherClient = remember { WeatherClient() }
    DisposableEffect(weatherClient) {
        onDispose { weatherClient.close() }
    }
    WeatherGrpcContent(fetchTemperatures = weatherClient::fetchTemperatures)
}

@Composable
internal fun WeatherGrpcContent(fetchTemperatures: suspend (String) -> List<WeatherRow>) {
    var queryInput by remember { mutableStateOf(TextInputValue()) }
    val resultsScroll = rememberScrollState()
    val fetch = rememberUpdatedState(fetchTemperatures)
    var submittedQuery by remember { mutableStateOf("") }
    var requestVersion by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<WeatherRow>>(emptyList()) }

    // Runs once on entry with an empty query (all observations), then once per submission.
    LaunchedEffect(requestVersion) {
        loading = true
        error = null
        results = emptyList()
        resultsScroll.scrollTo(0)
        try {
            results = fetch.value(submittedQuery)
        } catch (e: CancellationException) {
            throw e
        } catch (e: StatusRuntimeException) {
            error = e.status.description ?: e.status.code.name
        } catch (e: Exception) {
            error = "Could not load temperatures."
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        BorderedTitledBox(
            modifier = Modifier.fillMaxWidth(),
            title = "Query"
        ) {
            TextInput(
                value = queryInput,
                placeholder = "Enter full or partial city name...",
                onValueChange = {
                    queryInput = it
                },
                onSubmit = {
                    if (!loading) {
                        submittedQuery = queryInput.text
                        loading = true
                        requestVersion++
                    }
                }
            )
        }

        BorderedTitledBox(
            modifier = Modifier.fillMaxWidth()
                .weight(1f),
            title = "Results" + when {
                loading || error != null || results.isEmpty() -> ""
                else -> " • ${"observation".pluralizeWithCount(results.size)}"
            }
        ) {
            val message = when {
                loading -> "Loading..."
                error != null -> "Error: $error"
                results.isEmpty() && submittedQuery.isNotBlank() -> "No matching observations found."
                results.isEmpty() -> "No observations found."
                else -> null
            }
            WeatherResultsTable(
                results = results,
                scroll = resultsScroll,
                message = message,
                messageColor = if (error != null) AppTheme.colorScheme.error else Color.Unspecified,
            )
        }
    }
}

@Composable
private fun WeatherResultsTable(
    results: List<WeatherRow>,
    scroll: ScrollState,
    message: String?,
    messageColor: Color,
) {
    val rows = remember(results) { results.withIndex().toList() }
    var focusedIndex by remember(results) { mutableIntStateOf(-1) }
    val focusColor = AppTheme.colorScheme.primary

    Table(
        items = rows,
        modifier = Modifier.fillMaxSize(),
        bodyModifier = Modifier.verticalScroll(scroll),
        rowModifier = { index, _ ->
            Modifier.navigationFocusable(
                order = index + 1,
                onFocusChanged = { state ->
                    if (state.isFocused) {
                        focusedIndex = index
                    } else if (focusedIndex == index) {
                        focusedIndex = -1
                    }
                },
            )
        },
        emptyContent = {
            if (message != null) {
                Text(
                    value = message,
                    color = messageColor,
                    textStyle = TextStyle.Italic + TextStyle.Dim,
                )
            }
        },
    ) {
        column(
            alignment = Alignment.CenterStart,
            header = { WeatherHeading("City", alignment = Alignment.Start) },
            cell = { (index, row) ->
                val focused = index == focusedIndex
                WeatherCell(
                    value = if (focused) "> ${row.cityName}" else row.cityName,
                    color = if (focused) focusColor else Color.Unspecified,
                    alignment = Alignment.Start,
                )
            },
        )
        column(
            header = { WeatherHeading("Temperature") },
            cell = { (index, row) ->
                val temperature = row.temperature
                val color = when {
                    index == focusedIndex -> focusColor
                    temperature == null -> Color.Unspecified
                    else -> TEMPERATURE_COLOR_MAPPING.colorAt(
                        temperature.toFloat().coerceIn(MIN_TEMPERATURE, MAX_TEMPERATURE) / MAX_TEMPERATURE
                    )
                }
                WeatherCell(value = temperature?.let { "$it°C" } ?: "N/A", color = color)
            },
        )
        column(
            header = { WeatherHeading("Humidity") },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.humidity?.let { "$it%" } ?: "N/A",
                    color = if (index == focusedIndex) focusColor else Color.Unspecified,
                )
            },
        )
        column(
            header = { WeatherHeading("Air pressure (hPa)") },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.airPressure?.toString() ?: "N/A",
                    color = if (index == focusedIndex) focusColor else Color.Unspecified,
                )
            },
        )
        column(
            alignment = Alignment.CenterStart,
            header = { WeatherHeading("Wind direction", alignment = Alignment.CenterHorizontally) },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.windDirection?.let { WIND_DIRECTION_MAPPING[it] ?: it } ?: "N/A",
                    color = if (index == focusedIndex) focusColor else Color.Unspecified,
                    alignment = Alignment.CenterHorizontally,
                )
            },
        )
        column(
            header = { WeatherHeading("Wind speed (m/s)") },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.windSpeed?.toString() ?: "N/A",
                    color = if (index == focusedIndex) focusColor else Color.Unspecified,
                )
            },
        )
        column(
            header = {
                WeatherHeading("Weather", paddingRight = 0)
            },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.weather ?: "N/A",
                    color = if (index == focusedIndex) focusColor else Color.Unspecified,
                    paddingRight = 0,
                )
            },
        )
    }
}

@Composable
private fun WeatherHeading(
    value: String,
    paddingRight: Int = 1,
    alignment: Alignment.Horizontal = Alignment.End,
) {
    Text(
        value = value,
        modifier = Modifier.fillMaxWidth().padding(right = paddingRight).wrapped().textAlign(alignment),
        textStyle = TextStyle.Bold + TextStyle.Dim,
    )
}

@Composable
private fun WeatherCell(
    value: String,
    color: Color,
    paddingRight: Int = 1,
    alignment: Alignment.Horizontal = Alignment.End,
) {
    Text(
        value = value,
        color = color,
        modifier = Modifier.fillMaxWidth()
            .padding(right = paddingRight)
            .wrapped()
            .textAlign(alignment),
    )
}
