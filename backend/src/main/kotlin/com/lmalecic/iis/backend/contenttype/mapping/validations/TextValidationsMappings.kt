package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.TextValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.TextValidations

fun TextValidations.toDto() = TextValidationsDto(
    size = this.size?.toDto(),
    allowedValues = this.allowedValues?.toDto(),
    regex = this.regex?.toDto(),
    prohibitRegexRule = this.prohibitRegex?.toDto(),
)

fun TextValidationsDto.toEntity(): TextValidations {
    TODO("Not yet implemented")
}
