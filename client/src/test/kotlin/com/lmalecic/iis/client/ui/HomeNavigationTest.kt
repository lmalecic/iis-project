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
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HomeNavigationTest {
    @Test
    fun `explorer opens details and preview actions change only the selected type`() = runTest {
        var rows by mutableStateOf(
            listOf(
                ContentTypeDto(id = "article-id", name = "Article"),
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
        var height by mutableIntStateOf(19)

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
                                        onSave = { id, update ->
                                            val saved = update(rows.first { it.id == id })
                                            rows = rows.map { if (it.id == id) saved else it }
                                            if (selectedId == id) selectedId = saved.id
                                        },
                                        onDelete = { row -> rows = rows.filterNot { it.id == row.id } },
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

                val opened = press(13)
                assertTrue("Identifier: article-id" in opened, opened)
                assertTrue("Description: No description" in opened, opened)
                assertTrue(opened.lines().first { "Content Types" in it }.indexOf("Details") in 20..35)
                val person = press(KeyboardEvent.Down)
                assertTrue("Name: Person" in person, person)
                assertTrue("Description: A registered person" in person, person)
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
                    if (!focusedLabel.containsMatchIn(draw().render(AnsiLevel.TRUECOLOR, false))) {
                        snapshot = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    }
                    val styled = draw().render(AnsiLevel.TRUECOLOR, false)
                    val highlighted = requireNotNull(focusedLabel.find(styled)) { styled }
                    val afterLabel = styled.substring(highlighted.range.last + 1).lineSequence().first()
                    assertTrue(Regex("""^ *(?:\u001B\[[0-9;]*m)*:\u001B\[(?:0|[0-9;]*49[0-9;]*)m """).containsMatchIn(afterLabel), styled)
                    return snapshot
                }

                assertTrue("Please select a field" in fieldPane(person), person)
                assertFalse("Identifier: firstName" in fieldPane(person), person)

                val typeBrowse = press(13)
                assertTrue(hasButton(typeBrowse, "Edit") && hasButton(typeBrowse, "Delete"), typeBrowse)
                assertFalse(hasButton(typeBrowse, "Save"), typeBrowse)
                val typeLines = typeBrowse.lines()
                val nameRow = typeLines.indexOfFirst { "Name: Person" in it }
                assertTrue(typeLines[nameRow].endsWith("[ Edit ] │"), typeBrowse)
                assertTrue(typeLines[nameRow + 1].endsWith("[ Delete ] │"), typeBrowse)
                assertFalse("Name: Personx" in press('x'.code))

                val typeEdit = enterEdit("Name")
                assertTrue(hasButton(typeEdit, "Save") && hasButton(typeEdit, "Cancel"), typeEdit)
                assertFalse(hasButton(typeEdit, "Delete"), typeEdit)
                assertTrue("Name: Personx" in press('x'.code))
                press(9) // Name → Save.
                press(KeyboardEvent.Up) // Save is the first action.
                press(KeyboardEvent.Right) // Horizontal arrows keep the current button.
                assertFalse("Name: Personx!" in press('!'.code))
                press(9) // Save → Name.
                assertTrue("Name: Personxy" in press('y'.code))
                val actions = press(27) // Name → Save, with the draft intact.
                assertTrue("Name: Personxy" in actions, actions)
                press(KeyboardEvent.Down)
                val cancelled = press(27) // Escape on Cancel discards the draft.
                assertFalse("Personxy" in cancelled, cancelled)
                assertTrue(rows.last().name == "Person")

                enterEdit("Name")
                assertTrue("Name: Persony" in press('y'.code))
                press(KeyboardEvent.Down) // Name → Description skips Identifier.
                val descriptionEdit = press('2'.code)
                assertTrue("Identifier: person-id " in descriptionEdit, descriptionEdit)
                assertTrue("Description: A registered person2" in descriptionEdit, descriptionEdit)
                press(127) // Restore the original description before saving.
                press(9)
                press(13)
                assertTrue(rows.last().name == "Persony")
                assertTrue(rows.last().id == "person-id")
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName", "lastName"))

                enterEdit("Name")
                press(KeyboardEvent.Down) // Name → Description.
                val firstField = fieldPane(press(KeyboardEvent.Down))
                assertTrue(selectedFieldId == null)
                assertTrue("Identifier: firstName" in firstField, firstField)
                val returnedToDescription = fieldPane(press(KeyboardEvent.Up))
                assertTrue("Please select a field" in returnedToDescription, returnedToDescription)
                assertFalse("Identifier: firstName" in returnedToDescription, returnedToDescription)
                assertTrue("Description: A registered person!" in press('!'.code))
                press(KeyboardEvent.Down)
                assertTrue("Identifier: lastName" in fieldPane(press(9, modifiers = KeyboardEvent.ModifierShift)))
                assertTrue("Identifier: firstName" in fieldPane(press(9)))
                assertTrue("Identifier: lastName" in fieldPane(press(9)))
                assertTrue("Identifier: firstName" in fieldPane(press(9, modifiers = KeyboardEvent.ModifierShift)))
                val fieldBrowse = fieldPane(press(13))
                assertTrue(hasButton(fieldBrowse, "Edit") && hasButton(fieldBrowse, "Hide"), fieldBrowse)
                assertTrue(hasButton(fieldBrowse, "Omit") && !hasButton(fieldBrowse, "Delete"), fieldBrowse)
                assertFalse("Disabled:" in fieldBrowse, fieldBrowse)
                val fieldLines = fieldBrowse.lines()
                assertTrue(fieldLines[0].endsWith("[ Edit ] │"), fieldBrowse)
                assertTrue(fieldLines[1].endsWith("[ Hide ] │"), fieldBrowse)
                assertTrue("[ Omit ]" !in fieldLines[2] && fieldLines[3].endsWith("[ Omit ] │"), fieldBrowse)
                press(9, modifiers = KeyboardEvent.ModifierShift) // Edit → Omit.
                assertTrue(hasButton(fieldPane(press(13)), "Include"))
                assertFalse(rows.last().fields.first().omitted)
                assertTrue(hasButton(fieldPane(press(13)), "Omit"))
                assertFalse(rows.last().fields.first().omitted)
                press(9) // Omit → Edit.
                press(9) // Edit → Hide.
                assertTrue(hasButton(fieldPane(press(13)), "Show"))
                assertFalse(rows.last().fields.first().disabled)
                press(KeyboardEvent.Down) // Show → Omit.
                assertTrue(hasButton(fieldPane(press(13)), "Include"))
                assertFalse(rows.last().fields.first().omitted)

                repeat(2) { press(KeyboardEvent.Up) } // Include → Show → Edit.
                enterEdit("Identifier")
                assertTrue("Identifier: firstNamex" in press('x'.code))
                press(9)
                press(KeyboardEvent.Down)
                val afterCancel = fieldPane(press(13))
                assertTrue(hasButton(afterCancel, "Show") && hasButton(afterCancel, "Include"), afterCancel)
                assertTrue(rows.last().fields.first().let { it.id == "firstName" && !it.disabled && !it.omitted })

                press(27) // Field actions → Fields.
                press(27) // Fields → Description.
                press(9)
                press(13) // Save the description and field flags together.
                assertTrue(rows.last().description == "A registered person!")
                assertTrue(rows.last().fields.first().let { it.disabled && it.omitted })
                enterEdit("Name")
                repeat(2) { press(KeyboardEvent.Down) }
                val reopened = fieldPane(press(13))
                assertTrue(hasButton(reopened, "Show") && hasButton(reopened, "Include"), reopened)

                press(9) // Edit → Show.
                assertTrue(hasButton(fieldPane(press(13)), "Hide"))
                assertTrue(rows.last().fields.first().disabled)
                press(9) // Hide → Include.
                assertTrue(hasButton(fieldPane(press(13)), "Omit"))
                assertTrue(rows.last().fields.first().omitted)

                repeat(2) { press(KeyboardEvent.Up) } // Omit → Hide → Edit.
                val fieldEdit = fieldPane(enterEdit("Identifier"))
                assertTrue(hasButton(fieldEdit, "Confirm") && hasButton(fieldEdit, "Cancel"), fieldEdit)
                assertFalse(hasButton(fieldEdit, "Save") || hasButton(fieldEdit, "Hide") || hasButton(fieldEdit, "Omit"), fieldEdit)
                press(9) // Identifier → Confirm.
                height = 12
                val beforeScroll = fieldPane(press(KeyboardEvent.PageUp))
                val afterScroll = fieldPane(press(KeyboardEvent.PageDown))
                assertTrue(beforeScroll.lines()[0].endsWith("[ Confirm ] │"), beforeScroll)
                assertTrue(afterScroll.lines()[0].endsWith("[ Confirm ] │"), afterScroll)
                assertTrue(afterScroll.lines()[1].endsWith("[ Cancel ] │"), afterScroll)
                assertTrue("Identifier: firstName" in beforeScroll && "Identifier: firstName" !in afterScroll, afterScroll)
                height = 19
                press(KeyboardEvent.PageUp)
                press(9) // Confirm → Identifier.
                var renamed = press('2'.code)
                repeat(3) {
                    if ("Identifier: firstName2" !in renamed) {
                        renamed = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    }
                }
                assertTrue("Identifier: firstName2" in renamed, renamed)
                press(KeyboardEvent.Down)
                assertTrue("Name: First name2" in press('2'.code))
                press(KeyboardEvent.Down)
                assertTrue("Required: ✅" in press(' '.code))
                press(KeyboardEvent.Down)
                assertTrue("Localized: ✅" in press(' '.code))
                press(9, modifiers = KeyboardEvent.ModifierShift) // Localized → Confirm.
                assertTrue("Localized: ✅" in press('!'.code))
                press(9, modifiers = KeyboardEvent.ModifierShift) // Confirm → Localized.
                assertTrue("Localized: ❌" in press(' '.code))
                assertTrue("Localized: ✅" in press(' '.code))
                press(9)
                val confirmed = fieldPane(press(13))
                assertTrue("Identifier: firstName2" in confirmed && "Required: ✅" in confirmed, confirmed)
                assertTrue(hasButton(confirmed, "Hide") && hasButton(confirmed, "Omit"), confirmed)
                assertTrue(rows.last().fields.first().let { it.id == "firstName" && it.disabled && it.omitted && !it.required })
                assertTrue(rows.last().displayField == "firstName")

                enterEdit("Identifier")
                assertTrue("Identifier: firstName2x" in press('x'.code))
                assertTrue("Identifier: firstName2x" in press(27)) // Identifier → Confirm.
                val cancelledField = fieldPane(press(27))
                assertTrue("Identifier: firstName2" in cancelledField && "firstName2x" !in cancelledField, cancelledField)

                repeat(2) { press(KeyboardEvent.Down) }
                assertTrue(hasButton(fieldPane(press(13)), "Include"))
                press(9) // Include → Delete.
                press(9) // Delete → Edit.
                press(9, modifiers = KeyboardEvent.ModifierShift) // Edit → Delete.
                val afterDraftDelete = fieldPane(press(13))
                assertTrue("Identifier: lastName" in afterDraftDelete, afterDraftDelete)
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName", "lastName"))
                press(9)
                assertTrue("Identifier: lastName" in fieldPane(press(9, modifiers = KeyboardEvent.ModifierShift)))

                press(27) // Fields → Description.
                press(9) // Description → Save.
                press(KeyboardEvent.Down)
                press(13) // Discard the content type draft, including the field rename and deletion.
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName", "lastName"))
                assertTrue(rows.last().fields.first().let { it.disabled && it.omitted && !it.required })
                assertTrue(rows.last().displayField == "firstName")

                enterEdit("Name")
                repeat(2) { press(KeyboardEvent.Down) }
                val restored = fieldPane(press(13))
                assertTrue("Identifier: firstName" in restored && "Required: ❌" in restored, restored)
                assertTrue(hasButton(restored, "Show") && hasButton(restored, "Include"), restored)
                enterEdit("Identifier")
                assertTrue("Identifier: firstName2" in press('2'.code))
                repeat(2) { press(KeyboardEvent.Down) }
                press(' '.code) // Set Required.
                press(9)
                press(13) // Confirm the field rename and checkbox change.
                press(27) // Field actions → first field.
                press(9) // First field → last field.
                press(13)
                repeat(2) { press(KeyboardEvent.Down) }
                val pendingOmission = fieldPane(press(13)) // Omit the last field.
                assertTrue(hasButton(pendingOmission, "Delete"), pendingOmission)
                press(KeyboardEvent.Down)
                val blocked = fieldPane(press(13))
                assertTrue("Save changes first." in blocked && "Identifier: lastName" in blocked, blocked)
                assertFalse(rows.last().fields.last().omitted)

                press(27) // Field actions → Fields.
                press(27) // Fields → Description.
                press(9)
                press(13) // Commit the omission.
                assertTrue(rows.last().fields.map { it.id } == listOf("firstName2", "lastName"))
                assertTrue(rows.last().fields.last().omitted)

                enterEdit("Name")
                repeat(2) { press(KeyboardEvent.Down) }
                press(9) // First field → last field.
                val savedOmission = fieldPane(press(13))
                assertTrue(hasButton(savedOmission, "Delete") && "Save changes first." !in savedOmission, savedOmission)
                press(9, modifiers = KeyboardEvent.ModifierShift) // Edit → Delete.
                val deletedField = fieldPane(press(13))
                assertTrue("Identifier: firstName2" in deletedField, deletedField)
                assertTrue(rows.last().fields.size == 2)
                press(27)
                press(9)
                press(13) // Commit the deletion.
                val savedField = rows.last().fields.single()
                assertTrue(savedField.id == "firstName2" && savedField.required && savedField.disabled && savedField.omitted)
                assertTrue(rows.last().displayField == "firstName2" && selectedFieldId == "firstName2")

                press(KeyboardEvent.Down)
                assertTrue(hasButton(press(13), "Confirm delete"))
                press(13)
                assertTrue(rows.single().id == "article-id")
                assertTrue(selectedId == "article-id")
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
                press(KeyboardEvent.Down, "Browse fields", "Esc Actions")
                press(KeyboardEvent.Up, "Esc Actions", "Browse fields")
                press(KeyboardEvent.Down, "Browse fields", "Esc Actions")
                press(13, "Esc Fields", "Browse fields")
                repeat(2) { press(KeyboardEvent.Down, "Esc Fields", "Browse fields") }
                val fieldActions = press(13, "Esc Fields", "Browse fields").lines()
                val editRow = fieldActions.indexOfFirst { "[ Edit ]" in it }
                val deleteRow = fieldActions.indexOfFirst { "[ Delete ]" in it }
                assertTrue(editRow >= 0 && deleteRow == editRow + 4, fieldActions.joinToString("\n"))
                repeat(2) { press(KeyboardEvent.Up, "Esc Fields", "Browse fields") }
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
