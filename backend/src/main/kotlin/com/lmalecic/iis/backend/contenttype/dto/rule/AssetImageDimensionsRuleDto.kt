package com.lmalecic.iis.backend.contenttype.dto.rule

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "width", "height"])
data class AssetImageDimensionsRuleDto(
    var width: ImageDimensionBoundsDto? = null,
    var height: ImageDimensionBoundsDto? = null,
    var message: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["min", "max"])
data class ImageDimensionBoundsDto(
    var min: Long? = null,
    var max: Long? = null,
)
