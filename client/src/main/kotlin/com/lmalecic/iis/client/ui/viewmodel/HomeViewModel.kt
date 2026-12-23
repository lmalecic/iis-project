package com.lmalecic.iis.client.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lmalecic.iis.client.contenttype.ContentTypeRestClient
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import io.ktor.client.plugins.ResponseException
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
    var saveStatus by mutableStateOf<Status?>(null)
        private set
    var deleteStatus by mutableStateOf<Status?>(null)

    private val requestInProgress: Boolean
        get() = status is Status.InProgress
                || saveStatus is Status.InProgress
                || deleteStatus is Status.InProgress

    var results by mutableStateOf(emptyList<ContentTypeDto>())
        private set

    val resultsScroll = ScrollState()
    val fieldsScroll = ScrollState()

    private var selectedRowId by mutableStateOf<String?>(null)
    val selectedRow: ContentTypeDto?
        get() = results.firstOrNull { it.id == selectedRowId }

    private var selectedFieldId by mutableStateOf<String?>(null)
    val selectedField: FieldDto?
        get() = selectedRow?.fields?.firstOrNull { it.id == selectedFieldId }

    fun selectField(id: String) {
        selectedFieldId = id
    }

    fun selectRow(row: ContentTypeDto?) {
        if (selectedRowId == row?.id) return

        selectedRowId = row?.id
        selectedFieldId = null
        fieldsScroll.scrollTo(0)
    }

    fun fetchContentTypes() {
        if (requestInProgress) return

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
                status = Status.Error("Could not load content types.")
            }
        }
    }

    fun saveContentType(draft: ContentTypeDto, isNew: Boolean) {
        if (requestInProgress) return

        deleteStatus = null
        saveStatus = Status.InProgress(if (isNew) "Creating Content Type..." else "Saving Content Type...")
        val failure = if (isNew) "Could not create Content Type" else "Could not save Content Type"

        scope.launch {
            try {
                val saved = if (isNew) {
                    client.createContentType(draft)
                } else {
                    client.updateContentType(draft)
                }

                results = if (isNew) {
                    results + saved
                } else {
                    results.map { if (it.id == draft.id) saved else it }
                }

                saveStatus = Status.Success(if (isNew) "Content Type created." else "Content Type saved.")
            } catch (e: CancellationException) {
                saveStatus = null
                throw e
            } catch (e: ResponseException) {
                saveStatus = Status.Error("$failure (HTTP ${e.response.status.value}).")
            } catch (_: Exception) {
                saveStatus = Status.Error("$failure.")
            }
        }
    }

    fun deleteContentType(row: ContentTypeDto) {
        if (requestInProgress) return

        saveStatus = null
        deleteStatus = Status.InProgress("Deleting Content Type...")

        scope.launch {
            try {
                client.deleteContentType(row.id)
                results = results.filterNot { it.id == row.id }

                if (selectedRowId == row.id) selectRow(null)

                deleteStatus = Status.Success("Content Type deleted.")
            } catch (e: CancellationException) {
                deleteStatus = null
                throw e
            } catch (e: ResponseException) {
                deleteStatus = Status.Error("Could not delete Content Type (HTTP ${e.response.status.value}).")
            } catch (_: Exception) {
                deleteStatus = Status.Error("Could not delete Content Type.")
            }
        }
    }
}
