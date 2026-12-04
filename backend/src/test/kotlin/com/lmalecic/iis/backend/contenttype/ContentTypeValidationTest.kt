package com.lmalecic.iis.backend.contenttype

import com.lmalecic.iis.backend.contenttype.importing.xml.ContentTypeXmlReader
import com.lmalecic.iis.backend.contenttype.importing.xml.ImportValidationException
import org.junit.jupiter.api.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ContentTypeValidationTest {
    private val xmlReader: ContentTypeXmlReader = ContentTypeXmlReader()

    private val validXmlBytes = requireNotNull(
        javaClass.getResourceAsStream("/content-type-valid.xml")
    ) {
        "Missing test fixture: /content-type-valid.xml"
    }.use {
        it.readBytes()
    }

    private val invalidXmlBytes = requireNotNull(
        javaClass.getResourceAsStream("/content-type-invalid.xml")
    ) {
        "Missing test fixture: /content-type-invalid.xml"
    }.use {
        it.readBytes()
    }

    @Test
    fun `should read and validate XML successfully`() {
        xmlReader.read(validXmlBytes)
    }

    @Test
    fun `should read and fail XML validation`() {
        val exception = assertFailsWith<ImportValidationException> {
            xmlReader.read(invalidXmlBytes)
        }

        assertTrue(exception.errors.isNotEmpty(), "Expected validation to fail")
    }
}
