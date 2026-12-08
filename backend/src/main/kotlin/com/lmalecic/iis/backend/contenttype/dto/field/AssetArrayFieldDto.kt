package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.validations.ArrayValidationsDto
import com.lmalecic.iis.backend.contenttype.dto.validations.AssetValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("assetArray")
@XmlRootElement(name = "assetArrayField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["validations", "itemValidations"])
class AssetArrayFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var validations: ArrayValidationsDto? = null,
    var itemValidations: AssetValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
