package com.lmalecic.iis.client.contenttype

import com.lmalecic.iis.client.contenttype.exception.ImportFailedException
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.toUpdateDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.serialization.jackson3.jackson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

interface ContentTypeImportClient {
    suspend fun importFile(file: File): ContentTypeDto
}

class ContentTypeRestClient(
    val baseUrl: String = "http://localhost:8080/api/content-types"
) : ContentTypeImportClient, AutoCloseable {
    private val httpClient = HttpClient(CIO) {
        expectSuccess = true
        install(ContentNegotiation) {
            jackson()
        }
    }

    override suspend fun importFile(file: File): ContentTypeDto {
        val format = when (file.extension.lowercase()) {
            "json" -> ContentType.Application.Json
            "xml" -> ContentType.Application.Xml
            else -> throw IllegalArgumentException("Unsupported file format: ${file.extension}, JSON or XML are supported.")
        }

        val document = withContext(Dispatchers.IO) {
            file.readBytes()
        }

        return try {
            httpClient.post("$baseUrl/import") {
                contentType(format)
                accept(ContentType.Application.Json)
                setBody(document)
            }.body<ContentTypeDto>()
        } catch (e: ClientRequestException) {
            when (e.response.status) {
                HttpStatusCode.UnprocessableEntity -> throw ImportFailedException(e.response.body<ImportValidationFailedResponse>(), e)
                else -> throw e
            }
        }
    }

    suspend fun getContentTypes(): List<ContentTypeDto> = httpClient.get(baseUrl) {
        accept(ContentType.Application.Json)
    }.body<List<ContentTypeDto>>()

    suspend fun getContentType(id: String): ContentTypeDto = httpClient.get("$baseUrl/$id") {
        accept(ContentType.Application.Json)
    }.body<ContentTypeDto>()

    suspend fun createContentType(dto: ContentTypeDto) = httpClient.post(baseUrl) {
        contentType(ContentType.Application.Json)
        accept(ContentType.Application.Json)
        setBody(dto)
    }.body<ContentTypeDto>()

    suspend fun updateContentType(dto: ContentTypeDto) = httpClient.put("$baseUrl/${dto.id.encodeURLPathPart()}") {
        contentType(ContentType.Application.Json)
        accept(ContentType.Application.Json)
        setBody(dto.toUpdateDto())
    }.body<ContentTypeDto>()

    suspend fun deleteContentType(id: String) {
        httpClient.delete("$baseUrl/${id.encodeURLPathPart()}")
    }

    override fun close() {
        this.httpClient.close()
    }
}
