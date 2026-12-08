package com.lmalecic.iis.backend.contenttype.dto.validations

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.backend.contenttype.dto.rule.LinkContentTypeRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class EntryValidationsDto(
    var linkContentType: LinkContentTypeRuleDto? = null,
)