package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulDecimalFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues.toNumberDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toNumberValidationsDto
import com.lmalecic.iis.dto.contenttype.field.NumberFieldDto

fun ContentfulDecimalFieldDto.toDto() = NumberFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValue?.toNumberDefaultValuesDto(),
    validations = this.validations.toNumberValidationsDto(),
)