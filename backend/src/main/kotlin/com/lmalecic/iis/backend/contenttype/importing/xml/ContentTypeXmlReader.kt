package com.lmalecic.iis.backend.contenttype.importing.xml

import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.dto.field.FieldDto
import com.lmalecic.iis.backend.contenttype.importing.exception.ImportValidationError
import com.lmalecic.iis.backend.contenttype.importing.exception.ImportValidationException
import jakarta.xml.bind.JAXBContext
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import org.xml.sax.InputSource
import org.xml.sax.SAXException
import org.xml.sax.SAXParseException
import org.xml.sax.helpers.DefaultHandler
import javax.xml.XMLConstants
import javax.xml.parsers.SAXParserFactory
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
        val errors = mutableListOf<ImportValidationError>()
        val jaxbHandler = jaxbContext.createUnmarshaller().unmarshallerHandler

        val reader = SAXParserFactory.newInstance().apply {
            isNamespaceAware = true
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }.newSAXParser().xmlReader.apply {
            val validator = schema.newValidatorHandler().apply {
                contentHandler = jaxbHandler
                errorHandler = object : DefaultHandler() {
                    override fun error(e: SAXParseException) {
                        errors.add(e.toImportValidationError())
                        contentHandler = null
                    }

                    override fun fatalError(e: SAXParseException) {
                        error(e)
                        throw e
                    }
                }
            }

            contentHandler = validator
            errorHandler = validator.errorHandler
        }

        try {
            bytes.inputStream().use { inputStream ->
                reader.parse(InputSource(inputStream))
            }
        } catch (e: SAXException) {
            throw ImportValidationException(
                errors = errors.ifEmpty {
                    listOf(
                        (e as? SAXParseException)?.toImportValidationError()
                            ?: ImportValidationError(e.message ?: "Could not read the XML.",)
                    )
                },
                cause = e
            )
        }

        if (errors.isNotEmpty()) {
            throw ImportValidationException(errors)
        }

        return jaxbHandler.result as ContentTypeDto
    }

    private fun SAXParseException.toImportValidationError() = ImportValidationError(
        message = message ?: "Invalid XML.",
        line = lineNumber.takeIf { it > 0 },
        column = columnNumber.takeIf { it > 0 },
    )
}