package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.RichTextAssetNodeRestrictionDto
import com.lmalecic.iis.backend.contenttype.dto.rule.RichTextEntryNodeRestrictionDto
import com.lmalecic.iis.backend.contenttype.dto.rule.RichTextNodesRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextAssetNodeRestriction
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextEntryNodeRestriction
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodesRule

fun RichTextNodesRule.toDto() = RichTextNodesRuleDto(
    embeddedEntryBlock = this.restrictions?.embeddedEntryBlock?.toDto(),
    embeddedEntryInline = this.restrictions?.embeddedEntryInline?.toDto(),
    entryHyperlink = this.restrictions?.entryHyperlink?.toDto(),
    embeddedAssetBlock = this.restrictions?.embeddedAssetBlock?.toDto(),
    assetHyperlink = this.restrictions?.assetHyperlink?.toDto(),
)

fun RichTextNodesRuleDto.toEntity(): RichTextNodesRule {
    TODO("Not yet implemented")
}

fun RichTextEntryNodeRestriction.toDto() = RichTextEntryNodeRestrictionDto(
    size = this.size?.toDto(),
    linkContentType = this.linkContentType?.toDto(),
)

fun RichTextEntryNodeRestrictionDto.toEntity(): RichTextEntryNodeRestriction {
    TODO("Not yet implemented")
}

fun RichTextAssetNodeRestriction.toDto() = RichTextAssetNodeRestrictionDto(
    size = this.size.toDto(),
)