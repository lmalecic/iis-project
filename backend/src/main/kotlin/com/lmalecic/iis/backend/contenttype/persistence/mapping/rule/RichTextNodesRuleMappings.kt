package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.backend.contenttype.exception.requireValidContentTypeNotNull
import com.lmalecic.iis.dto.contenttype.rule.RichTextAssetNodeRestrictionDto
import com.lmalecic.iis.dto.contenttype.rule.RichTextEntryNodeRestrictionDto
import com.lmalecic.iis.dto.contenttype.rule.RichTextNodesRuleDto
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

fun RichTextNodesRule.applyDto(dto: RichTextNodesRuleDto) = apply {
    this.restrictions = (this.restrictions ?: RichTextNodeRestrictions()).applyDto(dto)
}

fun RichTextNodeRestrictions.applyDto(dto: RichTextNodesRuleDto) = apply {
    this.embeddedEntryBlock = dto.embeddedEntryBlock?.let {
        this.embeddedEntryBlock?.applyDto(it) ?: it.toEntity()
    }

    this.embeddedEntryInline = dto.embeddedEntryInline?.let {
        this.embeddedEntryInline?.applyDto(it) ?: it.toEntity()
    }

    this.entryHyperlink = dto.entryHyperlink?.let {
        this.entryHyperlink?.applyDto(it) ?: it.toEntity()
    }

    this.embeddedAssetBlock = dto.embeddedAssetBlock?.let {
        this.embeddedAssetBlock?.applyDto(it) ?: it.toEntity()
    }

    this.assetHyperlink = dto.assetHyperlink?.let {
        this.assetHyperlink?.applyDto(it) ?: it.toEntity()
    }
}

fun RichTextEntryNodeRestriction.toDto() = RichTextEntryNodeRestrictionDto(
    size = this.size?.toDto(),
    linkContentType = this.linkContentType?.toDto(),
)

fun RichTextEntryNodeRestrictionDto.toEntity() = RichTextEntryNodeRestriction(
    size = this.size?.toRichTextEntity(),
).apply {
    linkContentType = this@toEntity.linkContentType?.toRichTextEntity(this)
}

fun RichTextEntryNodeRestriction.applyDto(dto: RichTextEntryNodeRestrictionDto) = apply {
    this.size = dto.size?.toRichTextEntity()

    this.linkContentType = dto.linkContentType?.let {
        this.linkContentType?.applyDto(it) ?: it.toRichTextEntity(this)
    }
}

fun RichTextAssetNodeRestriction.toDto() = RichTextAssetNodeRestrictionDto(
    size = this.size.toDto(),
)

fun RichTextAssetNodeRestrictionDto.toEntity() = RichTextAssetNodeRestriction(
    size = requireValidContentTypeNotNull(this.size) { "An asset node restriction requires a size rule." }
        .toRichTextEntity(),
)

fun RichTextAssetNodeRestriction.applyDto(dto: RichTextAssetNodeRestrictionDto) = apply {
    this.size = requireValidContentTypeNotNull(dto.size) { "An asset node restriction requires a size rule." }
        .toRichTextEntity()
}