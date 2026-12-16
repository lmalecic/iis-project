package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.DateValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.DateField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.DateValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

fun DateValidations.toDto() = DateValidationsDto(
    dateRange = dateRange?.toDto(),
)

fun DateValidationsDto.toEntity(field: DateField) = DateValidations(
    dateRange = this.dateRange?.toEntity(field)
)

fun DateValidations.applyDto(dto: DateValidationsDto, field: DateField) = apply {
    this.dateRange = dto.dateRange?.let {
        this.dateRange?.applyDto(it) ?: it.toEntity(field)
    }
}