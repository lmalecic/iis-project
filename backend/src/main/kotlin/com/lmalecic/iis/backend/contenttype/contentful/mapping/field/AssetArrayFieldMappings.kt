package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulAssetArrayFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toArrayValidationsDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.validations.toAssetValidationsDto
import com.lmalecic.iis.dto.contenttype.field.AssetArrayFieldDto

fun ContentfulAssetArrayFieldDto.toDto() = AssetArrayFieldDto(
    id = this.id,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = this.validations.toArrayValidationsDto(),
    itemValidations = this.items.validations.toAssetValidationsDto(),
)