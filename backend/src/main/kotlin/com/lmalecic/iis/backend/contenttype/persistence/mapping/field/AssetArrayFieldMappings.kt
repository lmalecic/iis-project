package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.dto.contenttype.field.AssetArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ArrayValidations
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.AssetValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.applyFieldProperties
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity

fun AssetArrayField.toDto() = AssetArrayFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations?.toDto(),
    itemValidations = this.itemValidations?.toDto(),
)

fun AssetArrayFieldDto.toEntity(contentType: ContentType) = AssetArrayField(
    contentType = contentType,
    identifier = this.id,
    name = this.name
).applyFieldProperties(this).apply {
    validations = this@toEntity.validations?.toEntity(this)
    itemValidations = this@toEntity.itemValidations?.toEntity(this)
}

fun AssetArrayField.applyDto(dto: AssetArrayFieldDto) = applyFieldUpdate(dto).apply {
    this.validations = dto.validations?.let {
        (this.validations ?: ArrayValidations()).applyDto(it, this)
    }

    this.itemValidations = dto.itemValidations?.let {
        (this.itemValidations ?: AssetValidations()).applyDto(it, this)
    }
}