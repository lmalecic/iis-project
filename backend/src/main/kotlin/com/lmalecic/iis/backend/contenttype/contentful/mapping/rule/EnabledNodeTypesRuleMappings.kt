package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.dto.contenttype.rule.EnabledNodeTypesRuleDto

fun ContentfulValidationDto.EnabledNodeTypesRule.toDto() = EnabledNodeTypesRuleDto(
    nodeTypes = this.enabledNodeTypes.toMutableSet(),
    message = this.message
)