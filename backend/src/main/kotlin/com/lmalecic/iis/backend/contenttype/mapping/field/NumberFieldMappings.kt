package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.NumberFieldDto
import com.lmalecic.iis.backend.contenttype.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.NumberField

fun NumberField.toDto() = NumberFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = this.validations?.toDto()
)

fun NumberFieldDto.toEntity(contentType: ContentType, order: Int): NumberField {
    TODO("Not yet implemented")
}
