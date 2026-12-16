package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.ObjectValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.ObjectField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ObjectValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

fun ObjectValidations.toDto() = ObjectValidationsDto(
    size = this.size?.toDto()
)

fun ObjectValidationsDto.toEntity(field: ObjectField) = ObjectValidations(
    size = this.size?.toEntity(field)
)

fun ObjectValidations.applyDto(dto: ObjectValidationsDto, field: ObjectField) = apply {
    this.size = dto.size?.let {
        this.size?.applyDto(it) ?: it.toEntity(field)
    }
}