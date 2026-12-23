package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.KeyEvent
import com.jakewharton.mosaic.layout.clipToBounds
import com.jakewharton.mosaic.layout.drawBehind
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.layout.layout
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.text.AnnotatedString
import com.jakewharton.mosaic.text.SpanStyle
import com.jakewharton.mosaic.text.buildAnnotatedString
import com.jakewharton.mosaic.text.withStyle
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Layout
import com.jakewharton.mosaic.ui.TerminalColor
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.unit.constrainHeight
import com.jakewharton.mosaic.ui.unit.constrainWidth
import com.jakewharton.mosaic.ui.wrapped
import com.lmalecic.iis.client.contenttype.FieldOption
import com.lmalecic.iis.client.contenttype.FieldSettingsDraft
import com.lmalecic.iis.client.contenttype.FieldSettingsSpec
import com.lmalecic.iis.client.contenttype.FieldValueType
import com.lmalecic.iis.client.contenttype.fieldDefaultLocales
import com.lmalecic.iis.client.contenttype.jsonFieldValue
import com.lmalecic.iis.client.ui.component.DropdownOptions
import com.lmalecic.iis.client.ui.component.TextInputValue
import com.lmalecic.iis.client.ui.component.border
import com.lmalecic.iis.client.ui.component.handleTextInput
import com.lmalecic.iis.client.ui.component.rememberInputCursorVisible
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.navigation.ControlHelp
import com.lmalecic.iis.client.ui.navigation.focusControls
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.theme.AppTheme
import tools.jackson.databind.JsonNode

private const val addLabel = "+ Add item"
private val defaultsPath = listOf("defaultValues")
private val sharedOptions = listOf(
    FieldOption("id", "Id"),
    FieldOption("name", "Name"),
    FieldOption("required", "Required", FieldValueType.Boolean),
    FieldOption("localized", "Localized", FieldValueType.Boolean),
)

// Mosaic focuses the tree as one control. The selected path tracks focus as rows expand or disappear.
internal class JsonTreeState(initialProperty: String = "id") {
    private var selected by mutableStateOf(TreeKey(listOf(initialProperty)))
    private var expansion by mutableStateOf(emptyMap<List<String>, Boolean>())
    private var input by mutableStateOf<TextInputValue?>(null)
    private var menu by mutableStateOf<ChoiceMenu?>(null)
    private var error by mutableStateOf<String?>(null)

    fun selectProperty(vararg path: String) {
        selected = TreeKey(path.toList())
        expansion = expansion + (1 until path.size).associate { path.take(it) to true }
        clearInput()
    }

    private fun clearInput() {
        input = null
        menu = null
        error = null
    }

    private fun move(rows: List<TreeRow>, offset: Int): Boolean {
        val navigable = rows.filter { it.key != null }
        val index = navigable.indexOfFirst { it.key == selected }
        if (index < 0) return false
        val next = navigable.getOrNull(index + offset)?.key ?: return false
        selected = next
        return true
    }

