package com.lmalecic.iis.backend.contenttype.dto.defaultValues

import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlAttribute
import jakarta.xml.bind.annotation.XmlValue

@XmlAccessorType(XmlAccessType.FIELD)
data class LocalizedDefaultEntry(
    @XmlAttribute(required = true)
    var locale: String = "",
    @XmlValue
    var text: String = ""
)
