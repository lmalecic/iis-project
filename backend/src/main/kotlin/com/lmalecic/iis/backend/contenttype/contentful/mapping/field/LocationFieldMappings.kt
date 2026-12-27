package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulLocationFieldDto
import com.lmalecic.iis.dto.contenttype.field.LocationFieldDto

fun ContentfulLocationFieldDto.toDto() = LocationFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
)