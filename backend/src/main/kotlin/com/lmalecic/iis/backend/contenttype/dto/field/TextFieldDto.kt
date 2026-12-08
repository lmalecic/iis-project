package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.defaultValues.StringDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.dto.validations.TextValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("text")
@XmlRootElement(name = "textField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["defaultValues", "validations"])
class TextFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var defaultValues: StringDefaultValuesDto? = null,
    var validations: TextValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
