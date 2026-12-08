package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.validations.AssetValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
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
