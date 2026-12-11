package com.lmalecic.iis.dto.contenttype.rule

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "min", "max"])
data class SizeRuleDto(
    var min: Long? = null,
    var max: Long? = null,
    var message: String? = null,
)