package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.AssetImageDimensionsRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetImageDimensionsRule

fun AssetImageDimensionsRule.toDto() = AssetImageDimensionsRuleDto(
    width = this.width?.toDto(),
    height = this.height?.toDto(),
    message = this.message,
)

fun AssetImageDimensionsRuleDto.toEntity(): AssetImageDimensionsRule {
    TODO("Not yet implemented")
}
