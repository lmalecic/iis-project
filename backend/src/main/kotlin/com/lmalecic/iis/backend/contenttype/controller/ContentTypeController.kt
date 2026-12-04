package com.lmalecic.iis.backend.contenttype.controller

import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.importing.ImportResult
import com.lmalecic.iis.backend.contenttype.importing.ContentTypeImportService
import com.lmalecic.iis.backend.contenttype.service.ContentTypeService
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/content-types")
class ContentTypeController(
    private val importer: ContentTypeImportService,
    private val contentTypeService: ContentTypeService,
) {
    @PostMapping("/import", consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun importJson(@RequestBody document: ByteArray): ImportResult =
        TODO("Import is not implemented yet.")

    @PostMapping("/import", consumes = [MediaType.APPLICATION_XML_VALUE])
    fun importXml(@RequestBody document: ByteArray): ImportResult =
        TODO("Import is not implemented yet.")

    @GetMapping
    fun getContentTypes(): List<ContentTypeDto> {
        return contentTypeService.findAll()
    }
}