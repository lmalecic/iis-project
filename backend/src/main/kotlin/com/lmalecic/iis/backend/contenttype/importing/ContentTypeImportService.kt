package com.lmalecic.iis.backend.contenttype.importing

import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.importing.exception.ContentTypeAlreadyExistsException
import com.lmalecic.iis.backend.contenttype.importing.json.ContentTypeJsonReader
import com.lmalecic.iis.backend.contenttype.importing.xml.ContentTypeXmlReader
import com.lmalecic.iis.backend.contenttype.service.ContentTypeService
import org.springframework.stereotype.Service

@Service
class ContentTypeImportService(
    private val xmlReader: ContentTypeXmlReader,
    private val jsonReader: ContentTypeJsonReader,
    private val contentTypeService: ContentTypeService
) {
    fun importXml(bytes: ByteArray): ContentTypeDto {
        val dto = xmlReader.readAndValidate(bytes)

        if (contentTypeService.existsById(dto.id)) {
            throw ContentTypeAlreadyExistsException(dto.id)
        }

        return contentTypeService.create(dto)
    }

    fun importJson(bytes: ByteArray): ContentTypeDto {
        val dto = jsonReader.readAndValidate(bytes)

        if (contentTypeService.existsById(dto.id)) {
            throw ContentTypeAlreadyExistsException(dto.id)
        }

        return contentTypeService.create(dto)
    }
}