package com.lmalecic.iis.backend.contenttype.dto.rule

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlType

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