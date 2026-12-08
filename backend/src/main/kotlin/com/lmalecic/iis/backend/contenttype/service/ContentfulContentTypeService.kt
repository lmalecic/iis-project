package com.lmalecic.iis.backend.contenttype.service

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulClient
import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service

@Service
@ConditionalOnProperty(
    prefix = "app",
    name = ["useContentfulApi"],
    havingValue = "true"
)
class ContentfulContentTypeService(
    private val client: ContentfulClient,
) : ContentTypeService {
    override fun findAll(): List<ContentTypeDto> {
        TODO("Not yet implemented")
    }

    override fun findById(id: String): ContentTypeDto? {
        TODO("Not yet implemented")
    }

    override fun existsById(id: String): Boolean {
        TODO("Not yet implemented")
    }

    override fun create(dto: ContentTypeDto): ContentTypeDto {
        TODO("Not yet implemented")
    }

    override fun update(dto: ContentTypeDto): ContentTypeDto {
        TODO("Not yet implemented")
    }

    override fun deleteById(id: String): ContentTypeDto? {
        TODO("Not yet implemented")
    }
}