    private fun handle(
        event: KeyEvent,
        rows: List<TreeRow>,
        onBackToActions: () -> Boolean,
        onDownAtEnd: (() -> Boolean)?,
    ): Boolean {
        if (event.ctrl || event.alt) return false
        val row = rows.firstOrNull { it.key == selected } ?: return false
        val addItem = row.addItem
        val setText = addItem?.setText ?: row.setText
        val availableChoices = addItem?.choices ?: row.choices

        menu?.let { choices ->
            when (event) {
                KeyEvent("ArrowUp") -> if (choices.items.isNotEmpty()) {
                    menu = choices.copy(index = (choices.index - 1).coerceAtLeast(0))
                }
                KeyEvent("ArrowDown") -> if (choices.items.isNotEmpty()) {
                    menu = choices.copy(index = (choices.index + 1).coerceAtMost(choices.items.lastIndex))
                }
                KeyEvent("Enter") -> choices.items.getOrNull(choices.index)?.let { choice ->
                    choice.select()
                    menu = null
                }
                KeyEvent("Escape") -> clearInput()
            }
            return true
        }

        input?.let { value ->
            if (event == KeyEvent("Escape")) {
                clearInput()
                return true
            }
            value.handleTextInput(
                event,
                onValueChange = {
                    input = it
                    error = null
                },
                onSubmit = {
                    if (setText?.invoke(value.text) == true) {
                        if (addItem != null) input = TextInputValue() else clearInput()
                    } else {
                        error = "Enter a valid value."
                    }
                },
                maxLength = row.maxLength,
            )
            return true
        }

        return when (event) {
            KeyEvent("Tab"), KeyEvent("Tab", shift = true) -> onBackToActions()
            KeyEvent("Escape") -> onBackToActions()
            KeyEvent("ArrowUp"), KeyEvent("ArrowDown") -> {
                val movingDown = event.key == "ArrowDown"
                if (!move(rows, if (movingDown) 1 else -1) && movingDown) onDownAtEnd?.invoke()
                true
            }
            KeyEvent("ArrowRight") -> {
                if (row.canExpand && !row.open) expansion = expansion + (selected.path to true)
                true
            }
            KeyEvent("ArrowLeft") -> {
                if (row.canExpand && row.open && !row.alwaysOpen) expansion = expansion + (selected.path to false)
                true
            }
            KeyEvent("Backspace") -> {
                row.clear?.invoke()
                row.remove?.let { remove ->
                    val siblings = rows.filter { it.key != null && it.parent == row.parent }
                    val index = siblings.indexOfFirst { it.key == selected }
                    val following = siblings.getOrNull(index + 1)?.key
                    val preceding = siblings.getOrNull(index - 1)?.key
                    val next = when {
                        selected.index != null && following?.index != null -> selected
                        following != null -> following
                        preceding != null -> preceding
                        else -> TreeKey(row.parent)
                    }
                    remove()
                    selected = next
                }
                true
            }
            KeyEvent("Enter"), KeyEvent(" ") -> {
                if (event.key == " " && row.toggle == null) return true
                when {
                    row.toggle != null -> row.toggle.invoke()
                    availableChoices != null -> menu = ChoiceMenu(availableChoices)
                    setText != null -> input = TextInputValue(
                        if (addItem != null) "" else row.value?.takeUnless { it.isNull }?.let {
                            if (it.isString) it.asString() else jsonFieldValue(it)
                        }.orEmpty(),
                    )
                }
                true
            }
            else -> false
        }
    }

    @Composable
    fun Content(
        draft: FieldSettingsDraft,
        spec: FieldSettingsSpec,
        editing: Boolean,
        scroll: ScrollState,
        modifier: Modifier = Modifier,
        propertyErrors: Map<List<String>, String> = emptyMap(),
        linkContentTypes: Map<String, String> = emptyMap(),
        onBackToActions: () -> Boolean,
    ) {
        Editor(
            rows = TreeRows(draft, spec, editing, expansion, linkContentTypes).build(),
            editing = editing,
            modifier = modifier,
            scroll = scroll,
            propertyErrors = propertyErrors,
            onBackToActions = onBackToActions,
        )
    }

    @Composable
    fun StringProperties(
        properties: List<JsonStringProperty>,
        editing: Boolean,
        scroll: ScrollState,
        propertyErrors: Map<List<String>, String> = emptyMap(),
        onBackToActions: () -> Boolean,
        onDownAtEnd: () -> Boolean,
    ) {
        Editor(
            rows = jsonObject {
                for (property in properties) {
                    val update = property.onChange
                    val choices = property.choices
                    add(TreeRow(
                        key = update?.let { TreeKey(listOf(property.name)) },
                        parent = emptyList(),
                        depth = 1,
                        name = property.name,
                        value = property.value?.let(FieldValueType.String::parse),
                        valueLabel = property.valueLabel,
                        quoted = true,
                        maxLength = property.maxLength,
                        setText = if (update != null && choices == null) ({
                            update(it)
                            true
                        }) else null,
                        clear = update?.let { { it(null) } },
                        choices = if (update != null && choices != null) choices.map { choice ->
                            Choice(
                                text = jsonFieldValue((choice.label ?: choice.value)?.let(FieldValueType.String::parse)),
                                color = if (choice.value != null) TerminalColor.Green else Color.Unspecified,
                                detail = choice.value.takeIf { choice.label != null },
                            ) { update(choice.value) }
                        } else null,
                    ))
                }
            },
            editing = editing,
            scroll = scroll,
            fillViewport = false,
            propertyErrors = propertyErrors,
            onBackToActions = onBackToActions,
            onDownAtEnd = onDownAtEnd,
        )
    }

