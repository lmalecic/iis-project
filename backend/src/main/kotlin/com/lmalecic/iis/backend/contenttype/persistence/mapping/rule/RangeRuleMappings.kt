package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.RangeRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RangeRule

fun RangeRule.toDto() = RangeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun RangeRuleDto.toEntity(field: Field) = RangeRule(
    field = field,
    min = this.min,
    max = this.max,
    message = this.message
)

fun RangeRule.applyDto(dto: RangeRuleDto) = apply {
    this.min = dto.min
    this.max = dto.max
    this.message = dto.message
}