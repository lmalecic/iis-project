package com.lmalecic.iis.client.ui.navigation

import androidx.compose.runtime.Composable
import com.lmalecic.iis.client.ui.screen.WeatherGrpcScreen
import com.lmalecic.iis.client.ui.screen.HomeScreen
import com.lmalecic.iis.client.ui.screen.ImportScreen

enum class Destination(
    val label: String,
    val content: @Composable () -> Unit,
) {
    Home("\uF015 ", { HomeScreen() }),
    Import("Import", { ImportScreen() }),
    WeatherGrpc("Weather", { WeatherGrpcScreen() })
}
