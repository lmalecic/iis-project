package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.AssetImageDimensionsRuleDto
import com.lmalecic.iis.dto.contenttype.rule.ImageDimensionBoundsDto

fun ContentfulValidationDto.AssetImageDimensionsRule.toDto() = AssetImageDimensionsRuleDto(
    width = this.assetImageDimensions.width?.toDto(),
    height = this.assetImageDimensions.height?.toDto(),
    message = this.message,
)

private fun ContentfulValidationDto.Bounds<UInt>.toDto() = ImageDimensionBoundsDto(
    min = this.min?.toLong(),
    max = this.max?.toLong(),
)