package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.DateRangeRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.DateField
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.DateRangeRule

fun DateRangeRule.toDto() = DateRangeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun DateRangeRuleDto.toEntity(field: DateField) = DateRangeRule(
    field = field,
    min = this.min,
    max = this.max,
    message = this.message
)
