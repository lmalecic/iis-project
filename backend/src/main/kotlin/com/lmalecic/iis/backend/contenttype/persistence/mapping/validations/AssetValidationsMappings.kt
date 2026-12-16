package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.AssetValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.AssetValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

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

fun AssetValidations.applyDto(dto: AssetValidationsDto, field: Field) = apply {
    this.fileSize = dto.fileSize?.let {
        this.fileSize?.applyDto(it) ?: it.toEntity(field)
    }

    this.imageDimensions = dto.imageDimensions?.let {
        this.imageDimensions?.applyDto(it) ?: it.toEntity(field)
    }

    this.linkMimetypeGroup = dto.linkMimetypeGroup?.let {
        this.linkMimetypeGroup?.applyDto(it) ?: it.toEntity(field)
    }
}