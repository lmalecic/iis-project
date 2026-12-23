package com.lmalecic.iis.client.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.layout.height
import com.jakewharton.mosaic.layout.width
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.terminal.AnsiLevel
import com.jakewharton.mosaic.terminal.KeyboardEvent
import com.jakewharton.mosaic.testing.MosaicSnapshots
import com.jakewharton.mosaic.testing.runMosaicTest
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.contenttype.FieldSettingsDraft
import com.lmalecic.iis.client.contenttype.FieldValueType
import com.lmalecic.iis.client.contenttype.jsonFieldValue
import com.lmalecic.iis.client.contenttype.settingsSpec
import com.lmalecic.iis.client.ui.focus.FocusAxis
import com.lmalecic.iis.client.ui.focus.FocusNavigationGroup
import com.lmalecic.iis.client.ui.focus.rememberFocusNavigation
import com.lmalecic.iis.client.ui.screen.JsonTreeState
import com.lmalecic.iis.client.ui.state.ScrollState
import com.lmalecic.iis.client.ui.theme.AppTheme
import com.lmalecic.iis.dto.contenttype.defaultValues.IntegerDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.defaultValues.NumberDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.defaultValues.StringArrayDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.field.EntryFieldDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto
import com.lmalecic.iis.dto.contenttype.field.NumberFieldDto
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import com.lmalecic.iis.dto.contenttype.rule.LinkContentTypeRuleDto
import com.lmalecic.iis.dto.contenttype.rule.Mark
import com.lmalecic.iis.dto.contenttype.rule.NodeType
import com.lmalecic.iis.dto.contenttype.rule.SizeRuleDto
import com.lmalecic.iis.dto.contenttype.rule.UniqueRuleDto
import com.lmalecic.iis.dto.contenttype.validations.ArrayValidationsDto
import com.lmalecic.iis.dto.contenttype.validations.EntryValidationsDto
import com.lmalecic.iis.dto.contenttype.validations.SymbolValidationsDto
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Locale

class FieldSettingsTest {
    @Test
    fun `confirm preserves types and imported locales without changing the saved DTO`() {
        val field = SymbolArrayFieldDto(
            id = "tags",
            defaultValues = StringArrayDefaultValuesDto(mapOf("en-GB" to listOf("Existing"))),
            validations = ArrayValidationsDto(size = SizeRuleDto(min = 1)),
        )
        val draft = FieldSettingsDraft(field)
        draft.addLocale(Locale.US, field.settingsSpec)
        draft.setItems(listOf("defaultValues", "en-US"), listOfNotNull(FieldValueType.String.parse("New")))
        draft.set(listOf("validations", "size", "max"), FieldValueType.Integer.parse("20"))
        val regex = field.settingsSpec.itemValidations.single { it.key == "regex" }
        draft.addRule(listOf("itemValidations", "regex"), regex)
        draft.set(listOf("itemValidations", "regex", "pattern"), FieldValueType.String.parse("^[A-Z]"))

        val confirmed = draft.applyTo(field) as SymbolArrayFieldDto
        assertEquals(mapOf("en-GB" to listOf("Existing"), "en-US" to listOf("New")), confirmed.defaultValues?.asMap())
        assertEquals(SizeRuleDto(min = 1, max = 20), confirmed.validations?.size)
        assertEquals("^[A-Z]", confirmed.itemValidations?.regex?.pattern)
        assertEquals(mapOf("en-GB" to listOf("Existing")), field.defaultValues?.asMap())
        assertNull(field.validations?.size?.max)
        assertNull(field.itemValidations)

        val integer = IntegerFieldDto(defaultValues = IntegerDefaultValuesDto(mapOf("en-US" to 7L)))
        val integerDraft = FieldSettingsDraft(integer)
        integerDraft.set(listOf("defaultValues", "en-US"), FieldValueType.Integer.parse("0"))
        assertEquals(mapOf("en-US" to 0L), (integerDraft.applyTo(integer) as IntegerFieldDto).defaultValues?.asMap())
    }

