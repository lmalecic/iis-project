package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.RichTextAssetNodeRestrictionDto
import com.lmalecic.iis.backend.contenttype.dto.rule.RichTextEntryNodeRestrictionDto
import com.lmalecic.iis.backend.contenttype.dto.rule.RichTextNodesRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.RichTextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextAssetNodeRestriction
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextEntryNodeRestriction
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodeRestrictions
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodesRule

fun RichTextNodesRule.toDto() = RichTextNodesRuleDto(
    embeddedEntryBlock = this.restrictions?.embeddedEntryBlock?.toDto(),
    embeddedEntryInline = this.restrictions?.embeddedEntryInline?.toDto(),
    entryHyperlink = this.restrictions?.entryHyperlink?.toDto(),
    embeddedAssetBlock = this.restrictions?.embeddedAssetBlock?.toDto(),
    assetHyperlink = this.restrictions?.assetHyperlink?.toDto(),
)

fun RichTextNodesRuleDto.toEntity(field: RichTextField) = RichTextNodesRule(
    field = field,
    restrictions = RichTextNodeRestrictions(
        embeddedEntryBlock = this.embeddedEntryBlock?.toEntity(),
        embeddedEntryInline = this.embeddedEntryInline?.toEntity(),
        entryHyperlink = this.entryHyperlink?.toEntity(),
        embeddedAssetBlock = this.embeddedAssetBlock?.toEntity(),
        assetHyperlink = this.assetHyperlink?.toEntity(),
    )
)

fun RichTextEntryNodeRestriction.toDto() = RichTextEntryNodeRestrictionDto(
    size = this.size?.toDto(),
    linkContentType = this.linkContentType?.toDto(),
)

fun RichTextEntryNodeRestrictionDto.toEntity() = RichTextEntryNodeRestriction(
    size = this.size?.toRichTextEntity(),
).apply {
    linkContentType = this@toEntity.linkContentType?.toRichTextEntity(this)
}

fun RichTextAssetNodeRestriction.toDto() = RichTextAssetNodeRestrictionDto(
    size = this.size.toDto(),
)

fun RichTextAssetNodeRestrictionDto.toEntity() = RichTextAssetNodeRestriction(
    size = requireNotNull(this.size?.toRichTextEntity()) { "An asset node restriction requires a size rule." },
)