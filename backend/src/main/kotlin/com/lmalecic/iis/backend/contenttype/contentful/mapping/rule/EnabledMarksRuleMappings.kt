package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.EnabledMarksRuleDto

fun ContentfulValidationDto.EnabledMarksRule.toDto() = EnabledMarksRuleDto(
    marks = this.enabledMarks.toMutableSet(),
    message = this.message
)