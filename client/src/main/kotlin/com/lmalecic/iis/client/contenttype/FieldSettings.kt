package com.lmalecic.iis.client.contenttype

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lmalecic.iis.dto.contenttype.field.AssetFieldDto
import com.lmalecic.iis.dto.contenttype.field.AssetArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.BooleanFieldDto
import com.lmalecic.iis.dto.contenttype.field.DateFieldDto
import com.lmalecic.iis.dto.contenttype.field.EntryFieldDto
import com.lmalecic.iis.dto.contenttype.field.EntryArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto
import com.lmalecic.iis.dto.contenttype.field.LocationFieldDto
import com.lmalecic.iis.dto.contenttype.field.NumberFieldDto
import com.lmalecic.iis.dto.contenttype.field.ObjectFieldDto
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.TextFieldDto
import com.lmalecic.iis.dto.contenttype.rule.Mark
import com.lmalecic.iis.dto.contenttype.rule.Mimetype
import com.lmalecic.iis.dto.contenttype.rule.NodeType
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ArrayNode
import tools.jackson.databind.node.DecimalNode
import tools.jackson.databind.node.JsonNodeFactory
import tools.jackson.databind.node.NullNode
import tools.jackson.databind.node.ObjectNode
import tools.jackson.module.kotlin.kotlinModule
import java.time.OffsetDateTime
import java.util.Locale

private val mapper = JsonMapper.builder().addModule(kotlinModule()).build()
private val nodes = JsonNodeFactory.instance
internal val fieldDefaultLocales = listOf(Locale.US)

internal enum class FieldValueType {
    String, Integer, BigInteger, Decimal, Date, Boolean;

    fun parse(text: String): JsonNode? = when (this) {
        String -> nodes.stringNode(text)
        Integer -> text.trim().toLongOrNull()?.let(nodes::numberNode)
        BigInteger -> text.trim().toBigIntegerOrNull()?.let(nodes::numberNode)
        Decimal -> text.trim().toBigDecimalOrNull()?.let(nodes::numberNode)
        Date -> runCatching { OffsetDateTime.parse(text.trim()) }.getOrNull()
            ?.let { nodes.stringNode(it.toString()) }
        Boolean -> text.trim().toBooleanStrictOrNull()?.let(nodes::booleanNode)
    }
}

internal data class FieldOption(
    val key: String,
    val label: String,
    val type: FieldValueType = FieldValueType.String,
    val many: Boolean = false,
    val children: List<FieldOption> = emptyList(),
    val choices: Set<String> = emptySet(),
) {
    fun parse(text: String): JsonNode? =
        type.parse(text)?.takeIf { choices.isEmpty() || it.asString() in choices }
}

internal data class FieldSettingsSpec(
    val typeLabel: String,
    val defaultType: FieldValueType? = null,
    val arrayDefaults: Boolean = false,
    val validations: List<FieldOption> = emptyList(),
    val itemValidations: List<FieldOption> = emptyList(),
)

private val message = FieldOption("message", "Message")
private fun limits(type: FieldValueType) = listOf(FieldOption("min", "Min", type), FieldOption("max", "Max", type))

private fun rule(key: String, label: String, vararg options: FieldOption) =
    FieldOption(key, label, children = options.toList() + message)

private val size = rule("size", "Size", *limits(FieldValueType.Integer).toTypedArray())
private val unique = FieldOption("unique", "Unique", FieldValueType.Boolean)
private val regex = rule("regex", "Regex", FieldOption("pattern", "Pattern"), FieldOption("flags", "Flags"))
private val prohibitRegex = regex.copy(key = "prohibitRegex", label = "Prohibit regex")
private fun allowedValues(type: FieldValueType) =
    rule("allowedValues", "Allowed values", FieldOption("values", "Values", type, many = true))

private val textRules = listOf(regex, prohibitRegex, size, allowedValues(FieldValueType.String))
private fun numberRules(type: FieldValueType) =
    listOf(unique, rule("range", "Range", *limits(FieldValueType.Decimal).toTypedArray()), allowedValues(type))

private val linkTypes = rule("linkContentType", "Link content type", FieldOption("contentTypes", "Content types", many = true))
private fun enumValues(key: String, label: String, values: List<Enum<*>>) =
    FieldOption(key, label, many = true, choices = values.mapTo(mutableSetOf()) { mapper.valueToTree<JsonNode>(it).asString() })

private val assetRules = listOf(
    rule("assetFileSize", "File size", *limits(FieldValueType.BigInteger).toTypedArray()),
    rule(
        "assetImageDimensions", "Image dimensions",
        FieldOption("width", "Width", children = limits(FieldValueType.Integer)),
        FieldOption("height", "Height", children = limits(FieldValueType.Integer)),
    ),
    rule("linkMimetypeGroup", "MIME types", enumValues("mimetypes", "Groups", Mimetype.entries)),
)

private val richTextRules = listOf(
    size,
    FieldOption("enabledMarks", "Enabled marks", children = listOf(enumValues("marks", "Marks", Mark.entries))),
    FieldOption("enabledNodeTypes", "Enabled node types", children = listOf(enumValues("nodeTypes", "Node types", NodeType.entries))),
    FieldOption(
        "nodes", "Node restrictions", children = listOf(
            FieldOption("embedded-entry-block", "Embedded entry block", children = listOf(size, linkTypes)),
            FieldOption("embedded-entry-inline", "Embedded entry inline", children = listOf(size, linkTypes)),
            FieldOption("entry-hyperlink", "Entry hyperlink", children = listOf(size, linkTypes)),
            FieldOption("embedded-asset-block", "Embedded asset block", children = listOf(size)),
            FieldOption("asset-hyperlink", "Asset hyperlink", children = listOf(size)),
        ),
    ),
)

