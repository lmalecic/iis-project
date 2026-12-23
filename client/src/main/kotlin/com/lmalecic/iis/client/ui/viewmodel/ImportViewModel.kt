package com.lmalecic.iis.client.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lmalecic.iis.client.contenttype.ContentTypeImportClient
import com.lmalecic.iis.client.contenttype.ValidationError
import com.lmalecic.iis.client.contenttype.exception.ImportFailedException
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.util.pluralizeWithCount
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

internal val importExtensions = setOf("json", "xml")

internal class ImportViewModel(
    private val scope: CoroutineScope,
    private val client: ContentTypeImportClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    var selectedFile by mutableStateOf<File?>(null)
        private set
    var importStatus by mutableStateOf<Status?>(null)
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

    fun clearStatus() {
        if (importStatus !is Status.InProgress) importStatus = null
    }

    fun pickerFailed() {
        importStatus = Status.Error("Could not open the file picker.")
    }

    fun selectFile(file: File) {
        if (importStatus is Status.InProgress) return
        if (file.extension.lowercase() !in importExtensions) {
            importStatus = Status.Error("Please choose a JSON or XML file.")
            return
        }
        if (file == selectedFile) return

        clearStatus()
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
        if (importStatus is Status.InProgress) return

        importStatus = Status.InProgress()
        scope.launch {
            val imported = try {
                client.importFile(file)
            } catch (e: CancellationException) {
                importStatus = null
                throw e
            } catch (e: ImportFailedException) {
                importStatus = Status.Error(
                    message = e.problem.detail,
                    errors = e.problem.errors.map { it.toDisplayMessage() },
                )
                return@launch
            } catch (e: ClientRequestException) {
                importStatus = Status.Error(
                    when (e.response.status) {
                        HttpStatusCode.BadRequest -> "The server rejected the import file."
                        HttpStatusCode.Conflict -> "That content type already exists."
                        else -> "Import failed (HTTP ${e.response.status.value})."
                    }
                )
                return@launch
            } catch (e: Exception) {
                importStatus = Status.Error(
                    message = "Could not complete the import.",
                    errors = listOfNotNull(e.message?.takeIf { it.isNotBlank() }),
                )
                return@launch
            }

            previewJob?.cancel()
            selectedFile = null
            previewText = null
            previewError = false
            previewScroll.scrollTo(0)
            val success = Status.Success("Successfully imported ${imported.name} with ${"field".pluralizeWithCount(imported.fields.count())}.")
            importStatus = success
            delay(3_000)
            if (importStatus === success) importStatus = null
        }
    }
}
