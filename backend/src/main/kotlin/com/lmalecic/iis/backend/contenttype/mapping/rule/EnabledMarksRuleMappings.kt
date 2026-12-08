package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.EnabledMarksRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.EnabledMarksRule

fun EnabledMarksRule.toDto() = EnabledMarksRuleDto(
    marks = this.marks.toMutableSet(),
    message = this.message
)

fun EnabledMarksRuleDto.toEntity(): EnabledMarksRule {
    TODO("Not yet implemented")
}
