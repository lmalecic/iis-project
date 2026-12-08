package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.AssetArrayFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.FieldDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field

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