package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.field.EntryValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.EntryValidations

fun EntryValidations.toDto() = EntryValidationsDto(
    linkContentType = this.linkContentType?.toDto()
)

fun EntryValidationsDto.toEntity(): EntryValidations {
    TODO("Not yet implemented")
}
