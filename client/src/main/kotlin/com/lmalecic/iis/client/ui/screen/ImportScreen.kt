package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.focus.focusGroup
import com.jakewharton.mosaic.focus.focusTrap
import com.jakewharton.mosaic.focus.onFocusChanged
import com.jakewharton.mosaic.layout.KeyEvent
import com.jakewharton.mosaic.layout.fillMaxHeight
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.onPreviewKeyEvent
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Arrangement
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.ui.component.BorderedTitledBox
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.navigation.ControlHelp
import com.lmalecic.iis.client.ui.navigation.focusControls
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.rememberScrollState
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.client.ui.viewmodel.ImportViewModel
import com.lmalecic.iis.client.ui.viewmodel.importExtensions
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher

@Composable
internal fun ImportScreen(viewModel: ImportViewModel) {
    var pickerOpen by remember { mutableStateOf(false) }
    var focusConfirm by remember { mutableStateOf(false) }
    val launcher = rememberFilePickerLauncher(
        type = FileKitType.File(importExtensions),
        dialogSettings = FileKitDialogSettings(title = "Select a JSON or XML file"),
        onError = {
            pickerOpen = false
            viewModel.pickerFailed()
        },
    ) { selection ->
        pickerOpen = false
        selection?.file?.let { file ->
            viewModel.selectFile(file)
            focusConfirm = viewModel.selectedFile == file && viewModel.importStatus !is Status.InProgress
        }
    }

    ImportScreenContent(
        selectedPath = viewModel.selectedFile?.path,
        preview = viewModel.preview,
        previewPlaceholder = viewModel.previewText == null,
        pickerOpen = pickerOpen,
        importStatus = viewModel.importStatus,
        onChooseFile = {
            if (!pickerOpen && viewModel.importStatus !is Status.InProgress) {
                viewModel.clearStatus()
                pickerOpen = true
                launcher.launch()
            }
        },
        onConfirm = { if (!pickerOpen) viewModel.confirm() },
        previewScroll = viewModel.previewScroll,
        focusConfirm = focusConfirm,
        onConfirmFocused = { focusConfirm = false },
    )
}

