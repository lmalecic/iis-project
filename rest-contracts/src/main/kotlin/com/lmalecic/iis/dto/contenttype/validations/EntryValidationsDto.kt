package com.lmalecic.iis.dto.contenttype.validations

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.dto.contenttype.rule.LinkContentTypeRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class EntryValidationsDto(
    var linkContentType: LinkContentTypeRuleDto? = null,
)