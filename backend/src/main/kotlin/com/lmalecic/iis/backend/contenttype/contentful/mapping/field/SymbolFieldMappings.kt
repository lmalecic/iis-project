package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulSymbolFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues.toStringDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toSymbolValidationsDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto

fun ContentfulSymbolFieldDto.toDto() = SymbolFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValue?.toStringDefaultValuesDto(),
    validations = this.validations.toSymbolValidationsDto(),
)