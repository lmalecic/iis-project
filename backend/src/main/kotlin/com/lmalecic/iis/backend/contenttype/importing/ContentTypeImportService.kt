package com.lmalecic.iis.backend.contenttype.importing

import com.lmalecic.iis.backend.contenttype.importing.json.ContentTypeJsonReader
import com.lmalecic.iis.backend.contenttype.importing.xml.ContentTypeXmlReader
import com.lmalecic.iis.backend.contenttype.service.ContentTypeService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ContentTypeImportService(
    private val xmlReader: ContentTypeXmlReader,
    private val jsonReader: ContentTypeJsonReader,
    private val contentTypeService: ContentTypeService
) {
    @Transactional
    fun importXml(bytes: ByteArray) {
        val document = xmlReader.read(bytes)

    }
}