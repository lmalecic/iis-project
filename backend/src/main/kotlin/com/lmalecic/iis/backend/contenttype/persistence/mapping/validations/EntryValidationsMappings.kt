package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.EntryValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.EntryValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

fun EntryValidations.toDto() = EntryValidationsDto(
    linkContentType = this.linkContentType?.toDto()
)

fun EntryValidationsDto.toEntity(field: Field) = EntryValidations(
    linkContentType = this.linkContentType?.toEntity(field)
)

fun EntryValidations.applyDto(dto: EntryValidationsDto, field: Field) = apply {
    this.linkContentType = dto.linkContentType?.let {
        this.linkContentType?.applyDto(it) ?: it.toEntity(field)
    }
}