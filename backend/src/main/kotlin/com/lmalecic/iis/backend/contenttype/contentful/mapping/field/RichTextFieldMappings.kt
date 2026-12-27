package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulRichTextFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toRichTextValidationsDto
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto

fun ContentfulRichTextFieldDto.toDto() = RichTextFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations.toRichTextValidationsDto(),
)