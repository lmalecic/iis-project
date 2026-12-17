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
import com.jakewharton.mosaic.layout.layout
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.TerminalColor
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.lmalecic.iis.client.contenttype.FieldOption
import com.lmalecic.iis.client.contenttype.FieldSettingsDraft
import com.lmalecic.iis.client.contenttype.FieldSettingsSpec
import com.lmalecic.iis.client.contenttype.FieldValueType
import com.lmalecic.iis.client.contenttype.fieldDefaultLocales
import com.lmalecic.iis.client.contenttype.jsonFieldValue
import com.lmalecic.iis.client.ui.component.TextInputField
import com.lmalecic.iis.client.ui.component.TextInputValue
import com.lmalecic.iis.client.ui.component.border
import com.lmalecic.iis.client.ui.component.handleTextInput
import com.lmalecic.iis.client.ui.focus.navigationFocusable
import com.lmalecic.iis.client.ui.modifier.verticalScroll
import com.lmalecic.iis.client.ui.navigation.ControlHelp
import com.lmalecic.iis.client.ui.navigation.focusControls
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.theme.AppTheme
import tools.jackson.databind.JsonNode

private const val addLabel = "[ + Add ]"
private val defaultsPath = listOf("defaultValues")
private val sharedOptions = listOf(
    FieldOption("id", "Id"),
    FieldOption("name", "Name"),
    FieldOption("required", "Required", FieldValueType.Boolean),
    FieldOption("localized", "Localized", FieldValueType.Boolean),
)

// Mosaic focuses the tree as one control. The selected path and scope govern navigation
// inside it, so expanding or deleting rows cannot send focus into a neighboring pane.
internal class JsonTreeState(initialProperty: String = "id") {
    private var selected by mutableStateOf(TreeKey(listOf(initialProperty)))
    private var scope by mutableStateOf(emptyList<String>())
    private var collapsed by mutableStateOf(emptySet<List<String>>())
    private var input by mutableStateOf<TextInputValue?>(null)
    private var menu by mutableStateOf<ChoiceMenu?>(null)
    private var error by mutableStateOf<String?>(null)

    fun selectProperty(key: String) {
        selected = TreeKey(listOf(key))
        scope = emptyList()
        clearInput()
    }

    private fun clearInput() {
        input = null
        menu = null
        error = null
    }

