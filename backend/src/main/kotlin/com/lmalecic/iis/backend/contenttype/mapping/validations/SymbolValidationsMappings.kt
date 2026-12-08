package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.SymbolValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.mapping.rule.toSymbolEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.SymbolValidations

fun SymbolValidations.toDto() = SymbolValidationsDto(
    size = this.size?.toDto(),
    allowedValues = this.allowedValues?.toDto(),
    unique = this.unique?.toDto(),
    regex = this.regex?.toDto(),
    prohibitRegex = this.prohibitRegex?.toDto(),
)

fun SymbolValidationsDto.toEntity(field: SymbolField) = SymbolValidations(
    size = this.size?.toEntity(field),
    allowedValues = this.allowedValues?.toSymbolEntity(field),
    unique = this.unique?.toEntity(field),
    regex = this.regex?.toEntity(field),
)