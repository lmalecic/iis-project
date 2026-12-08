package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.DateFieldDto
import com.lmalecic.iis.backend.contenttype.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.DateField

fun DateField.toDto() = DateFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = this.validations?.toDto()
)

fun DateFieldDto.toEntity(contentType: ContentType, order: Int): DateField {
    TODO("Not yet implemented")
}