package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.RegexRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ProhibitRegexRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RegexRule

fun RegexRule.toDto() = RegexRuleDto(
    pattern = this.pattern,
    flags = this.flags,
)

fun RegexRuleDto.toEntity(field: Field) = RegexRule(
    field = field,
    pattern = this.pattern,
    flags = this.flags,
    message = this.message,
)

fun ProhibitRegexRule.toDto() = RegexRuleDto(
    pattern = this.pattern,
    flags = this.flags,
)

fun RegexRuleDto.toProhibitEntity(field: Field) = ProhibitRegexRule(
    field = field,
    pattern = this.pattern,
    flags = this.flags,
    message = this.message,
)