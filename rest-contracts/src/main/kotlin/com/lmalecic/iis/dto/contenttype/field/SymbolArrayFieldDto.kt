package com.lmalecic.iis.dto.contenttype.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.dto.contenttype.validations.ArrayValidationsDto
import com.lmalecic.iis.dto.contenttype.defaultValues.StringArrayDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.validations.SymbolArrayItemValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("symbolArray")
@XmlRootElement(name = "symbolArrayField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["defaultValues", "validations", "itemValidations"])
class SymbolArrayFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var defaultValues: StringArrayDefaultValuesDto? = null,
    var validations: ArrayValidationsDto? = null,
    var itemValidations: SymbolArrayItemValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
