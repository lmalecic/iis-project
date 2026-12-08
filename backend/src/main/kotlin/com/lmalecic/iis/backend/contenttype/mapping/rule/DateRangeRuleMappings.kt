package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.DateRangeRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.DateRangeRule

fun DateRangeRule.toDto() = DateRangeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun DateRangeRuleDto.toEntity(): DateRangeRule {
    TODO("Not yet implemented")
}
