package com.lmalecic.iis.backend.contenttype.persistence.mapping.validations

import com.lmalecic.iis.dto.contenttype.validations.RichTextValidationsDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.RichTextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.RichTextValidations
import com.lmalecic.iis.backend.contenttype.persistence.mapping.rule.applyDto

fun RichTextValidations.toDto() = RichTextValidationsDto(
    size = this.size?.toDto(),
    enabledMarks = this.enabledMarks?.toDto(),
    enabledNodeTypes = this.enabledNodeTypes?.toDto(),
    nodes = this.nodes?.toDto()
)

fun RichTextValidationsDto.toEntity(field: RichTextField) = RichTextValidations(
    size = this.size?.toEntity(field),
    enabledMarks = this.enabledMarks?.toEntity(field),
    enabledNodeTypes = this.enabledNodeTypes?.toEntity(field),
    nodes = this.nodes?.toEntity(field)
)

fun RichTextValidations.applyDto(dto: RichTextValidationsDto, field: RichTextField) = apply {
    this.size = dto.size?.let {
        this.size?.applyDto(it) ?: it.toEntity(field)
    }

    this.enabledMarks = dto.enabledMarks?.let {
        this.enabledMarks?.applyDto(it) ?: it.toEntity(field)
    }

    this.enabledNodeTypes = dto.enabledNodeTypes?.let {
        this.enabledNodeTypes?.applyDto(it) ?: it.toEntity(field)
    }

    this.nodes = dto.nodes?.let {
        this.nodes?.applyDto(it) ?: it.toEntity(field)
    }
}