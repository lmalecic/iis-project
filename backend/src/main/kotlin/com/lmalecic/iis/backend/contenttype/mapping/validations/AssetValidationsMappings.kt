package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.AssetValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.AssetValidations

fun AssetValidations.toDto() = AssetValidationsDto(
    fileSize = this.fileSize?.toDto(),
    imageDimensions = this.imageDimensions?.toDto(),
    linkMimetypeGroup = this.linkMimetypeGroup?.toDto()
)

fun AssetValidationsDto.toEntity(field: Field) = AssetValidations(
    fileSize = this.fileSize?.toEntity(field),
    imageDimensions = this.imageDimensions?.toEntity(field),
    linkMimetypeGroup = this.linkMimetypeGroup?.toEntity(field),
)