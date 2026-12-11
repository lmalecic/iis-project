package com.lmalecic.iis.dto.contenttype.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.dto.contenttype.defaultValues.StringDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.validations.SymbolValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("symbol")
@XmlRootElement(name = "symbolField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["defaultValues", "validations"])
class SymbolFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    val defaultValues: StringDefaultValuesDto? = null,
    val validations: SymbolValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
