package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.focus.focusGroup
import com.jakewharton.mosaic.focus.focusTrap
import com.jakewharton.mosaic.layout.fillMaxHeight
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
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
    val launcher = rememberFilePickerLauncher(
        type = FileKitType.File(importExtensions),
        dialogSettings = FileKitDialogSettings(title = "Select a JSON or XML file"),
        onError = {
            pickerOpen = false
            viewModel.pickerFailed()
        },
    ) { selection ->
        pickerOpen = false
        selection?.file?.let(viewModel::selectFile)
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
) {
    val panes = rememberFocusNavigation(FocusAxis.Horizontal)

    FocusNavigationGroup(panes, orderInParent = 0) {
        val controls = rememberFocusNavigation(
            axis = FocusAxis.Vertical,
        )
        val previewNavigation = rememberFocusNavigation(
            axis = FocusAxis.Vertical,
        )

        Row(Modifier.fillMaxSize().focusGroup()) {
            FocusNavigationGroup(controls, orderInParent = 0) {
                BorderedTitledBox(
                    title = "Import",
                    modifier = Modifier.fillMaxHeight()
                        .weight(0.4f)
                        .focusControls(
                            listOf(
                                ControlHelp("↑/↓", "Focus button"),
                                ControlHelp("↵", "Activate button"),
                                ControlHelp("→", "Preview"),
                                ControlHelp("Esc", "Back to tabs"),
                            ),
                        )
                        .focusTrap(enabled = pickerOpen),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1)) {
                        Column(verticalArrangement = Arrangement.spacedBy(1)) {
                            Text(
                                value = selectedPath?.map { if (it.isISOControl()) '\uFFFD' else it }?.joinToString("")
                                    ?: "Please select a .json or .xml file.",
                                textStyle = TextStyle.Dim + TextStyle.Italic,
                                modifier = Modifier.fillMaxWidth().wrapped(),
                            )

                            importStatus?.let { status ->
                                Text(
                                    value = if (status is Status.Error) {
                                        (listOf(status.message) + status.errors).joinToString("\n\n")
                                    } else {
                                        status.message
                                    },
                                    color = when (status) {
                                        is Status.Success -> AppTheme.colorScheme.primary
                                        is Status.Error -> AppTheme.colorScheme.error
                                        is Status.InProgress -> Color.Unspecified
                                    },
                                    modifier = Modifier.wrapped(),
                                )
                            }
                        }
                        Column {
                            TextButton(
                                text = "Choose file",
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
                    scroll = previewScroll,
                    placeholder = previewPlaceholder,
                    modifier = Modifier.fillMaxHeight().weight(0.6f).focusControls(
                        listOf(
                            ControlHelp("↑/↓", "Scroll"),
                            ControlHelp("PgUp/PgDn", "Page preview"),
                            ControlHelp("←", "Import controls"),
                            ControlHelp("Esc", "Back to tabs"),
                        ),
                    ),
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
    scroll: ScrollState = rememberScrollState(),
) {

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
