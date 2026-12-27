package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.RangeRuleDto

fun ContentfulValidationDto.RangeRule.toDto() = RangeRuleDto(
    min = this.range.min,
    max = this.range.max,
    message = this.message,
)