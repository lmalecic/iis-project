package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toArrayEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toProhibitEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toSymbolEntity
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.dto.contenttype.validations.ArrayValidationsDto
import com.lmalecic.iis.dto.contenttype.validations.SymbolArrayItemValidationsDto

fun SymbolArrayField.toDto() = SymbolArrayFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValuesByLocale.toDefaultValuesDto(),
    validations = ArrayValidationsDto(
        size = this.arraySizeRule?.toDto(),
    ).takeIf {
        it.size != null
    },
    itemValidations = SymbolArrayItemValidationsDto(
        size = this.itemSizeRule?.toDto(),
        allowedValues = this.itemAllowedValuesRule?.toDto(),
        regex = this.itemRegexRule?.toDto(),
        prohibitRegex = this.itemProhibitRegexRule?.toDto(),
    ).takeIf {
        it.size != null ||
            it.allowedValues != null ||
            it.regex != null ||
            it.prohibitRegex != null
    },
)

fun SymbolArrayFieldDto.toEntity(contentType: ContentType) = SymbolArrayField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    arraySizeRule = this@toEntity.validations?.size?.toArrayEntity(this)
    itemSizeRule = this@toEntity.itemValidations?.size?.toEntity(this)
    itemAllowedValuesRule = this@toEntity.itemValidations?.allowedValues?.toSymbolEntity(this)
    itemRegexRule = this@toEntity.itemValidations?.regex?.toEntity(this)
    itemProhibitRegexRule = this@toEntity.itemValidations?.prohibitRegex?.toProhibitEntity(this)

    this@toEntity.defaultValues?.let {
        defaultValuesByLocale.putAll(it.toEntity(this))
    }
}

fun SymbolArrayField.applyDto(dto: SymbolArrayFieldDto) = applyFieldUpdate(dto).apply {
    this.arraySizeRule = dto.validations?.size?.let {
        this.arraySizeRule?.applyDto(it) ?: it.toArrayEntity(this)
    }

    this.itemSizeRule = dto.itemValidations?.size?.let {
        this.itemSizeRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.itemAllowedValuesRule = dto.itemValidations?.allowedValues?.let {
        this.itemAllowedValuesRule?.applyDto(it) ?: it.toSymbolEntity(this)
    }

    this.itemRegexRule = dto.itemValidations?.regex?.let {
        this.itemRegexRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.itemProhibitRegexRule = dto.itemValidations?.prohibitRegex?.let {
        this.itemProhibitRegexRule?.applyDto(it) ?: it.toProhibitEntity(this)
    }

    this.defaultValuesByLocale.applyDto(dto.defaultValues, this)
}
