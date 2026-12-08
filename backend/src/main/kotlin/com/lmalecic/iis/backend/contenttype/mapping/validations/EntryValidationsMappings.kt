package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.EntryValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.EntryValidations

fun EntryValidations.toDto() = EntryValidationsDto(
    linkContentType = this.linkContentType?.toDto()
)

fun EntryValidationsDto.toEntity(field: Field) = EntryValidations(
    linkContentType = this.linkContentType?.toEntity(field)
)