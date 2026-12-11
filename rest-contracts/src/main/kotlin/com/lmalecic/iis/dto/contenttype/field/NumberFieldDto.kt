package com.lmalecic.iis.dto.contenttype.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.dto.contenttype.defaultValues.NumberDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.validations.NumberValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("number")
@XmlRootElement(name = "numberField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["defaultValues", "validations"])
class NumberFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var defaultValues: NumberDefaultValuesDto? = null,
    var validations: NumberValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
