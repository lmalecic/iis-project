package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.DateField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.dto.contenttype.field.DateFieldDto
import com.lmalecic.iis.dto.contenttype.validations.DateValidationsDto

fun DateField.toDto() = DateFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = DateValidationsDto(
        dateRange = this.dateRangeRule?.toDto(),
    ).takeIf {
        it.dateRange != null
    }
)

fun DateFieldDto.toEntity(contentType: ContentType) = DateField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    dateRangeRule = this@toEntity.validations?.dateRange?.toEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValueByLocale = it.toEntity()
    }
}

fun DateField.applyDto(dto: DateFieldDto) = applyFieldUpdate(dto).apply {
    this.dateRangeRule = dto.validations?.dateRange?.let {
        this.dateRangeRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.defaultValueByLocale.applyDto(
        dto.defaultValues?.toEntity().orEmpty()
    )
}
