package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulObjectFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toObjectValidationsDto
import com.lmalecic.iis.dto.contenttype.field.ObjectFieldDto

fun ContentfulObjectFieldDto.toDto() = ObjectFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations.toObjectValidationsDto(),
)