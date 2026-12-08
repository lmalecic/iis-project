package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.UniqueRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.UniqueRule

fun UniqueRule.toDto() = UniqueRuleDto(
    message = this.message,
)

fun UniqueRuleDto.toEntity(): UniqueRule {
    TODO("Not yet implemented")
}