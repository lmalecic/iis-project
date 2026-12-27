package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulEntryFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toEntryValidationsDto
import com.lmalecic.iis.dto.contenttype.field.EntryFieldDto

fun ContentfulEntryFieldDto.toDto() = EntryFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations.toEntryValidationsDto(),
)