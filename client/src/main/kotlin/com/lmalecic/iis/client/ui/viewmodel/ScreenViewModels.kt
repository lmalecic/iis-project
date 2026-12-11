package com.lmalecic.iis.client.ui.viewmodel

import com.lmalecic.iis.client.contenttype.ContentTypeRestClient
import com.lmalecic.iis.client.weather.WeatherClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel

/** Owns screen state and network clients for the lifetime of the app composition. */
internal class ScreenViewModels(private val scope: CoroutineScope) : AutoCloseable {
    private val weatherClient = lazy { WeatherClient() }
    private val restClient = lazy { ContentTypeRestClient() }

    val home by lazy { HomeViewModel(scope, restClient.value) }
    val weather by lazy { WeatherViewModel(scope, weatherClient.value) }
    val fileImport by lazy { ImportViewModel(scope, restClient.value) }

    override fun close() {
        scope.cancel()
        if (weatherClient.isInitialized()) weatherClient.value.close()
        if (restClient.isInitialized()) restClient.value.close()
    }
}