    @Composable
    private fun Editor(
        rows: List<TreeRow>,
        editing: Boolean,
        modifier: Modifier = Modifier,
        scroll: ScrollState,
        fillViewport: Boolean = true,
        propertyErrors: Map<List<String>, String> = emptyMap(),
        onBackToActions: () -> Boolean,
        onDownAtEnd: (() -> Boolean)? = null,
    ) {
        var focused by remember { mutableStateOf(false) }
        val selectedIndex = rows.indexOfFirst { it.key == selected }
        val selectedRow = rows.getOrNull(selectedIndex)
        var selectedBounds by remember { mutableStateOf<IntRange?>(null) }
        LaunchedEffect(focused, selectedBounds, scroll.viewportSize, menu != null) {
            val bounds = selectedBounds
            if (focused && bounds != null && scroll.viewportSize > 0) {
                val topInset = if (scroll.viewportSize > 2 && bounds.first > 0) 1 else 0
                val bottomInset = if (scroll.viewportSize > 2) 1 else 0
                val visibleTop = scroll.value + topInset
                val visibleBottom = scroll.value + scroll.viewportSize - bottomInset - 1
                when {
                    bounds.last - bounds.first > visibleBottom - visibleTop || bounds.first < visibleTop ->
                        scroll.scrollTo(bounds.first - topInset)
                    bounds.last > visibleBottom ->
                        scroll.scrollTo(bounds.last - scroll.viewportSize + bottomInset + 1)
                }
            }
        }

        Box(
            modifier.clipToBounds().focusControls(
                buildList {
                    if (menu != null) {
                        if (menu?.items?.isNotEmpty() == true) {
                            add(ControlHelp("↑/↓", "Options"))
                            add(ControlHelp("↵", "Use"))
                        }
                    } else if (input != null) {
                        add(ControlHelp("↵", if (selectedRow?.addItem != null) "Add value" else "Set value"))
                    } else {
                        add(ControlHelp("↑/↓", "Nodes"))
                        if (selectedRow?.canExpand == true && !selectedRow.alwaysOpen) {
                            add(ControlHelp("←/→", "Collapse/expand"))
                        }
                        if (selectedRow?.addItem != null) add(ControlHelp("↵", "Add item"))
                        else if (selectedRow?.container == null) add(ControlHelp("↵", "Use"))
                        if (selectedRow?.remove != null) add(ControlHelp("Backspace", "Remove"))
                        else if (selectedRow?.clear != null) add(ControlHelp("Backspace", "Clear"))
                        add(ControlHelp("Tab", "Group"))
                    }
                    add(ControlHelp("Esc", if (input == null && menu == null) "Actions" else "Back"))
                },
            ).navigationFocusable(
                order = 0,
                enabled = editing,
                onFocusChanged = {
                    focused = it.isFocused
                    if (!focused) clearInput()
                },
                onKeyEvent = { handle(it, rows, onBackToActions, onDownAtEnd) },
            ),
        ) {
            val viewport = if (fillViewport) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
            Layout(
                modifier = viewport.verticalScroll(scroll, showOverflow = scroll.viewportSize > 2),
                content = {
                    rows.forEachIndexed { index, row ->
                        val active = focused && index == selectedIndex
                        val next = rows.getOrNull(index + 1)
                        val comma = next != null && (next.key != null || next.name != null) && next.depth == row.depth
                        val propertyError = if (row.name != null) propertyErrors[row.key?.path] else null
                        val rowError = error.takeIf { active } ?: propertyError
                        JsonTreeRow(
                            row,
                            focused = active,
                            comma = comma,
                            input = input.takeIf { active },
                            error = rowError,
                        )
                    }
                },
            ) { measurables, constraints ->
                val rowConstraints = constraints.copy(minWidth = 0, minHeight = 0)
                val lines = measurables.map { it.measure(rowConstraints) }
                val width = constraints.constrainWidth(lines.maxOfOrNull { it.width } ?: 0)
                val height = constraints.constrainHeight(lines.sumOf { it.height })
                layout(width, height) {
                    var y = 0
                    lines.forEachIndexed { index, line ->
                        if (index == selectedIndex) selectedBounds = y until y + line.height
                        line.place(0, y)
                        y += line.height
                    }
                }
            }

            val choices = menu
            val bounds = selectedBounds
            if (choices != null && bounds != null && scroll.viewportSize > 0 && selectedRow != null) {
                // A match-parent sibling draws above the viewport without resizing its contents.
                Box(Modifier.matchParentSize().clipToBounds()) {
                    val indent = selectedRow.depth * 2
                    val nameWidth = selectedRow.name.orEmpty().length + 4
                    val offset = if (selectedRow.addItem != null) {
                        val spaces = if (selectedRow.isEmptyCollection()) 3 else 2
                        nameWidth + selectedRow.collectionWidth() + addLabel.length + spaces
                    } else nameWidth
                    ChoicePopup(choices, bounds.first - scroll.value, indent + offset, scroll.viewportSize)
                }
            }
        }
    }
}

