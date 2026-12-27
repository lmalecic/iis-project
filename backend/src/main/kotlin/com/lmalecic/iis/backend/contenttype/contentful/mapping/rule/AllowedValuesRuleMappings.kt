package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.IntegerAllowedValuesRuleDto
import com.lmalecic.iis.dto.contenttype.rule.NumberAllowedValuesRuleDto
import com.lmalecic.iis.dto.contenttype.rule.StringAllowedValuesRuleDto

fun ContentfulValidationDto.TextAllowedValuesRule.toDto() = StringAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message,
)

fun ContentfulValidationDto.IntegerAllowedValuesRule.toDto() = IntegerAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message,
)

fun ContentfulValidationDto.DecimalAllowedValuesRule.toDto() = NumberAllowedValuesRuleDto(
    values = this.values.toMutableSet(),
    message = this.message,
)