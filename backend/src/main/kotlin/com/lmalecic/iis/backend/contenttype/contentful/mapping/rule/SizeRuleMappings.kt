package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.SizeRuleDto

fun ContentfulValidationDto.SizeRule.toDto() = SizeRuleDto(
    min = this.size.min,
    max = this.size.max,
    message = this.message,
)