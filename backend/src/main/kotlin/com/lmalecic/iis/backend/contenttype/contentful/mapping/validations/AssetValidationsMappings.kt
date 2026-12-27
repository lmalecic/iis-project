package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.AssetValidationsDto

fun List<ContentfulValidationDto.Asset>.toAssetValidationsDto() = this.mapValidations(::AssetValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.AssetFileSizeRule -> this.fileSize = rule.toDto()
        is ContentfulValidationDto.AssetImageDimensionsRule -> this.imageDimensions = rule.toDto()
        is ContentfulValidationDto.LinkMimetypeGroupRule -> this.linkMimetypeGroup = rule.toDto()
    }
}