internal data class JsonStringProperty(
    val name: String,
    val value: String?,
    val maxLength: Int = Int.MAX_VALUE,
    val choices: List<JsonStringChoice>? = null,
    val valueLabel: String? = null,
    val onChange: ((String?) -> Unit)? = null,
)

internal data class JsonStringChoice(val value: String?, val label: String? = null)

private fun jsonObject(content: MutableList<TreeRow>.() -> Unit): List<TreeRow> = buildList {
    add(TreeRow(null, emptyList(), 0, punctuation = "{"))
    content()
    add(TreeRow(null, emptyList(), 0, punctuation = "}"))
}

private data class TreeKey(val path: List<String>, val index: Int? = null)
private data class Choice(
    val text: String,
    val color: Color = Color.Unspecified,
    val detail: String? = null,
    val select: () -> Unit,
)

private data class ChoiceMenu(val items: List<Choice>, val index: Int = 0)

private data class TreeRow(
    val key: TreeKey?,
    val parent: List<String>,
    val depth: Int,
    val name: String? = null,
    val value: JsonNode? = null,
    val valueLabel: String? = null,
    val punctuation: String = "",
    val container: Char? = null,
    val open: Boolean = false,
    val canExpand: Boolean = false,
    val alwaysOpen: Boolean = false,
    val addItem: AddItem? = null,
    val choices: List<Choice>? = null,
    val quoted: Boolean = false,
    val maxLength: Int = Int.MAX_VALUE,
    val setText: ((String) -> Boolean)? = null,
    val clear: (() -> Unit)? = null,
    val toggle: (() -> Unit)? = null,
    val remove: (() -> Unit)? = null,
)

private data class AddItem(
    val choices: List<Choice>? = null,
    val quoted: Boolean = false,
    val setText: ((String) -> Boolean)? = null,
)

