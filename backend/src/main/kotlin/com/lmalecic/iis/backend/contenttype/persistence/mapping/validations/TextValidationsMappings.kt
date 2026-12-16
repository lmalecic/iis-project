package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.TextValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toProhibitEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toTextEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.TextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.TextValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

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

fun TextValidations.applyDto(dto: TextValidationsDto, field: TextField) = apply {
    this.size = dto.size?.let {
        this.size?.applyDto(it) ?: it.toEntity(field)
    }

    this.allowedValues = dto.allowedValues?.let {
        this.allowedValues?.applyDto(it) ?: it.toTextEntity(field)
    }

    this.regex = dto.regex?.let {
        this.regex?.applyDto(it) ?: it.toEntity(field)
    }

    this.prohibitRegex = dto.prohibitRegexRule?.let {
        this.prohibitRegex?.applyDto(it) ?: it.toProhibitEntity(field)
    }
}