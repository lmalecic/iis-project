package com.lmalecic.iis.client

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

class ContentTypeRestClient(
    val baseUrl: String = "http://localhost:8080/api"
) : AutoCloseable {
    private val httpClient = HttpClient(CIO) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun importFile(file: File): ContentTypeSummary {
        val format = when (file.extension.lowercase()) {
            "json" -> ContentType.Application.Json
            "xml" -> ContentType.Application.Xml
            else -> throw IllegalArgumentException("Unsupported file format: ${file.extension}, JSON or XML are supported.")
        }

        val document = withContext(Dispatchers.IO) {
            file.readBytes()
        }

        return httpClient.post("$baseUrl/content-types/import") {
            contentType(format)
            accept(ContentType.Application.Json)
            setBody(document)
        }.body<ContentTypeSummary>()
    }

    override fun close() {
        this.httpClient.close()
    }
}

@Serializable
data class ContentTypeSummary(
    val id: String,
    val name: String,
)
