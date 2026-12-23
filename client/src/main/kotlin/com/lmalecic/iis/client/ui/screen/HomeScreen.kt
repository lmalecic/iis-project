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
import com.jakewharton.mosaic.layout.clipToBounds
import com.jakewharton.mosaic.layout.drawBehind
import com.jakewharton.mosaic.layout.fillMaxHeight
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.layout
import com.jakewharton.mosaic.layout.onPlaced
import com.jakewharton.mosaic.layout.onPreviewKeyEvent
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.text.SpanStyle
import com.jakewharton.mosaic.text.buildAnnotatedString
import com.jakewharton.mosaic.text.withStyle
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Arrangement
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.RowScope
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.textAlign
import com.jakewharton.mosaic.ui.unit.IntOffset
import com.jakewharton.mosaic.ui.unit.IntRect
import com.jakewharton.mosaic.ui.unit.constrainHeight
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.contenttype.FieldSettingsDraft
import com.lmalecic.iis.client.contenttype.effectiveId
import com.lmalecic.iis.client.contenttype.settingsSpec
import com.lmalecic.iis.client.contenttype.withDetails
import com.lmalecic.iis.client.ui.component.BorderedTitledBox
import com.lmalecic.iis.client.ui.component.DropdownOptions
import com.lmalecic.iis.client.ui.component.Table
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.component.border
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigation
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.focus.wrapFocusWithTab
import com.lmalecic.iis.client.ui.modifier.deltaToReveal
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.navigation.ControlHelp
import com.lmalecic.iis.client.ui.navigation.focusControls
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.client.ui.theme.asSymbol
import com.lmalecic.iis.client.ui.viewmodel.HomeViewModel
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.field.AssetArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.AssetFieldDto
import com.lmalecic.iis.dto.contenttype.field.BooleanFieldDto
import com.lmalecic.iis.dto.contenttype.field.DateFieldDto
import com.lmalecic.iis.dto.contenttype.field.EntryArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.EntryFieldDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto
import com.lmalecic.iis.dto.contenttype.field.LocationFieldDto
import com.lmalecic.iis.dto.contenttype.field.NumberFieldDto
import com.lmalecic.iis.dto.contenttype.field.ObjectFieldDto
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import com.lmalecic.iis.dto.contenttype.field.TextFieldDto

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
        onSave = viewModel::saveContentType,
        onDelete = viewModel::deleteContentType,
        saveStatus = viewModel.saveStatus,
        deleteStatus = viewModel.deleteStatus,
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
    onSave: (draft: ContentTypeDto, isNew: Boolean) -> Unit,
    onDelete: (ContentTypeDto) -> Unit,
    saveStatus: Status? = null,
    deleteStatus: Status? = null,
) {
    var explorerFocused by remember { mutableStateOf(false) }
    var detailsFocused by remember { mutableStateOf(false) }
    var fieldsFocused by remember { mutableStateOf(false) }
    var fieldDetailsFocused by remember { mutableStateOf(false) }
    val showFieldDetails = fieldsFocused || fieldDetailsFocused
    var editDraft by remember(selectedRow?.id) { mutableStateOf<ContentTypeDraft?>(null) }
    var draftFieldId by remember(selectedRow?.id) { mutableStateOf<String?>(null) }
    val linkContentTypes = remember(results) { results.associate { it.id to it.name } }
    val editingContentType = editDraft != null
    val creatingContentType = editDraft?.isNew == true
    var newContentTypeFocused by remember { mutableStateOf(false) }
    var pendingContentTypeId by remember { mutableStateOf<String?>(null) }
    var fieldTemplate by remember(selectedRow?.id, editingContentType) { mutableStateOf<FieldDto?>(null) }
    var fieldTypeIndex by remember(selectedRow?.id, editingContentType) { mutableStateOf<Int?>(null) }
    var newFieldAnchor by remember(selectedRow?.id) { mutableStateOf<IntOffset?>(null) }
    var pendingFieldFocus by remember(selectedRow?.id, editingContentType) { mutableStateOf<Int?>(null) }
    var fieldReorder by remember(selectedRow?.id, editingContentType) { mutableStateOf<FieldReorder?>(null) }
    val fieldsRow = editDraft?.contentType ?: selectedRow.takeUnless { newContentTypeFocused }
    val reordering = fieldReorder
    val orderedFields = remember(fieldsRow, reordering) {
        if (fieldsRow != null && reordering != null) reordering.applyTo(fieldsRow.fields) else null
    }
    val activeField = if (editingContentType) {
        fieldsRow?.fields?.firstOrNull { it.id == draftFieldId }
    } else {
        selectedField
    }

    val explorer = rememberFocusNavigation(FocusAxis.Vertical)
    LaunchedEffect(pendingContentTypeId, results) {
        val id = pendingContentTypeId ?: return@LaunchedEffect
        val index = results.indexOfFirst { it.id == id }
        if (index >= 0) {
            if (!explorer.requestFocus(index)) {
                withFrameNanos { }
                explorer.requestFocus(index)
            }
            pendingContentTypeId = null
        }
    }

    var pendingSaveId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(saveStatus, pendingSaveId) {
        val savedId = pendingSaveId ?: return@LaunchedEffect
        if (saveStatus is Status.InProgress) return@LaunchedEffect

        pendingSaveId = null
        if (saveStatus is Status.Success) {
            if (editDraft?.isNew == true) {
                pendingContentTypeId = savedId
            } else {
                activeField?.effectiveId?.let(onFieldSelected)
            }

            editDraft = null
            draftFieldId = null
        }
    }

    var pendingDeleteIndex by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(deleteStatus, pendingDeleteIndex) {
        val deletedIndex = pendingDeleteIndex ?: return@LaunchedEffect
        if (deleteStatus is Status.InProgress) return@LaunchedEffect

        pendingDeleteIndex = null
        if (deleteStatus is Status.Success) {
            val nextRow = results.getOrNull(deletedIndex) ?: results.getOrNull(deletedIndex - 1)
            if (nextRow == null) {
                explorer.requestFocus(NEW_CONTENT_TYPE_ORDER)
            } else {
                pendingContentTypeId = nextRow.id
            }
        }
    }

    val details = rememberFocusNavigation(
        axis = FocusAxis.Vertical,
        onExit = { explorer.requestCurrent() },
    )
    val fields = key(fieldsRow?.id) {
        rememberFocusNavigation(
            axis = FocusAxis.Vertical,
            onExit = { details.requestCurrent() },
        )
    }

    val cancelNewField = {
        fields.requestFocus(NEW_FIELD_ORDER)
        fieldTemplate = null
    }
    LaunchedEffect(pendingFieldFocus, fields) {
        val order = pendingFieldFocus ?: return@LaunchedEffect
        if (!fields.requestFocus(order)) {
            withFrameNanos { }
            fields.requestFocus(order)
        }
        pendingFieldFocus = null
    }

    val fieldDetails = rememberFocusNavigation(
        axis = FocusAxis.Vertical,
        onExit = {
            if (fieldTemplate != null) {
                cancelNewField()
            } else {
                val index = fieldsRow?.fields?.indexOfFirst { it.id == activeField?.id } ?: -1
                if (index < 0 || !fields.requestFocus(index)) fields.requestCurrent()
            }
        },
    )

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth()
                .weight(1f)
                .focusGroup()
                .onPreviewKeyEvent { event ->
                    val writePending = saveStatus is Status.InProgress
                            || deleteStatus is Status.InProgress
                            || pendingSaveId != null
                            || pendingDeleteIndex != null

                    writePending && event != KeyEvent("c", ctrl = true)
                }
        ) {
            FocusNavigationGroup(explorer, orderInParent = 0) {
                BorderedTitledBox(
                    title = "Content Types",
                    modifier = Modifier.fillMaxHeight().weight(0.25f)
                        .onFocusChanged { explorerFocused = it.hasFocus }
                        .focusControls(
                            listOf(
                                ControlHelp("↑/↓", "Browse"),
                                ControlHelp("↵", if (newContentTypeFocused) "Create" else "Open actions"),
                                ControlHelp("Esc", "Back to tabs"),
                            ),
                        ),
                ) {
                    Column(Modifier.fillMaxSize().verticalScroll(resultsScroll)) {
                        if (results.isEmpty()) {
                            val message = status?.takeUnless { it is Status.Success }?.message ?: "No content types."
                            Text(message, modifier = Modifier.wrapped(), textStyle = TextStyle.Dim + TextStyle.Italic)
                        }
                        results.forEachIndexed { index, row ->
                            key(row.id) {
                                Row(horizontalArrangement = Arrangement.spacedBy(1)) {
                                    val selected = row.id == selectedRow?.id && !newContentTypeFocused && !creatingContentType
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
                        if (status is Status.Success) {
                            val newRowHighlighted = newContentTypeFocused || creatingContentType
                            Text(
                                value = "+ New Content Type",
                                modifier = Modifier.wrapped().navigationFocusable(
                                    order = NEW_CONTENT_TYPE_ORDER,
                                    onFocusChanged = { newContentTypeFocused = it.isFocused },
                                    onKeyEvent = { event ->
                                        if (event != KeyEvent("Enter")) return@navigationFocusable false
                                        if (!creatingContentType) {
                                            editDraft = ContentTypeDraft(ContentTypeDto(), isNew = true)
                                            draftFieldId = null
                                        }
                                        true
                                    },
                                ),
                                background = if (newRowHighlighted) AppTheme.colorScheme.focused else Color.Unspecified,
                                textStyle = if (newRowHighlighted) TextStyle.Bold else TextStyle.Bold + TextStyle.Dim,
                            )
                        }
                    }
                }
            }

            Column(Modifier.fillMaxHeight().weight(0.75f)) {
                BorderedTitledBox(
                    title = if (creatingContentType) "New Content Type" else fieldsRow?.name ?: "Content Type",
                    titleDetail = if (!creatingContentType && fieldsRow != null) ": Content Type" else null,
                    modifier = Modifier.fillMaxWidth()
                        .layout { measurable, constraints ->
                            // Reserve space for the Fields header and a body row.
                            val maxHeight = constraints.constrainHeight(maxOf(5, constraints.maxHeight - 6))
                            val details = measurable.measure(constraints.copy(maxHeight = maxHeight))
                            layout(details.width, details.height) { details.place(0, 0) }
                        }
                        .onFocusChanged { detailsFocused = it.hasFocus }
                        .focusGroup(),
                ) {
                    if (fieldsRow == null) {
                        Text("Please select a content type.", textStyle = TextStyle.Dim + TextStyle.Italic)
                    } else {
                        FocusNavigationGroup(details) {
                            ContentTypeDetails(
                                row = fieldsRow,
                                editing = editingContentType,
                                identifierInUse = if (creatingContentType) {
                                    { id -> results.any { it.id == id } }
                                } else null,
                                onDisplayFieldChange = { fieldId ->
                                    editDraft = editDraft?.let { draft ->
                                        draft.copy(contentType = draft.contentType.copy(displayField = fieldId))
                                    }
                                },
                                onEditingChange = { editing ->
                                    if (!editing && creatingContentType && pendingContentTypeId == null) {
                                        explorer.requestFocus(NEW_CONTENT_TYPE_ORDER)
                                    }
                                    editDraft = if (editing) {
                                        ContentTypeDraft(
                                            contentType = fieldsRow.copy(fields = fieldsRow.fields.toMutableList()),
                                        )
                                    } else {
                                        null
                                    }
                                    draftFieldId = if (editing) selectedField?.id else null
                                },
                                onEnterFields = { fields.requestFocus(0) || fields.requestFocus(NEW_FIELD_ORDER) },
                                onSave = save@{ update ->
                                    if (
                                        status is Status.InProgress
                                        || saveStatus is Status.InProgress
                                        || deleteStatus is Status.InProgress
                                        || pendingSaveId != null
                                        || pendingDeleteIndex != null
                                    ) return@save

                                    val draft = editDraft ?: return@save
                                    val updated = update(draft.contentType)

                                    pendingSaveId = updated.id
                                    onSave(updated, draft.isNew)
                                },
                                onDelete = delete@{
                                    if (
                                        status is Status.InProgress
                                        || saveStatus is Status.InProgress
                                        || deleteStatus is Status.InProgress
                                        || pendingSaveId != null
                                        || pendingDeleteIndex != null
                                    ) return@delete

                                    val index = results.indexOfFirst { it.id == fieldsRow.id }
                                    if (index < 0) return@delete

                                    pendingDeleteIndex = index
                                    onDelete(fieldsRow)
                                },
                            )
                        }
                    }
                }

                FieldPanes(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    selectedFieldType = fieldTypeIndex,
                    newFieldAnchor = newFieldAnchor,
                ) {
                    BorderedTitledBox(
                        title = "Fields",
                        modifier = Modifier.fillMaxHeight()
                            .weight(1f)
                            .onFocusChanged {
                                fieldsFocused = it.hasFocus
                                if (!it.hasFocus) fieldReorder = null
                            },
                    ) {
                        fieldsRow?.let { row ->
                            key(row.id) {
                                FieldsPaneContent(
                                    row = if (orderedFields != null) row.copy(fields = orderedFields) else row,
                                    editing = editingContentType,
                                    highlightedFieldId = activeField?.id?.takeIf { showFieldDetails },
                                    creatingField = fieldTemplate != null,
                                    reordering = reordering,
                                    onMoveField = { index -> fieldReorder = fieldReorder?.copy(targetIndex = index) },
                                    onFinishReorder = { confirm ->
                                        val state = fieldReorder
                                        if (confirm && state != null) {
                                            editDraft = editDraft?.let { draft ->
                                                val contentType = draft.contentType
                                                draft.copy(contentType = contentType.copy(fields = state.applyTo(contentType.fields)))
                                            }
                                        }
                                        fieldReorder = null
                                    },
                                    scroll = fieldsScroll,
                                    fields = fields,
                                    onFieldSelected = { draftFieldId = it },
                                    onExitAtTop = { details.requestFocus(EDITABLE_DETAILS_ORDER) },
                                    onOpenFieldDetails = fieldDetails::requestFirst,
                                    onChooseFieldType = { fieldTemplate = it },
                                    menuIndex = fieldTypeIndex,
                                    onMenuIndexChange = { fieldTypeIndex = it },
                                    onNewFieldPlaced = { newFieldAnchor = it },
                                )
                            }
                        } ?: Text("Please select a content type.", textStyle = TextStyle.Dim + TextStyle.Italic)
                    }

                    BorderedTitledBox(
                        title = if (fieldTemplate != null) "New Field" else activeField?.takeIf { showFieldDetails }?.name ?: "Field",
                        titleDetail = (fieldTemplate ?: activeField?.takeIf { showFieldDetails })
                            ?.let { ": ${it.settingsSpec.typeLabel}" },
                        modifier = Modifier.fillMaxHeight()
                            .weight(1.25f)
                            .onFocusChanged { fieldDetailsFocused = it.hasFocus }
                            .focusGroup(),
                    ) {
                        val template = fieldTemplate
                        if (template != null && fieldsRow != null) {
                            FocusNavigationGroup(fieldDetails, orderInParent = 1) {
                                FieldDetails(
                                    field = template,
                                    enabled = true,
                                    linkContentTypes = linkContentTypes,
                                    identifierInUse = { id ->
                                        fieldsRow.fields.any { it.effectiveId == id } ||
                                            (!creatingContentType && selectedRow?.fields?.any { it.id == id } == true)
                                    },
                                    onUpdateDraft = { update ->
                                        editDraft?.let { draft ->
                                            val contentType = draft.contentType
                                            val updated = update(template)
                                            editDraft = draft.copy(
                                                contentType = contentType.copy(fields = (contentType.fields + updated).toMutableList()),
                                            )
                                            pendingFieldFocus = contentType.fields.size
                                            fieldTemplate = null
                                            draftFieldId = updated.id
                                        }
                                    },
                                    onCancelNew = cancelNewField,
                                )
                            }
                        } else if (fieldsRow == null || activeField == null || !showFieldDetails) {
                            Text("Please select a field.", textStyle = TextStyle.Dim + TextStyle.Italic, modifier = Modifier.wrapped())
                        } else {
                            FocusNavigationGroup(fieldDetails, orderInParent = 1) {
                                key(fieldsRow.id) {
                                    FieldDetails(
                                        field = activeField,
                                        enabled = editingContentType,
                                        linkContentTypes = linkContentTypes,
                                        persisted = !creatingContentType &&
                                            selectedRow?.fields?.any { it.id == activeField.id } == true,
                                        identifierInUse = { id ->
                                            fieldsRow.fields.any { it.id != activeField.id && it.effectiveId == id } ||
                                                (!creatingContentType && id != activeField.id &&
                                                    selectedRow?.fields?.any { it.id == id } == true)
                                        },
                                        onUpdateDraft = { update ->
                                            editDraft?.let { draft ->
                                                val current = draft.contentType
                                                val updated = update(activeField)
                                                val fields = current.fields.mapTo(mutableListOf()) { field ->
                                                    if (field.id == activeField.id) updated else field
                                                }
                                                val displayField = if (current.displayField == activeField.id) {
                                                    updated.id
                                                } else {
                                                    current.displayField
                                                }

                                                editDraft = draft.copy(
                                                    contentType = current.copy(fields = fields, displayField = displayField),
                                                )
                                                draftFieldId = updated.id
                                            }
                                        },
                                        onReorder = {
                                            val index = fieldsRow.fields.indexOfFirst { it.id == activeField.id }
                                            if (editDraft != null && index >= 0 && fields.requestFocus(index)) {
                                                fieldReorder = FieldReorder(activeField.id, index, index)
                                            }
                                        },
                                        onDelete = deleteField@{
                                            val draft = editDraft ?: return@deleteField false
                                            val savedField = selectedRow?.fields?.firstOrNull { it.id == activeField.id }
                                            if (draft.isNew || savedField?.omitted != true) return@deleteField false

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

        (saveStatus ?: deleteStatus)?.let { operation ->
            Text(
                value = operation.message,
                modifier = Modifier.wrapped(),
                color = if (operation is Status.Error) {
                    AppTheme.colorScheme.error
                } else {
                    Color.Unspecified
                },
            )
        }
    }
}

private data class ContentTypeDraft(
    val contentType: ContentTypeDto,
    val isNew: Boolean = false,
)

private data class FieldReorder(val fieldId: String, val originalIndex: Int, val targetIndex: Int) {
    fun applyTo(fields: List<FieldDto>): MutableList<FieldDto> = fields.toMutableList().apply {
        add(targetIndex, removeAt(originalIndex))
    }
}

private const val EDITABLE_DETAILS_ORDER = 1
private const val NEW_CONTENT_TYPE_ORDER = Int.MAX_VALUE
private const val NEW_FIELD_ORDER = Int.MAX_VALUE
private const val NEW_FIELD_LABEL = "New Field"

private val fieldTemplates = listOf(
    SymbolFieldDto(), TextFieldDto(), RichTextFieldDto(), IntegerFieldDto(), NumberFieldDto(),
    BooleanFieldDto(), DateFieldDto(), LocationFieldDto(), ObjectFieldDto(), AssetFieldDto(),
    EntryFieldDto(), SymbolArrayFieldDto(), AssetArrayFieldDto(), EntryArrayFieldDto(),
)

@Composable
private fun ContentTypeDetails(
    row: ContentTypeDto,
    editing: Boolean,
    identifierInUse: ((String) -> Boolean)?,
    onEditingChange: (Boolean) -> Unit,
    onDisplayFieldChange: (String?) -> Unit,
    onEnterFields: () -> Boolean,
    onSave: ((ContentTypeDto) -> ContentTypeDto) -> Unit,
    onDelete: () -> Unit,
) {
    var confirmingDelete by remember(row.id) { mutableStateOf(false) }
    var identifier by remember(row.id, editing) { mutableStateOf(row.id) }
    var name by remember(row.id, editing) { mutableStateOf(row.name) }
    var description by remember(row.id, editing) { mutableStateOf(row.description) }
    val tree = remember(row.id, editing) { JsonTreeState(initialProperty = if (identifierInUse == null) "name" else "id") }
    val scroll = remember(row.id, editing) { ScrollState() }
    val actions = rememberFocusNavigation(FocusAxis.Vertical)
    val details = rememberFocusNavigation(FocusAxis.Vertical)
    FocusFirstDetailOnEdit(editing, details)

    val updatedName = name.trim()
    val updatedId = identifier.trim()
    val displayField = row.fields.firstOrNull { it.id == row.displayField }
    val propertyErrors = if (editing) buildMap {
        if (identifierInUse != null) {
            if (updatedId.isEmpty()) put(listOf("id"), "Id is required.")
            else if (identifierInUse(updatedId)) put(listOf("id"), "Id is already in use.")
        }
        if (updatedName.isEmpty()) put(listOf("name"), "Name is required.")
    } else emptyMap()
    val finishEditing = {
        if (identifierInUse == null) actions.requestFirst()
        onEditingChange(false)
    }

    Row(Modifier.fillMaxWidth().scrollDetailsByPage(scroll)) {
        FocusNavigationGroup(details, orderInParent = EDITABLE_DETAILS_ORDER) {
            Column(Modifier.weight(1f)) {
                tree.StringProperties(
                    properties = listOf(
                        JsonStringProperty(
                            "id",
                            if (identifierInUse != null) identifier else row.id,
                            maxLength = 64,
                            onChange = if (identifierInUse != null) ({ identifier = it.orEmpty() }) else null,
                        ),
                        JsonStringProperty("name", if (editing) name else row.name, maxLength = 50) { name = it.orEmpty() },
                        JsonStringProperty("description", if (editing) description else row.description, maxLength = 500) {
                            description = it?.ifBlank { null }
                        },
                        JsonStringProperty(
                            name = "displayField",
                            value = displayField?.effectiveId ?: row.displayField,
                            choices = listOf(JsonStringChoice(null)) + row.fields
                                .filter { it is SymbolFieldDto || it is TextFieldDto }
                                .map { JsonStringChoice(it.effectiveId, it.name) },
                            valueLabel = displayField?.name,
                            onChange = { id -> onDisplayFieldChange(row.fields.firstOrNull { it.effectiveId == id }?.id) },
                        ),
                    ),
                    editing = editing,
                    scroll = scroll,
                    propertyErrors = propertyErrors,
                    onBackToActions = actions::requestCurrent,
                    onDownAtEnd = onEnterFields,
                )
            }
        }
        FocusNavigationGroup(actions, orderInParent = 0) {
            Column(
                modifier = Modifier.padding(left = 1)
                    .detailEditorKeys(editing, details::requestCurrent, finishEditing)
                    .focusControls(actionHelp(editing, backLabel = if (editing) "Cancel edit" else "Content types")),
                horizontalAlignment = Alignment.End,
            ) {
                TextButton(
                    text = if (editing) "Save" else "Edit",
                    focusOrder = 0,
                    onClick = {
                        if (editing) {
                            if (propertyErrors.isNotEmpty()) {
                                tree.selectProperty(propertyErrors.keys.first().single())
                                details.requestFirst()
                            } else {
                                onSave { current ->
                                    current.copy(
                                        id = if (identifierInUse != null) updatedId else current.id,
                                        name = updatedName,
                                        description = description,
                                    )
                                }
                            }
                        } else {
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

private fun Modifier.scrollDetailsByPage(scroll: ScrollState): Modifier = onPreviewKeyEvent { event ->
    val page = (scroll.viewportSize - 2).coerceAtLeast(1)
    when (event) {
        KeyEvent("PageUp") -> scroll.scrollBy(-page)
        KeyEvent("PageDown") -> scroll.scrollBy(page)
        else -> false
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

private fun actionHelp(editing: Boolean, backLabel: String): List<ControlHelp> =
    buildList {
        add(ControlHelp("↑/↓", "Actions"))
        add(ControlHelp("↵", "Use"))
        if (editing) add(ControlHelp("Tab/Shift+Tab", "Group"))
        add(ControlHelp("Esc", backLabel))
    }

@Composable
private fun FieldDetails(
    field: FieldDto,
    enabled: Boolean,
    linkContentTypes: Map<String, String>,
    identifierInUse: (String) -> Boolean,
    onUpdateDraft: (update: (FieldDto) -> FieldDto) -> Unit,
    persisted: Boolean = false,
    onDelete: (() -> Boolean)? = null,
    onReorder: (() -> Unit)? = null,
    onCancelNew: (() -> Unit)? = null,
) {
    var editing by remember(field.id, enabled) { mutableStateOf(onCancelNew != null) }
    var showSaveBeforeDelete by remember(field.id, field.omitted, editing) { mutableStateOf(false) }
    val spec = field.settingsSpec
    val settings = remember(field, editing) { FieldSettingsDraft(field) }
    val tree = remember(field.id, editing) { JsonTreeState() }
    var settingsError by remember(field.id, editing) { mutableStateOf<String?>(null) }
    var checkedDefaultValues by remember(field.id, editing) { mutableStateOf(false) }
    val scroll = remember(field.id, editing) { ScrollState() }
    val actions = rememberFocusNavigation(FocusAxis.Vertical)
    val actionsScroll = remember(field.id, editing) { ScrollState() }
    val details = rememberFocusNavigation(FocusAxis.Vertical)
    FocusFirstDetailOnEdit(editing, details)

    val id = settings.value(listOf("id"))?.asString().orEmpty().trim()
    val updatedName = settings.value(listOf("name"))?.asString().orEmpty().trim()
    val identifierError = when {
        id.isEmpty() -> "Id is required."
        identifierInUse(id) -> "Id is already in use."
        else -> null
    }
    val defaultValueErrors = if (checkedDefaultValues) settings.defaultValueErrors(spec) else emptyMap()
    val propertyErrors = if (editing) buildMap {
        if (identifierError != null) put(listOf("id"), identifierError)
        if (updatedName.isEmpty()) put(listOf("name"), "Name is required.")
        putAll(defaultValueErrors)
    } else emptyMap()
    val finishEditing: () -> Unit = onCancelNew ?: {
        actions.requestFirst()
        editing = false
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f).scrollDetailsByPage(scroll)) {
            FocusNavigationGroup(details, orderInParent = EDITABLE_DETAILS_ORDER) {
                tree.Content(
                    draft = settings,
                    spec = spec,
                    linkContentTypes = linkContentTypes,
                    editing = editing,
                    scroll = scroll,
                    modifier = Modifier.fillMaxHeight().weight(1f),
                    propertyErrors = propertyErrors,
                    onBackToActions = actions::requestCurrent,
                )
            }
            FocusNavigationGroup(actions, orderInParent = 0) {
                Column(
                    modifier = Modifier.padding(left = 1)
                        .wrapFocusWithTab(actions, enabled = !editing)
                        .detailEditorKeys(editing, details::requestCurrent, finishEditing)
                        .focusControls(actionHelp(editing, backLabel = if (editing) "Cancel edit" else "Fields"))
                        .verticalScroll(actionsScroll, showOverflow = false),
                    horizontalAlignment = Alignment.End,
                ) {
                    TextButton(
                        text = if (editing) "Confirm" else "Edit",
                        enabled = enabled,
                        focusOrder = 0,
                        onClick = {
                            if (editing) {
                                when {
                                    identifierError != null || updatedName.isEmpty() -> {
                                        tree.selectProperty(if (identifierError != null) "id" else "name")
                                        details.requestCurrent()
                                    }
                                    else -> {
                                        val invalidDefault = settings.defaultValueErrors(spec).keys.firstOrNull()
                                        if (invalidDefault != null) {
                                            checkedDefaultValues = true
                                            tree.selectProperty(*invalidDefault.toTypedArray())
                                            details.requestCurrent()
                                        } else {
                                            val confirmed = runCatching {
                                                val updated = field.withDetails(
                                                    id = if (persisted) field.id else id,
                                                    name = updatedName,
                                                    required = settings.value(listOf("required"))?.asBoolean() ?: field.required,
                                                    localized = settings.value(listOf("localized"))?.asBoolean() ?: field.localized,
                                                )
                                                updated.newId = id.takeIf { persisted && it != field.id }
                                                settings.applyTo(updated)
                                            }
                                            confirmed.onSuccess { updated ->
                                                onUpdateDraft { updated }
                                                if (onCancelNew == null) finishEditing()
                                            }.onFailure {
                                                settingsError = "Check the default values and validation settings."
                                            }
                                        }
                                    }
                                }
                            } else {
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
                                onUpdateDraft { current -> current.withDetails(disabled = !current.disabled) }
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
                                onUpdateDraft { current -> current.withDetails(omitted = !current.omitted) }
                            },
                        )
                        if (onReorder != null) {
                            TextButton("Reorder", enabled = enabled, focusOrder = 3, onClick = onReorder)
                        }
                        if (field.omitted && onDelete != null) {
                            TextButton(
                                text = "Delete",
                                color = AppTheme.colorScheme.danger,
                                enabled = enabled,
                                focusOrder = 4,
                                onClick = { showSaveBeforeDelete = !onDelete() },
                            )
                        }
                    }
                }
            }
        }
        settingsError?.let {
            Text(it, color = AppTheme.colorScheme.error, modifier = Modifier.wrapped())
        }
        if (showSaveBeforeDelete) {
            Text("Save changes first.", color = AppTheme.colorScheme.error, modifier = Modifier.wrapped())
        }
    }
}

@Composable
private fun FieldPanes(
    modifier: Modifier,
    selectedFieldType: Int?,
    newFieldAnchor: IntOffset?,
    content: @Composable RowScope.() -> Unit,
) {
    var bounds by remember { mutableStateOf<IntRect?>(null) }
    Box(modifier.onPlaced { bounds = IntRect(it.position, it.size) }) {
        Row(Modifier.fillMaxSize(), content = content)

        val pane = bounds
        if (selectedFieldType != null && newFieldAnchor != null && pane != null && pane.height > 0) {
            // The dropdown can extend over Field Details without changing either pane's layout.
            Box(Modifier.matchParentSize().clipToBounds()) {
                val anchor = newFieldAnchor - IntOffset(pane.left, pane.top)
                val spaceBelow = (pane.height - anchor.y + 1).coerceIn(0, pane.height)
                val availableHeight = if (spaceBelow >= minOf(5, pane.height)) spaceBelow else pane.height
                FieldTypeDropdown(selectedFieldType, availableHeight, anchor)
            }
        }
    }
}

@Composable
private fun FieldsPaneContent(
    row: ContentTypeDto,
    editing: Boolean,
    highlightedFieldId: String?,
    creatingField: Boolean,
    reordering: FieldReorder?,
    onMoveField: (Int) -> Unit,
    onFinishReorder: (Boolean) -> Unit,
    scroll: ScrollState,
    fields: FocusNavigation,
    onFieldSelected: (String?) -> Unit,
    onExitAtTop: () -> Boolean,
    onOpenFieldDetails: () -> Boolean,
    onChooseFieldType: (FieldDto) -> Unit,
    menuIndex: Int?,
    onMenuIndexChange: (Int?) -> Unit,
    onNewFieldPlaced: (IntOffset) -> Unit,
) {
    Box(
        Modifier.fillMaxSize()
            .focusControls(
                if (reordering != null) listOf(
                    ControlHelp("↑/↓", "Move field"),
                    ControlHelp("↵", "Confirm"),
                    ControlHelp("Esc", "Cancel"),
                ) else if (menuIndex != null) listOf(
                    ControlHelp("↑/↓", "Field type"),
                    ControlHelp("↵", "Use"),
                    ControlHelp("Esc", "Close"),
                ) else listOf(
                    ControlHelp("↑/↓", "Browse fields"),
                    ControlHelp("↵", "Use"),
                    ControlHelp("Tab", "Next row"),
                    ControlHelp("Esc", "Details"),
                ),
            )
            .onPreviewKeyEvent { event ->
                if (event.ctrl || event.alt) return@onPreviewKeyEvent false
                val index = menuIndex ?: return@onPreviewKeyEvent false
                when (event) {
                    KeyEvent("ArrowUp") -> onMenuIndexChange((index - 1).coerceAtLeast(0))
                    KeyEvent("ArrowDown") -> onMenuIndexChange((index + 1).coerceAtMost(fieldTemplates.lastIndex))
                    KeyEvent("Enter"), KeyEvent(" ") -> {
                        onMenuIndexChange(null)
                        onChooseFieldType(fieldTemplates[index])
                    }
                    KeyEvent("Escape") -> onMenuIndexChange(null)
                    else -> return@onPreviewKeyEvent false
                }
                true
            }
            .wrapFocusWithTab(fields, enabled = reordering == null),
    ) {
        FocusNavigationGroup(fields) {
            FieldsTable(
                contentType = row,
                enabled = editing,
                highlightedFieldId = highlightedFieldId,
                creatingField = creatingField,
                reordering = reordering,
                onMoveField = onMoveField,
                onFinishReorder = onFinishReorder,
                scroll = scroll,
                onFieldSelected = onFieldSelected,
                onExitAtTop = onExitAtTop,
                onOpenFieldDetails = onOpenFieldDetails,
                onNewField = { onMenuIndexChange(0) },
                onNewFieldBlur = { onMenuIndexChange(null) },
                onNewFieldPlaced = onNewFieldPlaced,
            )
        }
    }
}

@Composable
private fun FieldTypeDropdown(selected: Int, availableHeight: Int, anchor: IntOffset) {
    val borderRows = if (availableHeight >= 3) 2 else 0
    val frame = if (borderRows > 0) Modifier.border() else Modifier
    Column(
        Modifier.layout { measurable, constraints ->
            if (constraints.maxWidth <= borderRows) return@layout layout(0, 0) {}
            val menu = measurable.measure(constraints)
            val left = anchor.x.coerceIn(0, constraints.maxWidth - menu.width)
            val top = (anchor.y - 1).coerceIn(0, constraints.maxHeight - menu.height)
            layout(left + menu.width, top + menu.height) { menu.place(left, top) }
        }.drawBehind { clear() }
            .then(frame)
            .padding(horizontal = 1),
    ) {
        DropdownOptions(fieldTemplates.size, selected, availableHeight - borderRows) { index ->
            Text(
                fieldTemplates[index].settingsSpec.typeLabel,
                background = if (index == selected) AppTheme.colorScheme.focused else Color.Unspecified,
            )
        }
    }
}

private class FieldsTablePlacement {
    var viewportTop = 0
    val rows = mutableMapOf<String, IntRange>()
}

@Composable
private fun FieldsTable(
    contentType: ContentTypeDto,
    enabled: Boolean,
    highlightedFieldId: String?,
    creatingField: Boolean,
    reordering: FieldReorder?,
    onMoveField: (Int) -> Unit,
    onFinishReorder: (Boolean) -> Unit,
    scroll: ScrollState,
    onFieldSelected: (String?) -> Unit,
    onExitAtTop: () -> Boolean,
    onOpenFieldDetails: () -> Boolean,
    onNewField: () -> Unit,
    onNewFieldBlur: () -> Unit,
    onNewFieldPlaced: (IntOffset) -> Unit,
) {
    val fields = remember(contentType.fields, enabled) {
        val existing = contentType.fields.withIndex().toList()
        if (enabled) existing + listOf(null) else existing
    }
    val placement = remember { FieldsTablePlacement() }

    fun revealMovedRow(index: Int, targetIndex: Int) {
        if (index == targetIndex) return
        val current = placement.rows[contentType.fields[index].id] ?: return
        val destination = placement.rows[contentType.fields[targetIndex].id] ?: return
        val height = current.last - current.first + 1
        val top = if (targetIndex < index) destination.first else destination.last + 1 - height
        val relativeTop = top - placement.viewportTop
        scroll.scrollBy(scroll.deltaToReveal(relativeTop, relativeTop + height))
    }

    var newFieldFocused by remember { mutableStateOf(false) }
    val newFieldHighlighted = newFieldFocused || creatingField
    val newFieldStyle = if (newFieldHighlighted) TextStyle.Bold else TextStyle.Bold + TextStyle.Dim

    Table(
        items = fields,
        modifier = Modifier.fillMaxSize(),
        bodyModifier = Modifier.onPlaced { placement.viewportTop = it.position.y }.verticalScroll(scroll),
        rowModifier = { index, item ->
            val fieldId = item?.value?.id
            val moving = fieldId != null && fieldId == reordering?.fieldId
            val modifier = if (fieldId != null) {
                Modifier.onPlaced {
                    val top = it.position.y
                    placement.rows[fieldId] = top until top + it.size.height
                }
            } else Modifier
            modifier.navigationFocusable(
                order = item?.index ?: NEW_FIELD_ORDER,
                enabled = enabled && (reordering == null || moving),
                onFocusChanged = { state ->
                    if (item == null) {
                        newFieldFocused = state.isFocused
                        if (!state.isFocused) onNewFieldBlur()
                    }
                    if (state.isFocused) onFieldSelected(item?.value?.id)
                },
                onKeyEvent = { event ->
                    if (moving && !event.ctrl && !event.alt) {
                        when (event) {
                            KeyEvent("ArrowUp"), KeyEvent("ArrowDown") -> {
                                val offset = if (event.key == "ArrowUp") -1 else 1
                                val target = (item.index + offset).coerceIn(contentType.fields.indices)
                                revealMovedRow(item.index, target)
                                onMoveField(target)
                            }
                            KeyEvent("Enter") -> onFinishReorder(true)
                            KeyEvent("Escape") -> {
                                revealMovedRow(item.index, reordering.originalIndex)
                                onFinishReorder(false)
                            }
                        }
                        true
                    } else when {
                        item == null && (event == KeyEvent("Enter") || event == KeyEvent(" ")) -> {
                            onNewField()
                            true
                        }
                        event == KeyEvent("Enter") -> onOpenFieldDetails()
                        event == KeyEvent("ArrowUp") && index == 0 -> onExitAtTop()
                        else -> false
                    }
                },
            )
        },
        emptyContent = { Text("No fields.", textStyle = TextStyle.Dim) },
        rowKey = { it?.value?.id ?: Unit },
        spanAfterFirst = { it == null },
    ) {
        column(
            fitContents = true,
            header = { TableHeading("#", alignment = Alignment.End) },
            cell = { item ->
                TableCell(
                    value = item?.let { (it.index + 1).toString() } ?: "+",
                    focused = if (item == null) newFieldHighlighted else item.value.id == highlightedFieldId,
                    textStyle = if (item == null) newFieldStyle else TextStyle.Unspecified,
                    alignment = Alignment.End,
                )
            }
        )

        column(
            header = { TableHeading("Id") },
            cell = { item ->
                TableCell(
                    value = item?.value?.effectiveId ?: NEW_FIELD_LABEL,
                    focused = if (item == null) newFieldHighlighted else item.value.id == highlightedFieldId,
                    textStyle = if (item == null) newFieldStyle else TextStyle.Unspecified,
                    modifier = if (item == null) Modifier.onPlaced {
                        val labelWidth = (NEW_FIELD_LABEL.length + 1).coerceAtMost(it.size.width)
                        onNewFieldPlaced(it.position + IntOffset(labelWidth, 0))
                    } else Modifier,
                )
            }
        )

        column(
            header = { TableHeading("Name") },
            cell = { item ->
                item?.value?.let { field ->
                    TableCell(value = field.name, focused = field.id == highlightedFieldId)
                }
            }
        )

        column(
            weight = 0.5f,
            header = { TableHeading("Localized", alignment = Alignment.End, paddingRight = 0) },
            cell = { item ->
                item?.value?.let { field ->
                    TableCell(
                        value = field.localized.asSymbol(),
                        focused = field.id == highlightedFieldId,
                        alignment = Alignment.End,
                        paddingRight = 0,
                    )
                }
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
    modifier: Modifier = Modifier,
) {
    Text(
        value = value,
        background = if (focused) AppTheme.colorScheme.focused else color,
        modifier = modifier.fillMaxWidth()
            .padding(right = paddingRight)
            .wrapped()
            .textAlign(alignment),
        textStyle = if (focused) TextStyle.Bold + textStyle else textStyle,
    )
}
