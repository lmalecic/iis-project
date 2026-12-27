package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.ObjectValidationsDto

fun List<ContentfulValidationDto.Size>.toObjectValidationsDto() = this.mapValidations(::ObjectValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.SizeRule -> this.size = rule.toDto()
    }
}