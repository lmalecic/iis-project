package com.lmalecic.iis.soap.contenttype

import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlRootElement

const val CONTENT_TYPES_NS = "urn:lmalecic:iis:content-types"

@XmlRootElement(name = "SearchContentTypesRequest", namespace = CONTENT_TYPES_NS)
@XmlAccessorType(XmlAccessType.FIELD)
data class SearchContentTypesRequest(
    @XmlElement(name = "term", namespace = CONTENT_TYPES_NS, required = true)
    var term: String = "",
)

@XmlRootElement(name = "contentTypes", namespace = CONTENT_TYPES_NS)
@XmlAccessorType(XmlAccessType.FIELD)
data class ContentTypeList(
    @XmlElement(name = "contentType", namespace = "")
    var items: MutableList<ContentTypeDto> = mutableListOf(),
)

@XmlRootElement(name = "SearchContentTypesResponse", namespace = CONTENT_TYPES_NS)
@XmlAccessorType(XmlAccessType.FIELD)
data class SearchContentTypesResponse(
    @XmlElement(name = "contentTypes", namespace = CONTENT_TYPES_NS, required = true)
    var contentTypes: ContentTypeList = ContentTypeList(),
)