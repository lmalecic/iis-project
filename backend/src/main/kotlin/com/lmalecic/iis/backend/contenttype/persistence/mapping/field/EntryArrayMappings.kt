package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.EntryArrayField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toArrayEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.dto.contenttype.field.EntryArrayFieldDto
import com.lmalecic.iis.dto.contenttype.validations.ArrayValidationsDto
import com.lmalecic.iis.dto.contenttype.validations.EntryValidationsDto

fun EntryArrayField.toDto() = EntryArrayFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = ArrayValidationsDto(
        size = this.arraySizeRule?.toDto(),
    ).takeIf {
        it.size != null
    },
    itemValidations = EntryValidationsDto(
        linkContentType = this.itemLinkContentTypeRule?.toDto(),
    ).takeIf {
        it.linkContentType != null
    },
)

fun EntryArrayFieldDto.toEntity(contentType: ContentType) = EntryArrayField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    arraySizeRule = this@toEntity.validations?.size?.toArrayEntity(this)
    itemLinkContentTypeRule = this@toEntity.itemValidations?.linkContentType?.toEntity(this)
}

fun EntryArrayField.applyDto(dto: EntryArrayFieldDto) = applyFieldUpdate(dto).apply {
    this.arraySizeRule = dto.validations?.size?.let {
        this.arraySizeRule?.applyDto(it) ?: it.toArrayEntity(this)
    }

    this.itemLinkContentTypeRule = dto.itemValidations?.linkContentType?.let {
        this.itemLinkContentTypeRule?.applyDto(it) ?: it.toEntity(this)
    }
}
