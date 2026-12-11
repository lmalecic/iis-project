package com.lmalecic.iis.client.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lmalecic.iis.client.contenttype.ContentTypeRestClient
import com.lmalecic.iis.client.ui.component.TextInputValue
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.weather.WeatherRow
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

internal class HomeViewModel(
    private val scope: CoroutineScope,
    private val client: ContentTypeRestClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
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
        if (status == null) fetch()
    }

    fun updateQuery(value: TextInputValue) {
        queryInput = value
    }

    fun submitQuery() {
        if (status is Status.InProgress) return
        fetch(queryInput.text)
    }

    private fun fetch(query: String = "") {
        if (query.isBlank()) {
            // query REST API
        } else {
            // query SOAP
        }
    }
}
