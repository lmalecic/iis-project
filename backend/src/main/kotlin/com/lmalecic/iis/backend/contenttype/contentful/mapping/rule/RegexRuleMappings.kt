package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.RegexRuleDto

fun ContentfulValidationDto.RegexRule.toDto() = RegexRuleDto(
    pattern = this.regexp.pattern,
    flags = this.regexp.flags,
    message = this.message,
)

fun ContentfulValidationDto.ProhibitRegexRule.toDto() = RegexRuleDto(
    pattern = this.prohibitRegexp.pattern,
    flags = this.prohibitRegexp.flags,
    message = this.message,
)