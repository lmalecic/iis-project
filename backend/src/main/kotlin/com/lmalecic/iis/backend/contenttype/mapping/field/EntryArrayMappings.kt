package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.EntryArrayFieldDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.EntryArrayField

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