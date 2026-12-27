package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulDateFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues.toDateDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toDateValidationsDto
import com.lmalecic.iis.dto.contenttype.field.DateFieldDto

fun ContentfulDateFieldDto.toDto() = DateFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValue?.toDateDefaultValuesDto(),
    validations = this.validations.toDateValidationsDto(),
)