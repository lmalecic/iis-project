package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.RichTextField
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto
import com.lmalecic.iis.dto.contenttype.validations.RichTextValidationsDto

fun RichTextField.toDto() = RichTextFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
    validations = RichTextValidationsDto(
        size = this.sizeRule?.toDto(),
        enabledMarks = this.enabledMarksRule?.toDto(),
        enabledNodeTypes = this.enabledNodeTypesRule?.toDto(),
        nodes = this.nodesRule?.toDto(),
    ).takeIf {
        it.size != null ||
            it.enabledMarks != null ||
            it.enabledNodeTypes != null ||
            it.nodes != null
    }
)

fun RichTextFieldDto.toEntity(contentType: ContentType) = RichTextField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this).apply {
    sizeRule = this@toEntity.validations?.size?.toEntity(this)
    enabledMarksRule = this@toEntity.validations?.enabledMarks?.toEntity(this)
    enabledNodeTypesRule = this@toEntity.validations?.enabledNodeTypes?.toEntity(this)
    nodesRule = this@toEntity.validations?.nodes?.toEntity(this)
}

fun RichTextField.applyDto(dto: RichTextFieldDto) = applyFieldUpdate(dto).apply {
    this.sizeRule = dto.validations?.size?.let {
        this.sizeRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.enabledMarksRule = dto.validations?.enabledMarks?.let {
        this.enabledMarksRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.enabledNodeTypesRule = dto.validations?.enabledNodeTypes?.let {
        this.enabledNodeTypesRule?.applyDto(it) ?: it.toEntity(this)
    }

    this.nodesRule = dto.validations?.nodes?.let {
        this.nodesRule?.applyDto(it) ?: it.toEntity(this)
    }
}
