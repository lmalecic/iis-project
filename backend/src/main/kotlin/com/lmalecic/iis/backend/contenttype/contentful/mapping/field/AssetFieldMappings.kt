package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulAssetFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toAssetValidationsDto
import com.lmalecic.iis.dto.contenttype.field.AssetFieldDto

fun ContentfulAssetFieldDto.toDto() = AssetFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations.toAssetValidationsDto(),
)