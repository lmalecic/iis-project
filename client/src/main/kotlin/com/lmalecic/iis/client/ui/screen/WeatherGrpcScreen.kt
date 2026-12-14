package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.jakewharton.mosaic.focus.onFocusChanged
import com.jakewharton.mosaic.layout.drawBehind
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.onPreviewKeyEvent
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.textAlign
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.ui.component.BorderedTitledBox
import com.lmalecic.iis.client.ui.component.Table
import com.lmalecic.iis.client.ui.component.TextInputField
import com.lmalecic.iis.client.ui.component.handleTextInput
import com.lmalecic.iis.client.ui.focus.LocalFocusNavigation
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusRequester
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.navigation.ControlHelp
import com.lmalecic.iis.client.ui.navigation.focusControls
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.client.ui.util.colorAt
import com.lmalecic.iis.client.ui.util.pluralizeWithCount
import com.lmalecic.iis.client.ui.viewmodel.WeatherViewModel
import com.lmalecic.iis.client.weather.WeatherRow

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
internal fun WeatherGrpcScreen(viewModel: WeatherViewModel) {
    LaunchedEffect(viewModel) { viewModel.loadOnFirstVisit() }
    val results = viewModel.results
    val status = viewModel.status

    val navigation = LocalFocusNavigation.current
    val inputTarget = rememberFocusRequester()
    var screenFocused by remember { mutableStateOf(false) }
    var inputTargetFocused by remember { mutableStateOf(false) }
    var submitPending by remember { mutableStateOf(false) }
    val hasRows = results.isNotEmpty()

    LaunchedEffect(submitPending) {
        if (!submitPending) return@LaunchedEffect
        // Move focus before submitting, since submission replaces the rows with a status message.
        while (screenFocused && !inputTargetFocused) {
            withFrameNanos { }
            if (screenFocused && inputTarget.requestFocus()) break
        }
        if (screenFocused || inputTargetFocused) viewModel.submitQuery()
        submitPending = false
    }

    LaunchedEffect(navigation, hasRows, inputTargetFocused, submitPending) {
        if (!hasRows || !inputTargetFocused || submitPending || navigation == null) return@LaunchedEffect
        while (inputTargetFocused) {
            withFrameNanos { }
            if (inputTargetFocused && navigation.requestFocus(1)) break
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .onFocusChanged { screenFocused = it.hasFocus }
            .focusControls(
                buildList {
                    add(ControlHelp("Type", "Edit search"))
                    add(ControlHelp("↵", "Search"))
                    if (hasRows) add(ControlHelp("↑/↓", "Browse results"))
                    add(ControlHelp("Esc", "Back to tabs"))
                },
            )
            .onPreviewKeyEvent { event ->
                viewModel.queryInput.handleTextInput(
                    event = event,
                    onValueChange = viewModel::updateQuery,
                    onSubmit = {
                        if (viewModel.status !is Status.InProgress && !submitPending) {
                            if (inputTargetFocused) viewModel.submitQuery() else submitPending = true
                        }
                    },
                )
            },
    ) {
        // Keep keyboard input available while there are no result rows to hold focus.
        Box(
            Modifier.matchParentSize().navigationFocusable(
                order = 0,
                enabled = !hasRows || submitPending || inputTargetFocused,
                requester = inputTarget,
                onFocusChanged = { inputTargetFocused = it.isFocused },
            ),
        )

        Column(Modifier.fillMaxSize()) {
            BorderedTitledBox(modifier = Modifier.fillMaxWidth(), title = "Search") {
                TextInputField(
                    value = viewModel.queryInput,
                    placeholder = "Enter full or partial city name...",
                    active = screenFocused,
                )
            }

            BorderedTitledBox(
                modifier = Modifier.fillMaxWidth().weight(1f),
                title = if (status is Status.Success && hasRows) {
                    "Results • ${"observation".pluralizeWithCount(results.size)}"
                } else {
                    "Results"
                },
            ) {
                if (hasRows) {
                    WeatherResultsTable(results, viewModel.resultsScroll)
                } else {
                    val message = when (status) {
                        is Status.InProgress -> status.message
                        is Status.Error -> "Error: ${status.message}"
                        is Status.Success -> if (viewModel.submittedQuery.isNotBlank()) {
                            "No matching observations found."
                        } else {
                            "No observations found."
                        }
                        null -> null
                    }
                    if (message != null) {
                        Text(
                            value = message,
                            color = if (status is Status.Error) AppTheme.colorScheme.error else Color.Unspecified,
                            textStyle = TextStyle.Italic + TextStyle.Dim,
                            modifier = Modifier.wrapped(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherResultsTable(
    results: List<WeatherRow>,
    scroll: ScrollState,
) {
    val rows = remember(results) { results.withIndex().toList() }
    var focusedIndex by remember(results) { mutableIntStateOf(-1) }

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
    ) {
        column(
            alignment = Alignment.CenterStart,
            header = { WeatherHeading("City", alignment = Alignment.Start) },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.cityName,
                    focused = index == focusedIndex,
                    alignment = Alignment.Start,
                )
            },
        )
        column(
            fitContents = true,
            header = { WeatherHeading("Temperature") },
            cell = { (index, row) ->
                val focused = index == focusedIndex
                val temperature = row.temperature

                WeatherCell(
                    value = temperature?.let { "$it°C" } ?: "N/A",
                    color = when {
                        focused || temperature == null -> Color.Unspecified
                        else -> TEMPERATURE_COLOR_MAPPING.colorAt(
                            temperature.toFloat().coerceIn(MIN_TEMPERATURE, MAX_TEMPERATURE) / MAX_TEMPERATURE
                        )
                    },
                    focused = focused,
                )
            },
        )
        column(
            fitContents = true,
            header = { WeatherHeading("Humidity") },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.humidity?.let { "$it%" } ?: "N/A",
                    focused = index == focusedIndex,
                )
            },
        )
        column(
            fitContents = true,
            header = { WeatherHeading("Air pressure (hPa)") },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.airPressure?.toString() ?: "N/A",
                    focused = index == focusedIndex,
                )
            },
        )
        column(
            fitContents = true,
            alignment = Alignment.CenterStart,
            header = { WeatherHeading("Wind direction", alignment = Alignment.CenterHorizontally) },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.windDirection?.let { WIND_DIRECTION_MAPPING[it] ?: it } ?: "N/A",
                    focused = index == focusedIndex,
                    alignment = Alignment.CenterHorizontally,
                )
            },
        )
        column(
            fitContents = true,
            header = { WeatherHeading("Wind speed (m/s)") },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.windSpeed?.toString() ?: "N/A",
                    focused = index == focusedIndex,
                )
            },
        )
        column(
            fitContents = true,
            header = {
                WeatherHeading("Weather", paddingRight = 0)
            },
            cell = { (index, row) ->
                WeatherCell(
                    value = row.weather ?: "N/A",
                    focused = index == focusedIndex,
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
        modifier = Modifier.fillMaxWidth()
            .padding(right = paddingRight)
            .wrapped()
            .textAlign(alignment),
        textStyle = TextStyle.Bold + TextStyle.Dim,
    )
}

@Composable
private fun WeatherCell(
    value: String,
    color: Color = Color.Unspecified,
    background: Color = Color.Unspecified,
    paddingRight: Int = 1,
    alignment: Alignment.Horizontal = Alignment.End,
    focused: Boolean = false,
) {
    Text(
        value = value,
        color = color,
        background = if (focused) AppTheme.colorScheme.focused else background,
        modifier = Modifier.fillMaxWidth()
            .padding(right = paddingRight)
            .wrapped()
            .textAlign(alignment),
        textStyle = if (focused) TextStyle.Bold else TextStyle.Unspecified
    )
}
