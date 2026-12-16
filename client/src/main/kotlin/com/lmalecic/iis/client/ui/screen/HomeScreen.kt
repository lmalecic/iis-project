package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.jakewharton.mosaic.focus.focusGroup
import com.jakewharton.mosaic.focus.onFocusChanged
import com.jakewharton.mosaic.layout.KeyEvent
import com.jakewharton.mosaic.layout.fillMaxHeight
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.onPreviewKeyEvent
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.text.SpanStyle
import com.jakewharton.mosaic.text.buildAnnotatedString
import com.jakewharton.mosaic.text.withStyle
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Arrangement
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.textAlign
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.contenttype.withDetails
import com.lmalecic.iis.client.ui.component.BorderedTitledBox
import com.lmalecic.iis.client.ui.component.Checkbox
import com.lmalecic.iis.client.ui.component.Table
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.component.TextInputField
import com.lmalecic.iis.client.ui.component.TextInputValue
import com.lmalecic.iis.client.ui.component.handleTextInput
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigation
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.focus.wrapFocusWithTab
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.navigation.ControlHelp
import com.lmalecic.iis.client.ui.navigation.focusControls
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.client.ui.theme.asSymbol
import com.lmalecic.iis.client.ui.viewmodel.HomeViewModel
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto

@Composable
internal fun HomeScreen(viewModel: HomeViewModel) {
    LaunchedEffect(viewModel) {
        viewModel.fetchContentTypes()
    }

    HomePanes(
        results = viewModel.results,
        selectedRow = viewModel.selectedRow,
        selectedField = viewModel.selectedField,
        status = viewModel.status,
        resultsScroll = viewModel.resultsScroll,
        fieldsScroll = viewModel.fieldsScroll,
        onRowSelected = viewModel::selectRow,
        onFieldSelected = viewModel::selectField,
        onSave = viewModel::savePreview,
        onDelete = viewModel::deletePreview,
    )
}

