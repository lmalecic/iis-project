package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.LinkMimetypeGroupRuleDto

fun ContentfulValidationDto.LinkMimetypeGroupRule.toDto() = LinkMimetypeGroupRuleDto(
    mimetypes = this.linkMimetypeGroup.toMutableSet(),
    message = this.message,
)