    @Test
    fun `decimal values have plain display text without changing the saved precision`() {
        val original = "1.23000000000000000001".toBigDecimal()
        val field = NumberFieldDto(defaultValues = NumberDefaultValuesDto(mapOf("en-US" to original)))
        val draft = FieldSettingsDraft(field)
        val path = listOf("defaultValues", "en-US")

        assertEquals(original.toPlainString(), jsonFieldValue(draft.value(path)))
        assertEquals(original, (draft.applyTo(field) as NumberFieldDto).defaultValues?.asMap()?.get("en-US"))

        for ((input, expected) in mapOf(
            "0E-10" to "0",
            "0001.0000000000" to "1",
            "-0001.23000" to "-1.23",
            "1E-10" to "0.0000000001",
            "1E+4" to "10000",
        )) {
            assertEquals(expected, jsonFieldValue(FieldValueType.Decimal.parse(input)), input)
        }
    }

    @Test
    fun `wrapped values stay in the same property and scalar Backspace clears the value`() {
        val longName = "A".repeat(75)
        val field = SymbolArrayFieldDto(id = "tags", name = longName)
        val draft = FieldSettingsDraft(field)

        testTree(field, draft) {
            val wrapped = press(KeyboardEvent.Down)
            val nameLine = wrapped.lines().indexOfFirst { "\"name\": \"AAAA" in it }
            assertTrue(nameLine >= 0 && wrapped.lines()[nameLine + 1].trimStart().startsWith("AAAA"), wrapped)
            val cleared = press(127)
            assertTrue("\"name\": \"\"" in cleared, cleared)
            assertEquals("", draft.value(listOf("name"))?.asString())
            assertEquals("tags", draft.value(listOf("id"))?.asString())
        }
    }

