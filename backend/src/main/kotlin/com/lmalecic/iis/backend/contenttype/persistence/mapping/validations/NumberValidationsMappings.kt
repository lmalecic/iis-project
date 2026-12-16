package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.NumberValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.NumberField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.NumberValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

fun NumberValidations.toDto() = NumberValidationsDto(
    unique = this.unique?.toDto(),
    range = this.range?.toDto(),
    allowedValues = this.allowedValues?.toDto()
)

fun NumberValidationsDto.toEntity(field: NumberField) = NumberValidations(
    unique = this.unique?.toEntity(field),
    range = this.range?.toEntity(field),
    allowedValues = this.allowedValues?.toEntity(field)
)

fun NumberValidations.applyDto(dto: NumberValidationsDto, field: NumberField) = apply {
    this.unique = dto.unique?.let {
        this.unique?.applyDto(it) ?: it.toEntity(field)
    }

    this.range = dto.range?.let {
        this.range?.applyDto(it) ?: it.toEntity(field)
    }

    this.allowedValues = dto.allowedValues?.let {
        this.allowedValues?.applyDto(it) ?: it.toEntity(field)
    }
}