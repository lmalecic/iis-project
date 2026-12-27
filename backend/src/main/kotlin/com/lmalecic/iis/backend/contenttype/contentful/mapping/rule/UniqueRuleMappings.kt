package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.UniqueRuleDto

fun ContentfulValidationDto.UniqueRule.toDto() = if (this.unique) {
    UniqueRuleDto(message = this.message)
} else {
    null
}
