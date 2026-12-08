package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.ObjectValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.ObjectField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ObjectValidations

fun ObjectValidations.toDto() = ObjectValidationsDto(
    size = this.size?.toDto()
)

fun ObjectValidationsDto.toEntity(field: ObjectField) = ObjectValidations(
    size = this.size?.toEntity(field)
)