internal val FieldDto.settingsSpec: FieldSettingsSpec
    get() = when (this) {
        is AssetArrayFieldDto -> FieldSettingsSpec("Asset Array", validations = listOf(size), itemValidations = assetRules)
        is AssetFieldDto -> FieldSettingsSpec("Asset", validations = assetRules)
        is BooleanFieldDto -> FieldSettingsSpec("Boolean", FieldValueType.Boolean)
        is DateFieldDto -> FieldSettingsSpec("Date", FieldValueType.Date, validations = listOf(
            rule("dateRange", "Date range", *limits(FieldValueType.Date).toTypedArray()),
        ))
        is EntryArrayFieldDto -> FieldSettingsSpec("Entry Array", validations = listOf(size), itemValidations = listOf(linkTypes))
        is EntryFieldDto -> FieldSettingsSpec("Entry", validations = listOf(linkTypes))
        is IntegerFieldDto -> FieldSettingsSpec("Integer", FieldValueType.Integer, validations = numberRules(FieldValueType.Integer))
        is LocationFieldDto -> FieldSettingsSpec("Location")
        is NumberFieldDto -> FieldSettingsSpec("Number", FieldValueType.Decimal, validations = numberRules(FieldValueType.Decimal))
        is ObjectFieldDto -> FieldSettingsSpec("Object", validations = listOf(size))
        is RichTextFieldDto -> FieldSettingsSpec("Rich Text", validations = richTextRules)
        is SymbolArrayFieldDto -> FieldSettingsSpec(
            "Symbol Array", FieldValueType.String, arrayDefaults = true,
            validations = listOf(size), itemValidations = textRules,
        )
        is SymbolFieldDto -> FieldSettingsSpec("Symbol", FieldValueType.String, validations = textRules + unique)
        is TextFieldDto -> FieldSettingsSpec(
            "Text", FieldValueType.String,
            validations = listOf(regex, prohibitRegex.copy(key = "prohibitRegexRule"), size, allowedValues(FieldValueType.String)),
        )
    }

internal class FieldSettingsDraft(field: FieldDto) {
    private var values by mutableStateOf(mapper.valueToTree<ObjectNode>(field).put("id", field.effectiveId))

    fun value(path: List<String>): JsonNode? =
        path.fold(values as JsonNode?) { parent, key -> parent?.get(key) }

    fun keys(path: List<String>): Set<String> = value(path)?.properties()?.mapTo(linkedSetOf()) { it.key }.orEmpty()

    fun set(path: List<String>, value: JsonNode?) {
        val updated = values.deepCopy()
        var parent = updated
        for (key in path.dropLast(1)) {
            val child = parent.get(key) as? ObjectNode ?: nodes.objectNode().also { parent.set(key, it) }
            parent = child
        }
        if (value == null) parent.remove(path.last()) else parent.set(path.last(), value)
        values = updated
    }

    fun addLocale(locale: Locale, spec: FieldSettingsSpec) {
        val value = when {
            spec.arrayDefaults -> nodes.arrayNode()
            spec.defaultType == FieldValueType.String -> nodes.stringNode("")
            spec.defaultType == FieldValueType.Boolean -> nodes.booleanNode(false)
            else -> NullNode.instance
        }
        set(listOf("defaultValues", locale.toLanguageTag()), value)
    }

    fun setUniqueMessage(path: List<String>, message: String) {
        val value = if (message.isBlank()) nodes.booleanNode(true)
        else nodes.objectNode().put("message", message)
        set(path, value)
    }

    fun addRule(path: List<String>, rule: FieldOption) {
        set(path, if (rule == unique) nodes.booleanNode(true) else nodes.objectNode())
    }

    fun items(path: List<String>): List<JsonNode> = (value(path) as? ArrayNode)?.toList().orEmpty()

    fun setItems(path: List<String>, items: List<JsonNode>) {
        set(path, nodes.arrayNode().addAll(items))
    }

    fun defaultValueErrors(spec: FieldSettingsSpec): Map<List<String>, String> = buildMap {
        for (locale in keys(listOf("defaultValues"))) {
            val path = listOf("defaultValues", locale)
            val value = value(path)
            if (value == null || value.isNull || (spec.arrayDefaults && value.isEmpty)) {
                put(path, "Enter a default value.")
            }
        }
    }

    fun applyTo(field: FieldDto): FieldDto {
        val updated = mapper.valueToTree<ObjectNode>(field)
        for (section in listOf("defaultValues", "validations", "itemValidations")) {
            val value = values.get(section)
            if (value == null || value.isNull || value.isEmpty) updated.remove(section)
            else updated.set(section, value)
        }
        return mapper.treeToValue(updated, field.javaClass).also { it.newId = field.newId }
    }
}

internal fun jsonFieldValue(value: JsonNode?): String = when (value) {
    null -> "null"
    is DecimalNode -> value.decimalValue().stripTrailingZeros().toPlainString()
    else -> mapper.writeValueAsString(value)
}
