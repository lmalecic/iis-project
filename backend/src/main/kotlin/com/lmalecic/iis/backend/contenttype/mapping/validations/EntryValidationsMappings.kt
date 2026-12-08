package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.EntryValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.EntryValidations

fun EntryValidations.toDto() = EntryValidationsDto(
    linkContentType = this.linkContentType?.toDto()
)

fun EntryValidationsDto.toEntity(): EntryValidations {
    TODO("Not yet implemented")
}
