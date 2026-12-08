package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.SymbolValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.SymbolValidations

fun SymbolValidations.toDto() = SymbolValidationsDto(
    size = this.size?.toDto(),
    allowedValues = this.allowedValues?.toDto(),
    unique = this.unique?.toDto(),
    regex = this.regex?.toDto(),
    prohibitRegex = this.prohibitRegex?.toDto(),
)

fun SymbolValidationsDto.toEntity(): SymbolValidations {
    TODO("Not yet implemented")
}