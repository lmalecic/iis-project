package com.lmalecic.iis.client.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lmalecic.iis.client.contenttype.ContentTypeRestClient
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

internal class HomeViewModel(
    private val scope: CoroutineScope,
    private val client: ContentTypeRestClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    var status by mutableStateOf<Status?>(null)
        private set
    var results by mutableStateOf(emptyList<ContentTypeDto>())
        private set
    val resultsScroll = ScrollState()
    val fieldsScroll = ScrollState()

    var selectedRow by mutableStateOf<ContentTypeDto?>(null)
        private set
    var selectedField by mutableStateOf<FieldDto?>(null)

    fun selectRow(row: ContentTypeDto?) {
        if (selectedRow == row) return

        selectedRow = row
        selectedField = null
        fieldsScroll.scrollTo(0)
    }

    fun fetchContentTypes() {
        if (status is Status.InProgress) return

        status = Status.InProgress("Loading...")
        results = emptyList()
        resultsScroll.scrollTo(0)
        selectRow(null)

        scope.launch {
            try {
                results = client.getContentTypes()
                status = Status.Success()
            } catch (e: CancellationException) {
                status = null
                throw e
            } catch (_: Exception) {
                status = Status.Error("Could not load temperatures.")
            }
        }
    }
}
