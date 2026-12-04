package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.DateDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.dto.DateRangeRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("date")
@XmlRootElement(name = "dateField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["defaultValues", "validations"])
class DateFieldDto : FieldDto() {
    var defaultValues: DateDefaultValuesDto? = null
    var validations: DateValidationsDto? = null
}

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class DateValidationsDto(
    var dateRange: DateRangeRuleDto? = null,
)
