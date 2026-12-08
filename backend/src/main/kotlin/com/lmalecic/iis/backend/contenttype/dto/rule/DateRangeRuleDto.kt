package com.lmalecic.iis.backend.contenttype.dto.rule

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.backend.contenttype.importing.xml.OffsetDateTimeXmlAdapter
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlType
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter
import java.time.OffsetDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "min", "max"])
data class DateRangeRuleDto(
    @XmlJavaTypeAdapter(OffsetDateTimeXmlAdapter::class)
    var min: OffsetDateTime? = null,
    @XmlJavaTypeAdapter(OffsetDateTimeXmlAdapter::class)
    var max: OffsetDateTime? = null,
    var message: String? = null,
)