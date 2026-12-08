package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.IntegerValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.IntegerValidations

fun IntegerValidations.toDto() = IntegerValidationsDto(
    unique = this.unique?.toDto(),
    range = this.range?.toDto(),
    allowedValues = this.allowedValues?.toDto()
)

fun IntegerValidationsDto.toEntity(): IntegerValidations {
    TODO("Not yet implemented")
}
