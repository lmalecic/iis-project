package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.dto.contenttype.field.EntryFieldDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.EntryField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.EntryValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.applyFieldProperties
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity

fun EntryField.toDto() = EntryFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations?.toDto()
)

fun EntryFieldDto.toEntity(contentType: ContentType) = EntryField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    validations = this@toEntity.validations?.toEntity(this)
}

fun EntryField.applyDto(dto: EntryFieldDto) = applyFieldUpdate(dto).apply {
    this.validations = dto.validations?.let {
        (this.validations ?: EntryValidations()).applyDto(it, this)
    }
}