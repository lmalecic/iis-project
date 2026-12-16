package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.ArrayValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toArrayEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.ArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ArrayValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

fun ArrayValidations.toDto() = ArrayValidationsDto(
    size = this.size?.toDto()
)

fun ArrayValidationsDto.toEntity(field: ArrayField) = ArrayValidations(
    size = this.size?.toArrayEntity(field)
)

fun ArrayValidations.applyDto(dto: ArrayValidationsDto, field: ArrayField) = apply {
    this.size = dto.size?.let {
        this.size?.applyDto(it) ?: it.toArrayEntity(field)
    }
}