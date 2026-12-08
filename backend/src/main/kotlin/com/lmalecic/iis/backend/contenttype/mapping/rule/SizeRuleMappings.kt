package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.SizeRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ArraySizeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodeSize
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.SizeRule

fun SizeRule.toDto() = SizeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun SizeRuleDto.toEntity(): SizeRule {
    TODO("Not yet implemented")
}

fun ArraySizeRule.toDto() = SizeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun SizeRuleDto.toArrayEntity(): ArraySizeRule {
    TODO("Not yet implemented")
}

fun RichTextNodeSize.toDto() = SizeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun SizeRuleDto.toRichTextEntity(): RichTextNodeSize {
    TODO("Not yet implemented")
}