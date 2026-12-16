package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.dto.contenttype.field.EntryArrayFieldDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.EntryArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ArrayValidations
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.EntryValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.applyFieldProperties
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity

fun EntryArrayField.toDto() = EntryArrayFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations?.toDto(),
    itemValidations = this.itemValidations?.toDto(),
)

fun EntryArrayFieldDto.toEntity(contentType: ContentType) = EntryArrayField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    validations = this@toEntity.validations?.toEntity(this)
    itemValidations = this@toEntity.itemValidations?.toEntity(this)
}

fun EntryArrayField.applyDto(dto: EntryArrayFieldDto) = applyFieldUpdate(dto).apply {
    this.validations = dto.validations?.let {
        (this.validations ?: ArrayValidations()).applyDto(it, this)
    }

    this.itemValidations = dto.itemValidations?.let {
        (this.itemValidations ?: EntryValidations()).applyDto(it, this)
    }
}