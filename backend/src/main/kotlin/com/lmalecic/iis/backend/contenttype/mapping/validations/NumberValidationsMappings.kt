package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.NumberValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.NumberValidations

fun NumberValidations.toDto() = NumberValidationsDto(
    unique = this.unique?.toDto(),
    range = this.range?.toDto(),
    allowedValues = this.allowedValues?.toDto()
)

fun NumberValidationsDto.toEntity(): NumberValidations {
    TODO("Not yet implemented")
}
