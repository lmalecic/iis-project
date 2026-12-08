package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.DateValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.DateValidations

fun DateValidations.toDto() = DateValidationsDto(
    dateRange = dateRange?.toDto(),
)

fun DateValidationsDto.toEntity(): DateValidations {
    TODO("Not yet implemented")
}