private class TreeRows(
    private val draft: FieldSettingsDraft,
    private val spec: FieldSettingsSpec,
    private val editing: Boolean,
    private val expansion: Map<List<String>, Boolean>,
    private val linkContentTypes: Map<String, String>,
) {
    fun build(): List<TreeRow> = jsonObject {
        sharedOptions.forEach { add(option(it, emptyList())) }
        spec.defaultType?.let { addAll(defaults(it)) }
        for ((key, rules) in listOf("validations" to spec.validations, "itemValidations" to spec.itemValidations)) {
            val path = listOf(key)
            if (rules.isEmpty()) continue
            val present = draft.keys(path)
            val choices = rules.filterNot { it.key in present }.map { rule ->
                Choice(rule.label) { draft.addRule(path + rule.key, rule) }
            }
            addAll(container(path, '{', addItem = AddItem(choices)) {
                val rulesByKey = rules.associateBy { it.key }
                present.mapNotNull(rulesByKey::get).flatMap { optionRows(it, path, removable = true) }
            })
        }
    }

    private fun defaults(type: FieldValueType): List<TreeRow> {
        val locales = draft.keys(defaultsPath)
        val choices = fieldDefaultLocales.filterNot { it.toLanguageTag() in locales }.map { locale ->
            Choice(locale.toLanguageTag()) { draft.addLocale(locale, spec) }
        }
        return container(defaultsPath, '{', addItem = AddItem(choices)) {
            locales.flatMap { locale ->
                optionRows(FieldOption(locale, locale, type, many = spec.arrayDefaults), defaultsPath, removable = true)
            }
        }
    }

    private fun optionRows(option: FieldOption, parent: List<String>, removable: Boolean = false): List<TreeRow> {
        val path = parent + option.key
        val remove: (() -> Unit)? = if (removable && editing) ({ draft.set(path, null) }) else null
        return when {
            option.many -> array(path, option, remove)
            option.key == "unique" ->
                container(path, '{', remove, alwaysOpen = true) {
                    val message = option(FieldOption("message", "Message"), path)
                    listOf(message.copy(setText = { text ->
                        draft.setUniqueMessage(path, text)
                        true
                    }, clear = { draft.setUniqueMessage(path, "") }))
                }
            option.children.isNotEmpty() -> container(path, '{', remove) {
                option.children.flatMap { child -> optionRows(child, path) }
            }
            else -> {
                val row = option(option, parent)
                listOf(if (remove == null) row else row.copy(remove = remove, clear = null))
            }
        }
    }

    private fun option(option: FieldOption, parent: List<String>): TreeRow {
        val path = parent + option.key
        val value = draft.value(path)
        val optional = path.size > 1 && parent != defaultsPath
        return TreeRow(
            key = TreeKey(path),
            parent = parent,
            depth = path.size,
            name = option.key,
            value = value,
            quoted = option.type.isQuoted,
            setText = { text ->
                val parsed = option.parse(text)
                when {
                    optional && text.isEmpty() -> {
                        draft.set(path, null)
                        true
                    }
                    parsed == null -> false
                    else -> {
                        draft.set(path, parsed)
                        true
                    }
                }
            },
            clear = if (option.type == FieldValueType.Boolean) null else ({
                val cleared = if (optional || option.type != FieldValueType.String) null else option.type.parse("")
                draft.set(path, cleared)
            }),
            toggle = if (option.type == FieldValueType.Boolean) ({
                draft.set(path, FieldValueType.Boolean.parse((value?.asBoolean() != true).toString()))
            }) else null,
        )
    }

    private fun array(path: List<String>, option: FieldOption, remove: (() -> Unit)?): List<TreeRow> {
        val items = draft.items(path)
        val contentTypePicker = path.takeLast(2) == listOf("linkContentType", "contentTypes")
        val pickerOnly = contentTypePicker || option.choices.isNotEmpty()
        val add = if (!editing) {
            null
        } else if (!pickerOnly) {
            AddItem(quoted = option.type.isQuoted, setText = { text ->
                val parsed = option.parse(text)
                if (text.isBlank() || parsed == null) false
                else {
                    draft.setItems(path, items + listOf(parsed))
                    true
                }
            })
        } else {
            val used = items.mapTo(hashSetOf()) { it.asString() }
            val choices = if (contentTypePicker) linkContentTypes.keys else option.choices
            AddItem(choices = choices.filterNot { it in used }.map { choice ->
                val value = requireNotNull(option.parse(choice))
                val label = if (contentTypePicker) linkContentTypes.getValue(choice) else jsonFieldValue(value)
                val detail = if (contentTypePicker) choice else null
                Choice(label, TerminalColor.Green, detail) {
                    draft.setItems(path, items + listOf(value))
                }
            })
        }
        return container(path, '[', remove, addItem = add) {
            items.mapIndexed { index, value ->
                TreeRow(
                    key = TreeKey(path, index),
                    parent = path,
                    depth = path.size + 1,
                    value = value,
                    quoted = option.type.isQuoted,
                    setText = if (editing && !pickerOnly) ({ text ->
                        val parsed = option.parse(text)
                        if (text.isBlank() || parsed == null) false
                        else {
                            draft.setItems(path, items.toMutableList().apply { set(index, parsed) })
                            true
                        }
                    }) else null,
                    remove = if (editing) ({ draft.setItems(path, items.toMutableList().apply { removeAt(index) }) }) else null,
                )
            }
        }
    }

    private fun container(
        path: List<String>,
        bracket: Char,
        remove: (() -> Unit)? = null,
        alwaysOpen: Boolean = false,
        addItem: AddItem? = null,
        children: () -> List<TreeRow>,
    ): List<TreeRow> {
        val value = draft.value(path)
        // Fixed-shape rule objects can expose declared properties even when their DTO omits nulls.
        // An absent object or a collection with no rows to show stays compact.
        val contents = if (alwaysOpen || value?.isObject == true || value?.isArray == true) {
            children()
        } else emptyList()
        val canExpand = contents.isNotEmpty()
        val open = alwaysOpen || (canExpand && expansion[path] != false)
        val row = TreeRow(
            TreeKey(path), path.dropLast(1), path.size, name = path.last(),
            value = value, container = bracket, open = open, canExpand = canExpand, alwaysOpen = alwaysOpen,
            addItem = addItem.takeIf { editing },
            remove = remove,
        )
        return if (!open) listOf(row)
        else listOf(row) + contents + TreeRow(null, path, path.size, punctuation = bracket.closing.toString())
    }

    private val FieldValueType.isQuoted: Boolean
        get() = this == FieldValueType.String || this == FieldValueType.Date
}

