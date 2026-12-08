package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.AssetArrayFieldDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetArrayField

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

fun AssetArrayFieldDto.toEntity(contentType: ContentType, order: Int): AssetArrayField {
    TODO("Not yet implemented")
}