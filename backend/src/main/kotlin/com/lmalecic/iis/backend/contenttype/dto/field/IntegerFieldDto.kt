package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.defaultValues.IntegerDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.dto.validations.IntegerValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("integer")
@XmlRootElement(name = "integerField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["defaultValues", "validations"])
class IntegerFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var defaultValues: IntegerDefaultValuesDto? = null,
    var validations: IntegerValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
