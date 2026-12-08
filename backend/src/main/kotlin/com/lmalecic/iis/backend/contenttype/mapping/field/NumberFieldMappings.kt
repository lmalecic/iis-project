package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.NumberFieldDto
import com.lmalecic.iis.backend.contenttype.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.NumberField

fun NumberField.toDto() = NumberFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = this.validations?.toDto()
)

fun NumberFieldDto.toEntity(contentType: ContentType) = NumberField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    validations = this@toEntity.validations?.toEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValueByLocale = it.toEntity()
    }
}