private fun TreeRow.isEmptyCollection(): Boolean =
    !canExpand && (value?.isObject == true || value?.isArray == true) && value.isEmpty

private fun TreeRow.collectionSummary(): String {
    val count = value?.size() ?: 0
    return when {
        container == '[' && count > 0 -> " $count ${if (count == 1) "item" else "items"} "
        container == '{' && canExpand -> " ... "
        else -> ""
    }
}

private fun TreeRow.collectionWidth(): Int = when {
    open -> 1
    value == null || value.isNull -> 4
    else -> 2 + collectionSummary().length
}

private val Char.closing: Char get() = if (this == '[') ']' else '}'

private val delimiterStyle = TextStyle.Bold

@Composable
private fun JsonTreeRow(
    row: TreeRow,
    focused: Boolean,
    comma: Boolean,
    input: TextInputValue?,
    error: String?,
) {
    val focusBackground = AppTheme.colorScheme.focused
    val highlight = if (focused) focusBackground else Color.Unspecified
    val errorColor = AppTheme.colorScheme.error
    val hasValue = row.value?.isNull == false
    val addItem = row.addItem.takeIf { focused }
    val inlineAdd = addItem != null && row.isEmptyCollection()
    val cursorVisible = if (input != null) rememberInputCursorVisible(input, active = true) else false

    val line = buildAnnotatedString {
        if (row.name != null) {
            withStyle(SpanStyle(
                color = if (focused) Color.Unspecified else TerminalColor.Blue,
                background = highlight,
                textStyle = TextStyle.Bold,
            )) { append("\"${row.name}\"") }
            withStyle(SpanStyle(background = highlight, textStyle = TextStyle.Bold)) { append(":") }
            append(" ")
        }
        when {
            input != null && row.addItem == null -> appendInput(input, row.quoted, cursorVisible)
            row.container != null -> {
                val bracket = row.container
                val delimiter = SpanStyle(textStyle = delimiterStyle)
                val dim = SpanStyle(textStyle = TextStyle.Dim)
                when {
                    row.open -> withStyle(delimiter) { append(bracket.toString()) }
                    !hasValue -> withStyle(dim) { append("null") }
                    else -> {
                        withStyle(delimiter) { append(bracket.toString()) }
                        if (inlineAdd && addItem != null) {
                            appendAddItem(addItem, input, cursorVisible)
                            append(" ")
                        } else {
                            withStyle(dim) { append(row.collectionSummary()) }
                        }
                        withStyle(delimiter) { append(bracket.closing.toString()) }
                    }
                }
            }
            row.punctuation.isNotEmpty() -> withStyle(SpanStyle(textStyle = delimiterStyle)) {
                append(row.punctuation)
            }
            else -> withStyle(SpanStyle(
                background = if (row.name == null) highlight else Color.Unspecified,
                textStyle = if (hasValue) TextStyle.Unspecified else TextStyle.Dim,
            )) {
                val label = row.valueLabel?.let(FieldValueType.String::parse)
                val detail = if (label != null) row.value?.asString() else null
                val color = if (row.value?.isString == true && !(focused && row.name == null)) {
                    TerminalColor.Green
                } else Color.Unspecified
                appendWithDetail(jsonFieldValue(label ?: row.value), detail, color)
            }
        }
        if (addItem != null && !inlineAdd) appendAddItem(addItem, input, cursorVisible)
        if (comma && input == null) append(",")
        if (error != null) withStyle(SpanStyle(color = errorColor)) { append("  $error") }
    }
    Text(line, modifier = Modifier.padding(left = row.depth * 2).wrapped())
}

