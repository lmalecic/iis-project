package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.dto.contenttype.field.AssetFieldDto
import com.lmalecic.iis.dto.contenttype.validations.AssetValidationsDto

fun AssetField.toDto() = AssetFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = AssetValidationsDto(
        fileSize = this.fileSizeRule?.toDto(),
        imageDimensions = this.imageDimensionsRule?.toDto(),
        linkMimetypeGroup = this.linkMimetypeGroupRule?.toDto(),
    ).takeIf {
        it.fileSize != null ||
            it.imageDimensions != null ||
            it.linkMimetypeGroup != null
    }
)

fun AssetFieldDto.toEntity(contentType: ContentType) = AssetField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    fileSizeRule = this@toEntity.validations?.fileSize?.toEntity(this)
    imageDimensionsRule = this@toEntity.validations?.imageDimensions?.toEntity(this)
    linkMimetypeGroupRule = this@toEntity.validations?.linkMimetypeGroup?.toEntity(this)
}

fun AssetField.applyDto(dto: AssetFieldDto) = applyFieldUpdate(dto).apply {
    this.fileSizeRule = dto.validations?.fileSize?.let {
        this.fileSizeRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.imageDimensionsRule = dto.validations?.imageDimensions?.let {
        this.imageDimensionsRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.linkMimetypeGroupRule = dto.validations?.linkMimetypeGroup?.let {
        this.linkMimetypeGroupRule?.applyDto(it) ?: it.toEntity(this)
    }
}
