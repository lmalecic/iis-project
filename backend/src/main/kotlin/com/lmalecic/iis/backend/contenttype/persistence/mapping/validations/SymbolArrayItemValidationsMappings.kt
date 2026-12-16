package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.SymbolArrayItemValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toProhibitEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toSymbolEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.SymbolArrayItemValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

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

fun SymbolArrayItemValidations.applyDto(dto: SymbolArrayItemValidationsDto, field: SymbolArrayField) = apply {
    this.size = dto.size?.let {
        this.size?.applyDto(it) ?: it.toEntity(field)
    }

    this.allowedValues = dto.allowedValues?.let {
        this.allowedValues?.applyDto(it) ?: it.toSymbolEntity(field)
    }

    this.regex = dto.regex?.let {
        this.regex?.applyDto(it) ?: it.toEntity(field)
    }

    this.prohibitRegex = dto.prohibitRegex?.let {
        this.prohibitRegex?.applyDto(it) ?: it.toProhibitEntity(field)
    }
}