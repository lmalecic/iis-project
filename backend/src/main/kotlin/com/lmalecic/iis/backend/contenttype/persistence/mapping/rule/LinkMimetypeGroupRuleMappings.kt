package com.lmalecic.iis.backend.contenttype.persistence.mapping.rule

import com.lmalecic.iis.dto.contenttype.rule.LinkMimetypeGroupRuleDto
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

fun LinkMimetypeGroupRule.applyDto(dto: LinkMimetypeGroupRuleDto) = apply {
    this.groups.retainAll(dto.mimetypes)
    this.groups.addAll(dto.mimetypes)
    this.message = dto.message
}