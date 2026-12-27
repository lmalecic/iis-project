package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.SymbolValidationsDto

fun List<ContentfulValidationDto.Symbol>.toSymbolValidationsDto() = this.mapValidations(::SymbolValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.RegexRule -> this.regex = rule.toDto()
        is ContentfulValidationDto.ProhibitRegexRule -> this.prohibitRegex = rule.toDto()
        is ContentfulValidationDto.SizeRule -> this.size = rule.toDto()
        is ContentfulValidationDto.TextAllowedValuesRule -> this.allowedValues = rule.toDto()
        is ContentfulValidationDto.UniqueRule -> this.unique = rule.toDto()
    }
}?.takeIf {
    it.regex != null
            || it.prohibitRegex != null
            || it.size != null
            || it.allowedValues != null
            || it.unique != null
}