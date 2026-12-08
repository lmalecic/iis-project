package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.SymbolArrayItemValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.SymbolArrayItemValidations

fun SymbolArrayItemValidations.toDto() = SymbolArrayItemValidationsDto(
    size = this.size?.toDto(),
    allowedValues = this.allowedValues?.toDto(),
    regex = this.regex?.toDto(),
    prohibitRegex = this.prohibitRegex?.toDto(),
)

fun SymbolArrayItemValidationsDto.toEntity(): SymbolArrayItemValidations {
    TODO("Not yet implemented")
}