package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.IntegerAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.NumberAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.StringAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.IntegerAllowedValuesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.NumberAllowedValuesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.SymbolAllowedValuesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.TextAllowedValuesRule

fun SymbolAllowedValuesRule.toDto() = StringAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun StringAllowedValuesRuleDto.toSymbolEntity() {
    TODO("Not yet implemented")
}

fun TextAllowedValuesRule.toDto() = StringAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun StringAllowedValuesRuleDto.toTextEntity() {
    TODO("Not yet implemented")
}

fun IntegerAllowedValuesRule.toDto() = IntegerAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun IntegerAllowedValuesRuleDto.toEntity() {
    TODO("Not yet implemented")
}

fun NumberAllowedValuesRule.toDto() = NumberAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message
)

fun NumberAllowedValuesRuleDto.toEntity() {
    TODO("Not yet implemented")
}