    @Test
    fun `array entries append until Escape and Backspace removes the selected node`() {
        val field = SymbolArrayFieldDto(validations = ArrayValidationsDto(size = SizeRuleDto(min = 1)))
        val draft = FieldSettingsDraft(field)
        val localePath = listOf("defaultValues", "en-US")

        testTree(field, draft) {
            val expanded = press(KeyboardEvent.Down)
            assertTrue("\"defaultValues\": null" in expanded, expanded)
            assertTrue("\"validations\": {" in expanded && "\"min\": 1" in expanded, expanded)
            assertFalse("+ Add item" in expanded, expanded)
            repeat(2) { press(KeyboardEvent.Down) }
            val defaults = press(KeyboardEvent.Down)
            assertTrue("\"defaultValues\": null + Add item" in defaults, defaults)
            val afterRight = press(KeyboardEvent.Right)
            assertTrue("\"defaultValues\": null + Add item" in afterRight, afterRight)
            assertNull(draft.value(listOf("defaultValues")))
            val popup = press(13)
            val popupLines = popup.lines()
            val borderRow = popupLines.indexOfFirst { "╭─" in it }
            val addRow = popupLines.indexOfFirst { "\"defaultValues\": null + Add item" in it }
            assertTrue(borderRow >= 0 && borderRow + 1 == addRow, popup)
            val addEnd = popupLines[addRow].indexOf("+ Add item") + "+ Add item".length
            assertTrue(popupLines[borderRow].indexOf("╭") >= addEnd, popup)
            assertTrue("│ en-US │" in popup && "─╯" in popup, popup)
            val styles = styled()
            assertTrue(Regex("""\u001B\[34(?:;[0-9]+)*m"id"""").containsMatchIn(styles), styles)
            assertTrue(Regex("""\u001B\[[0-9;]*1;2m\+ Add item""").containsMatchIn(styles), styles)
            press(13) // Add en-US.
            assertEquals(setOf("en-US"), draft.keys(listOf("defaultValues")))
            assertTrue("│ No options available │" in press(13))
            press(KeyboardEvent.Down)
            assertTrue("No options available" in press(13))
            assertEquals(setOf("en-US"), draft.keys(listOf("defaultValues")))
            press(27) // Close the empty menu.
            val locale = press(KeyboardEvent.Down)
            assertTrue("\"en-US\": [ + Add item ]" in locale, locale)
            assertFalse("\"defaultValues\": { + Add item" in locale, locale)
            val compactArray = press(KeyboardEvent.Right)
            assertTrue("\"en-US\": [ + Add item ]" in compactArray, compactArray)
            val array = press(13) // Start appending without expanding the empty array.
            assertTrue("\"en-US\": [ + Add item \"" in array, array)
            assertTrue("Enter a valid value." in press(13))
            assertTrue(draft.items(localePath).isEmpty())
            press('A'.code)
            val typedStyles = styled()
            assertTrue(Regex("""\u001B\[32(?:;[0-9]+)*m"A""").containsMatchIn(typedStyles), typedStyles)
            press(13)
            press('B'.code)
            val appended = press(13)
            assertEquals(listOf("A", "B"), draft.items(localePath).map { it.asString() }, appended)
            val styledValues = styled()
            assertTrue(Regex("""\u001B\[32(?:;[0-9]+)*m"A"""").containsMatchIn(styledValues), styledValues)
            val entryLines = appended.lines()
            val addLine = entryLines.indexOfFirst { "+ Add" in it }
            val firstItem = entryLines.indexOfFirst { "\"A\"," in it }
            val secondItem = entryLines.indexOfFirst { "\"B\"" in it }
            assertTrue(addLine >= 0 && addLine < firstItem && firstItem < secondItem, appended)
            press('C'.code)
            press(27) // Drop unfinished input.
            val collapsedArray = press(KeyboardEvent.Left)
            assertTrue("\"en-US\": [ 2 items ]" in collapsedArray && "\"A\"" !in collapsedArray, collapsedArray)
            press(KeyboardEvent.Right) // Reopen the array and navigate to its entries.
            repeat(2) { press(KeyboardEvent.Down) } // Focus B.
            press(127)
            assertEquals(listOf("A"), draft.items(localePath).map { it.asString() })
            press(KeyboardEvent.Up) // Return to the locale row.
            press(127)
            assertNull(draft.value(localePath))
            val emptyObject = press(KeyboardEvent.Right)
            assertTrue("\"defaultValues\": { + Add item }" in emptyObject, emptyObject)
            press(KeyboardEvent.Down) // defaultValues → validations.
            val collapsedObject = press(KeyboardEvent.Left)
            assertTrue("\"validations\": { ... }" in collapsedObject && "\"min\"" !in collapsedObject, collapsedObject)
            press(KeyboardEvent.Right)
            press(KeyboardEvent.Down) // Size.
            val properties = press(KeyboardEvent.Down) // Min, without entering Size.
            assertTrue("\"min\": 1" in properties && "\"max\": null" in properties, properties)
            press(13)
            press('2'.code)
            press(13)
            assertEquals(12, draft.value(listOf("validations", "size", "min"))?.asInt())
        }
    }

    @Test
    fun `linked content types picker offers unused types and stores their IDs`() {
        val field = EntryFieldDto(validations = EntryValidationsDto(
            linkContentType = LinkContentTypeRuleDto(mutableSetOf("unavailable")),
        ))
        val draft = FieldSettingsDraft(field)

        testTree(field, draft, linkContentTypes = linkedMapOf("article" to "Article", "person" to "Person")) {
            repeat(6) { press(KeyboardEvent.Down) } // Focus contentTypes.
            val chooser = press(13)
            assertTrue("Article (article)" in chooser && "Person (person)" in chooser, chooser)
            press(13)
            val remaining = press(13)
            assertFalse("Article (article)" in remaining, remaining)
            assertTrue("Person (person)" in remaining, remaining)
            press(13)
            val empty = press(13)
            assertTrue("No options" in empty, empty)
        }

        val confirmed = draft.applyTo(field) as EntryFieldDto
        assertEquals(setOf("unavailable", "article", "person"), confirmed.validations?.linkContentType?.contentTypeIds)
    }

    @Test
    fun `rich text enum pickers hide selected values and round trip their wire spelling`() {
        val field = RichTextFieldDto()
        val draft = FieldSettingsDraft(field)

        testTree(field, draft, height = 15) {
            repeat(4) { press(KeyboardEvent.Down) }
            press(13) // Open the available rules directly from validations.
            press(KeyboardEvent.Down)
            press(13) // Enabled marks.
            repeat(2) { press(KeyboardEvent.Down) } // Enabled marks → marks.
            val picker = press(13)
            assertTrue("\"bold\"" in picker && "\"italic\"" in picker, picker)
            val pickerStyles = styled()
            assertTrue(Regex("""\u001B\[48;2;255;2;107m"bold"""").containsMatchIn(pickerStyles), pickerStyles)
            assertTrue(Regex("""\u001B\[32(?:;[0-9]+)*m"italic"""").containsMatchIn(pickerStyles), pickerStyles)
            assertFalse("\"message\"" in picker, picker)
            press(13) // Add bold.
            press(13) // Reopen the remaining enum choices.
            press(13) // Add italic (bold is no longer offered).
            repeat(2) { press(KeyboardEvent.Up) } // marks → enabledMarks → validations.
            press(13)
            press(KeyboardEvent.Down)
            press(13) // Enabled node types.
            repeat(6) { press(KeyboardEvent.Down) } // Walk through marks to the nodeTypes property.
            val nodes = press(13)
            assertTrue("\"heading-1\"" in nodes && "│ ↓ ..." in nodes, nodes)
            repeat(12) { press(KeyboardEvent.Down) }
            val afterScrolling = press(KeyboardEvent.Down)
            assertTrue("│ ↑ ..." in afterScrolling, afterScrolling)
            repeat(20) { press(KeyboardEvent.Up) }
            press(13)
        }

        val confirmed = draft.applyTo(field) as RichTextFieldDto
        assertEquals(setOf(Mark.BOLD, Mark.ITALIC), confirmed.validations?.enabledMarks?.marks)
        assertEquals(setOf(NodeType.HEADING_1), confirmed.validations?.enabledNodeTypes?.nodeTypes)
        assertNull(field.validations)
    }

    @Test
    fun `unique displays as an object in preview with a null message`() {
        val field = SymbolFieldDto(validations = SymbolValidationsDto(unique = UniqueRuleDto()))
        testTree(field, FieldSettingsDraft(field), editing = false) {
            val preview = press(KeyboardEvent.Down)
            assertTrue("\"unique\": {" in preview && "\"message\": null" in preview, preview)
            assertFalse("\"unique\": true" in preview, preview)
        }
    }

    @Test
    fun `arrows reach Unique properties without entering their parent objects`() {
        val field = SymbolFieldDto(validations = SymbolValidationsDto(unique = UniqueRuleDto()))
        val draft = FieldSettingsDraft(field)
        val uniquePath = listOf("validations", "unique")

        testTree(field, draft) {
            repeat(6) { press(KeyboardEvent.Down) } // Reach unique through the expanded validations object.
            assertTrue("\"message\": null" in press(KeyboardEvent.Left))
            press(KeyboardEvent.Down) // unique → message.
            press(13)
            press('A'.code)
            press(13)
            assertEquals("A", draft.value(uniquePath + "message")?.asString())
            press(KeyboardEvent.Up) // message → unique.
            press(KeyboardEvent.Down)
            val cleared = press(127)
            assertTrue("\"unique\": {" in cleared && "\"message\": null" in cleared, cleared)
            assertTrue(draft.value(uniquePath)?.asBoolean() == true)
        }

        val confirmed = draft.applyTo(field) as SymbolFieldDto
        assertEquals(true, confirmed.validations?.unique?.toJson())
    }

    private fun testTree(
        field: FieldDto,
        draft: FieldSettingsDraft,
        height: Int = 21,
        editing: Boolean = true,
        linkContentTypes: Map<String, String> = emptyMap(),
        block: suspend TreeTest.() -> Unit,
    ) = runTest {
        var frame by mutableIntStateOf(0)
        var requestFirst: () -> Boolean = { false }
        val tree = JsonTreeState()
        val scroll = ScrollState()

        runMosaicTest(MosaicSnapshots) {
            try {
                setContentAndSnapshot {
                    AppTheme {
                        val navigation = rememberFocusNavigation(FocusAxis.Vertical)
                        requestFirst = navigation::requestFirst
                        FocusNavigationGroup(navigation) {
                            Column(Modifier.width(65)) {
                                Text(frame.toString())
                                tree.Content(
                                    draft, field.settingsSpec, editing, scroll, Modifier.height(height),
                                    linkContentTypes = linkContentTypes,
                                ) { false }
                            }
                        }
                    }
                }
                if (editing) assertTrue(requestFirst())
                val press: suspend (Int) -> String = { key ->
                    sendKeyEvent(KeyboardEvent(key))
                    testScheduler.runCurrent()
                    frame++
                    var text: String
                    do {
                        text = awaitSnapshot().draw().render(AnsiLevel.NONE, supportsKittyUnderlines = false)
                    } while (text.lineSequence().first().trimEnd() != frame.toString())
                    text
                }
                TreeTest(press) { draw().render(AnsiLevel.TRUECOLOR, supportsKittyUnderlines = false) }.block()
            } finally {
                cancel()
            }
        }
    }

    private class TreeTest(val press: suspend (Int) -> String, val styled: () -> String)
}
