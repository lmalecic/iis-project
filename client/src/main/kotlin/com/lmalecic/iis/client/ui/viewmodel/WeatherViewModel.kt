package com.lmalecic.iis.client.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lmalecic.iis.client.ui.component.TextInputValue
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.weather.WeatherDataClient
import com.lmalecic.iis.client.weather.WeatherRow
import io.grpc.StatusRuntimeException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class WeatherViewModel(
    private val scope: CoroutineScope,
    private val client: WeatherDataClient,
) {
    var queryInput by mutableStateOf(TextInputValue())
        private set
    var submittedQuery by mutableStateOf("")
        private set
    var status by mutableStateOf<Status?>(null)
        private set
    var results by mutableStateOf(emptyList<WeatherRow>())
        private set
    val resultsScroll = ScrollState()

    fun loadOnFirstVisit() {
        if (status == null) fetch("")
    }

    fun updateQuery(value: TextInputValue) {
        queryInput = value
    }

    fun submitQuery() {
        if (status is Status.InProgress) return
        fetch(queryInput.text)
    }

    private fun fetch(query: String) {
        submittedQuery = query
        status = Status.InProgress("Loading...")
        results = emptyList()
        resultsScroll.scrollTo(0)
        scope.launch {
            try {
                results = client.fetchTemperatures(query)
                status = Status.Success()
            } catch (e: CancellationException) {
                status = null
                throw e
            } catch (e: StatusRuntimeException) {
                status = Status.Error(e.status.description ?: e.status.code.name)
            } catch (_: Exception) {
                status = Status.Error("Could not load temperatures.")
            }
        }
    }
}
