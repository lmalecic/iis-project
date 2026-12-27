package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.LinkContentTypeRuleDto

fun ContentfulValidationDto.LinkContentTypeRule.toDto() = LinkContentTypeRuleDto(
    contentTypeIds = this.linkContentType.toMutableSet(),
    message = this.message,
)