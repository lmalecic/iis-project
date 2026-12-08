package com.lmalecic.iis.backend.contenttype.dto.rule

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlType
import java.math.BigInteger

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "min", "max"])
data class AssetFileSizeRuleDto(
    var min: BigInteger? = null,
    var max: BigInteger? = null,
    var message: String? = null,
)