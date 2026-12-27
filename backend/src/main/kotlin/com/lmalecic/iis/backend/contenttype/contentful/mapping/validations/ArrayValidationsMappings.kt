package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.ArrayValidationsDto

fun List<ContentfulValidationDto.Size>.toArrayValidationsDto() = this.mapValidations(::ArrayValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.SizeRule -> this.size = rule.toDto()
    }
}