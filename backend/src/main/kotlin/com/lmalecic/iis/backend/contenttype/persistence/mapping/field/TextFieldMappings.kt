package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.dto.contenttype.field.TextFieldDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.TextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.TextValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.validations.applyDto

fun TextField.toDto() = TextFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = this.validations?.toDto()
)

fun TextFieldDto.toEntity(contentType: ContentType) = TextField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    validations = this@toEntity.validations?.toEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValueByLocale = it.toEntity()
    }
}

fun TextField.applyDto(dto: TextFieldDto) = applyFieldUpdate(dto).apply {
    this.validations = dto.validations?.let {
        (this.validations ?: TextValidations()).applyDto(it, this)
    }

    this.defaultValueByLocale.applyDto(
        dto.defaultValues?.toEntity().orEmpty()
    )
}