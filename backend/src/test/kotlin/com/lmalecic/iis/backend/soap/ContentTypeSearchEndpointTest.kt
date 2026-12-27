package com.lmalecic.iis.backend.soap

import com.lmalecic.iis.backend.config.ContentTypeSoapConfiguration
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulClient
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulContentTypeDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulContentTypeSysDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulContentTypesResponse
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulSymbolFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulTextFieldDto
import com.lmalecic.iis.soap.contenttype.CONTENT_TYPES_NS
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import org.springframework.ws.config.annotation.EnableWs
import org.springframework.ws.soap.SoapMessage
import org.springframework.ws.test.server.MockWebServiceClient
import org.springframework.ws.test.server.RequestCreators.withPayload
import org.springframework.ws.test.server.ResponseMatchers.clientOrSenderFault
import org.springframework.ws.test.server.ResponseMatchers.noFault
import org.springframework.ws.test.server.ResponseMatchers.serverOrReceiverFault
import org.springframework.ws.test.server.ResponseMatchers.xpath
import org.springframework.xml.transform.StringSource

@SpringJUnitConfig(ContentTypeSearchEndpointTest.SoapTestConfig::class)
class ContentTypeSearchEndpointTest @Autowired constructor(context: ApplicationContext) {
    @Configuration(proxyBeanMethods = false)
    @EnableWs
    @Import(ContentTypeSearchEndpoint::class, ContentTypeSoapConfiguration::class)
    class SoapTestConfig

    @MockitoBean
    private lateinit var contentfulClient: ContentfulClient

    private val client = MockWebServiceClient.createClient(context)
    private val namespaces = mapOf("ct" to CONTENT_TYPES_NS)
    private val collection = "/ct:SearchContentTypesResponse/ct:contentTypes"
    private val records = "$collection/contentType"

    private val article = ContentfulContentTypeDto(
        sys = ContentfulContentTypeSysDto("article"),
        name = "News Story",
        fields = listOf(
            ContentfulSymbolFieldDto(id = "author", name = "Author"),
            ContentfulTextFieldDto(id = "bodyText", name = "Editor's notes"),
        ),
    )
    private val author = ContentfulContentTypeDto(
        sys = ContentfulContentTypeSysDto("authorProfile"),
        name = "Writer",
        fields = emptyList(),
    )

    @ParameterizedTest
    @ValueSource(strings = ["article", "Story", "bodyText", "Editor's"])
    fun `matches the content type or its second field and returns both fields`(term: String) {
        stubContentful(article, author)

        search(term)
            .andExpect(noFault())
            .andExpect(xpath("count($records)", namespaces).evaluatesTo(1))
            .andExpect(xpath("$records/id", namespaces).evaluatesTo("article"))
            .andExpect(xpath("$records/fields/symbolField/id", namespaces).evaluatesTo("author"))
            .andExpect(xpath("$records/fields/textField/name", namespaces).evaluatesTo("Editor's notes"))
    }

    @Test
    fun `returns all matching content types once when a term matches several elements`() {
        stubContentful(article, author)

        search("author")
            .andExpect(noFault())
            .andExpect(xpath("count($records)", namespaces).evaluatesTo(2))
            .andExpect(xpath("$records[id='article']", namespaces).exists())
            .andExpect(xpath("$records[id='authorProfile']", namespaces).exists())
    }

    @Test
    fun `returns an empty collection when nothing matches`() {
        stubContentful(article, author)

        search("missing")
            .andExpect(noFault())
            .andExpect(xpath(collection, namespaces).exists())
            .andExpect(xpath("count($records)", namespaces).evaluatesTo(0))
    }

    @Test
    fun `rejects an empty term before fetching content types`() {
        search("").andExpect(clientOrSenderFault("Enter a search term."))

        Mockito.verifyNoInteractions(contentfulClient)
    }

    @Test
    fun `reports a validation fault even when the invalid record would not match`() {
        stubContentful(article, author.copy(name = ""))

        search("article")
            .andExpect(serverOrReceiverFault())
            .andExpect { _, response ->
                val reason = (response as SoapMessage).soapBody.fault?.faultStringOrReason
                assertThat(reason).contains("Invalid Content Types XML at line", "column")
            }
    }

    private fun stubContentful(vararg items: ContentfulContentTypeDto) {
        Mockito.`when`(contentfulClient.fetchContentTypes()).thenReturn(
            ContentfulContentTypesResponse(total = items.size, skip = 0, limit = 100, items = items.toList())
        )
    }

    private fun search(term: String) = client.sendRequest(
        withPayload(
            StringSource(
                """
                <ct:SearchContentTypesRequest xmlns:ct="$CONTENT_TYPES_NS">
                    <ct:term>$term</ct:term>
                </ct:SearchContentTypesRequest>
                """.trimIndent()
            )
        )
    )
}
