package com.lmalecic.iis.backend.contenttype.mapping.rule

import com.lmalecic.iis.backend.contenttype.dto.rule.LinkMimetypeGroupRuleDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.LinkMimetypeGroupRule

fun LinkMimetypeGroupRule.toDto() = LinkMimetypeGroupRuleDto(
    mimetypes = this.groups.toMutableSet(),
    message = this.message
)

fun LinkMimetypeGroupRuleDto.toEntity(): LinkMimetypeGroupRule {
    TODO("Not yet implemented")
}
