package com.lmalecic.iis.client.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lmalecic.iis.client.ui.component.TextInputValue
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.weather.WeatherRow
import io.grpc.StatusRuntimeException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class WeatherViewModel(
    private val scope: CoroutineScope,
    private val fetchTemperatures: suspend (String) -> List<WeatherRow>,
) {
    var queryInput by mutableStateOf(TextInputValue())
        private set
    var submittedQuery by mutableStateOf("")
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var results by mutableStateOf(emptyList<WeatherRow>())
        private set
    val resultsScroll = ScrollState()

    private var started = false

    fun loadOnFirstVisit() {
        if (started) return
        started = true
        fetch("")
    }

    fun updateQuery(value: TextInputValue) {
        queryInput = value
    }

    fun submitQuery() {
        if (loading) return
        fetch(queryInput.text)
    }

    private fun fetch(query: String) {
        submittedQuery = query
        loading = true
        error = null
        results = emptyList()
        resultsScroll.scrollTo(0)
        scope.launch {
            try {
                results = fetchTemperatures(query)
            } catch (e: CancellationException) {
                throw e
            } catch (e: StatusRuntimeException) {
                error = e.status.description ?: e.status.code.name
            } catch (_: Exception) {
                error = "Could not load temperatures."
            } finally {
                loading = false
            }
        }
    }
}
