package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.SymbolFieldDto
import com.lmalecic.iis.backend.contenttype.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolField

fun SymbolField.toDto() = SymbolFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = this.validations?.toDto()
)

fun SymbolFieldDto.toEntity(contentType: ContentType, order: Int): SymbolField {
    TODO("Not yet implemented")
}