package com.lmalecic.iis.backend.contenttype.dto.validations

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.lmalecic.iis.backend.contenttype.dto.rule.AssetFileSizeRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.AssetImageDimensionsRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.LinkMimetypeGroupRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class AssetValidationsDto(
    @JsonProperty("assetFileSize")
    @XmlElement(name = "assetFileSize")
    var fileSize: AssetFileSizeRuleDto? = null,
    @JsonProperty("assetImageDimensions")
    @XmlElement(name = "assetImageDimensions")
    var imageDimensions: AssetImageDimensionsRuleDto? = null,
    var linkMimetypeGroup: LinkMimetypeGroupRuleDto? = null,
)