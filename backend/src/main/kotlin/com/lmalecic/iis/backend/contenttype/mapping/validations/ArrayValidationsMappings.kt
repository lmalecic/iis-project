package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.ArrayValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ArrayValidations

fun ArrayValidations.toDto() = ArrayValidationsDto(
    size = this.size?.toDto()
)

fun ArrayValidations.toEntity(): ArrayValidations {
    TODO("Not yet implemented")
}
