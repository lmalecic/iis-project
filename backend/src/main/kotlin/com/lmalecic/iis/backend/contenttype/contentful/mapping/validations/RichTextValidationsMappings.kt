package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.RichTextValidationsDto

fun List<ContentfulValidationDto.RichText>.toRichTextValidationsDto() = this.mapValidations(::RichTextValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.SizeRule -> this.size = rule.toDto()
        is ContentfulValidationDto.EnabledMarksRule -> this.enabledMarks = rule.toDto()
        is ContentfulValidationDto.EnabledNodeTypesRule -> this.enabledNodeTypes = rule.toDto()
        is ContentfulValidationDto.NodesRule -> this.nodes = rule.toDto()
    }
}