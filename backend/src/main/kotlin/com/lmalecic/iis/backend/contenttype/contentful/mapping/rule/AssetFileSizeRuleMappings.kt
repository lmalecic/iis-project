package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.AssetFileSizeRuleDto

fun ContentfulValidationDto.AssetFileSizeRule.toDto() = AssetFileSizeRuleDto(
    min = this.assetFileSize.min?.toBigInteger(),
    max = this.assetFileSize.max?.toBigInteger(),
    message = this.message,
)