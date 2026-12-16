package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.SizeRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.ArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ArraySizeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodeSize
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.SizeRule

fun SizeRule.toDto() = SizeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun SizeRuleDto.toEntity(field: Field) = SizeRule(
    field = field,
    min = this.min,
    max = this.max,
    message = this.message,
)

fun SizeRule.applyDto(dto: SizeRuleDto) = apply {
    this.min = dto.min
    this.max = dto.max
    this.message = dto.message
}

fun ArraySizeRule.toDto() = SizeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun SizeRuleDto.toArrayEntity(arrayField: ArrayField) = ArraySizeRule(
    field = arrayField,
    min = this.min,
    max = this.max,
    message = this.message,
)

fun ArraySizeRule.applyDto(dto: SizeRuleDto) = apply {
    this.min = dto.min
    this.max = dto.max
    this.message = dto.message
}

fun RichTextNodeSize.toDto() = SizeRuleDto(
    min = this.min,
    max = this.max,
    message = this.message
)

fun SizeRuleDto.toRichTextEntity() = RichTextNodeSize(
    min = this.min,
    max = this.max,
    message = this.message
)