private fun AnnotatedString.Builder.appendAddItem(item: AddItem, input: TextInputValue?, cursorVisible: Boolean) {
    append(" ")
    withStyle(SpanStyle(textStyle = TextStyle.Bold + TextStyle.Dim)) { append(addLabel) }
    if (input != null) {
        append(" ")
        appendInput(input, item.quoted, cursorVisible)
    }
}

private fun AnnotatedString.Builder.appendInput(input: TextInputValue, quoted: Boolean, cursorVisible: Boolean) {
    val color = if (quoted) TerminalColor.Green else Color.Unspecified
    val cursor = input.cursor.coerceIn(0, input.text.length)
    withStyle(SpanStyle(color = color)) {
        if (quoted) append("\"")
        append(input.text.take(cursor))
    }
    withStyle(SpanStyle(
        color = if (cursorVisible) Color.Black else color,
        background = if (cursorVisible) Color.White else Color.Unspecified,
    )) {
        append(input.text.getOrNull(cursor)?.toString() ?: " ")
    }
    withStyle(SpanStyle(color = color)) {
        append(input.text.drop(cursor + 1))
        if (quoted) append("\"")
    }
}

private fun AnnotatedString.Builder.appendWithDetail(text: String, detail: String?, color: Color) {
    withStyle(SpanStyle(color = color)) { append(text) }
    if (detail != null) withStyle(SpanStyle(textStyle = TextStyle.Dim + TextStyle.Italic)) { append(" ($detail)") }
}

@Composable
private fun ChoicePopup(menu: ChoiceMenu, anchor: Int, column: Int, viewport: Int) {
    val borderRows = if (viewport >= 3) 2 else 0
    val empty = menu.items.isEmpty()
    val count = minOf(menu.items.size.coerceAtLeast(1), viewport - borderRows)
    val height = count + borderRows
    val top = (anchor - 1).coerceIn(0, viewport - height)
    val frame = if (borderRows > 0) Modifier.border() else Modifier
    Column(
        Modifier.layout { measurable, constraints ->
            if (constraints.maxWidth <= borderRows) return@layout layout(0, 0) {}
            val popup = measurable.measure(constraints)
            val left = column.coerceAtMost(constraints.maxWidth - popup.width)
            layout(left + popup.width, popup.height) { popup.place(left, 0) }
        }.padding(top = top)
            .drawBehind { clear() }
            .then(frame)
            .padding(horizontal = 1),
    ) {
        if (empty) {
            Text("No options available", textStyle = TextStyle.Dim + TextStyle.Italic)
        } else {
            DropdownOptions(menu.items.size, menu.index, count) { index ->
                val choice = menu.items[index]
                val focused = index == menu.index
                Text(
                    buildAnnotatedString {
                        appendWithDetail(choice.text, choice.detail, if (focused) Color.Unspecified else choice.color)
                    },
                    background = if (focused) AppTheme.colorScheme.focused else Color.Unspecified,
                )
            }
        }
    }
}
