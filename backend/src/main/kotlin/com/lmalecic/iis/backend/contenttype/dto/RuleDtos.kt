package com.lmalecic.iis.backend.contenttype.dto

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonValue
import com.lmalecic.iis.backend.contenttype.Mark
import com.lmalecic.iis.backend.contenttype.Mimetype
import com.lmalecic.iis.backend.contenttype.NodeType
import com.lmalecic.iis.backend.contenttype.importing.xml.OffsetDateTimeXmlAdapter
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlType
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter
import tools.jackson.databind.JsonNode
import java.math.BigDecimal
import java.math.BigInteger
import java.time.OffsetDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "pattern", "flags"])
data class RegexRuleDto(
    var pattern: String = "",
    var flags: String? = null,
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "min", "max"])
data class SizeRuleDto(
    var min: Long? = null,
    var max: Long? = null,
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "values"])
data class StringAllowedValuesRuleDto(
    @XmlElement(name = "value")
    var values: MutableList<String> = mutableListOf(),
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "values"])
data class IntegerAllowedValuesRuleDto(
    @XmlElement(name = "value")
    var values: MutableList<Long> = mutableListOf(),
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "values"])
data class NumberAllowedValuesRuleDto(
    @XmlElement(name = "value")
    var values: MutableList<BigDecimal> = mutableListOf(),
    var message: String? = null,
)

@XmlAccessorType(XmlAccessType.FIELD)
class UniqueRuleDto(
    var message: String? = null,
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(value: JsonNode) : this(
        message = when {
            value.isBoolean && value.booleanValue() -> null
            value.isObject -> requireNotNull(
                value.get("message")?.takeIf { it.isString }
            ) {
                "A unique rule object must contain a message."
            }.asString()

            else -> throw IllegalArgumentException("Expected true or a unique rule object.")
        }
    )

    @JsonValue
    fun toJson(): Any = message?.let { mapOf("message" to it) } ?: true
}


@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "min", "max"])
data class RangeRuleDto(
    var min: BigDecimal? = null,
    var max: BigDecimal? = null,
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "min", "max"])
data class DateRangeRuleDto(
    @XmlJavaTypeAdapter(OffsetDateTimeXmlAdapter::class)
    var min: OffsetDateTime? = null,
    @XmlJavaTypeAdapter(OffsetDateTimeXmlAdapter::class)
    var max: OffsetDateTime? = null,
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "contentTypeIds"])
data class LinkContentTypeRuleDto(
    @JsonProperty("contentTypes")
    @XmlElement(name = "contentType")
    var contentTypeIds: MutableList<String> = mutableListOf(),
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "min", "max"])
data class AssetFileSizeRuleDto(
    var min: BigInteger? = null,
    var max: BigInteger? = null,
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "width", "height"])
data class AssetImageDimensionsRuleDto(
    var width: ImageDimensionBoundsDto? = null,
    var height: ImageDimensionBoundsDto? = null,
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["min", "max"])
data class ImageDimensionBoundsDto(
    var min: Long? = null,
    var max: Long? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "mimetypes"])
data class LinkMimetypeGroupRuleDto(
    @XmlElement(name = "mimetype")
    var mimetypes: MutableSet<Mimetype> = mutableSetOf(),
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "marks"])
data class EnabledMarksRuleDto(
    @XmlElement(name = "mark")
    var marks: MutableSet<Mark> = mutableSetOf(),
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "nodeTypes"])
data class EnabledNodeTypesRuleDto(
    @XmlElement(name = "nodeType")
    var nodeTypes: MutableSet<NodeType> = mutableSetOf(),
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["embeddedEntryBlock", "embeddedEntryInline", "entryHyperlink", "embeddedAssetBlock", "assetHyperlink"])
data class RichTextNodesRuleDto(
    @JsonProperty("embedded-entry-block")
    @XmlElement(name = "embedded-entry-block")
    var embeddedEntryBlock: RichTextEntryNodeRestrictionDto? = null,
    @JsonProperty("embedded-entry-inline")
    @XmlElement(name = "embedded-entry-inline")
    var embeddedEntryInline: RichTextEntryNodeRestrictionDto? = null,
    @JsonProperty("entry-hyperlink")
    @XmlElement(name = "entry-hyperlink")
    var entryHyperlink: RichTextEntryNodeRestrictionDto? = null,
    @JsonProperty("embedded-asset-block")
    @XmlElement(name = "embedded-asset-block")
    var embeddedAssetBlock: RichTextAssetNodeRestrictionDto? = null,
    @JsonProperty("asset-hyperlink")
    @XmlElement(name = "asset-hyperlink")
    var assetHyperlink: RichTextAssetNodeRestrictionDto? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["size", "linkContentType"])
data class RichTextEntryNodeRestrictionDto(
    var size: SizeRuleDto? = null,
    var linkContentType: LinkContentTypeRuleDto? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["size"])
data class RichTextAssetNodeRestrictionDto(
    var size: SizeRuleDto? = null,
)