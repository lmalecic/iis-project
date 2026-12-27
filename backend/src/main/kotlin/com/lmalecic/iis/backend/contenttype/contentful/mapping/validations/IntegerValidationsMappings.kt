package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.IntegerValidationsDto

fun List<ContentfulValidationDto.Integer>.toIntegerValidationsDto() = this.mapValidations(::IntegerValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.UniqueRule -> this.unique = rule.toDto()
        is ContentfulValidationDto.RangeRule -> this.range = rule.toDto()
        is ContentfulValidationDto.IntegerAllowedValuesRule -> this.allowedValues = rule.toDto()
    }
}?.takeIf {
    it.unique != null
            || it.range != null
            || it.allowedValues != null
}