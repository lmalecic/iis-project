package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.rule.toDto
import com.lmalecic.iis.dto.contenttype.validations.EntryValidationsDto

fun List<ContentfulValidationDto.Entry>.toEntryValidationsDto() = this.mapValidations(::EntryValidationsDto) { rule ->
    when (rule) {
        is ContentfulValidationDto.LinkContentTypeRule -> this.linkContentType = rule.toDto()
    }
}