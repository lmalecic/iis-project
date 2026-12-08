package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.AssetFileSizeRuleDto
import com.lmalecic.iis.backend.contenttype.dto.AssetImageDimensionsRuleDto
import com.lmalecic.iis.backend.contenttype.dto.LinkMimetypeGroupRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlRootElement

@JsonTypeName("asset")
@XmlRootElement(name = "assetField")
@XmlAccessorType(XmlAccessType.FIELD)
class AssetFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var validations: AssetValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)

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