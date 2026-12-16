package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.EnabledNodeTypesRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.RichTextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.EnabledNodeTypesRule

fun EnabledNodeTypesRule.toDto() = EnabledNodeTypesRuleDto(
    nodeTypes = this.nodeTypes.toMutableSet(),
    message = this.message
)

fun EnabledNodeTypesRuleDto.toEntity(field: RichTextField) = EnabledNodeTypesRule(
    field = field,
    nodeTypes = this.nodeTypes.toMutableSet(),
    message = this.message
)

fun EnabledNodeTypesRule.applyDto(dto: EnabledNodeTypesRuleDto) = apply {
    this.nodeTypes.retainAll(dto.nodeTypes)
    this.nodeTypes.addAll(dto.nodeTypes)
    this.message = dto.message
}