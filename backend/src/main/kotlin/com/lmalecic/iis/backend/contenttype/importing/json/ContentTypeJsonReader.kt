package com.lmalecic.iis.backend.contenttype.importing.json

import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.importing.exception.ImportValidationError
import com.lmalecic.iis.backend.contenttype.importing.exception.ImportValidationException
import com.networknt.schema.SchemaRegistry
import com.networknt.schema.SchemaRegistryConfig
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import tools.jackson.core.JacksonException
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.treeToValue

@Component
class ContentTypeJsonReader(
    private val jsonMapper: JsonMapper
) {
    private val reader = jsonMapper.reader().with(
        DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
        DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY,
        DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS
    )

    private val schema = ClassPathResource("json/content-type.schema.json")
        .inputStream.use { inputStream ->
            SchemaRegistry.builder()
                .schemaRegistryConfig(
                    SchemaRegistryConfig.builder()
                        .formatAssertionsEnabled(true)
                        .build()
                )
                .build()
                .getSchema(inputStream)
        }

    fun readAndValidate(bytes: ByteArray): ContentTypeDto {
        val root = try {
            reader.readTree(bytes)
        } catch (exception: JacksonException) {
            throw exception.toImportValidationException()
        }

        if (root == null || root.isMissingNode) {
            throw ImportValidationException(
                listOf(ImportValidationError("The JSON document is empty."))
            )
        }

        // slijedi kancer kod al malo se igramo s Kotlinom :D

        schema.validate(root).takeIf { it.isNotEmpty() }?.map {
            ImportValidationError(
                message = it.message,
                path = it.instanceLocation.toString()
            )
        }?.let {
            throw ImportValidationException(it)
        }

        mutableSetOf<String>().let { seenIds ->
            root.path("fields").mapIndexedNotNull { index, field ->
                field.path("id").asString()
                    .takeIf {
                        !seenIds.add(it)
                    }?.let { id ->
                        ImportValidationError(
                            message = "Duplicate field id '$id'.",
                            path = "/fields/$index/id"
                        )
                    }
            }
        }.takeIf { it.isNotEmpty() }?.let {
            throw ImportValidationException(it)
        }

        return try {
            jsonMapper.treeToValue<ContentTypeDto>(root)
        } catch (exception: JacksonException) {
            throw exception.toImportValidationException()
        }
    }

    private fun JacksonException.toImportValidationException(): ImportValidationException =
        ImportValidationException(
            errors = listOf(
                ImportValidationError(
                    message = originalMessage,
                    line = location?.lineNr?.takeIf { it > 0 },
                    column = location?.columnNr?.takeIf { it > 0 },
                )
            ),
            cause = this
        )
}