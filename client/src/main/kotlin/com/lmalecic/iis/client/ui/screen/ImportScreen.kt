package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.focus.focusGroup
import com.jakewharton.mosaic.focus.focusTrap
import com.jakewharton.mosaic.layout.fillMaxHeight
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Arrangement
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.ContentTypeRestClient
import com.lmalecic.iis.client.ui.component.BorderedTitledBox
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.state.rememberScrollState
import com.lmalecic.iis.client.ui.theme.AppTheme
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

private val importExtensions = setOf("json", "xml")

@Composable
fun ImportScreen() {
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var pickerOpen by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val launcher = rememberFilePickerLauncher(
        type = FileKitType.File(importExtensions),
        dialogSettings = FileKitDialogSettings(title = "Select a JSON or XML file"),
        onError = {
            pickerOpen = false
            error = "Could not open the file picker."
        },
    ) { selection ->
        pickerOpen = false
        val file = selection?.file
        if (file != null) {
            if (file.extension.lowercase() in importExtensions) {
                selectedFile = file
            } else {
                error = "Choose a JSON or XML file."
            }
        }
    }

    var previewText by remember(selectedFile) { mutableStateOf<String?>(null) }
    var previewError by remember(selectedFile) { mutableStateOf(false) }
    LaunchedEffect(selectedFile) {
        val file = selectedFile ?: return@LaunchedEffect
        try {
            previewText = withContext(Dispatchers.IO) { file.readText() }
        } catch (_: IOException) {
            previewError = true
        } catch (_: SecurityException) {
            previewError = true
        }
    }

    val contentTypeRestClient = remember { ContentTypeRestClient() }
    DisposableEffect(contentTypeRestClient) {
        onDispose { contentTypeRestClient.close() }
    }

    val importScope = rememberCoroutineScope()
    var importing by remember { mutableStateOf(false) }

    ImportScreenContent(
        selectedPath = selectedFile?.path,
        preview = previewText ?: when {
            previewError -> "Could not read the selected file."
            selectedFile != null -> "Loading preview..."
            else -> "Nothing to preview."
        },
        previewPlaceholder = previewText == null,
        pickerOpen = pickerOpen,
        error = error,
        onChooseFile = {
            if (!pickerOpen) {
                error = null
                pickerOpen = true
                launcher.launch()
            }
        },
        onConfirm = {
            val file = selectedFile ?: return@ImportScreenContent
            if (importing || pickerOpen) return@ImportScreenContent

            importing = true

            importScope.launch {
                try {
                    val imported = contentTypeRestClient.importFile(file)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: ClientRequestException) {
                    error = when (exception.response.status) {
                        HttpStatusCode.BadRequest -> "The server rejected the import file."
                        HttpStatusCode.Conflict -> "That content type already exists."
                        else -> "Import failed (HTTP ${exception.response.status.value})."
                    }
                } catch (e: Exception) {
                    error = "Could not complete the import." + "\n${e.message}"
                } finally {
                    importing = false
                }
            }
        }
    )
}

@Composable
internal fun ImportScreenContent(
    selectedPath: String?,
    preview: String,
    previewPlaceholder: Boolean,
    pickerOpen: Boolean,
    error: String?,
    onChooseFile: () -> Unit,
    onConfirm: () -> Unit,
) {
    val panes = rememberFocusNavigation(FocusAxis.Horizontal)

    FocusNavigationGroup(panes, orderInParent = 0) {
        val controls = rememberFocusNavigation(
            axis = FocusAxis.Vertical,
            exitAtStart = true,
        )
        val previewNavigation = rememberFocusNavigation(
            axis = FocusAxis.Vertical,
            exitAtStart = true,
        )

        Row(Modifier.fillMaxSize().focusGroup()) {
            FocusNavigationGroup(controls, orderInParent = 0) {
                BorderedTitledBox(
                    title = "Import",
                    modifier = Modifier.fillMaxHeight()
                        .weight(0.4f)
                        .focusTrap(enabled = pickerOpen),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1)) {
                        Column {
                            Text(
                                value = selectedPath?.map { if (it.isISOControl()) '\uFFFD' else it }?.joinToString("")
                                    ?: "Please select a .json or .xml file.",
                                textStyle = TextStyle.Dim + TextStyle.Italic,
                                modifier = Modifier.fillMaxWidth().wrapped(),
                            )
                            error?.let { Text(it, color = AppTheme.colorScheme.error) }
                        }
                        Column {
                            TextButton(
                                text = "Choose File...",
                                focusOrder = 0,
                                onClick = onChooseFile,
                            )
                            if (selectedPath != null) {
                                TextButton(
                                    text = "Confirm",
                                    focusOrder = 1,
                                    onClick = onConfirm,
                                )
                            }
                        }
                    }
                }
            }

            FocusNavigationGroup(previewNavigation, orderInParent = 1) {
                ImportPreview(
                    value = preview,
                    placeholder = previewPlaceholder,
                    modifier = Modifier.fillMaxHeight().weight(0.6f),
                )
            }
        }
    }
}

@Composable
internal fun ImportPreview(
    value: String,
    modifier: Modifier = Modifier,
    placeholder: Boolean = false,
) {
    val scroll = rememberScrollState()
    LaunchedEffect(value, placeholder) { scroll.scrollTo(0) }

    BorderedTitledBox(title = "Preview", modifier = modifier) {
        Box(
            Modifier.fillMaxSize().navigationFocusable(order = 2, onKeyEvent = { event ->
                if (event.ctrl || event.alt || event.shift) {
                    false
                } else {
                    when (event.key) {
                        "ArrowUp" -> {
                            scroll.scrollBy(-1)
                            true
                        }
                        "ArrowDown" -> {
                            scroll.scrollBy(1)
                            true
                        }
                        "PageUp" -> scroll.scrollBy(-(scroll.viewportSize - 2).coerceAtLeast(1))
                        "PageDown" -> scroll.scrollBy((scroll.viewportSize - 2).coerceAtLeast(1))
                        else -> false
                    }
                }
            }),
        ) {
            Text(
                value = value,
                textStyle = if (placeholder) TextStyle.Dim + TextStyle.Italic
                    else TextStyle.Unspecified,
                modifier = Modifier.fillMaxWidth()
                    .verticalScroll(scroll)
                    .wrapped(),
            )
        }
    }
}
