package com.lmalecic.iis.backend.contenttype.service

import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.ContentTypeUpdateDto

interface ContentTypeService {
    fun findAll(): List<ContentTypeDto>
    fun findById(id: String): ContentTypeDto?
    fun existsById(id: String): Boolean
    fun create(dto: ContentTypeDto): ContentTypeDto
    fun update(id: String, dto: ContentTypeUpdateDto): ContentTypeDto
    fun deleteById(id: String): ContentTypeDto?
}
