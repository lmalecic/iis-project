package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.LinkMimetypeGroupRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.LinkMimetypeGroupRule

fun LinkMimetypeGroupRule.toDto() = LinkMimetypeGroupRuleDto(
    mimetypes = this.groups.toMutableSet(),
    message = this.message
)

fun LinkMimetypeGroupRuleDto.toEntity(field: Field) = LinkMimetypeGroupRule(
    field = field,
    groups = this.mimetypes.toMutableSet(),
    message = this.message
)
