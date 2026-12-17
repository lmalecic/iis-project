package com.lmalecic.iis.dto.contenttype

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlElementRef
import jakarta.xml.bind.annotation.XmlElementWrapper
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlRootElement(name = "contentType")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["id", "name", "description", "displayField", "fields"])
data class ContentTypeDto(
    @XmlElement(required = true)
    val id: String = "",
    @XmlElement(required = true)
    val name: String = "",
    val description: String? = null,
    val displayField: String? = null,

    @XmlElementWrapper(name = "fields", required = true)
    @XmlElementRef
    val fields: MutableList<FieldDto> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ContentTypeUpdateDto(
    val name: String = "",
    val description: String? = null,
    val displayField: String? = null,
    val fields: MutableList<FieldDto> = mutableListOf()
)

fun ContentTypeDto.toUpdateDto() = ContentTypeUpdateDto(
    name = this.name,
    description = this.description,
    displayField = this.displayField,
    fields = this.fields.toMutableList()
)