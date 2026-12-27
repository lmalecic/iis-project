package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulIntegerFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues.toIntegerDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toIntegerValidationsDto
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto

fun ContentfulIntegerFieldDto.toDto() = IntegerFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValue?.toIntegerDefaultValuesDto(),
    validations = this.validations.toIntegerValidationsDto(),
)