    private fun move(rows: List<TreeRow>, offset: Int): Boolean {
        val siblings = rows.filter { it.key != null && it.parent == scope }
        val index = siblings.indexOfFirst { it.key == selected }
        if (index < 0) return false
        val next = siblings.getOrNull(index + offset)?.key ?: return false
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

        menu?.let { choices ->
            when (event) {
                KeyEvent("ArrowUp") -> if (choices.items.isNotEmpty()) {
                    menu = choices.copy(index = (choices.index - 1).coerceAtLeast(0))
                }
                KeyEvent("ArrowDown") -> if (choices.items.isNotEmpty()) {
                    menu = choices.copy(index = (choices.index + 1).coerceAtMost(choices.items.lastIndex))
                }
                KeyEvent("Enter") -> choices.items.getOrNull(choices.index)?.let { choice ->
                    choice.add()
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
                    if (row.setText?.invoke(value.text) == true) {
                        if (row.isAdd) input = TextInputValue() else clearInput()
                    } else {
                        error = "Enter a valid value."
                    }
                },
                maxLength = row.maxLength,
            )
            return true
        }

        return when (event) {
            KeyEvent("Tab"), KeyEvent("Tab", shift = true) ->
                scope.isNotEmpty() || onBackToActions()
            KeyEvent("Escape") -> {
                if (scope.isEmpty()) onBackToActions()
                else {
                    selected = TreeKey(scope)
                    scope = scope.dropLast(1)
                    true
                }
            }
            KeyEvent("ArrowUp"), KeyEvent("ArrowDown") -> {
                val movingDown = event.key == "ArrowDown"
                if (!move(rows, if (movingDown) 1 else -1) && movingDown && scope.isEmpty()) {
                    onDownAtEnd?.invoke()
                }
                true
            }
            KeyEvent("ArrowRight"), KeyEvent("ArrowLeft") -> {
                if (row.container != null) {
                    if (event.key == "ArrowRight") collapsed = collapsed - setOf(selected.path)
                    else collapsed = collapsed + listOf(selected.path)
                }
                true
            }
            KeyEvent("Backspace") -> {
                row.remove?.let { remove ->
                    val index = selected.index
                    val next = if (index != null) {
                        val following = selected.copy(index = index + 1)
                        if (rows.any { it.key == following }) selected else TreeKey(scope, add = true)
                    } else {
                        rows.dropWhile { it.key != selected }.drop(1)
                            .firstOrNull { it.key != null && it.parent == scope }?.key
                            ?: rows.lastOrNull { it.key != selected && it.key != null && it.parent == scope }?.key
                            ?: TreeKey(scope)
                    }
                    remove()
                    selected = next
                }
                true
            }
            KeyEvent("Enter"), KeyEvent(" ") -> {
                if (event.key == " " && row.toggle == null) return true
                when {
                    row.container != null -> {
                        collapsed = collapsed - setOf(selected.path)
                        row.firstChild?.invoke()?.let { first ->
                            scope = selected.path
                            selected = first
                        }
                    }
                    row.toggle != null -> row.toggle.invoke()
                    row.choices != null -> {
                        menu = ChoiceMenu(row.choices)
                    }
                    row.setText != null -> input = TextInputValue(
                        row.value?.takeUnless { it.isNull }?.let {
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
        onBackToActions: () -> Boolean,
    ) {
        Editor(
            rows = TreeRows(draft, spec, editing, collapsed, scope).build(),
            editing = editing,
            modifier = modifier,
            scroll = scroll,
            onBackToActions = onBackToActions,
        )
    }

    @Composable
    fun StringProperties(
        properties: List<JsonStringProperty>,
        editing: Boolean,
        onBackToActions: () -> Boolean,
        onDownAtEnd: () -> Boolean,
    ) {
        Editor(
            rows = jsonObject {
                for (property in properties) {
                    add(TreeRow(
                        key = property.onChange?.let { TreeKey(listOf(property.name)) },
                        parent = emptyList(),
                        depth = 1,
                        name = property.name,
                        value = property.value?.let(FieldValueType.String::parse),
                        quoted = true,
                        maxLength = property.maxLength,
                        setText = property.onChange?.let { update ->
                            { value ->
                                update(value)
                                true
                            }
                        },
                    ))
                }
            },
            editing = editing,
            onBackToActions = onBackToActions,
            onDownAtEnd = onDownAtEnd,
        )
    }

    @Composable
    private fun Editor(
        rows: List<TreeRow>,
        editing: Boolean,
        modifier: Modifier = Modifier,
        scroll: ScrollState? = null,
        onBackToActions: () -> Boolean,
        onDownAtEnd: (() -> Boolean)? = null,
    ) {
        var focused by remember { mutableStateOf(false) }
        val visibleRows = rows.filter { row -> !row.isAdd || (focused && row.parent == scope) }
        val selectedIndex = visibleRows.indexOfFirst { it.key == selected }
        val selectedRow = visibleRows.getOrNull(selectedIndex)
        LaunchedEffect(focused, selectedIndex, scroll?.viewportSize, visibleRows.size) {
            if (scroll != null && focused && selectedIndex >= 0 && scroll.viewportSize > 0) {
                val lower = if (scroll.viewportSize > 2) 1 else 0
                val upper = (scroll.viewportSize - 1 - lower).coerceAtLeast(0)
                val screenRow = selectedIndex - scroll.value
                if (screenRow < lower) scroll.scrollTo(selectedIndex - lower)
                else if (screenRow > upper) scroll.scrollTo(selectedIndex - upper)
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
                        add(ControlHelp("↵", if (selected.add) "Add value" else "Set value"))
                    } else {
                        add(ControlHelp("↑/↓", "Nodes"))
                        if (selectedRow?.container != null) add(ControlHelp("←/→", "Collapse/expand"))
                        add(ControlHelp("↵", "Use"))
                        if (selectedRow?.remove != null) add(ControlHelp("Backspace", "Remove"))
                        if (scope.isEmpty()) add(ControlHelp("Tab/Shift+Tab", "Group"))
                    }
                    add(ControlHelp("Esc", if (scope.isEmpty() && input == null && menu == null) "Actions" else "Back"))
                },
            ).navigationFocusable(
                order = 0,
                enabled = editing,
                onFocusChanged = {
                    focused = it.isFocused
                    if (!focused) clearInput()
                },
                onKeyEvent = { handle(it, visibleRows, onBackToActions, onDownAtEnd) },
            ),
        ) {
            val viewport = if (scroll != null) {
                Modifier.fillMaxSize().verticalScroll(scroll, showOverflow = scroll.viewportSize > 2)
            } else Modifier
            Column(viewport) {
                visibleRows.forEachIndexed { index, row ->
                    val active = focused && row.key == selected
                    val next = visibleRows.getOrNull(index + 1)
                    val comma = !row.isAdd && next != null && (next.key != null || next.name != null) && !next.isAdd && next.depth == row.depth
                    JsonTreeRow(row, active, comma, input.takeIf { active }, error.takeIf { active })
                }
            }

            val choices = menu
            if (choices != null && scroll != null && scroll.viewportSize > 0 && selectedRow != null) {
                // A match-parent sibling draws above the viewport without resizing its contents.
                Box(Modifier.matchParentSize().clipToBounds()) {
                    ChoicePopup(
                        choices,
                        anchor = selectedIndex - scroll.value,
                        column = selectedRow.depth * 2 + addLabel.length + 1,
                        viewport = scroll.viewportSize,
                    )
                }
            }
        }
    }
}

internal data class JsonStringProperty(
    val name: String,
    val value: String?,
    val maxLength: Int = Int.MAX_VALUE,
    val onChange: ((String) -> Unit)? = null,
)

private fun jsonObject(content: MutableList<TreeRow>.() -> Unit): List<TreeRow> = buildList {
    add(TreeRow(null, emptyList(), 0, punctuation = "{"))
    content()
    add(TreeRow(null, emptyList(), 0, punctuation = "}"))
}

private data class TreeKey(val path: List<String>, val index: Int? = null, val add: Boolean = false)
private data class Choice(val text: String, val color: Color = Color.Unspecified, val add: () -> Unit)
private data class ChoiceMenu(val items: List<Choice>, val index: Int = 0)

private data class TreeRow(
    val key: TreeKey?,
    val parent: List<String>,
    val depth: Int,
    val name: String? = null,
    val value: JsonNode? = null,
    val punctuation: String = "",
    val container: Char? = null,
    val open: Boolean = false,
    val firstChild: (() -> TreeKey?)? = null,
    val isAdd: Boolean = false,
    val choices: List<Choice>? = null,
    val quoted: Boolean = false,
    val maxLength: Int = Int.MAX_VALUE,
    val setText: ((String) -> Boolean)? = null,
    val toggle: (() -> Unit)? = null,
    val remove: (() -> Unit)? = null,
)

private class TreeRows(
    private val draft: FieldSettingsDraft,
    private val spec: FieldSettingsSpec,
    private val editing: Boolean,
    private val collapsed: Set<List<String>>,
    private val scope: List<String>,
) {
    fun build(): List<TreeRow> = jsonObject {
        sharedOptions.forEach { add(option(it, emptyList())) }
        spec.defaultType?.let { addAll(defaults(it)) }
        for ((key, rules) in listOf("validations" to spec.validations, "itemValidations" to spec.itemValidations)) {
            val path = listOf(key)
            if (rules.isEmpty()) continue
            addAll(container(path, '{') {
                val present = draft.keys(path)
                val rulesByKey = rules.associateBy { it.key }
                val children = present.mapNotNull(rulesByKey::get).flatMap { optionRows(it, path, removable = true) }
                val choices = rules.filterNot { it.key in present }.map { rule ->
                    Choice(rule.label) { draft.addRule(path + rule.key, rule) }
                }
                if (editing) listOf(addRow(path, choices = choices)) + children else children
            })
        }
    }

    private fun defaults(type: FieldValueType): List<TreeRow> = container(defaultsPath, '{') {
        val locales = draft.keys(defaultsPath)
        val rows = locales.flatMap { locale ->
            optionRows(FieldOption(locale, locale, type, many = spec.arrayDefaults), defaultsPath, removable = true)
        }
        val choices = fieldDefaultLocales.filterNot { it.toLanguageTag() in locales }.map { locale ->
            Choice(locale.toLanguageTag()) { draft.addLocale(locale, spec) }
        }
        if (editing) listOf(addRow(defaultsPath, choices = choices)) + rows else rows
    }

    private fun optionRows(option: FieldOption, parent: List<String>, removable: Boolean = false): List<TreeRow> {
        val path = parent + option.key
        val remove: (() -> Unit)? = if (removable && editing) ({ draft.set(path, null) }) else null
        return when {
            option.many -> container(path, '[', remove) { arrayRows(path, option) }
            option.key == "unique" && (editing || draft.value(path)?.isObject == true) ->
                container(path, '{', remove) {
                    val message = option(FieldOption("message", "Message"), path)
                    listOf(message.copy(setText = { text ->
                        draft.setUniqueMessage(path, text)
                        true
                    }))
                }
            option.children.isNotEmpty() -> container(path, '{', remove) {
                option.children.flatMap { child -> optionRows(child, path) }
            }
            else -> listOf(option(option, parent).copy(remove = remove))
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
            toggle = if (option.type == FieldValueType.Boolean) ({
                draft.set(path, FieldValueType.Boolean.parse((value?.asBoolean() != true).toString()))
            }) else null,
        )
    }

    private fun arrayRows(path: List<String>, option: FieldOption): List<TreeRow> {
        val items = draft.items(path)
        if (!editing) {
            return items.mapIndexed { index, value ->
                TreeRow(TreeKey(path, index), path, path.size + 1, value = value)
            }
        }
        val rows = items.mapIndexed { index, value ->
            TreeRow(
                key = TreeKey(path, index),
                parent = path,
                depth = path.size + 1,
                value = value,
                quoted = option.type.isQuoted,
                setText = if (option.choices.isEmpty()) ({ text ->
                    val parsed = option.parse(text)
                    if (text.isBlank() || parsed == null) false
                    else {
                        draft.setItems(path, items.toMutableList().apply { set(index, parsed) })
                        true
                    }
                }) else null,
                remove = { draft.setItems(path, items.toMutableList().apply { removeAt(index) }) },
            )
        }
        val add = if (option.choices.isEmpty()) {
            addRow(path, quoted = option.type.isQuoted, setText = { text ->
                val parsed = option.parse(text)
                if (text.isBlank() || parsed == null) false
                else {
                    draft.setItems(path, items + listOf(parsed))
                    true
                }
            })
        } else {
            val used = items.mapTo(hashSetOf()) { it.asString() }
            addRow(path, choices = option.choices.filterNot { it in used }.map { choice ->
                Choice(jsonFieldValue(option.parse(choice)), TerminalColor.Green) {
                    val value = requireNotNull(option.parse(choice))
                    draft.setItems(path, items + listOf(value))
                }
            })
        }
        return listOf(add) + rows
    }

    private fun addRow(
        path: List<String>,
        choices: List<Choice>? = null,
        quoted: Boolean = false,
        setText: ((String) -> Boolean)? = null,
    ) = TreeRow(
        TreeKey(path, add = true), path, path.size + 1,
        isAdd = true, choices = choices, quoted = quoted, setText = setText,
    )

    private fun container(
        path: List<String>,
        bracket: Char,
        remove: (() -> Unit)? = null,
        children: () -> List<TreeRow>,
    ): List<TreeRow> {
        val value = draft.value(path)
        val entered = editing && scope.take(path.size) == path
        val hasContentToShow = value?.isObject == true || (value?.isArray == true && !value.isEmpty)
        val open = path !in collapsed && (entered || hasContentToShow)
        val contents = if (open) children() else emptyList()
        val row = TreeRow(
            TreeKey(path), path.dropLast(1), path.size, name = path.last(),
            value = value, container = bracket, open = open,
            firstChild = { (if (open) contents else children()).firstOrNull()?.key },
            remove = remove,
        )
        return if (!open) listOf(row)
        else listOf(row) + contents + TreeRow(null, path, path.size, punctuation = bracket.closing.toString())
    }

    private val FieldValueType.isQuoted: Boolean
        get() = this == FieldValueType.String || this == FieldValueType.Date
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
    val highlight = if (focused) AppTheme.colorScheme.focused else Color.Unspecified
    val hasValue = row.value?.isNull == false

    Row(Modifier.padding(left = row.depth * 2)) {
        if (row.name != null) {
            Text(
                value = "\"${row.name}\"",
                color = if (focused) Color.Unspecified else TerminalColor.Blue,
                background = highlight,
                textStyle = TextStyle.Bold,
            )
            Text(":", color = Color.Unspecified, background = highlight, textStyle = TextStyle.Bold)
            Text(" ")
        }
        when {
            row.isAdd -> {
                Text(addLabel, background = highlight)
                if (input != null) {
                    Text(" ")
                    TreeTextInput(row, input, error)
                }
            }
            input != null -> TreeTextInput(row, input, error)
            row.container != null -> {
                val bracket = row.container
                when {
                    row.open -> Text(bracket.toString(), textStyle = delimiterStyle)
                    !hasValue -> Text("null", textStyle = TextStyle.Dim)
                    bracket == '[' -> {
                        val count = row.value.size()
                        Text("[", textStyle = delimiterStyle)
                        if (count > 0) {
                            Text(" $count ${if (count == 1) "item" else "items"} ", textStyle = TextStyle.Dim)
                        }
                        Text("]", textStyle = delimiterStyle)
                    }
                    row.value.isBoolean -> Text(jsonFieldValue(row.value))
                    else -> {
                        Text("{", textStyle = delimiterStyle)
                        if (!row.value.isEmpty) Text(" ... ", textStyle = TextStyle.Dim)
                        Text("}", textStyle = delimiterStyle)
                    }
                }
            }
            row.punctuation.isNotEmpty() -> Text(row.punctuation, textStyle = delimiterStyle)
            else -> Text(
                jsonFieldValue(row.value),
                color = if (row.value?.isString == true && !(focused && row.name == null)) {
                    TerminalColor.Green
                } else Color.Unspecified,
                background = if (row.name == null) highlight else Color.Unspecified,
                textStyle = if (hasValue) TextStyle.Unspecified else TextStyle.Dim,
            )
        }
        if (comma && input == null) Text(",")
    }
}

@Composable
private fun TreeTextInput(row: TreeRow, input: TextInputValue, error: String?) {
    val color = if (row.quoted) TerminalColor.Green else Color.Unspecified
    if (row.quoted) Text("\"", color = color)
    TextInputField(input, "", active = true, showPrefix = false, color = color)
    if (row.quoted) Text("\"", color = color)
    if (error != null) Text("  $error", color = AppTheme.colorScheme.error)
}

@Composable
private fun ChoicePopup(menu: ChoiceMenu, anchor: Int, column: Int, viewport: Int) {
    val borderRows = if (viewport >= 3) 2 else 0
    val empty = menu.items.isEmpty()
    val count = minOf(menu.items.size.coerceAtLeast(1), viewport - borderRows)
    val height = count + borderRows
    val start = if (empty) 0 else (menu.index - count / 2).coerceIn(0, menu.items.size - count)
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
            for (index in start until start + count) {
                val choice = menu.items[index]
                val focused = index == menu.index
                Text(
                    choice.text,
                    color = if (focused) Color.Unspecified else choice.color,
                    background = if (focused) AppTheme.colorScheme.focused else Color.Unspecified,
                )
            }
        }
    }
}
