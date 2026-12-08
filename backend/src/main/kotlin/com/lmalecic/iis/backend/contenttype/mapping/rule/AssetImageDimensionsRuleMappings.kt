package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.AssetImageDimensionsRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.ImageDimensionBoundsDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetImageDimensionsRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ImageDimensionBounds

fun AssetImageDimensionsRule.toDto() = AssetImageDimensionsRuleDto(
    width = this.width?.toDto(),
    height = this.height?.toDto(),
    message = this.message,
)

fun AssetImageDimensionsRuleDto.toEntity(): AssetImageDimensionsRule {
    TODO("Not yet implemented")
}

fun ImageDimensionBounds.toDto() = ImageDimensionBoundsDto(
    min = this.min,
    max = this.max,
)

fun ImageDimensionBoundsDto.toEntity(): ImageDimensionBounds {
    TODO("Not yet implemented")
}
