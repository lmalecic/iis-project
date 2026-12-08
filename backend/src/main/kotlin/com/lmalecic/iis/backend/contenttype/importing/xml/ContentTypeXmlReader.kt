package com.lmalecic.iis.backend.contenttype.importing.xml

import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.dto.field.FieldDto
import com.lmalecic.iis.backend.contenttype.importing.exception.ImportValidationError
import com.lmalecic.iis.backend.contenttype.importing.exception.ImportValidationException
import jakarta.xml.bind.JAXBContext
import jakarta.xml.bind.UnmarshalException
import jakarta.xml.bind.ValidationEvent
import jakarta.xml.bind.util.ValidationEventCollector
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import org.xml.sax.InputSource
import org.xml.sax.SAXParseException
import javax.xml.XMLConstants
import javax.xml.parsers.SAXParserFactory
import javax.xml.transform.sax.SAXSource
import javax.xml.validation.SchemaFactory

@Component
class ContentTypeXmlReader {

    private val jaxbContext = JAXBContext.newInstance(
        ContentTypeDto::class.java,
        *FieldDto::class.sealedSubclasses.map { it.java }.toTypedArray()
    )

    private val schema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
        .apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "")
            setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "")
        }.newSchema(ClassPathResource("xml/content-type.xsd").url)

    fun readAndValidate(bytes: ByteArray): ContentTypeDto {
        val reader = SAXParserFactory.newInstance().apply {
            isNamespaceAware = true
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }.newSAXParser().xmlReader

        val collector = ValidationEventCollector()
        val unmarshaller = jaxbContext.createUnmarshaller().apply {
            schema = this@ContentTypeXmlReader.schema
            eventHandler = collector
        }

        val document = try {
            bytes.inputStream().use { input ->
                unmarshaller.unmarshal(
                    SAXSource(reader, InputSource(input)),
                    ContentTypeDto::class.java
                ).value
            }
        } catch (exception: UnmarshalException) {
            val errors = collector.validationErrors().ifEmpty {
                val cause = exception.linkedException
                val location = cause as? SAXParseException

                listOf(
                    ImportValidationError(
                        message = cause?.message ?: exception.message ?: "Could not read the XML.",
                        line = location?.lineNumber?.takeIf { it > 0 },
                        column = location?.columnNumber?.takeIf { it > 0 },
                    )
                )
            }

            throw ImportValidationException(errors, exception)
        }

        val errors = collector.validationErrors()
        if (errors.isNotEmpty()) throw ImportValidationException(errors)

        return document
    }

    private fun ValidationEventCollector.validationErrors(): List<ImportValidationError> =
        events.filter { it.severity != ValidationEvent.WARNING }
            .map { event ->
                val location = event.locator
                ImportValidationError(
                    message = event.message,
                    line = location?.lineNumber?.takeIf { it > 0 },
                    column = location?.columnNumber?.takeIf { it > 0 }
                )
            }
}