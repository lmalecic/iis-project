package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.SymbolArrayFieldDto
import com.lmalecic.iis.backend.contenttype.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField

fun SymbolArrayField.toDto() = SymbolArrayFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValuesByLocale.toDefaultValuesDto(),
    validations = this.validations?.toDto(),
    itemValidations = this.itemValidations?.toDto(),
)

fun SymbolArrayFieldDto.toEntity(contentType: ContentType, order: Int): SymbolArrayField {
    TODO("Not yet implemented")
}
