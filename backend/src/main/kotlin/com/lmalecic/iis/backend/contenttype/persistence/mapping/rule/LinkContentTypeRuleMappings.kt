package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.LinkContentTypeRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.LinkContentTypeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextEntryNodeRestriction
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodeLinkContentTypeRule

fun LinkContentTypeRule.toDto() = LinkContentTypeRuleDto(
    contentTypeIds = this.contentTypeIds.toMutableSet(),
    message = this.message
)

fun LinkContentTypeRuleDto.toEntity(field: Field) = LinkContentTypeRule(
    field = field,
    contentTypeIds = this.contentTypeIds.toMutableSet(),
    message = this.message
)

fun LinkContentTypeRule.applyDto(dto: LinkContentTypeRuleDto) = apply {
    this.contentTypeIds.retainAll(dto.contentTypeIds)
    this.contentTypeIds.addAll(dto.contentTypeIds)
    this.message = dto.message
}

fun RichTextNodeLinkContentTypeRule.toDto() = LinkContentTypeRuleDto(
    contentTypeIds = this.contentTypeIds.toMutableSet(),
    message = this.message
)

fun LinkContentTypeRuleDto.toRichTextEntity(node: RichTextEntryNodeRestriction) = RichTextNodeLinkContentTypeRule(
    node = node,
    contentTypeIds = this.contentTypeIds.toMutableSet(),
    message = this.message,
)

fun RichTextNodeLinkContentTypeRule.applyDto(dto: LinkContentTypeRuleDto) = apply {
    this.contentTypeIds.retainAll(dto.contentTypeIds)
    this.contentTypeIds.addAll(dto.contentTypeIds)
    this.message = dto.message
}