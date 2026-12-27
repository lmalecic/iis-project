package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulTextFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues.toStringDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toTextValidationsDto
import com.lmalecic.iis.dto.contenttype.field.TextFieldDto

fun ContentfulTextFieldDto.toDto() = TextFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValue?.toStringDefaultValuesDto(),
    validations = this.validations.toTextValidationsDto(),
)