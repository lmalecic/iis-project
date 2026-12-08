package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.SymbolArrayItemValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.mapping.rule.toProhibitEntity
import com.lmalecic.iis.backend.contenttype.mapping.rule.toSymbolEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.SymbolArrayItemValidations

fun SymbolArrayItemValidations.toDto() = SymbolArrayItemValidationsDto(
    size = this.size?.toDto(),
    allowedValues = this.allowedValues?.toDto(),
    regex = this.regex?.toDto(),
    prohibitRegex = this.prohibitRegex?.toDto(),
)

fun SymbolArrayItemValidationsDto.toEntity(field: SymbolArrayField) = SymbolArrayItemValidations(
    size = this.size?.toEntity(field),
    allowedValues = this.allowedValues?.toSymbolEntity(field),
    regex = this.regex?.toEntity(field),
    prohibitRegex = this.prohibitRegex?.toProhibitEntity(field),
)