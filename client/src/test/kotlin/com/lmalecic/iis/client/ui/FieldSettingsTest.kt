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
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto
import com.lmalecic.iis.dto.contenttype.field.NumberFieldDto
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.dto.contenttype.rule.Mark
import com.lmalecic.iis.dto.contenttype.rule.NodeType
import com.lmalecic.iis.dto.contenttype.rule.SizeRuleDto
import com.lmalecic.iis.dto.contenttype.validations.ArrayValidationsDto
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
    fun `array entries append until Escape and Backspace removes the selected node`() {
        val field = SymbolArrayFieldDto(validations = ArrayValidationsDto(size = SizeRuleDto(min = 1)))
        val draft = FieldSettingsDraft(field)
        val localePath = listOf("defaultValues", "en-US")

        testTree(field, draft) {
            val expanded = press(KeyboardEvent.Down)
            assertTrue("\"defaultValues\": null" in expanded, expanded)
            assertTrue("\"validations\": {" in expanded && "\"min\": 1" in expanded && "\"max\": null" in expanded, expanded)
            assertFalse("+ Add" in expanded, expanded)
            repeat(3) { press(KeyboardEvent.Down) }
            val defaults = press(13) // Enter defaultValues.
            assertTrue(defaults.lines().any { it.trim() == "[ + Add ]" }, defaults)
            val popup = press(13)
            val popupLines = popup.lines()
            val borderRow = popupLines.indexOfFirst { "╭─" in it }
            val addRow = popupLines.indexOfFirst { "[ + Add ]" in it }
            assertTrue(borderRow >= 0 && borderRow + 1 == addRow, popup)
            assertTrue(popupLines[borderRow].indexOf("╭") > popupLines[addRow].indexOf("]"), popup)
            assertTrue("│ en-US │" in popup && "─╯" in popup, popup)
            val styles = styled()
            assertTrue(Regex("""\u001B\[34(?:;[0-9]+)*m"id"""").containsMatchIn(styles), styles)
            val styledBorder = styles.lines().first { "╭" in it }
            assertTrue(Regex("""\u001B\[39;22m╭""").containsMatchIn(styledBorder), styledBorder)
            assertFalse(Regex("""\u001B\[(?:[0-9]+;)*40(?:;[0-9]+)*m""").containsMatchIn(styledBorder), styledBorder)
            press(13) // Add en-US.
            assertEquals(setOf("en-US"), draft.keys(listOf("defaultValues")))
            assertTrue("│ No options available │" in press(13))
            press(KeyboardEvent.Down)
            assertTrue("No options available" in press(13))
            assertEquals(setOf("en-US"), draft.keys(listOf("defaultValues")))
            press(27) // Close the empty menu.
            val locale = press(KeyboardEvent.Down)
            assertTrue("\"en-US\": []" in locale, locale)
            val array = press(13) // Enter the empty locale array.
            assertTrue(Regex(""""en-US": \[\s*\[ \+ Add ]""").containsMatchIn(array), array)
            val exited = press(27)
            assertTrue("\"en-US\": []" in exited, exited)
            press(13) // Re-enter the empty array.
            press(13) // Start appending.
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
            press(27) // Return to the locale row.
            val collapsedArray = press(KeyboardEvent.Left)
            assertTrue("\"en-US\": [ 2 items ]" in collapsedArray && "\"A\"" !in collapsedArray, collapsedArray)
            press(13) // Reopen the locale array at + Add.
            repeat(2) { press(KeyboardEvent.Down) } // Focus B.
            press(127)
            assertEquals(listOf("A"), draft.items(localePath).map { it.asString() })
            press(27) // Return to the locale row within defaultValues.
            press(127)
            assertNull(draft.value(localePath))
            press(27) // Return to the root.
            press(KeyboardEvent.Down)
            val collapsedObject = press(KeyboardEvent.Left)
            assertTrue("\"validations\": { ... }" in collapsedObject && "\"min\"" !in collapsedObject, collapsedObject)
            press(13) // Enter validations at + Add.
            press(KeyboardEvent.Down) // Size.
            val properties = press(13) // Enter size.
            assertTrue("\"min\": 1" in properties && "\"max\": null" in properties, properties)
            press(KeyboardEvent.Up) // First property remains selected at its boundary.
            press(13)
            press('2'.code)
            press(13)
            assertEquals(12, draft.value(listOf("validations", "size", "min"))?.asInt())
        }
    }

    @Test
    fun `rich text enum pickers hide selected values and round trip their wire spelling`() {
        val field = RichTextFieldDto()
        val draft = FieldSettingsDraft(field)

        testTree(field, draft) {
            repeat(4) { press(KeyboardEvent.Down) }
            press(13) // Enter validations.
            press(13) // Open the available rules.
            press(KeyboardEvent.Down)
            press(13) // Enabled marks.
            press(KeyboardEvent.Down)
            press(13) // Enter Enabled marks.
            press(13) // Enter marks.
            val picker = press(13)
            assertTrue("\"bold\"" in picker && "\"italic\"" in picker, picker)
            val pickerStyles = styled()
            assertTrue(Regex("""\u001B\[48;2;255;2;107m"bold"""").containsMatchIn(pickerStyles), pickerStyles)
            assertTrue(Regex("""\u001B\[32(?:;[0-9]+)*m"italic"""").containsMatchIn(pickerStyles), pickerStyles)
            assertFalse("\"message\"" in picker, picker)
            press(13) // Add bold.
            press(13) // Reopen the remaining enum choices.
            press(13) // Add italic (bold is no longer offered).
            press(27) // marks.
            press(27) // enabledMarks.
            press(KeyboardEvent.Up) // + Add rule.
            press(13)
            press(KeyboardEvent.Down)
            press(13) // Enabled node types.
            repeat(2) { press(KeyboardEvent.Down) }
            press(13) // Enter Enabled node types.
            press(13) // Enter nodeTypes.
            assertTrue("\"heading-1\"" in press(13))
            press(13)
        }

        val confirmed = draft.applyTo(field) as RichTextFieldDto
        assertEquals(setOf(Mark.BOLD, Mark.ITALIC), confirmed.validations?.enabledMarks?.marks)
        assertEquals(setOf(NodeType.HEADING_1), confirmed.validations?.enabledNodeTypes?.nodeTypes)
        assertNull(field.validations)
    }

    private fun testTree(field: FieldDto, draft: FieldSettingsDraft, block: suspend TreeTest.() -> Unit) = runTest {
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
                                tree.Content(draft, field.settingsSpec, true, scroll, Modifier.height(21)) { false }
                            }
                        }
                    }
                }
                assertTrue(requestFirst())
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
