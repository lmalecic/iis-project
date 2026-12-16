package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toProhibitEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toSymbolEntity
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import com.lmalecic.iis.dto.contenttype.validations.SymbolValidationsDto

fun SymbolField.toDto() = SymbolFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValueByLocale.toDefaultValuesDto(),
    validations = SymbolValidationsDto(
        size = this.sizeRule?.toDto(),
        allowedValues = this.allowedValuesRule?.toDto(),
        unique = this.uniqueRule?.toDto(),
        regex = this.regexRule?.toDto(),
        prohibitRegex = this.prohibitRegexRule?.toDto(),
    ).takeIf {
        it.size != null ||
            it.allowedValues != null ||
            it.unique != null ||
            it.regex != null ||
            it.prohibitRegex != null
    }
)

fun SymbolFieldDto.toEntity(contentType: ContentType) = SymbolField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    sizeRule = this@toEntity.validations?.size?.toEntity(this)
    allowedValuesRule = this@toEntity.validations?.allowedValues?.toSymbolEntity(this)
    uniqueRule = this@toEntity.validations?.unique?.toEntity(this)
    regexRule = this@toEntity.validations?.regex?.toEntity(this)
    prohibitRegexRule = this@toEntity.validations?.prohibitRegex?.toProhibitEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValueByLocale = it.toEntity()
    }
}

fun SymbolField.applyDto(dto: SymbolFieldDto) = applyFieldUpdate(dto).apply {
    this.sizeRule = dto.validations?.size?.let {
        this.sizeRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.allowedValuesRule = dto.validations?.allowedValues?.let {
        this.allowedValuesRule?.applyDto(it) ?: it.toSymbolEntity(this)
    }

    this.uniqueRule = dto.validations?.unique?.let {
        this.uniqueRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.regexRule = dto.validations?.regex?.let {
        this.regexRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.prohibitRegexRule = dto.validations?.prohibitRegex?.let {
        this.prohibitRegexRule?.applyDto(it) ?: it.toProhibitEntity(this)
    }

    this.defaultValueByLocale.applyDto(
        dto.defaultValues?.toEntity().orEmpty()
    )
}
