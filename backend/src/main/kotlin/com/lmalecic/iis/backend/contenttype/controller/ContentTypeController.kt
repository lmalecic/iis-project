package com.lmalecic.iis.backend.contenttype.controller

import com.lmalecic.iis.backend.contenttype.exception.ResourceNotFoundException
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.importing.ContentTypeImportService
import com.lmalecic.iis.backend.contenttype.service.ContentTypeService
import com.lmalecic.iis.dto.contenttype.ContentTypeUpdateDto
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.io.FileNotFoundException

@RestController
@RequestMapping("/api/content-types")
class ContentTypeController(
    private val importer: ContentTypeImportService,
    private val contentTypeService: ContentTypeService,
) {
    @PostMapping("/import", consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun importJson(@RequestBody document: ByteArray): ContentTypeDto = this.importer.importJson(document)

    @PostMapping("/import", consumes = [MediaType.APPLICATION_XML_VALUE])
    fun importXml(@RequestBody document: ByteArray): ContentTypeDto = this.importer.importXml(document)

    @GetMapping
    fun getContentTypes(): List<ContentTypeDto> = this.contentTypeService.findAll()

    @GetMapping("/{id}")
    fun getContentType(@PathVariable id: String): ContentTypeDto = this.contentTypeService.findById(id)
        ?: throw ResourceNotFoundException("Content Type $id not found!")

    @PostMapping
    fun createContentType(@RequestBody dto: ContentTypeDto): ContentTypeDto = this.contentTypeService.create(dto)

    @PutMapping("/{id}")
    fun updateContentType(@PathVariable id: String, @RequestBody dto: ContentTypeUpdateDto) = this.contentTypeService.update(id, dto)

    @DeleteMapping("/{id}")
    fun deleteContentType(@PathVariable id: String) = this.contentTypeService.deleteById(id)
        ?: throw ResourceNotFoundException("Content Type $id not found!")
}