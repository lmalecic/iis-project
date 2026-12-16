package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.dto.contenttype.field.AssetFieldDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.AssetValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.applyFieldProperties
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity

fun AssetField.toDto() = AssetFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations?.toDto()
)

fun AssetFieldDto.toEntity(contentType: ContentType) = AssetField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    validations = this@toEntity.validations?.toEntity(this)
}

fun AssetField.applyDto(dto: AssetFieldDto) = applyFieldUpdate(dto).apply {
    this.validations = dto.validations?.let {
        (this.validations ?: AssetValidations()).applyDto(it, this)
    }
}