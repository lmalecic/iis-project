package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement

@JsonTypeName("location")
@XmlRootElement(name = "locationField")
@XmlAccessorType(XmlAccessType.FIELD)
class LocationFieldDto : FieldDto()