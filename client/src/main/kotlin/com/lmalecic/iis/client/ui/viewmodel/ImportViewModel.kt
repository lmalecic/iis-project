package com.lmalecic.iis.client.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lmalecic.iis.client.ui.state.ScrollState
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

internal val importExtensions = setOf("json", "xml")

internal class ImportViewModel(
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val importFile: suspend (File) -> Unit,
) {
    var selectedFile by mutableStateOf<File?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var importing by mutableStateOf(false)
        private set
    var previewText by mutableStateOf<String?>(null)
        private set
    private var previewError by mutableStateOf(false)
    private var previewJob: Job? = null
    val previewScroll = ScrollState()

    val preview: String
        get() = previewText ?: when {
            previewError -> "Could not read the selected file."
            selectedFile != null -> "Loading preview..."
            else -> "Nothing to preview."
        }

    fun clearError() {
        error = null
    }

    fun pickerFailed() {
        error = "Could not open the file picker."
    }

    fun selectFile(file: File) {
        if (file.extension.lowercase() !in importExtensions) {
            error = "Choose a JSON or XML file."
            return
        }
        if (file == selectedFile) return

        previewJob?.cancel()
        selectedFile = file
        previewScroll.scrollTo(0)
        previewText = null
        previewError = false
        previewJob = scope.launch {
            val text = withContext(ioDispatcher) {
                try {
                    file.readText()
                } catch (_: IOException) {
                    null
                } catch (_: SecurityException) {
                    null
                }
            }
            previewText = text
            previewError = text == null
        }
    }

    fun confirm() {
        val file = selectedFile ?: return
        if (importing) return

        importing = true
        scope.launch {
            try {
                importFile(file)
            } catch (e: CancellationException) {
                throw e
            } catch (e: ClientRequestException) {
                error = when (e.response.status) {
                    HttpStatusCode.BadRequest -> "The server rejected the import file."
                    HttpStatusCode.Conflict -> "That content type already exists."
                    else -> "Import failed (HTTP ${e.response.status.value})."
                }
            } catch (e: Exception) {
                error = "Could not complete the import.\n${e.message}"
            } finally {
                importing = false
            }
        }
    }
}
