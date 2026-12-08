package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.AssetFileSizeRuleDto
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
