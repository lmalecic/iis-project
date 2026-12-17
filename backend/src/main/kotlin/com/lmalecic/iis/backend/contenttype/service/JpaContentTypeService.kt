package com.lmalecic.iis.backend.contenttype.service

import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.exception.ContentTypeAlreadyExistsException
import com.lmalecic.iis.backend.contenttype.exception.ResourceNotFoundException
import com.lmalecic.iis.backend.contenttype.persistence.mapping.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.toEntity
import com.lmalecic.iis.backend.contenttype.repository.ContentTypeRepository
import com.lmalecic.iis.dto.contenttype.ContentTypeUpdateDto
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.jvm.optionals.getOrNull

@Service
@ConditionalOnProperty(
    prefix = "app",
    name = ["useContentfulApi"],
    havingValue = "false"
)
class JpaContentTypeService(
    private val repository: ContentTypeRepository
) : ContentTypeService {

    @Transactional(readOnly = true)
    override fun findAll(): List<ContentTypeDto> = this.repository.findAll()
        .map { it.toDto() }

    @Transactional(readOnly = true)
    override fun findById(id: String): ContentTypeDto? = this.repository.findByIdOrNull(id)
        ?.toDto()

    @Transactional(readOnly = true)
    override fun existsById(id: String): Boolean = this.repository.existsById(id)

    @Transactional
    override fun create(dto: ContentTypeDto): ContentTypeDto {
        if (this.existsById(dto.id)) {
            throw ContentTypeAlreadyExistsException(dto.id)
        }

        return this.repository.save(dto.toEntity()).toDto()
    }

    @Transactional
    override fun update(id: String, dto: ContentTypeUpdateDto): ContentTypeDto = this.repository.findByIdOrNull(id)?.applyDto(dto)?.toDto()
        ?: throw ResourceNotFoundException("Content Type $id not found.")

    @Transactional
    override fun deleteById(id: String): ContentTypeDto? = this.repository.findByIdOrNull(id)
        ?.also { this.repository.delete(it) }
        ?.toDto()
}