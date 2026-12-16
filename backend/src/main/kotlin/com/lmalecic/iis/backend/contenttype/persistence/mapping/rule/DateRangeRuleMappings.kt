package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.DateRangeRuleDto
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

fun DateRangeRule.applyDto(dto: DateRangeRuleDto) = apply {
    this.min = dto.min
    this.max = dto.max
    this.message = dto.message
}