@Composable
internal fun ImportScreenContent(
    selectedPath: String?,
    preview: String,
    previewPlaceholder: Boolean,
    pickerOpen: Boolean,
    importStatus: Status?,
    onChooseFile: () -> Unit,
    onConfirm: () -> Unit,
    previewScroll: ScrollState = rememberScrollState(),
    focusConfirm: Boolean = false,
    onConfirmFocused: () -> Unit = {},
) {
    val panes = rememberFocusNavigation(FocusAxis.Vertical)
    val progress = importStatus as? Status.InProgress
    val success = importStatus as? Status.Success
    val error = importStatus as? Status.Error
    val errorScroll = remember(error) { ScrollState() }
    var lastFocusedPane by remember { mutableStateOf<ImportPane?>(null) }

    FocusNavigationGroup(panes, orderInParent = 0) {
        val controls = rememberFocusNavigation(FocusAxis.Horizontal)
        val documents = rememberFocusNavigation(FocusAxis.Horizontal)

        LaunchedEffect(progress != null, selectedPath, error != null, focusConfirm) {
            when {
                focusConfirm && selectedPath != null && progress == null -> {
                    if (controls.requestFocus(CONFIRM_ORDER)) onConfirmFocused()
                }
                lastFocusedPane == ImportPane.Controls -> controls.requestCurrent()
                lastFocusedPane == ImportPane.Errors && error == null -> documents.requestFirst()
            }
        }

        Column(
            Modifier.fillMaxSize().focusGroup().onPreviewKeyEvent { event ->
                if (event == KeyEvent("Escape") && !pickerOpen) lastFocusedPane = null
                false
            },
        ) {
            FocusNavigationGroup(controls, orderInParent = 0) {
                BorderedTitledBox(
                    title = "Import",
                    modifier = Modifier.fillMaxWidth()
                        .onFocusChanged { if (it.hasFocus) lastFocusedPane = ImportPane.Controls }
                        .onPreviewKeyEvent { event ->
                            event == KeyEvent("ArrowDown") && !pickerOpen && documents.requestFirst()
                        }
                        .focusControls(
                            buildList {
                                if (progress == null) {
                                    add(ControlHelp("←/→", "Focus button"))
                                    add(ControlHelp("↵", "Activate button"))
                                }
                                add(ControlHelp("↓", "Preview"))
                                add(ControlHelp("Esc", "Back to tabs"))
                            },
                        )
                        .focusTrap(enabled = pickerOpen),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1)) {
                        Text(
                            value = success?.message
                                ?: selectedPath?.map { if (it.isISOControl()) '\uFFFD' else it }?.joinToString("")
                                ?: "Please select a .json or .xml file.",
                            color = Color.Unspecified,
                            textStyle = TextStyle.Dim + TextStyle.Italic,
                            modifier = Modifier.weight(1f).wrapped(),
                        )

                        if (progress != null) {
                            Text(
                                value = progress.message,
                                textStyle = TextStyle.Italic,
                                modifier = Modifier.navigationFocusable(order = 0),
                            )
                        } else {
                            TextButton(
                                text = "Choose file",
                                focusOrder = 0,
                                onClick = onChooseFile,
                            )
                            if (selectedPath != null) {
                                TextButton(
                                    text = "Confirm",
                                    focusOrder = CONFIRM_ORDER,
                                    onClick = onConfirm,
                                )
                            }
                        }
                    }
                }
            }

            FocusNavigationGroup(documents, orderInParent = 1) {
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    ImportPreview(
                        value = preview,
                        scroll = previewScroll,
                        placeholder = previewPlaceholder,
                        modifier = Modifier.fillMaxHeight().weight(2f)
                            .onFocusChanged { if (it.hasFocus) lastFocusedPane = ImportPane.Preview }
                            .focusControls(
                                buildList {
                                    add(ControlHelp("↑/↓", "Scroll"))
                                    add(ControlHelp("PgUp/PgDn", "Page preview"))
                                    add(ControlHelp("↑ at top", "Import controls"))
                                    if (error != null) add(ControlHelp("→", "Errors"))
                                    add(ControlHelp("Esc", "Back to tabs"))
                                },
                            ),
                        onUpAtTop = controls::requestCurrent,
                    )

                    if (error != null) {
                        ImportDocumentPane(
                            title = "Errors",
                            value = (listOf(error.message) + error.errors).joinToString("\n\n"),
                            scroll = errorScroll,
                            order = 3,
                            color = AppTheme.colorScheme.error,
                            modifier = Modifier.fillMaxHeight().weight(1f)
                                .onFocusChanged { if (it.hasFocus) lastFocusedPane = ImportPane.Errors }
                                .focusControls(
                                    listOf(
                                        ControlHelp("↑/↓", "Scroll"),
                                        ControlHelp("PgUp/PgDn", "Page errors"),
                                        ControlHelp("↑ at top", "Import controls"),
                                        ControlHelp("←", "Preview"),
                                        ControlHelp("Esc", "Back to tabs"),
                                    ),
                                ),
                            onUpAtTop = controls::requestCurrent,
                        )
                    }
                }
            }
        }
    }
}

private const val CONFIRM_ORDER = 1

private enum class ImportPane { Controls, Preview, Errors }

@Composable
internal fun ImportPreview(
    value: String,
    modifier: Modifier = Modifier,
    placeholder: Boolean = false,
    scroll: ScrollState = rememberScrollState(),
    onUpAtTop: () -> Boolean = { false },
) {
    ImportDocumentPane(
        title = "Preview",
        value = value,
        modifier = modifier,
        scroll = scroll,
        order = 2,
        textStyle = if (placeholder) TextStyle.Dim + TextStyle.Italic else TextStyle.Unspecified,
        onUpAtTop = onUpAtTop,
    )
}

@Composable
private fun ImportDocumentPane(
    title: String,
    value: String,
    scroll: ScrollState,
    order: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textStyle: TextStyle = TextStyle.Unspecified,
    onUpAtTop: () -> Boolean = { false },
) {
    BorderedTitledBox(title = title, modifier = modifier) {
        Box(
            Modifier.fillMaxSize().navigationFocusable(order = order, onKeyEvent = { event ->
                when (event) {
                    KeyEvent("ArrowUp") -> {
                        if (!scroll.scrollBy(-1)) onUpAtTop()
                        true
                    }
                    KeyEvent("ArrowDown") -> {
                        scroll.scrollBy(1)
                        true
                    }
                    KeyEvent("PageUp") -> scroll.scrollBy(-(scroll.viewportSize - 2).coerceAtLeast(1))
                    KeyEvent("PageDown") -> scroll.scrollBy((scroll.viewportSize - 2).coerceAtLeast(1))
                    else -> false
                }
            }),
        ) {
            Text(
                value = value,
                color = color,
                textStyle = textStyle,
                modifier = Modifier.fillMaxWidth().verticalScroll(scroll).wrapped(),
            )
        }
    }
}
