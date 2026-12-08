package com.lmalecic.iis.backend.contenttype.dto.rule

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlType
import java.math.BigDecimal

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "min", "max"])
data class RangeRuleDto(
    var min: BigDecimal? = null,
    var max: BigDecimal? = null,
    var message: String? = null,
)