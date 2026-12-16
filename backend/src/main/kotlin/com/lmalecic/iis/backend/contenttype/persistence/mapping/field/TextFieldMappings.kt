package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.TextField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toProhibitEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toTextEntity
import com.lmalecic.iis.dto.contenttype.field.TextFieldDto
import com.lmalecic.iis.dto.contenttype.validations.TextValidationsDto

fun TextField.toDto() = TextFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = TextValidationsDto(
        size = this.sizeRule?.toDto(),
        allowedValues = this.allowedValuesRule?.toDto(),
        regex = this.regexRule?.toDto(),
        prohibitRegexRule = this.prohibitRegexRule?.toDto(),
    ).takeIf {
        it.size != null ||
            it.allowedValues != null ||
            it.regex != null ||
            it.prohibitRegexRule != null
    }
)

fun TextFieldDto.toEntity(contentType: ContentType) = TextField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    sizeRule = this@toEntity.validations?.size?.toEntity(this)
    allowedValuesRule = this@toEntity.validations?.allowedValues?.toTextEntity(this)
    regexRule = this@toEntity.validations?.regex?.toEntity(this)
    prohibitRegexRule = this@toEntity.validations?.prohibitRegexRule?.toProhibitEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValueByLocale = it.toEntity()
    }
}

fun TextField.applyDto(dto: TextFieldDto) = applyFieldUpdate(dto).apply {
    this.sizeRule = dto.validations?.size?.let {
        this.sizeRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.allowedValuesRule = dto.validations?.allowedValues?.let {
        this.allowedValuesRule?.applyDto(it) ?: it.toTextEntity(this)
    }

    this.regexRule = dto.validations?.regex?.let {
        this.regexRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.prohibitRegexRule = dto.validations?.prohibitRegexRule?.let {
        this.prohibitRegexRule?.applyDto(it) ?: it.toProhibitEntity(this)
    }

    this.defaultValueByLocale.applyDto(
        dto.defaultValues?.toEntity().orEmpty()
    )
}
