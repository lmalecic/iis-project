package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.UniqueRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.UniqueRule

fun UniqueRule.toDto() = UniqueRuleDto(
    message = this.message,
)

fun UniqueRuleDto.toEntity(field: Field) = UniqueRule(
    field = field,
    message = this.message,
)

fun UniqueRule.applyDto(dto: UniqueRuleDto) = apply {
    this.message = dto.message
}