package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.AssetImageDimensionsRuleDto
import com.lmalecic.iis.dto.contenttype.rule.ImageDimensionBoundsDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetImageDimensionsRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ImageDimensionBounds

fun AssetImageDimensionsRule.toDto() = AssetImageDimensionsRuleDto(
    width = this.width?.toDto(),
    height = this.height?.toDto(),
    message = this.message,
)

fun AssetImageDimensionsRuleDto.toEntity(field: Field) = AssetImageDimensionsRule(
    field = field,
    width = this.width?.toEntity(),
    height = this.height?.toEntity(),
    message = this.message,
)

fun AssetImageDimensionsRule.applyDto(dto: AssetImageDimensionsRuleDto) = apply {
    this.width = dto.width?.toEntity()
    this.height = dto.height?.toEntity()
    this.message = dto.message
}

fun ImageDimensionBounds.toDto() = ImageDimensionBoundsDto(
    min = this.min,
    max = this.max,
)

fun ImageDimensionBoundsDto.toEntity() = ImageDimensionBounds(
    min = this.min,
    max = this.max,
)