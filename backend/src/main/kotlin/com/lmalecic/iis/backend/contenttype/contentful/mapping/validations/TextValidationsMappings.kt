package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.TextValidationsDto

fun List<ContentfulValidationDto.Text>.toTextValidationsDto() = this.mapValidations(::TextValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.RegexRule -> this.regex = rule.toDto()
        is ContentfulValidationDto.ProhibitRegexRule -> this.prohibitRegex = rule.toDto()
        is ContentfulValidationDto.SizeRule -> this.size = rule.toDto()
        is ContentfulValidationDto.TextAllowedValuesRule -> this.allowedValues = rule.toDto()
    }
}