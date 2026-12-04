package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.BooleanDefaultValuesDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement

@JsonTypeName("boolean")
@XmlRootElement(name = "booleanField")
@XmlAccessorType(XmlAccessType.FIELD)
class BooleanFieldDto : FieldDto() {
    var defaultValues: BooleanDefaultValuesDto? = null
}