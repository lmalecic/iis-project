package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.RegexRuleDto
import com.lmalecic.iis.backend.contenttype.dto.SizeRuleDto
import com.lmalecic.iis.backend.contenttype.dto.StringAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.StringDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.dto.UniqueRuleDto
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

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class SymbolValidationsDto(
    var regex: RegexRuleDto? = null,
    var prohibitRegex: RegexRuleDto? = null,
    var size: SizeRuleDto? = null,
    var allowedValues: StringAllowedValuesRuleDto? = null,
    var unique: UniqueRuleDto? = null
)
