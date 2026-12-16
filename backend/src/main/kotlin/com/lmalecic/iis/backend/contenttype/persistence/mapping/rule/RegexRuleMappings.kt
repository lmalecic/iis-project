package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.RegexRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ProhibitRegexRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RegexRule

fun RegexRule.toDto() = RegexRuleDto(
    pattern = this.pattern,
    flags = this.flags,
    message = this.message,
)

fun RegexRuleDto.toEntity(field: Field) = RegexRule(
    field = field,
    pattern = this.pattern,
    flags = this.flags,
    message = this.message,
)

fun RegexRule.applyDto(dto: RegexRuleDto) = apply {
    this.pattern = dto.pattern
    this.flags = dto.flags
    this.message = dto.message
}

fun ProhibitRegexRule.toDto() = RegexRuleDto(
    pattern = this.pattern,
    flags = this.flags,
    message = this.message,
)

fun RegexRuleDto.toProhibitEntity(field: Field) = ProhibitRegexRule(
    field = field,
    pattern = this.pattern,
    flags = this.flags,
    message = this.message,
)

fun ProhibitRegexRule.applyDto(dto: RegexRuleDto) = apply {
    this.pattern = dto.pattern
    this.flags = dto.flags
    this.message = dto.message
}