package com.lmalecic.iis.backend.soap

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulClient
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulContentTypeDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.toDto
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.soap.contenttype.CONTENT_TYPES_NS
import com.lmalecic.iis.soap.contenttype.ContentTypeList
import com.lmalecic.iis.soap.contenttype.SearchContentTypesRequest
import com.lmalecic.iis.soap.contenttype.SearchContentTypesResponse
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlElementWrapper
import jakarta.xml.bind.annotation.XmlRootElement
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.core.io.ClassPathResource
import org.springframework.oxm.jaxb.Jaxb2Marshaller
import org.springframework.ws.server.endpoint.annotation.Endpoint
import org.springframework.ws.server.endpoint.annotation.PayloadRoot
import org.springframework.ws.server.endpoint.annotation.RequestPayload
import org.springframework.ws.server.endpoint.annotation.ResponsePayload
import org.springframework.ws.soap.server.endpoint.annotation.FaultCode
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault
import org.xml.sax.SAXParseException
import java.beans.Introspector
import java.nio.file.Files
import java.nio.file.Path
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.stream.StreamResult
import javax.xml.transform.stream.StreamSource
import javax.xml.validation.SchemaFactory
import javax.xml.xpath.XPathFactory
import javax.xml.xpath.XPathNodes
import kotlin.reflect.KClass
import kotlin.reflect.KProperty
import kotlin.reflect.jvm.javaField

@Endpoint
class ContentTypeSearchEndpoint(
    private val contentfulClient: ContentfulClient,
    @Qualifier("contentTypeSoapMarshaller")
    private val marshaller: Jaxb2Marshaller,
) {
    private val schema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
        .apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "")
            setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "")
        }.newSchema(
            arrayOf(
                StreamSource(ClassPathResource("xml/content-type.xsd").url.toExternalForm()),
                StreamSource(ClassPathResource("xml/content-types-schema.xsd").url.toExternalForm()),
            )
        )

    @PayloadRoot(namespace = CONTENT_TYPES_NS, localPart = "SearchContentTypesRequest")
    @ResponsePayload
    fun search(@RequestPayload request: SearchContentTypesRequest): SearchContentTypesResponse {
        val term = request.term.takeIf { it.isNotEmpty() } ?: throw InvalidSearchTermException("Enter a search term.")
        val records = contentfulClient.fetchContentTypes().items.mapTo(mutableListOf(), ContentfulContentTypeDto::toDto)
        val file = Files.createTempFile("content-types-", ".xml")

        try {
            marshaller.marshal(ContentTypeList(records), StreamResult(file.toFile()))
            validate(file)

            val matches = findMatches(file, term)
            return SearchContentTypesResponse(ContentTypeList(matches))
        } finally {
            Files.deleteIfExists(file)
        }
    }

    private fun validate(file: Path) {
        try {
            schema.newValidator().validate(StreamSource(file.toFile()))
        } catch (e: SAXParseException) {
            throw GeneratedXmlValidationException("Invalid Content Types XML at line ${e.lineNumber}, column ${e.columnNumber}: ${e.message}", e)
        }
    }

    private fun findMatches(file: Path, term: String): MutableList<ContentTypeDto> {
        val factory = DocumentBuilderFactory.newNSInstance().apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }

        val document = factory.newDocumentBuilder().parse(file.toFile())
        val xpath = XPathFactory.newInstance().newXPath().apply {
            this.xPathVariableResolver = { variable ->
                if (variable.localPart == "term") term else null
            }
        }

        val expression = getSearchExpressionFor(listOf("id", "name"), listOf("id", "name"))
        val matches = xpath.evaluateExpression(expression, document, XPathNodes::class.java)
        val unmarshaller = this.marshaller.jaxbContext.createUnmarshaller()

        return matches.mapTo(mutableListOf()) { node ->
            unmarshaller.unmarshal(node, ContentTypeDto::class.java).value
        }
    }

    private fun getSearchExpressionFor(rootElements: List<String>, fieldElements: List<String> = emptyList()): String {
        val predicates = buildList {
            if (rootElements.isNotEmpty()) add(rootElements.toContainsExpressionString())
            if (fieldElements.isNotEmpty()) add("${ContentTypeDto::fields.xmlElementName()}/*[${fieldElements.toContainsExpressionString()}]")
        }

        require(predicates.isNotEmpty()) { "Select at least one element to search." }

        return "/*[local-name()='${ContentTypeList::class.xmlElementName()}' and namespace-uri()='${ContentTypeList::class.xmlNamespace()}']" +
                "/${ContentTypeList::items.xmlElementName()}[${predicates.joinToString(" or ")}]"
    }

    private fun List<String>.toContainsExpressionString() = this.joinToString(" or ") { $$"contains($$it, $term)" }

    private fun KProperty<*>.xmlElementName(): String {
        val field = this.javaField ?: return this.name
        val xmlName = field.getAnnotation(XmlElementWrapper::class.java)?.name
            ?: field.getAnnotation(XmlElement::class.java)?.name
        return xmlName?.takeUnless { it == "##default" } ?: this.name
    }

    private fun KClass<*>.xmlElementName(): String {
        val root = requireNotNull(this.java.getAnnotation(XmlRootElement::class.java)) {
            "$qualifiedName must have @XmlRootElement."
        }
        return if (root.name == "##default") Introspector.decapitalize(this.java.simpleName) else root.name
    }

    private fun KClass<*>.xmlNamespace(): String {
        val root = requireNotNull(this.java.getAnnotation(XmlRootElement::class.java)) {
            "$qualifiedName must have @XmlRootElement."
        }
        return if (root.namespace == "##default") "" else root.namespace
    }
}

@SoapFault(faultCode = FaultCode.CLIENT)
private class InvalidSearchTermException(message: String): RuntimeException(message)

@SoapFault(faultCode = FaultCode.SERVER)
private class GeneratedXmlValidationException(message: String, cause: Throwable) : RuntimeException(message, cause)