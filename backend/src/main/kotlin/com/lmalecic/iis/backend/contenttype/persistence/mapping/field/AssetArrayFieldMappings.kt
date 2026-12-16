package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetArrayField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toArrayEntity
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.dto.contenttype.field.AssetArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.dto.contenttype.validations.ArrayValidationsDto
import com.lmalecic.iis.dto.contenttype.validations.AssetValidationsDto

fun AssetArrayField.toDto() = AssetArrayFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = ArrayValidationsDto(
        size = this.arraySizeRule?.toDto(),
    ).takeIf {
        it.size != null
    },
    itemValidations = AssetValidationsDto(
        fileSize = this.itemFileSizeRule?.toDto(),
        imageDimensions = this.itemImageDimensionsRule?.toDto(),
        linkMimetypeGroup = this.itemLinkMimetypeGroupRule?.toDto(),
    ).takeIf {
        it.fileSize != null ||
            it.imageDimensions != null ||
            it.linkMimetypeGroup != null
    },
)

fun AssetArrayFieldDto.toEntity(contentType: ContentType) = AssetArrayField(
    contentType = contentType,
    identifier = this.id,
    name = this.name
).applyFieldProperties(this).apply {
    arraySizeRule = this@toEntity.validations?.size?.toArrayEntity(this)
    itemFileSizeRule = this@toEntity.itemValidations?.fileSize?.toEntity(this)
    itemImageDimensionsRule = this@toEntity.itemValidations?.imageDimensions?.toEntity(this)
    itemLinkMimetypeGroupRule = this@toEntity.itemValidations?.linkMimetypeGroup?.toEntity(this)
}

fun AssetArrayField.applyDto(dto: AssetArrayFieldDto) = applyFieldUpdate(dto).apply {
    this.arraySizeRule = dto.validations?.size?.let {
        this.arraySizeRule?.applyDto(it) ?: it.toArrayEntity(this)
    }

    this.itemFileSizeRule = dto.itemValidations?.fileSize?.let {
        this.itemFileSizeRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.itemImageDimensionsRule = dto.itemValidations?.imageDimensions?.let {
        this.itemImageDimensionsRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.itemLinkMimetypeGroupRule = dto.itemValidations?.linkMimetypeGroup?.let {
        this.itemLinkMimetypeGroupRule?.applyDto(it) ?: it.toEntity(this)
    }
}
