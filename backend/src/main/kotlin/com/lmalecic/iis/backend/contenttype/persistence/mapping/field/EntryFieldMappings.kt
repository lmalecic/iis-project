package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.EntryField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.dto.contenttype.field.EntryFieldDto
import com.lmalecic.iis.dto.contenttype.validations.EntryValidationsDto

fun EntryField.toDto() = EntryFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = EntryValidationsDto(
        linkContentType = this.linkContentTypeRule?.toDto(),
    ).takeIf {
        it.linkContentType != null
    }
)

fun EntryFieldDto.toEntity(contentType: ContentType) = EntryField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    linkContentTypeRule = this@toEntity.validations?.linkContentType?.toEntity(this)
}

fun EntryField.applyDto(dto: EntryFieldDto) = applyFieldUpdate(dto).apply {
    this.linkContentTypeRule = dto.validations?.linkContentType?.let {
        this.linkContentTypeRule?.applyDto(it) ?: it.toEntity(this)
    }
}
