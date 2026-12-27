package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.DateValidationsDto

fun List<ContentfulValidationDto.Date>.toDateValidationsDto() = this.mapValidations(::DateValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.DateRangeRule -> this.dateRange = rule.toDto()
    }
}