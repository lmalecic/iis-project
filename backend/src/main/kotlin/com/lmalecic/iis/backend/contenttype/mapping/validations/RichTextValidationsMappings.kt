package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.RichTextValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.RichTextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.RichTextValidations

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