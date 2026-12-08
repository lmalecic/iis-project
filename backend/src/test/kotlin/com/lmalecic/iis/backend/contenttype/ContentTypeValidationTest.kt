package com.lmalecic.iis.backend.contenttype

import com.lmalecic.iis.backend.contenttype.importing.xml.ContentTypeXmlReader
import com.lmalecic.iis.backend.contenttype.importing.exception.ImportValidationException
import com.lmalecic.iis.backend.contenttype.importing.json.ContentTypeJsonReader
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.io.ClassPathResource
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@SpringBootTest
class ContentTypeValidationTest @Autowired constructor(
    private val xmlReader: ContentTypeXmlReader,
    private val jsonReader: ContentTypeJsonReader,
) {

    private val validXmlBytes = ClassPathResource("content-type-valid.xml").contentAsByteArray
    private val invalidXmlBytes = ClassPathResource("content-type-invalid.xml").contentAsByteArray
    private val validJsonBytes = ClassPathResource("content-type-valid.json").contentAsByteArray
    private val invalidJsonBytes = ClassPathResource("content-type-invalid.json").contentAsByteArray

    @Test
    fun `should read and validate XML successfully`() {
        xmlReader.readAndValidate(validXmlBytes)
    }

    @Test
    fun `should read and fail XML validation`() {
        val exception = assertFailsWith<ImportValidationException> {
            xmlReader.readAndValidate(invalidXmlBytes)
        }

        assertTrue(exception.errors.isNotEmpty(), "Expected validation to fail")
    }

    @Test
    fun `should read and validate JSON successfully`() {
        jsonReader.readAndValidate(validJsonBytes)
    }

    @Test
    fun `should read and fail JSON validation`() {
        val exception = assertFailsWith<ImportValidationException> {
            jsonReader.readAndValidate(invalidJsonBytes)
        }

        assertTrue(exception.errors.isNotEmpty(), "Expected validation to fail")
    }
}
