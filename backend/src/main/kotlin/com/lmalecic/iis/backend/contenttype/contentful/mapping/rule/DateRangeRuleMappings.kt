package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.toOffsetDateTime
import com.lmalecic.iis.dto.contenttype.rule.DateRangeRuleDto

fun ContentfulValidationDto.DateRangeRule.toDto() = DateRangeRuleDto(
    min = this.dateRange.min?.toOffsetDateTime(),
    max = this.dateRange.max?.toOffsetDateTime(),
    message = this.message,
)