package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.dto.contenttype.field.DateFieldDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.DateField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.DateValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.applyFieldProperties
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity

fun DateField.toDto() = DateFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = this.validations?.toDto()
)

fun DateFieldDto.toEntity(contentType: ContentType) = DateField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    validations = this@toEntity.validations?.toEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValueByLocale = it.toEntity()
    }
}

fun DateField.applyDto(dto: DateFieldDto) = applyFieldUpdate(dto).apply {
    this.validations = dto.validations?.let {
        (this.validations ?: DateValidations()).applyDto(it, this)
    }

    this.defaultValueByLocale.applyDto(
        dto.defaultValues?.toEntity().orEmpty()
    )
}