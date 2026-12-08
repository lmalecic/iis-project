package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.RangeRuleDto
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
