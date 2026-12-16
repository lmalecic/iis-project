package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.SymbolValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toSymbolEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.SymbolValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toProhibitEntity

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
    prohibitRegex = this.prohibitRegex?.toProhibitEntity(field)
)

fun SymbolValidations.applyDto(dto: SymbolValidationsDto, field: SymbolField) = apply {
    this.size = dto.size?.let {
        this.size?.applyDto(it) ?: it.toEntity(field)
    }

    this.allowedValues = dto.allowedValues?.let {
        this.allowedValues?.applyDto(it) ?: it.toSymbolEntity(field)
    }

    this.unique = dto.unique?.let {
        this.unique?.applyDto(it) ?: it.toEntity(field)
    }

    this.regex = dto.regex?.let {
        this.regex?.applyDto(it) ?: it.toEntity(field)
    }

    this.prohibitRegex = dto.prohibitRegex?.let {
        this.prohibitRegex?.applyDto(it) ?: it.toProhibitEntity(field)
    }
}