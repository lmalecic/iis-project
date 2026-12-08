package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.DateValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.DateField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.DateValidations

fun DateValidations.toDto() = DateValidationsDto(
    dateRange = dateRange?.toDto(),
)

fun DateValidationsDto.toEntity(field: DateField) = DateValidations(
    dateRange = this.dateRange?.toEntity(field)
)
