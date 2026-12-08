package com.lmalecic.iis.backend.contenttype.mapping.validations

import com.lmalecic.iis.backend.contenttype.dto.validations.RichTextValidationsDto
import com.lmalecic.iis.backend.contenttype.mapping.rule.toDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.RichTextValidations

fun RichTextValidations.toDto() = RichTextValidationsDto(
    size = this.size?.toDto(),
    enabledMarks = this.enabledMarks?.toDto(),
    enabledNodeTypes = this.enabledNodeTypes?.toDto(),
    nodes = this.nodes?.toDto()
)

fun RichTextValidationsDto.toEntity(): RichTextValidations {
    TODO("Not yet implemented")
}