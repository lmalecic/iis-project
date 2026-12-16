package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.EnabledMarksRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.RichTextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.EnabledMarksRule

fun EnabledMarksRule.toDto() = EnabledMarksRuleDto(
    marks = this.marks.toMutableSet(),
    message = this.message
)

fun EnabledMarksRuleDto.toEntity(field: RichTextField) = EnabledMarksRule(
    field = field,
    marks = this.marks.toMutableSet(),
    message = this.message
)

fun EnabledMarksRule.applyDto(dto: EnabledMarksRuleDto) = apply {
    this.marks.retainAll(dto.marks)
    this.marks.addAll(dto.marks)
    this.message = dto.message
}