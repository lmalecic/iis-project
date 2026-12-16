package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.IntegerField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto
import com.lmalecic.iis.dto.contenttype.validations.IntegerValidationsDto

fun IntegerField.toDto() = IntegerFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = IntegerValidationsDto(
        unique = this.uniqueRule?.toDto(),
        range = this.rangeRule?.toDto(),
        allowedValues = this.allowedValuesRule?.toDto(),
    ).takeIf {
        it.unique != null ||
            it.range != null ||
            it.allowedValues != null
    }
)

fun IntegerFieldDto.toEntity(contentType: ContentType) = IntegerField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    uniqueRule = this@toEntity.validations?.unique?.toEntity(this)
    rangeRule = this@toEntity.validations?.range?.toEntity(this)
    allowedValuesRule = this@toEntity.validations?.allowedValues?.toEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValueByLocale = it.toEntity()
    }
}

fun IntegerField.applyDto(dto: IntegerFieldDto) = applyFieldUpdate(dto).apply {
    this.uniqueRule = dto.validations?.unique?.let {
        this.uniqueRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.rangeRule = dto.validations?.range?.let {
        this.rangeRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.allowedValuesRule = dto.validations?.allowedValues?.let {
        this.allowedValuesRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.defaultValueByLocale.applyDto(
        dto.defaultValues?.toEntity().orEmpty()
    )
}
