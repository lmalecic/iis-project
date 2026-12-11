package com.lmalecic.iis.client.ui.navigation

import androidx.compose.runtime.Composable
import com.lmalecic.iis.client.ui.screen.WeatherGrpcScreen
import com.lmalecic.iis.client.ui.screen.HomeScreen
import com.lmalecic.iis.client.ui.screen.ImportScreen
import com.lmalecic.iis.client.ui.viewmodel.ScreenViewModels

enum class Destination(
    val label: String,
    internal val content: @Composable (ScreenViewModels) -> Unit,
) {
    Home("\uF015 ", { HomeScreen(it.home) }),
    Import("Import", { ImportScreen(it.fileImport) }),
    WeatherGrpc("Weather", { WeatherGrpcScreen(it.weather) })
}
