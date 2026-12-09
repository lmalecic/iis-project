package com.lmalecic.iis.client.ui.viewmodel

import com.lmalecic.iis.client.ContentTypeRestClient
import com.lmalecic.iis.client.weather.WeatherClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel

/** Owns screen state and network clients for the lifetime of the app composition. */
internal class ScreenViewModels(private val scope: CoroutineScope) : AutoCloseable {
    private val weatherClient = lazy { WeatherClient() }
    private val importClient = lazy { ContentTypeRestClient() }

    val weather = WeatherViewModel(scope) { weatherClient.value.fetchTemperatures(it) }
    val fileImport = ImportViewModel(scope) { importClient.value.importFile(it) }

    override fun close() {
        scope.cancel()
        if (weatherClient.isInitialized()) weatherClient.value.close()
        if (importClient.isInitialized()) importClient.value.close()
    }
}
