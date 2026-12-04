package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.ArrayValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("assetArray")
@XmlRootElement(name = "assetArrayField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["validations", "itemValidations"])
class AssetArrayFieldDto: FieldDto() {
    var validations: ArrayValidationsDto? = null
    var itemValidations: AssetValidationsDto? = null
}
