package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.IntegerAllowedValuesRuleDto
import com.lmalecic.iis.dto.contenttype.rule.NumberAllowedValuesRuleDto
import com.lmalecic.iis.dto.contenttype.rule.StringAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.IntegerField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.NumberField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.TextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.IntegerAllowedValuesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.NumberAllowedValuesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.SymbolAllowedValuesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.TextAllowedValuesRule

fun SymbolAllowedValuesRule.toDto() = StringAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun SymbolAllowedValuesRule.applyDto(dto: StringAllowedValuesRuleDto) = apply {
    this.values.retainAll(dto.values)
    this.values.addAll(dto.values)
    this.message = dto.message
}

fun StringAllowedValuesRuleDto.toSymbolEntity(field: Field) = SymbolAllowedValuesRule(
    field = field,
    values = this.values.toMutableSet(),
    message = this.message
)

fun TextAllowedValuesRule.toDto() = StringAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun StringAllowedValuesRuleDto.toTextEntity(field: TextField) = TextAllowedValuesRule(
    field = field,
    values = this.values.toMutableSet(),
    message = this.message,
)

fun TextAllowedValuesRule.applyDto(dto: StringAllowedValuesRuleDto) = apply {
    this.values.retainAll(dto.values)
    this.values.addAll(dto.values)
    this.message = dto.message
}

fun IntegerAllowedValuesRule.toDto() = IntegerAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun IntegerAllowedValuesRuleDto.toEntity(field: IntegerField) = IntegerAllowedValuesRule(
    field = field,
    values = this.values.toMutableSet(),
    message = this.message
)

fun IntegerAllowedValuesRule.applyDto(dto: IntegerAllowedValuesRuleDto) = apply {
    this.values.retainAll(dto.values)
    this.values.addAll(dto.values)
    this.message = dto.message
}

fun NumberAllowedValuesRule.toDto() = NumberAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun NumberAllowedValuesRuleDto.toEntity(field: NumberField) = NumberAllowedValuesRule(
    field = field,
    values = this.values.toMutableSet(),
    message = this.message
)

fun NumberAllowedValuesRule.applyDto(dto: NumberAllowedValuesRuleDto) = apply {
    this.values.retainAll(dto.values)
    this.values.addAll(dto.values)
    this.message = dto.message
}