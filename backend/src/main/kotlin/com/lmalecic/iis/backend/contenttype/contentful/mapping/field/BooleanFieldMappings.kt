package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulBooleanFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues.toBooleanDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.field.BooleanFieldDto

fun ContentfulBooleanFieldDto.toDto() = BooleanFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValue?.toBooleanDefaultValuesDto(),
)