package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulEntryArrayFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toArrayValidationsDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toEntryValidationsDto
import com.lmalecic.iis.dto.contenttype.field.EntryArrayFieldDto

fun ContentfulEntryArrayFieldDto.toDto() = EntryArrayFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations.toArrayValidationsDto(),
    itemValidations = this.items.validations.toEntryValidationsDto(),
)