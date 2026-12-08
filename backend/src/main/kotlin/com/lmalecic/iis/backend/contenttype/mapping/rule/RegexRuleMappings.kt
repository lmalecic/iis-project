package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.RegexRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ProhibitRegexRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RegexRule

fun RegexRule.toDto() = RegexRuleDto(
    pattern = this.pattern,
    flags = this.flags,
)

fun RegexRuleDto.toEntity(): RegexRule {
    TODO("Not yet implemented")
}

fun ProhibitRegexRule.toDto() = RegexRuleDto(
    pattern = this.pattern,
    flags = this.flags,
)

fun RegexRuleDto.toProhibitEntity(): ProhibitRegexRule {
    TODO("Not yet implemented")
}