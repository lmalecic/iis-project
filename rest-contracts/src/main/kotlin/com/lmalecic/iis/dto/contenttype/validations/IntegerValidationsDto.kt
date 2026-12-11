package com.lmalecic.iis.dto.contenttype.validations

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.dto.contenttype.rule.IntegerAllowedValuesRuleDto
import com.lmalecic.iis.dto.contenttype.rule.RangeRuleDto
import com.lmalecic.iis.dto.contenttype.rule.UniqueRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class IntegerValidationsDto(
    var unique: UniqueRuleDto? = null,
    var range: RangeRuleDto? = null,
    var allowedValues: IntegerAllowedValuesRuleDto? = null
)