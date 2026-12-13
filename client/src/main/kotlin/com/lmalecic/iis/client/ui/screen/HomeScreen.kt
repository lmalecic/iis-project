package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.focus.focusGroup
import com.jakewharton.mosaic.focus.onFocusChanged
import com.jakewharton.mosaic.layout.fillMaxHeight
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.textAlign
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.ui.component.BorderedTitledBox
import com.lmalecic.iis.client.ui.component.Table
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.navigation.ControlHelp
import com.lmalecic.iis.client.ui.navigation.focusControls
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.client.ui.theme.asSymbol
import com.lmalecic.iis.client.ui.viewmodel.HomeViewModel
import com.lmalecic.iis.dto.contenttype.ContentTypeDto

@Composable
internal fun HomeScreen(viewModel: HomeViewModel) {
    LaunchedEffect(viewModel) {
        viewModel.fetchContentTypes()
    }

    HomePanes(
        results = viewModel.results,
        selectedRow = viewModel.selectedRow,
        status = viewModel.status,
        resultsScroll = viewModel.resultsScroll,
        fieldsScroll = viewModel.fieldsScroll,
        onRowSelected = viewModel::selectRow,
    )
}

@Composable
internal fun HomePanes(
    results: List<ContentTypeDto>,
    selectedRow: ContentTypeDto?,
    status: Status?,
    resultsScroll: ScrollState,
    fieldsScroll: ScrollState,
    onRowSelected: (ContentTypeDto) -> Unit,
) {
    var fieldsHaveFocus by remember { mutableStateOf(false) }
    val contentTypes = rememberFocusNavigation(FocusAxis.Vertical)
    val fields = key(selectedRow?.id) {
        rememberFocusNavigation(
            axis = FocusAxis.Vertical,
            onExit = { contentTypes.requestCurrent() },
        )
    }

    Row(Modifier.fillMaxSize().focusGroup()) {
        FocusNavigationGroup(contentTypes, orderInParent = 0) {
            BorderedTitledBox(
                title = "Content Types" + when {
                    status !is Status.Success || results.isEmpty() -> ""
                    else -> " • ${results.size} total"
                },
                modifier = Modifier.fillMaxHeight().weight(1f).focusControls(
                    buildList {
                        add(ControlHelp("↑/↓", "Browse content types"))
                        if (selectedRow?.fields?.isNotEmpty() == true) {
                            add(ControlHelp("↵", "Enter fields"))
                        }
                        add(ControlHelp("Esc", "Back to tabs"))
                    },
                ),
            ) {
                ContentTypesTable(
                    results = results,
                    highlightedRowId = selectedRow?.id?.takeIf { fieldsHaveFocus },
                    scroll = resultsScroll,
                    onRowSelected = onRowSelected,
                    onEnterFields = { fields.requestCurrent() },
                )
            }
        }

        BorderedTitledBox(
            title = "Fields",
            modifier = Modifier.fillMaxHeight().weight(1f)
                .onFocusChanged { fieldsHaveFocus = it.hasFocus }
                .focusControls(
                    listOf(
                        ControlHelp("↑/↓", "Browse fields"),
                        ControlHelp("Esc", "Back to content types"),
                    ),
                ),
        ) {
            if (selectedRow == null) {
                Text("Please select a Content Type.", textStyle = TextStyle.Italic + TextStyle.Dim)
            } else {
                key(selectedRow.id) {
                    FocusNavigationGroup(fields) {
                        FieldsTable(contentType = selectedRow, scroll = fieldsScroll)
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldsTable(
    contentType: ContentTypeDto,
    scroll: ScrollState,
) {
    val fields = remember(contentType.fields) { contentType.fields.withIndex().toList() }
    var focusedIndex by remember(contentType) { mutableIntStateOf(-1) }

    Table(
        items = fields,
        modifier = Modifier.fillMaxSize(),
        bodyModifier = Modifier.verticalScroll(scroll),
        rowModifier = { index, _ ->
            Modifier.navigationFocusable(
                order = index + 1,
                onFocusChanged = { state ->
                    if (state.isFocused) {
                        focusedIndex = index
                    } else if (focusedIndex == index) {
                        focusedIndex = -1
                    }
                }
            )
        }
    ) {
        column(
            weight = 0.25f,
            header = { TableHeading("#") },
            cell = { (index, _) ->
                TableCell(
                    value = (index + 1).toString(),
                    focused = index == focusedIndex,
                )
            }
        )

        column(
            header = { TableHeading("Identifier") },
            cell = { (index, field) ->
                TableCell(
                    value = field.id,
                    focused = index == focusedIndex
                )
            }
        )

        column(
            header = { TableHeading("Name") },
            cell = { (index, field) ->
                TableCell(
                    value = field.name,
                    focused = index == focusedIndex
                )
            }
        )

        column(
            weight = 0.5f,
            header = { TableHeading("Localized") },
            cell = { (index, field) ->
                TableCell(
                    value = field.localized.asSymbol(),
                    focused = index == focusedIndex
                )
            }
        )
    }
}

@Composable
private fun ContentTypesTable(
    results: List<ContentTypeDto>,
    highlightedRowId: String?,
    scroll: ScrollState,
    onRowSelected: (ContentTypeDto) -> Unit,
    onEnterFields: () -> Unit,
) {
    val rows = remember(results) { results.withIndex().toList() }
    var focusedIndex by remember(results) { mutableIntStateOf(-1) }

    Table(
        items = rows,
        modifier = Modifier.fillMaxSize(),
        bodyModifier = Modifier.verticalScroll(scroll),
        rowModifier = { index, row ->
            Modifier.navigationFocusable(
                order = index + 1,
                onKeyEvent = { event ->
                    if (event.key == "Enter" && !event.ctrl && !event.alt && !event.shift) {
                        onEnterFields()
                        true
                    } else {
                        false
                    }
                },
                onFocusChanged = { state ->
                    if (state.isFocused) {
                        focusedIndex = index
                        onRowSelected(row.value)
                    } else if (focusedIndex == index) {
                        focusedIndex = -1
                    }
                }
            )
        }
    ) {
        column(
            header = { TableHeading("Identifier") },
            cell = { (index, row) ->
                TableCell(
                    value = row.id,
                    focused = index == focusedIndex || row.id == highlightedRowId,
                )
            }
        )

        column(
            header = { TableHeading("Name") },
            cell = { (index, row) ->
                TableCell(
                    value = row.name,
                    focused = index == focusedIndex || row.id == highlightedRowId
                )
            }
        )

        column(
            weight = 0.333f,
            header = { TableHeading("Fields") },
            cell = { (index, row) ->
                TableCell(
                    value = row.fields.size.toString(),
                    focused = index == focusedIndex || row.id == highlightedRowId
                )
            }
        )
    }
}

@Composable
private fun TableHeading(
    value: String,
    paddingRight: Int = 1,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Text(
        value = value,
        modifier = Modifier.fillMaxWidth()
            .padding(right = paddingRight)
            .wrapped()
            .textAlign(alignment),
        textStyle = TextStyle.Bold + TextStyle.Dim
    )
}

@Composable
private fun TableCell(
    value: String,
    color: Color = Color.Unspecified,
    textStyle: TextStyle = TextStyle.Unspecified,
    paddingRight: Int = 1,
    alignment: Alignment.Horizontal = Alignment.Start,
    focused: Boolean = false,
) {
    Text(
        value = value,
        background = if (focused) AppTheme.colorScheme.focused else color,
        modifier = Modifier.fillMaxWidth()
            .padding(right = paddingRight)
            .wrapped()
            .textAlign(alignment),
        textStyle = if (focused) TextStyle.Bold + textStyle else textStyle,
    )
}
