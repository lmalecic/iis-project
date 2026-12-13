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
    Home(
        label = "\uF015 ",
        content = { HomeScreen(it.home) },
    ),
    Import(
        label = "Import",
        content = { ImportScreen(it.fileImport) },
    ),
    WeatherGrpc(
        label = "Weather",
        content = { WeatherGrpcScreen(it.weather) },
    ),
}
