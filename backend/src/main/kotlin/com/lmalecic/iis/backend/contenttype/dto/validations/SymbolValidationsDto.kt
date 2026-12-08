package com.lmalecic.iis.backend.contenttype.dto.validations

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.backend.contenttype.dto.rule.RegexRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.SizeRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.StringAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.UniqueRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class SymbolValidationsDto(
    var regex: RegexRuleDto? = null,
    var prohibitRegex: RegexRuleDto? = null,
    var size: SizeRuleDto? = null,
    var allowedValues: StringAllowedValuesRuleDto? = null,
    var unique: UniqueRuleDto? = null
)