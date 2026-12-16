package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.ObjectField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.dto.contenttype.field.ObjectFieldDto
import com.lmalecic.iis.dto.contenttype.validations.ObjectValidationsDto

fun ObjectField.toDto() = ObjectFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = ObjectValidationsDto(
        size = this.sizeRule?.toDto(),
    ).takeIf {
        it.size != null
    }
)

fun ObjectFieldDto.toEntity(contentType: ContentType) = ObjectField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    sizeRule = this@toEntity.validations?.size?.toEntity(this)
}

fun ObjectField.applyDto(dto: ObjectFieldDto) = applyFieldUpdate(dto).apply {
    this.sizeRule = dto.validations?.size?.let {
        this.sizeRule?.applyDto(it) ?: it.toEntity(this)
    }
}
