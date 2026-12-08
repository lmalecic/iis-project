package com.lmalecic.iis.backend.contenttype.dto.rule

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.backend.contenttype.Mimetype
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "mimetypes"])
data class LinkMimetypeGroupRuleDto(
    @XmlElement(name = "mimetype")
    var mimetypes: MutableSet<Mimetype> = mutableSetOf(),
    var message: String? = null,
)