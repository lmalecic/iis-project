package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.AssetImageDimensionsRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.ImageDimensionBoundsDto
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

fun ImageDimensionBounds.toDto() = ImageDimensionBoundsDto(
    min = this.min,
    max = this.max,
)

fun ImageDimensionBoundsDto.toEntity() = ImageDimensionBounds(
    min = this.min,
    max = this.max,
)
