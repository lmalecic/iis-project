package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulSymbolArrayFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues.toStringArrayDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toArrayValidationsDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toSymbolArrayItemValidationsDto
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto

fun ContentfulSymbolArrayFieldDto.toDto() = SymbolArrayFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    defaultValues = this.defaultValue?.toStringArrayDefaultValuesDto(),
    validations = this.validations.toArrayValidationsDto(),
    itemValidations = this.items.validations.toSymbolArrayItemValidationsDto(),
)