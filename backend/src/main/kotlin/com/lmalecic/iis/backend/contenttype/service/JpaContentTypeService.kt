package com.lmalecic.iis.backend.contenttype.service

import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.repository.ContentTypeRepository
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service

@Service
@ConditionalOnProperty(
    prefix = "app",
    name = ["useContentfulApi"],
    havingValue = "false"
)
class JpaContentTypeService(
    private val repository: ContentTypeRepository
) : ContentTypeService {
    override fun findAll(): List<ContentTypeDto> {
        TODO("Not yet implemented")
    }

    override fun findById(id: String): ContentTypeDto? {
        TODO("Not yet implemented")
    }

    override fun existsById(id: String): Boolean =
        repository.existsById(id)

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