package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.ArrayValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toArrayEntity
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.ArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ArrayValidations

fun ArrayValidations.toDto() = ArrayValidationsDto(
    size = this.size?.toDto()
)

fun ArrayValidationsDto.toEntity(field: ArrayField) = ArrayValidations(
    size = this.size?.toArrayEntity(field)
)
