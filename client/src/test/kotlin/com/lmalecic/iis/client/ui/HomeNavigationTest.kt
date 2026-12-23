package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.AnsiLevel
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.MosaicSnapshots
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.contenttype.withDetails
import com.lmalecic.iis.client.ui.component.TextButton
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.focus.rememberFocusRequester
import com.lmalecic.iis.client.ui.screen.HomePanes
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import com.lmalecic.iis.dto.contenttype.field.TextFieldDto
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HomeNavigationTest {
    private fun applyFieldRenames(draft: ContentTypeDto): ContentTypeDto = draft.copy(
        displayField = draft.fields.firstOrNull { it.id == draft.displayField }?.newId ?: draft.displayField,
        fields = draft.fields.mapTo(mutableListOf()) { field ->
            field.newId?.let { field.withDetails(id = it).apply { newId = null } } ?: field
        },
    )

    @Test
    fun `explorer opens details and preview actions change only the selected type`() = runTest {
        var rows by mutableStateOf(
            listOf(
                ContentTypeDto(
                    id = "article-id",
                    name = "Article",
                    fields = mutableListOf(
                        SymbolFieldDto(id = "title", name = "Title"),
                        TextFieldDto(id = "headline", name = "Headline"),
                        IntegerFieldDto(id = "rank", name = "Rank"),
                    ),
                ),
                ContentTypeDto(
                    id = "person-id",
                    name = "Person",
                    description = "A registered person",
                    displayField = "firstName",
                    fields = mutableListOf(
                        SymbolFieldDto(id = "firstName", name = "First name"),
                        SymbolFieldDto(id = "lastName", name = "Last name"),
                    ),
                ),
            ),
        )
        var selectedId by mutableStateOf<String?>(null)
        var selectedFieldId by mutableStateOf<String?>(null)
        var frame by mutableIntStateOf(0)
        var height by mutableIntStateOf(20)
        var saveStatus by mutableStateOf<Status?>(null)
        var deleteStatus by mutableStateOf<Status?>(null)
        var failNextSave = false
        var sentUpdate: ContentTypeDto? = null

        runMosaicTest(MosaicSnapshots) {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        val navbar = rememberFocusRequester()
                        val navigation = rememberFocusNavigation(
                            FocusAxis.Vertical,
                            onExit = { navbar.requestFocus() },
                        )
                        Column(Modifier.width(100).height(height)) {
                            Text("$frame")
                            TextButton(
                                text = "Home tab",
                                onClick = { navigation.requestFirst() },
                                autoFocus = true,
                                focusRequester = navbar,
                            )
                            Box(Modifier.weight(1f)) {
                                FocusNavigationGroup(navigation) {
                                    val selected = rows.firstOrNull { it.id == selectedId }
                                    HomePanes(
                                        results = rows,
                                        selectedRow = selected,
                                        selectedField = selected?.fields?.firstOrNull { it.id == selectedFieldId },
                                        status = Status.Success(),
                                        resultsScroll = remember { ScrollState() },
                                        fieldsScroll = remember { ScrollState() },
                                        onRowSelected = {
                                            if (selectedId != it.id) {
                                                selectedId = it.id
                                                selectedFieldId = null
                                            }
                                        },
                                        onFieldSelected = { selectedFieldId = it },
                                        saveStatus = saveStatus,
                                        deleteStatus = deleteStatus,
                                        onSave = { draft, isNew ->
                                            check(!isNew)
                                            sentUpdate = draft
                                            deleteStatus = null
                                            if (failNextSave) {
                                                failNextSave = false
                                                saveStatus = Status.Error("Could not save Content Type.")
                                            } else {
                                                val saved = applyFieldRenames(draft)
                                                rows = rows.map { if (it.id == saved.id) saved else it }
                                                saveStatus = Status.Success()
                                            }
                                        },
                                        onDelete = { row ->
                                            rows = rows.filterNot { it.id == row.id }
                                            saveStatus = null
                                            deleteStatus = Status.Success()
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                suspend fun press(key: Int, modifiers: Int = 0): String {
                    sendKeyEvent(KeyboardEvent(key, modifiers = modifiers))
                    testScheduler.runCurrent()
                    frame++
                    val expectedFrame = frame.toString()
                    var snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    while (snapshot.lineSequence().first().trimEnd() != expectedFrame) {
                        snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    }
                    return snapshot
                }

                suspend fun saveAndWait(): String {
                    var snapshot = press(13)
                    while ("[ Save ]" in snapshot) {
                        snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    }
                    return snapshot
                }

                suspend fun checkDisplayFieldPicker() {
                    val opened = press(13)
                    assertTrue("\"id\": \"article-id\"" in opened, opened)
                    assertTrue("\"description\": null" in opened, opened)
                    assertTrue(opened.lines().first { "Content Types" in it }.indexOf("Article : Content Type") in 20..35, opened)
                    assertTrue("\"displayField\": null" in opened, opened)
                    press(13) // Explorer → actions.
                    press(13) // Edit Article.
                    val missingName = press(127)
                    assertTrue(missingName.lines().any { "\"name\": \"\"" in it && "Name is required." in it }, missingName)
                    press(9)
                    press(27) // Cancel the blank name.
                    press(13)
                    repeat(2) { press(KeyboardEvent.Down) } // name → description → displayField.
                    val options = press(13)
                    assertTrue("│ null" in options && "\"Title\" (title)" in options && "\"Headline\" (headline)" in options, options)
                    assertFalse("\"Rank\" (rank)" in options, options)
                    val styledId = Regex("""\u001B\[39;2;3m \(headline\)""")
                    assertTrue(styledId.containsMatchIn(draw().render(AnsiLevel.TRUECOLOR, false)), options)
                    repeat(2) { press(KeyboardEvent.Down) }
                    val displayField = press(13)
                    assertTrue("\"displayField\": \"Headline\" (headline)" in displayField, displayField)
                    assertTrue(styledId.containsMatchIn(draw().render(AnsiLevel.TRUECOLOR, false)), displayField)
                    assertTrue(rows.first().displayField == null)
                    press(9)
                    saveAndWait()
                    assertTrue(rows.first().displayField == "headline")

                    val editingAgain = press(13)
                    assertTrue("[ Save ]" in editingAgain, editingAgain)
                    repeat(2) { press(KeyboardEvent.Down) }
                    press(13) // Open the picker and choose null.
                    press(13)
                    press(9)
                    val cleared = saveAndWait()
                    assertTrue(rows.first().displayField == null, cleared)
                    press(27) // Actions → explorer.
                }

                checkDisplayFieldPicker()
                val person = press(KeyboardEvent.Down)
                assertTrue("\"name\": \"Person\"" in person, person)
                assertTrue("\"description\": \"A registered person\"" in person, person)
                fun hasButton(snapshot: String, label: String): Boolean =
                    Regex("""\[ *${label} *]""").containsMatchIn(snapshot)

                fun fieldPane(snapshot: String): String =
                    snapshot.lines().mapNotNull { line ->
                        val rightPane = line.substringAfterLast("││", missingDelimiterValue = "")
                        rightPane.takeIf { line.indexOf("││") != line.lastIndexOf("││") }
                    }.joinToString("\n")

                suspend fun enterEdit(label: String): String {
                    val focusedLabel = Regex("""\u001B\[[0-9;]*48;2;255;2;107[0-9;]*m${label}""")
                    var snapshot = press(13)
                    repeat(4) {
                        if (!focusedLabel.containsMatchIn(draw().render(AnsiLevel.TRUECOLOR, false))) {
                            snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                        }
                    }
                    val styled = draw().render(AnsiLevel.TRUECOLOR, false)
                    val highlighted = requireNotNull(focusedLabel.find(styled)) { styled }
                    val afterLabel = styled.substring(highlighted.range.last + 1).lineSequence().first()
                    assertTrue(Regex("""^ *(?:\u001B\[[0-9;]*m)*:\u001B\[(?:0|[0-9;]*49[0-9;]*)m """).containsMatchIn(afterLabel), styled)
                    return snapshot
                }

                assertTrue("Please select a field" in fieldPane(person), person)
                assertFalse("Id: firstName" in fieldPane(person), person)

                val typeBrowse = press(13)
                assertTrue(hasButton(typeBrowse, "Edit") && hasButton(typeBrowse, "Delete"), typeBrowse)
                assertFalse(hasButton(typeBrowse, "Save"), typeBrowse)
                val typeLines = typeBrowse.lines()
                val idRow = typeLines.indexOfFirst { "\"id\": \"person-id\"" in it }
                assertTrue(typeLines[idRow - 1].endsWith("[ Edit ] │"), typeBrowse)
                assertTrue(typeLines[idRow].endsWith("[ Delete ] │"), typeBrowse)
                assertFalse("Personx" in press('x'.code))

                suspend fun appendToNode(character: Char): String {
                    press(13)
                    press(character.code)
                    return press(13)
                }

                val typeEdit = enterEdit("\"name\"")
                assertTrue(hasButton(typeEdit, "Save") && hasButton(typeEdit, "Cancel"), typeEdit)
                assertFalse(hasButton(typeEdit, "Delete"), typeEdit)
                press(KeyboardEvent.Up) // The read-only id is skipped.
                val renamedType = appendToNode('x')
                assertTrue("\"name\": \"Personx\"" in renamedType && "\"id\": \"person-id\"" in renamedType, renamedType)
                press(9) // Name → Save.
                press(KeyboardEvent.Up) // Save is the first action.
                press(KeyboardEvent.Right) // Horizontal arrows keep the current button.
                assertFalse("Personx!" in press('!'.code))
                press(9) // Save → Name.
                assertTrue("\"name\": \"Personxy\"" in appendToNode('y'))
                val actions = press(27) // Name → Save, with the draft intact.
                assertTrue("\"name\": \"Personxy\"" in actions, actions)
                press(KeyboardEvent.Down)
                val cancelled = press(27) // Escape on Cancel discards the draft.
                assertFalse("Personxy" in cancelled, cancelled)
                assertTrue(rows.last().name == "Person")

                enterEdit("\"name\"")
                assertTrue("\"name\": \"Persony\"" in appendToNode('y'))
                press(KeyboardEvent.Down) // Name → Description.
                val descriptionEdit = appendToNode('2')
                assertTrue("\"id\": \"person-id\"" in descriptionEdit, descriptionEdit)
                assertTrue("\"description\": \"A registered person2\"" in descriptionEdit, descriptionEdit)
                press(13)
                press(127) // Restore the original description before saving.
                press(13)
                press(9)
                saveAndWait()
                assertTrue(rows.last().name == "Persony")
                assertTrue(rows.last().id == "person-id")
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName", "lastName"))

                enterEdit("\"name\"")
                repeat(2) { press(KeyboardEvent.Down) } // Name → Description → Display Field.
                val firstField = fieldPane(press(KeyboardEvent.Down))
                assertTrue(selectedFieldId == null)
                assertTrue("\"id\": \"firstName\"" in firstField, firstField)
                assertTrue("\"defaultValues\": null" in firstField && "\"validations\": null" in firstField, firstField)
                val returnedToDetails = fieldPane(press(KeyboardEvent.Up))
                assertTrue("Please select a field" in returnedToDetails, returnedToDetails)
                assertFalse("\"id\": \"firstName\"" in returnedToDetails, returnedToDetails)
                press(KeyboardEvent.Up) // Display Field → Description.
                assertTrue("\"description\": \"A registered person!\"" in appendToNode('!'))
                repeat(2) { press(KeyboardEvent.Down) }
                assertTrue("\"id\": \"lastName\"" in fieldPane(press(9)))
                assertTrue("Please select a field" in fieldPane(press(9)))
                assertTrue("\"id\": \"firstName\"" in fieldPane(press(9)))
                val fieldBrowse = fieldPane(press(13))
                assertTrue(hasButton(fieldBrowse, "Edit") && hasButton(fieldBrowse, "Hide"), fieldBrowse)
                assertTrue(hasButton(fieldBrowse, "Omit") && !hasButton(fieldBrowse, "Delete"), fieldBrowse)
                assertFalse("\"disabled\":" in fieldBrowse, fieldBrowse)
                val fieldLines = fieldBrowse.lines()
                assertTrue(fieldLines[0].endsWith("[ Edit ] │"), fieldBrowse)
                assertTrue(fieldLines[1].endsWith("[ Hide ] │"), fieldBrowse)
                assertTrue("[ Omit ]" !in fieldLines[2] && fieldLines[3].endsWith("[ Omit ] │"), fieldBrowse)
                repeat(2) { press(9, modifiers = KeyboardEvent.ModifierShift) } // Edit → Reorder → Omit.
                assertTrue(hasButton(fieldPane(press(13)), "Include"))
                assertFalse(rows.last().fields.first().omitted)
                assertTrue(hasButton(fieldPane(press(13)), "Omit"))
                assertFalse(rows.last().fields.first().omitted)
                repeat(2) { press(9) } // Omit → Reorder → Edit.
                press(9) // Edit → Hide.
                assertTrue(hasButton(fieldPane(press(13)), "Show"))
                assertFalse(rows.last().fields.first().disabled)
                press(KeyboardEvent.Down) // Show → Omit.
                assertTrue(hasButton(fieldPane(press(13)), "Include"))
                assertFalse(rows.last().fields.first().omitted)

                repeat(2) { press(KeyboardEvent.Up) } // Include → Show → Edit.
                enterEdit("\"id\"")
                press(13)
                press('x'.code)
                assertTrue("\"id\": \"firstNamex\"" in press(13))
                press(9)
                press(KeyboardEvent.Down)
                val afterCancel = fieldPane(press(13))
                assertTrue(hasButton(afterCancel, "Show") && hasButton(afterCancel, "Include"), afterCancel)
                assertTrue(rows.last().fields.first().let { it.id == "firstName" && !it.disabled && !it.omitted })

                press(27) // Field actions → Fields.
                press(27) // Fields → Description.
                press(9)
                saveAndWait() // Save the description and field flags together.
                assertTrue(rows.last().description == "A registered person!")
                assertTrue(rows.last().fields.first().let { it.disabled && it.omitted })
                enterEdit("\"name\"")
                repeat(3) { press(KeyboardEvent.Down) }
                val reopened = fieldPane(press(13))
                assertTrue(hasButton(reopened, "Show") && hasButton(reopened, "Include"), reopened)

                press(9) // Edit → Show.
                assertTrue(hasButton(fieldPane(press(13)), "Hide"))
                assertTrue(rows.last().fields.first().disabled)
                press(9) // Hide → Include.
                assertTrue(hasButton(fieldPane(press(13)), "Omit"))
                assertTrue(rows.last().fields.first().omitted)

                repeat(2) { press(KeyboardEvent.Up) } // Omit → Hide → Edit.
                val fieldEdit = fieldPane(enterEdit("\"id\""))
                assertTrue(hasButton(fieldEdit, "Confirm") && hasButton(fieldEdit, "Cancel"), fieldEdit)
                assertFalse(hasButton(fieldEdit, "Save") || hasButton(fieldEdit, "Hide") || hasButton(fieldEdit, "Omit"), fieldEdit)
                press(9) // Identifier → Confirm.
                height = 15
                val beforeScroll = fieldPane(press(KeyboardEvent.PageUp))
                val afterScroll = fieldPane(press(KeyboardEvent.PageDown))
                assertTrue(beforeScroll.lines()[0].endsWith("[ Confirm ] │"), beforeScroll)
                assertTrue(afterScroll.lines()[0].endsWith("[ Confirm ] │"), afterScroll)
                assertTrue(afterScroll.lines()[1].endsWith("[ Cancel ] │"), afterScroll)
                assertTrue("\"id\": \"firstName\"" in beforeScroll && "\"id\": \"firstName\"" !in afterScroll, afterScroll)
                height = 20
                press(KeyboardEvent.PageUp)
                press(9) // Confirm → Identifier.
                press(13)
                press('2'.code)
                var renamed = press(13)
                repeat(3) {
                    if ("\"id\": \"firstName2\"" !in renamed) {
                        renamed = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    }
                }
                assertTrue("\"id\": \"firstName2\"" in renamed, renamed)
                press(KeyboardEvent.Down)
                press(13)
                press('2'.code)
                assertTrue("\"name\": \"First name2\"" in press(13))
                press(KeyboardEvent.Down)
                assertTrue("\"required\": true" in press(' '.code))
                press(KeyboardEvent.Down)
                assertTrue("\"localized\": true" in press(' '.code))
                press(9, modifiers = KeyboardEvent.ModifierShift) // Localized → Confirm.
                assertTrue("\"localized\": true" in press('!'.code))
                press(9, modifiers = KeyboardEvent.ModifierShift) // Confirm → Localized.
                assertTrue("\"localized\": false" in press(' '.code))
                assertTrue("\"localized\": true" in press(' '.code))
                press(9)
                var confirmedScreen = press(13)
                repeat(4) {
                    if (!hasButton(fieldPane(confirmedScreen), "Hide")) {
                        confirmedScreen = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    }
                }
                val confirmed = fieldPane(confirmedScreen)
                assertTrue("\"id\": \"firstName2\"" in confirmed && "\"required\": true" in confirmed, confirmed)
                assertTrue(hasButton(confirmed, "Hide") && hasButton(confirmed, "Omit"), confirmedScreen)
                assertTrue(rows.last().fields.first().let { it.id == "firstName" && it.disabled && it.omitted && !it.required })
                assertTrue(rows.last().displayField == "firstName")

                enterEdit("\"id\"")
                press(13)
                press('x'.code)
                assertTrue("\"id\": \"firstName2x\"" in press(13))
                assertTrue("\"id\": \"firstName2x\"" in press(27)) // Identifier → Confirm.
                val cancelledField = fieldPane(press(27))
                assertTrue("\"id\": \"firstName2\"" in cancelledField && "firstName2x" !in cancelledField, cancelledField)

                repeat(2) { press(KeyboardEvent.Down) }
                assertTrue(hasButton(fieldPane(press(13)), "Include"))
                repeat(2) { press(9) } // Include → Reorder → Delete.
                press(9) // Delete → Edit.
                press(9, modifiers = KeyboardEvent.ModifierShift) // Edit → Delete.
                val afterDraftDelete = fieldPane(press(13))
                assertTrue("\"id\": \"lastName\"" in afterDraftDelete, afterDraftDelete)
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName", "lastName"))
                press(9)
                assertTrue("\"id\": \"lastName\"" in fieldPane(press(9, modifiers = KeyboardEvent.ModifierShift)))

                press(27) // Fields → Description.
                press(9) // Description → Save.
                press(KeyboardEvent.Down)
                press(13) // Discard the content type draft, including the field rename and deletion.
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName", "lastName"))
                assertTrue(rows.last().fields.first().let { it.disabled && it.omitted && !it.required })
                assertTrue(rows.last().displayField == "firstName")

                enterEdit("\"name\"")
                repeat(3) { press(KeyboardEvent.Down) }
                val restored = fieldPane(press(13))
                assertTrue("\"id\": \"firstName\"" in restored && "\"required\": false" in restored, restored)
                assertTrue(hasButton(restored, "Show") && hasButton(restored, "Include"), restored)
                enterEdit("\"id\"")
                press(13)
                press('2'.code)
                assertTrue("\"id\": \"firstName2\"" in press(13))
                repeat(2) { press(KeyboardEvent.Down) }
                press(' '.code) // Set Required.
                press(9)
                press(13) // Confirm the field rename and checkbox change.
                press(KeyboardEvent.Down)
                val shown = fieldPane(press(13))
                assertTrue("\"id\": \"firstName2\"" in shown && hasButton(shown, "Hide"), shown)
                val hidden = fieldPane(press(13))
                assertTrue("\"id\": \"firstName2\"" in hidden && hasButton(hidden, "Show"), hidden)
                press(27) // Field actions → first field.
                press(KeyboardEvent.Down) // First field → last field.
                press(13)
                repeat(2) { press(KeyboardEvent.Down) }
                val pendingOmission = fieldPane(press(13)) // Omit the last field.
                assertTrue(hasButton(pendingOmission, "Delete"), pendingOmission)
                repeat(2) { press(KeyboardEvent.Down) }
                val blocked = fieldPane(press(13))
                assertTrue("Save changes first." in blocked && "\"id\": \"lastName\"" in blocked, blocked)
                assertFalse(rows.last().fields.last().omitted)

                press(27) // Field actions → Fields.
                press(27) // Fields → Description.
                press(9)
                failNextSave = true
                val failedSave = press(13)
                assertTrue("Could not save Content Type." in failedSave && hasButton(failedSave, "Save"), failedSave)
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName", "lastName"))
                saveAndWait() // Retry the same draft.
                val request = requireNotNull(sentUpdate)
                val renamedField = request.fields.first()
                assertTrue(renamedField.id == "firstName" && renamedField.newId == "firstName2")
                assertTrue(request.displayField == "firstName")
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName2", "lastName"))
                assertTrue(rows.last().fields.last().omitted)

                enterEdit("\"name\"")
                repeat(3) { press(KeyboardEvent.Down) }
                press(KeyboardEvent.Down) // First field → last field.
                val savedOmission = fieldPane(press(13))
                assertTrue(hasButton(savedOmission, "Delete") && "Save changes first." !in savedOmission, savedOmission)
                press(9, modifiers = KeyboardEvent.ModifierShift) // Edit → Delete.
                val deletedField = fieldPane(press(13))
                assertTrue("\"id\": \"firstName2\"" in deletedField, deletedField)
                assertTrue(rows.last().fields.size == 2)
                press(27)
                press(9)
                saveAndWait() // Commit the deletion.
                val savedField = rows.last().fields.single()
                assertTrue(savedField.id == "firstName2" && savedField.required && savedField.disabled && savedField.omitted)
                assertTrue(rows.last().displayField == "firstName2" && selectedFieldId == "firstName2")

                press(KeyboardEvent.Down)
                assertTrue(hasButton(press(13), "Confirm delete"))
                press(13)
                assertTrue(rows.single().id == "article-id")
                withTimeout(2_000) {
                    while (selectedId != "article-id") awaitSnapshot()
                }
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `new field is the last table row and its dropdown shows overflow`() = runTest {
        var row by mutableStateOf(ContentTypeDto(id = "article", name = "Article"))
        var selected by mutableStateOf(false)
        var saveStatus by mutableStateOf<Status?>(null)
        var frame by mutableIntStateOf(0)
        val resultsScroll = ScrollState()
        val fieldsScroll = ScrollState()

        runMosaicTest(MosaicSnapshots) {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        val navigation = rememberFocusNavigation(FocusAxis.Vertical)
                        Column(Modifier.width(100).height(23)) {
                            Text(frame.toString())
                            TextButton("Home tab", autoFocus = true, onClick = { navigation.requestFirst() })
                            Box(Modifier.weight(1f)) {
                                FocusNavigationGroup(navigation) {
                                    HomePanes(
                                        results = listOf(row),
                                        selectedRow = row.takeIf { selected },
                                        selectedField = null,
                                        status = Status.Success(),
                                        resultsScroll = resultsScroll,
                                        fieldsScroll = fieldsScroll,
                                        onRowSelected = { selected = true },
                                        onFieldSelected = {},
                                        saveStatus = saveStatus,
                                        onSave = { draft, _ ->
                                            row = draft
                                            saveStatus = Status.Success()
                                        },
                                        onDelete = {},
                                    )
                                }
                            }
                        }
                    }
                }

                suspend fun press(key: Int): String {
                    sendKeyEvent(KeyboardEvent(key))
                    testScheduler.runCurrent()
                    frame++
                    var snapshot: String
                    do {
                        snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    } while (snapshot.lineSequence().first().trimEnd() != frame.toString())
                    return snapshot
                }

                suspend fun enterValue(value: String) {
                    press(13)
                    for (character in value) press(character.code)
                    press(13)
                }

                val newRowPattern = Regex("""│ *\+ +New Field +│""")
                assertFalse(newRowPattern.containsMatchIn(press(13)))
                press(13) // Open Content Type actions.
                press(13) // Edit Content Type.
                repeat(2) { press(KeyboardEvent.Down) }
                val addRow = press(KeyboardEvent.Down)
                val lines = addRow.lines()
                val header = lines.indexOfFirst { "# Id" in it }
                val add = lines.indexOfFirst { newRowPattern.containsMatchIn(it) }
                assertTrue(header >= 0 && add > header, addRow)
                val addStyle = draw().render(AnsiLevel.TRUECOLOR, false).lines()[add]
                assertTrue(Regex("""\u001B\[48;2;255;2;107;1mNew Field""").containsMatchIn(addStyle), addStyle)

                val types = press(13)
                assertTrue("│ Symbol" in types && "│ Text" in types && "│ ↓ ..." in types, types)
                val labelEnd = lines[add].indexOf("New Field") + "New Field".length
                val menuLine = types.lines()[add]
                assertTrue(menuLine.indexOf("│ Symbol") > labelEnd && "New Field" in menuLine, types)
                repeat(14) { press(KeyboardEvent.Down) }
                val last = press(KeyboardEvent.Down)
                assertTrue("│ ↑ ..." in last && "│ ↓ ..." !in last, last)
                press(27) // Dismiss the picker and return to the add row.
                assertTrue("│ Symbol" in press(13))
                val creating = press(13) // Start a Symbol field, then cancel its editor.
                assertTrue("[ Confirm ]" in creating, creating)
                val creatingStyle = draw().render(AnsiLevel.TRUECOLOR, false).lines()[add]
                assertTrue(Regex("""\u001B\[48;2;255;2;107;1mNew Field""").containsMatchIn(creatingStyle), creatingStyle)
                press(9)
                press(KeyboardEvent.Down)
                val cancelled = press(13)
                assertTrue(newRowPattern.containsMatchIn(cancelled), cancelled)
                assertTrue("│ Symbol" in press(13))
                press(KeyboardEvent.Down)
                press(13) // Create a Text field in the editor.
                enterValue("headline")
                press(KeyboardEvent.Down)
                enterValue("Headline")
                press(9)
                press(13) // Confirm the field into the Content Type draft.
                val staged = press(KeyboardEvent.PageUp)
                val stagedLines = staged.lines()
                val firstField = stagedLines.indexOfFirst { "1 headline" in it }
                val newField = stagedLines.indexOfFirst { newRowPattern.containsMatchIn(it) }
                assertTrue(firstField >= 0 && newField == firstField + 1, staged)
                val unfocusedStyle = draw().render(AnsiLevel.TRUECOLOR, false).lines()[newField]
                assertTrue(Regex("""\u001B\[[0-9;]*1;2mNew Field""").containsMatchIn(unfocusedStyle), unfocusedStyle)
                assertTrue(row.fields.isEmpty())
                press(27) // Fields → Content Type details.
                press(9)
                press(13) // Save the Content Type.
                val saved = row.fields.single()
                assertTrue(saved is TextFieldDto && saved.id == "headline" && saved.name == "Headline")

                // The add row stays after all fields, including when the table scrolls.
                row = row.copy(fields = (listOf(saved) + (2..18).map { SymbolFieldDto(id = "f$it", name = "Field $it") }).toMutableList())
                press(KeyboardEvent.Up) // Let the new rows render before starting another draft.
                press(13)
                repeat(2) { press(KeyboardEvent.Down) }
                val top = press(KeyboardEvent.Down)
                assertFalse(newRowPattern.containsMatchIn(top), top)
                repeat(17) { press(KeyboardEvent.Down) }
                val scrolled = press(KeyboardEvent.Down)
                assertTrue(fieldsScroll.value > 0)
                assertTrue(newRowPattern.containsMatchIn(scrolled) && "↑ ..." in scrolled, scrolled)
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `explorer scrolls to the new content type and keeps it highlighted while creating`() = runTest {
        var rows by mutableStateOf((1..25).map { ContentTypeDto(id = "type$it", name = "Type $it") })
        var selectedId by mutableStateOf<String?>(null)
        var fetchStatus by mutableStateOf<Status>(Status.Error("Could not load content types."))
        var saveStatus by mutableStateOf<Status?>(null)
        var frame by mutableIntStateOf(0)
        val resultsScroll = ScrollState()
        val fieldsScroll = ScrollState()

        runMosaicTest(MosaicSnapshots) {
            try {
                val offline = setContentAndSnapshot {
                    AppTheme {
                        val navigation = rememberFocusNavigation(FocusAxis.Vertical)
                        Column(Modifier.width(110).height(23)) {
                            Text(frame.toString())
                            TextButton("Home tab", autoFocus = true, onClick = { navigation.requestFirst() })
                            Box(Modifier.weight(1f)) {
                                FocusNavigationGroup(navigation) {
                                    HomePanes(
                                        results = if (fetchStatus is Status.Success) rows else emptyList(),
                                        selectedRow = rows.firstOrNull { it.id == selectedId },
                                        selectedField = null,
                                        status = fetchStatus,
                                        resultsScroll = resultsScroll,
                                        fieldsScroll = fieldsScroll,
                                        onRowSelected = { selectedId = it.id },
                                        onFieldSelected = {},
                                        saveStatus = saveStatus,
                                        onSave = { draft, isNew ->
                                            check(isNew)
                                            rows = rows + draft
                                            saveStatus = Status.Success()
                                        },
                                        onDelete = {},
                                    )
                                }
                            }
                        }
                    }
                }

                suspend fun press(key: Int): String {
                    sendKeyEvent(KeyboardEvent(key))
                    testScheduler.runCurrent()
                    frame++
                    var snapshot: String
                    do {
                        snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    } while (snapshot.lineSequence().first().trimEnd() != frame.toString())
                    return snapshot
                }

                suspend fun enterValue(value: String) {
                    press(13)
                    for (character in value) press(character.code)
                    press(13)
                }

                val unavailable = offline.draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                assertTrue("Could not load content" in unavailable, unavailable)
                assertFalse("+ New Content Type" in unavailable, unavailable)
                fetchStatus = Status.Success()
                press(KeyboardEvent.Right) // Wait for the available rows to render.

                assertFalse("+ New Content Type" in press(13))
                repeat(24) { press(KeyboardEvent.Down) }
                val addRow = press(KeyboardEvent.Down)
                assertTrue("+ New Content Type" in addRow && "↑ ..." in addRow, addRow)
                assertTrue(resultsScroll.value > 0)

                val editing = press(13)
                assertTrue("Id is required." in editing && "[ Save ]" in editing, editing)
                val highlighted = Regex("""\u001B\[[0-9;]*48;2;255;2;107[0-9;]*m\+ New Content Type""")
                assertTrue(highlighted.containsMatchIn(draw().render(AnsiLevel.TRUECOLOR, false)), editing)
                enterValue("type1")
                val duplicate = press(9)
                assertTrue("Id is already in use." in duplicate, duplicate)
                press(27) // Cancel from the action group.
                assertTrue(rows.size == 25)

                val restarted = press(13)
                assertTrue("Id is required." in restarted, restarted)
                enterValue("article")
                press(KeyboardEvent.Down)
                enterValue("Article")
                repeat(3) { press(KeyboardEvent.Down) } // Description → Display Field → New Field.
                val types = press(13)
                assertTrue("│ Symbol" in types, types)
                val fieldEditor = press(13)
                assertTrue("[ Confirm ]" in fieldEditor, fieldEditor)
                enterValue("title")
                press(KeyboardEvent.Down)
                enterValue("Title")
                press(9)
                val staged = press(13) // Confirm the field into the new Content Type draft.
                assertTrue("1 title" in staged, staged)
                assertTrue(rows.size == 25)
                press(27) // Return from Fields to Content Type details.
                press(9)
                val saved = press(13)
                val created = rows.last()
                assertTrue(created.id == "article" && created.name == "Article", saved)
                val field = created.fields.single()
                assertTrue(field is SymbolFieldDto && field.id == "title" && field.name == "Title", field.toString())
                val opened = press(13)
                assertTrue(selectedId == "article", "$saved\n$opened")
                assertTrue("[ Edit ]" in opened, opened)
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `reorder moves the selected field rejects moves past the edges and can cancel or save`() = runTest {
        val originalIds = (1..18).map { "field$it" }
        var row by mutableStateOf(ContentTypeDto(
            id = "article",
            name = "Article",
            displayField = "field1",
            fields = originalIds.mapTo(mutableListOf()) { SymbolFieldDto(id = it, name = it) },
        ))
        var selected by mutableStateOf(false)
        var saveStatus by mutableStateOf<Status?>(null)
        var frame by mutableIntStateOf(0)
        val resultsScroll = ScrollState()
        val fieldsScroll = ScrollState()

        runMosaicTest(MosaicSnapshots) {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        val navigation = rememberFocusNavigation(FocusAxis.Vertical)
                        Column(Modifier.width(110).height(25)) {
                            Text(frame.toString())
                            TextButton("Home tab", autoFocus = true, onClick = { navigation.requestFirst() })
                            Box(Modifier.weight(1f)) {
                                FocusNavigationGroup(navigation) {
                                    HomePanes(
                                        results = listOf(row),
                                        selectedRow = row.takeIf { selected },
                                        selectedField = null,
                                        status = Status.Success(),
                                        resultsScroll = resultsScroll,
                                        fieldsScroll = fieldsScroll,
                                        onRowSelected = { selected = true },
                                        onFieldSelected = {},
                                        saveStatus = saveStatus,
                                        onSave = { draft, _ ->
                                            row = draft
                                            saveStatus = Status.Success()
                                        },
                                        onDelete = {},
                                    )
                                }
                            }
                        }
                    }
                }

                suspend fun press(key: Int): String {
                    sendKeyEvent(KeyboardEvent(key))
                    testScheduler.runCurrent()
                    frame++
                    var snapshot: String
                    do {
                        snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    } while (snapshot.lineSequence().first().trimEnd() != frame.toString())
                    return snapshot
                }

                suspend fun startReordering() {
                    val actions = press(13)
                    assertTrue("[ Reorder ]" in actions, actions)
                    repeat(3) { press(KeyboardEvent.Down) }
                    press(13)
                }

                fun assertPosition(position: Int, snapshot: String) {
                    assertTrue(Regex("""│ *$position +field1 +""").containsMatchIn(snapshot), snapshot)
                }

                repeat(3) { press(13) } // Open Home, Content Type actions, and Edit.
                repeat(3) { press(KeyboardEvent.Down) } // Name → Description → Display Field → Fields.
                startReordering()
                assertPosition(1, press(KeyboardEvent.Up))
                assertPosition(2, press(KeyboardEvent.Down))
                assertPosition(3, press(KeyboardEvent.Down))
                assertPosition(2, press(KeyboardEvent.Up))
                assertPosition(1, press(27)) // Restore the original order in the draft.

                startReordering()
                repeat(18) { press(KeyboardEvent.Down) }
                assertPosition(18, press(KeyboardEvent.Down))
                assertTrue(fieldsScroll.value > 0)
                assertPosition(18, press(9)) // Tab cannot leave reorder mode.
                assertPosition(1, press(27)) // The original row is outside the viewport.

                startReordering()
                repeat(17) { press(KeyboardEvent.Down) }
                assertPosition(18, press(13))
                assertTrue(row.fields.map { it.id } == originalIds)
                press(27) // Return to Content Type details.
                press(9) // Focus Save.
                press(13)
                assertTrue(row.fields.map { it.id } == originalIds.drop(1) + originalIds.first())
                assertTrue(row.displayField == originalIds.first())
            } finally {
                cancel()
            }
        }
    }

    @Test
    fun `footer follows Home focus and keeps the global shortcut last`() = runTest {
        val contentType = ContentTypeDto(
            id = "person",
            name = "Person",
            fields = mutableListOf(SymbolFieldDto(id = "name", name = "Name")),
        )
        var selected by mutableStateOf<ContentTypeDto?>(null)
        var selectedFieldId by mutableStateOf<String?>(null)
        val resultsScroll = ScrollState()
        val fieldsScroll = ScrollState()

        runMosaicTest(MosaicSnapshots) {
            try {
                val initial = setContentAndSnapshot {
                    AppTheme {
                        AppContent {
                            HomePanes(
                                results = listOf(contentType),
                                selectedRow = selected,
                                selectedField = selected?.fields?.firstOrNull { it.id == selectedFieldId },
                                status = Status.Success(),
                                resultsScroll = resultsScroll,
                                fieldsScroll = fieldsScroll,
                                onRowSelected = { selected = it },
                                onFieldSelected = { selectedFieldId = it },
                                onSave = { _, _ -> },
                                onDelete = {},
                            )
                        }
                    }
                }.draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)

                fun checkFooter(snapshot: String, expected: String, absent: String) {
                    assertTrue(snapshot.trimEnd().endsWith("Ctrl+C Exit"), snapshot)
                    assertTrue(expected in snapshot, snapshot)
                    assertFalse(absent in snapshot, snapshot)
                }

                suspend fun press(key: Int, expected: String, absent: String, modifiers: Int = 0): String {
                    sendKeyEvent(KeyboardEvent(key, modifiers = modifiers))
                    var snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    repeat(4) {
                        if (expected !in snapshot || absent in snapshot) {
                            snapshot = try {
                                awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                                throw AssertionError("Expected $expected in:\n$snapshot", e)
                            }
                        }
                    }
                    checkFooter(snapshot, expected, absent)
                    return snapshot
                }

                checkFooter(if ("Focus tab" in initial) initial else awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false), "Focus tab", "Browse content types")
                press(13, "Open actions", "Focus tab")
                press(13, "Esc Content types", "Open actions")
                press(13, "Esc Actions", "Esc Content types")
                press(9, "Esc Cancel edit", "Esc Actions")
                press(9, "Esc Actions", "Esc Cancel edit", KeyboardEvent.ModifierShift)
                press(KeyboardEvent.Down, "Esc Actions", "Browse fields")
                press(KeyboardEvent.Down, "Esc Actions", "Browse fields")
                press(KeyboardEvent.Down, "Browse fields", "Esc Actions")
                press(KeyboardEvent.Up, "Esc Actions", "Browse fields")
                press(KeyboardEvent.Down, "Browse fields", "Esc Actions")
                press(13, "Esc Fields", "Browse fields")
                repeat(2) { press(KeyboardEvent.Down, "Esc Fields", "Browse fields") }
                press(13, "Esc Fields", "Browse fields")
                press(KeyboardEvent.Down, "Esc Fields", "Browse fields")
                val fieldActions = press(KeyboardEvent.Down, "Esc Fields", "Browse fields").lines()
                val reorderRow = fieldActions.indexOfFirst { "[ Reorder ]" in it }
                val deleteRow = fieldActions.indexOfFirst { "[ Delete ]" in it }
                assertTrue(reorderRow >= 0 && deleteRow == reorderRow + 1, fieldActions.joinToString("\n"))
                repeat(4) { press(KeyboardEvent.Up, "Esc Fields", "Browse fields") }
                press(13, "Esc Actions", "Esc Fields")
                press(27, "Esc Cancel edit", "Esc Actions")
                press(27, "Esc Fields", "Esc Cancel edit")
                press(27, "Browse fields", "Esc Fields")
                press(27, "Esc Actions", "Browse fields")
                press(27, "Esc Cancel edit", "Esc Actions")
                press(27, "Esc Content types", "Esc Cancel edit")
                press(9, "Esc Content types", "Browse fields")
                press(9, "Focus tab", "Browse fields")
            } finally {
                cancel()
            }
        }
    }
}
