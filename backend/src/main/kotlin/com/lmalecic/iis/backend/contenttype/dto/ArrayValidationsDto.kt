package com.lmalecic.iis.backend.contenttype.dto

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class ArrayValidationsDto(
    var size: SizeRuleDto? = null,
)