@Composable
internal fun HomePanes(
    results: List<ContentTypeDto>,
    selectedRow: ContentTypeDto?,
    selectedField: FieldDto?,
    status: Status?,
    resultsScroll: ScrollState,
    fieldsScroll: ScrollState,
    onRowSelected: (ContentTypeDto) -> Unit,
    onFieldSelected: (String) -> Unit,
    onSave: (id: String, update: (ContentTypeDto) -> ContentTypeDto) -> Unit,
    onDelete: (ContentTypeDto) -> Unit,
) {
    var explorerFocused by remember { mutableStateOf(false) }
    var detailsFocused by remember { mutableStateOf(false) }
    var fieldsFocused by remember { mutableStateOf(false) }
    var fieldDetailsFocused by remember { mutableStateOf(false) }
    val showFieldDetails = fieldsFocused || fieldDetailsFocused
    var editDraft by remember(selectedRow?.id) { mutableStateOf<ContentTypeDraft?>(null) }
    var draftFieldId by remember(selectedRow?.id) { mutableStateOf<String?>(null) }
    val editingContentType = editDraft != null
    val fieldsRow = editDraft?.contentType ?: selectedRow
    val activeField = if (editingContentType) {
        fieldsRow?.fields?.firstOrNull { it.id == draftFieldId }
    } else {
        selectedField
    }
    val explorer = rememberFocusNavigation(FocusAxis.Vertical)
    val details = rememberFocusNavigation(
        axis = FocusAxis.Vertical,
        onExit = { explorer.requestCurrent() },
    )
    val fields = key(selectedRow?.id) {
        rememberFocusNavigation(
            axis = FocusAxis.Vertical,
            onExit = { details.requestCurrent() },
        )
    }

    val fieldDetails = rememberFocusNavigation(
        axis = FocusAxis.Vertical,
        onExit = {
            val index = fieldsRow?.fields?.indexOfFirst { it.id == activeField?.id } ?: -1
            if (!fields.requestFocus(index)) fields.requestCurrent()
        },
    )

    Row(Modifier.fillMaxSize().focusGroup()) {
        FocusNavigationGroup(explorer, orderInParent = 0) {
            BorderedTitledBox(
                title = "Content Types",
                modifier = Modifier.fillMaxHeight().weight(0.25f)
                    .onFocusChanged { explorerFocused = it.hasFocus }
                    .focusControls(
                        listOf(
                            ControlHelp("↑/↓", "Browse"),
                            ControlHelp("↵", "Open actions"),
                            ControlHelp("Esc", "Back to tabs"),
                        ),
                    ),
            ) {
                Column(Modifier.fillMaxSize().verticalScroll(resultsScroll)) {
                    if (results.isEmpty()) {
                        val message = status?.takeUnless { it is Status.Success }?.message ?: "No content types."
                        Text(message, modifier = Modifier.wrapped(), textStyle = TextStyle.Dim)
                    }
                    results.forEachIndexed { index, row ->
                        key(row.id) {
                            Row(horizontalArrangement = Arrangement.spacedBy(1)) {
                                val selected = row.id == selectedRow?.id
                                Text(
                                    value = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                textStyle = if (selected) TextStyle.Bold else TextStyle.Unspecified,
                                                background = if (selected && (explorerFocused || detailsFocused || fieldsFocused || fieldDetailsFocused)) {
                                                    AppTheme.colorScheme.focused
                                                } else {
                                                    Color.Unspecified
                                                },
                                            )
                                        ) {
                                            append(row.name)
                                        }

                                        withStyle(SpanStyle(textStyle = TextStyle.Dim + TextStyle.Italic)) {
                                            append(" (${row.id})")
                                        }
                                    },
                                    modifier = Modifier.wrapped()
                                        .navigationFocusable(
                                            order = index,
                                            onFocusChanged = { if (it.isFocused) onRowSelected(row) },
                                            onKeyEvent = { event ->
                                                if (event.key == "Enter" && !event.ctrl && !event.alt && !event.shift) {
                                                    details.requestFirst()
                                                    true
                                                } else {
                                                    false
                                                }
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(Modifier.fillMaxHeight().weight(0.75f)) {
            BorderedTitledBox(
                title = "Content Type details",
                modifier = Modifier.fillMaxWidth()
                    .onFocusChanged { detailsFocused = it.hasFocus }
                    .focusGroup(),
            ) {
                if (selectedRow == null) {
                    Text("Please select a content type.", textStyle = TextStyle.Dim + TextStyle.Italic)
                } else {
                    FocusNavigationGroup(details) {
                        ContentTypeDetails(
                            row = selectedRow,
                            editing = editingContentType,
                            onEditingChange = { editing ->
                                editDraft = if (editing) {
                                    ContentTypeDraft(
                                        contentType = selectedRow.copy(fields = selectedRow.fields.toMutableList()),
                                        savedOmittedFieldIds = selectedRow.fields.filter { it.omitted }.mapTo(mutableSetOf()) { it.id },
                                    )
                                } else {
                                    null
                                }
                                draftFieldId = if (editing) selectedField?.id else null
                            },
                            onEnterFields = fields::requestFirst,
                            onSave = { update ->
                                editDraft?.let { draft ->
                                    onSave(selectedRow.id) { current ->
                                        update(current.copy(fields = draft.contentType.fields, displayField = draft.contentType.displayField))
                                    }
                                    draftFieldId?.let(onFieldSelected)
                                }
                            },
                            onDelete = {
                                val deleted = selectedRow
                                val index = results.indexOfFirst { it.id == deleted.id }
                                val neighbor = if (index < results.lastIndex) index + 1 else index - 1
                                if (neighbor >= 0) explorer.requestFocus(neighbor)
                                onDelete(deleted)
                            },
                        )
                    }
                }
            }

            Row(Modifier.fillMaxWidth().weight(1f)) {
                BorderedTitledBox(
                    title = "Fields",
                    modifier = Modifier.fillMaxHeight()
                        .weight(1f)
                        .onFocusChanged { fieldsFocused = it.hasFocus }
                        .wrapFocusWithTab(fields)
                        .focusControls(
                            listOf(
                                ControlHelp("↑/↓", "Browse fields"),
                                ControlHelp("↵", "Field actions"),
                                ControlHelp("Esc", "Back to details"),
                            ),
                        ),
                ) {
                    fieldsRow?.let { row ->
                        key(row.id) {
                            FocusNavigationGroup(fields) {
                                FieldsTable(
                                    contentType = row,
                                    enabled = editingContentType,
                                    highlightedFieldId = activeField?.id?.takeIf { showFieldDetails },
                                    scroll = fieldsScroll,
                                    onFieldSelected = { draftFieldId = it },
                                    onExitAtTop = { details.requestFocus(EDITABLE_DETAILS_ORDER) },
                                    onOpenFieldDetails = fieldDetails::requestFirst,
                                )
                            }
                        }
                    } ?: Text("Select a content type.", textStyle = TextStyle.Dim)
                }

                BorderedTitledBox(
                    title = "Field details",
                    modifier = Modifier.fillMaxHeight()
                        .weight(1.25f)
                        .onFocusChanged { fieldDetailsFocused = it.hasFocus }
                        .focusGroup(),
                ) {
                    if (fieldsRow == null || activeField == null || !showFieldDetails) {
                        Text("Please select a field.", textStyle = TextStyle.Dim + TextStyle.Italic, modifier = Modifier.wrapped())
                    } else {
                        FocusNavigationGroup(fieldDetails, orderInParent = 1) {
                            key(fieldsRow.id) {
                                FieldDetails(
                                    field = activeField,
                                    enabled = editingContentType,
                                    identifierInUse = { id ->
                                        fieldsRow.fields.any { it.id == id && it.id != activeField.id }
                                    },
                                    onUpdateDraft = { fieldId, update ->
                                        editDraft?.let { draft ->
                                            val current = draft.contentType
                                            val fields = current.fields.mapTo(mutableListOf()) { field ->
                                                if (field.id == activeField.id) update(field) else field
                                            }
                                            val displayField = if (current.displayField == activeField.id) {
                                                fieldId
                                            } else {
                                                current.displayField
                                            }
                                            val savedOmissions = draft.savedOmittedFieldIds
                                            editDraft = draft.copy(
                                                contentType = current.copy(fields = fields, displayField = displayField),
                                                savedOmittedFieldIds = if (activeField.id in savedOmissions && fieldId != activeField.id) {
                                                    savedOmissions - activeField.id + fieldId
                                                } else {
                                                    savedOmissions
                                                },
                                            )
                                            draftFieldId = fieldId
                                        }
                                    },
                                    onDelete = deleteField@{
                                        val draft = editDraft ?: return@deleteField false
                                        if (activeField.id !in draft.savedOmittedFieldIds) return@deleteField false

                                        val current = draft.contentType
                                        val index = current.fields.indexOfFirst { it.id == activeField.id && it.omitted }
                                        if (index < 0) return@deleteField false

                                        val neighbor = if (index < current.fields.lastIndex) index + 1 else index - 1
                                        if (neighbor >= 0) {
                                            fields.requestFocus(neighbor)
                                        } else {
                                            details.requestCurrent()
                                            draftFieldId = null
                                        }
                                        val fields = current.fields.toMutableList()
                                        fields.removeAt(index)
                                        editDraft = draft.copy(
                                            contentType = current.copy(
                                                fields = fields,
                                                displayField = current.displayField.takeUnless { it == activeField.id },
                                            ),
                                            savedOmittedFieldIds = draft.savedOmittedFieldIds - activeField.id,
                                        )
                                        true
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ContentTypeDraft(
    val contentType: ContentTypeDto,
    val savedOmittedFieldIds: Set<String>,
)

private const val EDITABLE_DETAILS_ORDER = 1

@Composable
private fun ContentTypeDetails(
    row: ContentTypeDto,
    editing: Boolean,
    onEditingChange: (Boolean) -> Unit,
    onEnterFields: () -> Boolean,
    onSave: ((ContentTypeDto) -> ContentTypeDto) -> Unit,
    onDelete: () -> Unit,
) {
    var confirmingDelete by remember(row.id) { mutableStateOf(false) }
    var name by remember { mutableStateOf(TextInputValue()) }
    var description by remember { mutableStateOf(TextInputValue()) }
    val actions = rememberFocusNavigation(FocusAxis.Vertical)
    val details = rememberFocusNavigation(FocusAxis.Vertical)
    FocusFirstDetailOnEdit(editing, details)

    val updatedName = name.text.trim()
    val finishEditing = {
        actions.requestFirst()
        onEditingChange(false)
    }

    Row(Modifier.fillMaxWidth()) {
        FocusNavigationGroup(details, orderInParent = EDITABLE_DETAILS_ORDER) {
            Column(
                Modifier.weight(1f)
                    .detailEditorKeys(editing, actions::requestCurrent) { actions.requestCurrent() }
                    .focusControls(detailHelp(editing, backLabel = "Actions")),
            ) {
                Row {
                    DetailLabel("Id")
                    Text(row.id)
                }
                DetailText(
                    label = "Name",
                    value = if (editing) name else TextInputValue(row.name),
                    editing = editing,
                    order = 0,
                    maxLength = 50,
                    onValueChange = { name = it },
                )
                if (editing && updatedName.isEmpty()) {
                    Text("Name is required.", color = AppTheme.colorScheme.error, modifier = Modifier.wrapped())
                }
                DetailText(
                    label = "Description",
                    value = if (editing) description else TextInputValue(row.description.orEmpty()),
                    editing = editing,
                    order = 1,
                    placeholder = "No description",
                    maxLength = 500,
                    modifier = Modifier.onPreviewKeyEvent { event ->
                        editing && event == KeyEvent("ArrowDown") && onEnterFields()
                    },
                    onValueChange = { description = it },
                )
            }
        }
        FocusNavigationGroup(actions, orderInParent = 0) {
            Column(
                modifier = Modifier.padding(left = 1)
                    .detailEditorKeys(editing, details::requestCurrent, finishEditing)
                    .focusControls(detailHelp(editing, backLabel = if (editing) "Cancel edit" else "Content types", actions = true)),
                horizontalAlignment = Alignment.End,
            ) {
                TextButton(
                    text = if (editing) "Save" else "Edit",
                    focusOrder = 0,
                    onClick = {
                        if (editing) {
                            if (updatedName.isEmpty()) {
                                details.requestFocus(0)
                            } else {
                                onSave { current ->
                                    current.copy(name = updatedName, description = description.text.ifBlank { null })
                                }
                                finishEditing()
                            }
                        } else {
                            name = TextInputValue(row.name)
                            description = TextInputValue(row.description.orEmpty())
                            onEditingChange(true)
                        }
                    },
                )
                TextButton(
                    text = when {
                        editing -> "Cancel"
                        confirmingDelete -> "Confirm delete"
                        else -> "Delete"
                    },
                    color = if (editing) Color.Unspecified else AppTheme.colorScheme.danger,
                    modifier = Modifier.onFocusChanged { state ->
                        if (!state.isFocused) confirmingDelete = false
                    },
                    focusOrder = 1,
                    onClick = {
                        when {
                            editing -> finishEditing()
                            confirmingDelete -> {
                                confirmingDelete = false
                                onDelete()
                            }
                            else -> confirmingDelete = true
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun FocusFirstDetailOnEdit(editing: Boolean, details: FocusNavigation) {
    LaunchedEffect(editing, details) {
        if (editing && !details.requestFirst()) {
            withFrameNanos { }
            details.requestFirst()
        }
    }
}

private fun Modifier.detailEditorKeys(
    editing: Boolean,
    switchGroup: () -> Boolean,
    onEscape: () -> Unit,
): Modifier =
    onPreviewKeyEvent { event ->
        if (!editing) return@onPreviewKeyEvent false
        when (event) {
            KeyEvent("Tab"), KeyEvent("Tab", shift = true) -> switchGroup()
            KeyEvent("Escape") -> {
                onEscape()
                true
            }
            else -> false
        }
    }

private fun detailHelp(editing: Boolean, backLabel: String, actions: Boolean = false): List<ControlHelp> =
    buildList {
        add(ControlHelp("↑/↓", if (actions) "Actions" else "Details"))
        if (actions) add(ControlHelp("↵", "Use"))
        if (editing) add(ControlHelp("Tab/Shift+Tab", "Group"))
        add(ControlHelp("Esc", backLabel))
    }

@Composable
private fun DetailLabel(label: String, focused: Boolean = false) {
    val background = if (focused) AppTheme.colorScheme.focused else Color.Unspecified
    val foreground = if (focused) Color.Unspecified else AppTheme.colorScheme.primary
    Text(label, color = foreground, background = background, textStyle = TextStyle.Bold)
    Text(":", color = if (focused) Color.Unspecified else Color.White, background = background)
    Text(" ")
}

@Composable
private fun DetailText(
    label: String,
    value: TextInputValue,
    editing: Boolean,
    order: Int,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    maxLength: Int = Int.MAX_VALUE,
    onValueChange: (TextInputValue) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val inputModifier = if (editing) {
        modifier.navigationFocusable(
            order = order,
            onFocusChanged = { focused = it.isFocused },
            onKeyEvent = { event -> value.handleTextInput(event, onValueChange, onSubmit = {}, maxLength = maxLength) },
        )
    } else {
        modifier
    }
    Row(inputModifier) {
        DetailLabel(label, focused = editing && focused)
        TextInputField(
            value = value,
            placeholder = placeholder,
            active = editing && focused,
            modifier = Modifier.weight(1f),
            showPrefix = false,
        )
    }
}

@Composable
private fun DetailFlag(
    label: String,
    checked: Boolean,
    editing: Boolean,
    order: Int,
    onCheckedChange: (Boolean) -> Unit,
) {
    if (editing) {
        Checkbox(
            label = { focused -> DetailLabel(label, focused) },
            checked = checked,
            focusOrder = order,
            onCheckedChange = onCheckedChange,
        )
    } else {
        Row {
            DetailLabel(label)
            Text(checked.asSymbol())
        }
    }
}

@Composable
private fun FieldDetails(
    field: FieldDto,
    enabled: Boolean,
    identifierInUse: (String) -> Boolean,
    onUpdateDraft: (id: String, update: (FieldDto) -> FieldDto) -> Unit,
    onDelete: () -> Boolean,
) {
    var editing by remember(field.id, enabled) { mutableStateOf(false) }
    var showSaveBeforeDelete by remember(field.id, field.omitted, editing) { mutableStateOf(false) }
    var identifier by remember { mutableStateOf(TextInputValue()) }
    var name by remember { mutableStateOf(TextInputValue()) }
    var required by remember { mutableStateOf(false) }
    var localized by remember { mutableStateOf(false) }
    val scroll = remember(field.id) { ScrollState() }
    val actions = rememberFocusNavigation(FocusAxis.Vertical)
    val details = rememberFocusNavigation(FocusAxis.Vertical)
    FocusFirstDetailOnEdit(editing, details)

    val id = identifier.text.trim()
    val updatedName = name.text.trim()
    val identifierError = when {
        id.isEmpty() -> "Id is required."
        identifierInUse(id) -> "Id is already in use."
        else -> null
    }
    val finishEditing = {
        actions.requestFirst()
        editing = false
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f).onPreviewKeyEvent { event ->
                val page = (scroll.viewportSize - 2).coerceAtLeast(1)
                when (event) {
                    KeyEvent("PageUp") -> scroll.scrollBy(-page)
                    KeyEvent("PageDown") -> scroll.scrollBy(page)
                    else -> false
                }
            },
        ) {
            FocusNavigationGroup(details, orderInParent = EDITABLE_DETAILS_ORDER) {
                Column(
                    Modifier.fillMaxHeight().weight(1f)
                        .detailEditorKeys(editing, actions::requestCurrent) { actions.requestCurrent() }
                        .focusControls(detailHelp(editing, backLabel = "Actions"))
                        .verticalScroll(scroll),
                ) {
                    DetailText(
                        label = "Id",
                        value = if (editing) identifier else TextInputValue(field.id),
                        editing = editing,
                        order = 0,
                        onValueChange = { identifier = it },
                    )
                    if (editing && identifierError != null) {
                        Text(identifierError, color = AppTheme.colorScheme.error, modifier = Modifier.wrapped())
                    }
                    DetailText(
                        label = "Name",
                        value = if (editing) name else TextInputValue(field.name),
                        editing = editing,
                        order = 1,
                        onValueChange = { name = it },
                    )
                    if (editing && updatedName.isEmpty()) {
                        Text("Name is required.", color = AppTheme.colorScheme.error, modifier = Modifier.wrapped())
                    }
                    DetailFlag("Required", if (editing) required else field.required, editing, order = 2) { required = it }
                    DetailFlag("Localized", if (editing) localized else field.localized, editing, order = 3) { localized = it }
                }
            }
            FocusNavigationGroup(actions, orderInParent = 0) {
                Column(
                    modifier = Modifier.padding(left = 1)
                        .wrapFocusWithTab(actions, enabled = !editing)
                        .detailEditorKeys(editing, details::requestCurrent, finishEditing)
                        .focusControls(detailHelp(editing, backLabel = if (editing) "Cancel edit" else "Fields", actions = true)),
                    horizontalAlignment = Alignment.End,
                ) {
                    TextButton(
                        text = if (editing) "Confirm" else "Edit",
                        enabled = enabled,
                        focusOrder = 0,
                        onClick = {
                            if (editing) {
                                when {
                                    identifierError != null -> details.requestFocus(0)
                                    updatedName.isEmpty() -> details.requestFocus(1)
                                    else -> {
                                        onUpdateDraft(id) { current ->
                                            current.withDetails(id = id, name = updatedName, required = required, localized = localized)
                                        }
                                        finishEditing()
                                    }
                                }
                            } else {
                                identifier = TextInputValue(field.id)
                                name = TextInputValue(field.name)
                                required = field.required
                                localized = field.localized
                                editing = true
                            }
                        },
                    )
                    TextButton(
                        text = if (editing) "Cancel" else if (field.disabled) "Show" else "Hide",
                        enabled = enabled,
                        focusOrder = 1,
                        onClick = {
                            if (editing) {
                                finishEditing()
                            } else {
                                onUpdateDraft(field.id) { current -> current.withDetails(disabled = !current.disabled) }
                            }
                        },
                    )
                    if (!editing) {
                        TextButton(
                            text = if (field.omitted) "Include" else "Omit",
                            modifier = Modifier.padding(top = 1),
                            enabled = enabled,
                            focusOrder = 2,
                            onClick = {
                                onUpdateDraft(field.id) { current -> current.withDetails(omitted = !current.omitted) }
                            },
                        )
                        if (field.omitted) {
                            TextButton(
                                text = "Delete",
                                color = AppTheme.colorScheme.danger,
                                enabled = enabled,
                                focusOrder = 3,
                                onClick = { showSaveBeforeDelete = !onDelete() },
                            )
                        }
                    }
                }
            }
        }
        if (showSaveBeforeDelete) {
            Text("Save changes first.", color = AppTheme.colorScheme.error, modifier = Modifier.wrapped())
        }
    }
}

@Composable
private fun FieldsTable(
    contentType: ContentTypeDto,
    enabled: Boolean,
    highlightedFieldId: String?,
    scroll: ScrollState,
    onFieldSelected: (String) -> Unit,
    onExitAtTop: () -> Boolean,
    onOpenFieldDetails: () -> Boolean,
) {
    val fields = remember(contentType.fields) { contentType.fields.withIndex().toList() }

    Table(
        items = fields,
        modifier = Modifier.fillMaxSize(),
        bodyModifier = Modifier.verticalScroll(scroll),
        rowModifier = { index, (_, field) ->
            Modifier.navigationFocusable(
                order = index,
                enabled = enabled,
                onFocusChanged = { state -> if (state.isFocused) onFieldSelected(field.id) },
                onKeyEvent = { event ->
                    when (event) {
                        KeyEvent("Enter") -> onOpenFieldDetails()
                        KeyEvent("ArrowUp") -> index == 0 && onExitAtTop()
                        else -> false
                    }
                },
            )
        },
        emptyContent = { Text("No fields.", textStyle = TextStyle.Dim) },
        rowKey = { (_, field) -> field.id },
    ) {
        column(
            fitContents = true,
            header = { TableHeading("#", alignment = Alignment.End) },
            cell = { (index, field) ->
                TableCell(
                    value = (index + 1).toString(),
                    focused = field.id == highlightedFieldId,
                    alignment = Alignment.End,
                )
            }
        )

        column(
            header = { TableHeading("Id") },
            cell = { (_, field) ->
                TableCell(
                    value = field.id,
                    focused = field.id == highlightedFieldId
                )
            }
        )

        column(
            header = { TableHeading("Name") },
            cell = { (_, field) ->
                TableCell(
                    value = field.name,
                    focused = field.id == highlightedFieldId
                )
            }
        )

        column(
            weight = 0.5f,
            header = { TableHeading("Localized", alignment = Alignment.End, paddingRight = 0) },
            cell = { (_, field) ->
                TableCell(
                    value = field.localized.asSymbol(),
                    focused = field.id == highlightedFieldId,
                    alignment = Alignment.End,
                    paddingRight = 0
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
