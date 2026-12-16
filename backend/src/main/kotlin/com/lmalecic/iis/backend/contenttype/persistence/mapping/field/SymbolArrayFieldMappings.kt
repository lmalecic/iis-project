package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ArrayValidations
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.SymbolArrayItemValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.applyDto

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

fun SymbolArrayFieldDto.toEntity(contentType: ContentType) = SymbolArrayField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    validations = this@toEntity.validations?.toEntity(this)
    itemValidations = this@toEntity.itemValidations?.toEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValuesByLocale.putAll(it.toEntity(this))
    }
}

fun SymbolArrayField.applyDto(dto: SymbolArrayFieldDto) = applyFieldUpdate(dto).apply {
    this.validations = dto.validations?.let {
        (this.validations ?: ArrayValidations()).applyDto(it, this)
    }

    this.itemValidations = dto.itemValidations?.let {
        (this.itemValidations ?: SymbolArrayItemValidations()).applyDto(it, this)
    }

    this.defaultValuesByLocale.applyDto(dto.defaultValues, this)
}