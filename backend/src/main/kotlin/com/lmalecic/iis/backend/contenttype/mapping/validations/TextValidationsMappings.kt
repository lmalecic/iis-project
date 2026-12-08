package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.TextValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.mapping.rule.toProhibitEntity
import com.lmalecic.iis.backend.contenttype.mapping.rule.toTextEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.TextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.TextValidations

fun TextValidations.toDto() = TextValidationsDto(
    size = this.size?.toDto(),
    allowedValues = this.allowedValues?.toDto(),
    regex = this.regex?.toDto(),
    prohibitRegexRule = this.prohibitRegex?.toDto(),
)

fun TextValidationsDto.toEntity(field: TextField) = TextValidations(
    size = this.size?.toEntity(field),
    allowedValues = this.allowedValues?.toTextEntity(field),
    regex = this.regex?.toEntity(field),
    prohibitRegex = this.prohibitRegexRule?.toProhibitEntity(field),
)
