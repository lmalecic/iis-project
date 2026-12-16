package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.AssetFileSizeRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetFileSizeRule

fun AssetFileSizeRule.toDto() = AssetFileSizeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun AssetFileSizeRuleDto.toEntity(field: Field) = AssetFileSizeRule(
    field = field,
    min = this.min,
    max = this.max,
    message = this.message
)

fun AssetFileSizeRule.applyDto(dto: AssetFileSizeRuleDto) = apply {
    this.min = dto.min
    this.max = dto.max
    this.message = dto.message
}