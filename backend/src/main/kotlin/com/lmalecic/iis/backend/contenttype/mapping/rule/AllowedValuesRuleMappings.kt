package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.IntegerAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.NumberAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.StringAllowedValuesRuleDto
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

fun IntegerAllowedValuesRule.toDto() = IntegerAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun IntegerAllowedValuesRuleDto.toEntity(field: IntegerField) = IntegerAllowedValuesRule(
    field = field,
    values = this.values.toMutableSet(),
    message = this.message
)

fun NumberAllowedValuesRule.toDto() = NumberAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun NumberAllowedValuesRuleDto.toEntity(field: NumberField) = NumberAllowedValuesRule(
    field = field,
    values = this.values.toMutableSet(),
    message = this.message
)