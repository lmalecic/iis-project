package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.defaultValues.BooleanDefaultValuesDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement

@JsonTypeName("boolean")
@XmlRootElement(name = "booleanField")
@XmlAccessorType(XmlAccessType.FIELD)
class BooleanFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var defaultValues: BooleanDefaultValuesDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
