package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.NumberAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.NumberDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.dto.RangeRuleDto
import com.lmalecic.iis.backend.contenttype.dto.UniqueRuleDto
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

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class NumberValidationsDto(
    var unique: UniqueRuleDto? = null,
    var range: RangeRuleDto? = null,
    var allowedValues: NumberAllowedValuesRuleDto? = null
)
