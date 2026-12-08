package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.LinkContentTypeRuleDto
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

fun RichTextNodeLinkContentTypeRule.toDto() = LinkContentTypeRuleDto(
    contentTypeIds = this.contentTypeIds.toMutableSet(),
    message = this.message
)

fun LinkContentTypeRuleDto.toRichTextEntity(node: RichTextEntryNodeRestriction) = RichTextNodeLinkContentTypeRule(
    node = node,
    contentTypeIds = this.contentTypeIds.toMutableSet(),
    message = this.message,
)
