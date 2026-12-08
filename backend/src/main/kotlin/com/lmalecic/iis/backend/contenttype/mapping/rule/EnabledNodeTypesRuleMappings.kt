package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.EnabledNodeTypesRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.EnabledNodeTypesRule

fun EnabledNodeTypesRule.toDto() = EnabledNodeTypesRuleDto(
    nodeTypes = this.nodeTypes.toMutableSet(),
    message = this.message
)

fun EnabledNodeTypesRuleDto.toEntity(): EnabledNodeTypesRule {
    TODO("Not yet implemented")
}
