package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.LinkContentTypeRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.LinkContentTypeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodeLinkContentTypeRule

fun LinkContentTypeRule.toDto() = LinkContentTypeRuleDto(
    contentTypeIds = this.contentTypeIds.toMutableSet(),
    message = this.message
)

fun LinkContentTypeRuleDto.toEntity(): LinkContentTypeRule {
    TODO("Not yet implemented")
}

fun RichTextNodeLinkContentTypeRule.toDto() = LinkContentTypeRuleDto(
    contentTypeIds = this.contentTypeIds.toMutableSet(),
    message = this.message
)

fun LinkContentTypeRuleDto.toRichTextEntity(): RichTextNodeLinkContentTypeRule {
    TODO("Not yet implemented")
}
