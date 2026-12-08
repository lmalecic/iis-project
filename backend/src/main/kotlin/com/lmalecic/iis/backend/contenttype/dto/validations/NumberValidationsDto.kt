package com.lmalecic.iis.backend.contenttype.dto.validations

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.backend.contenttype.dto.rule.NumberAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.RangeRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.UniqueRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class NumberValidationsDto(
    var unique: UniqueRuleDto? = null,
    var range: RangeRuleDto? = null,
    var allowedValues: NumberAllowedValuesRuleDto? = null
)