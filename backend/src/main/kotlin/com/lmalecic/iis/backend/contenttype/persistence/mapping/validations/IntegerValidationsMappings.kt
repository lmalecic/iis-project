package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.IntegerValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.IntegerField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.IntegerValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

fun IntegerValidations.toDto() = IntegerValidationsDto(
    unique = this.unique?.toDto(),
    range = this.range?.toDto(),
    allowedValues = this.allowedValues?.toDto()
)

fun IntegerValidationsDto.toEntity(field: IntegerField) = IntegerValidations(
    unique = this.unique?.toEntity(field),
    range = this.range?.toEntity(field),
    allowedValues = this.allowedValues?.toEntity(field)
)

fun IntegerValidations.applyDto(dto: IntegerValidationsDto, field: IntegerField) = apply {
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