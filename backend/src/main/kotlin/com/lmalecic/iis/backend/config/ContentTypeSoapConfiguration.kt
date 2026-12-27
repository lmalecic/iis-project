package com.lmalecic.iis.backend.config

import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.soap.contenttype.ContentTypeList
import com.lmalecic.iis.soap.contenttype.SearchContentTypesRequest
import com.lmalecic.iis.soap.contenttype.SearchContentTypesResponse
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.oxm.jaxb.Jaxb2Marshaller
import org.springframework.ws.config.annotation.WsConfigurer
import org.springframework.ws.server.endpoint.adapter.method.MarshallingPayloadMethodProcessor
import org.springframework.ws.server.endpoint.adapter.method.MethodArgumentResolver
import org.springframework.ws.server.endpoint.adapter.method.MethodReturnValueHandler

@Configuration(proxyBeanMethods = false)
class ContentTypeSoapConfiguration {

    @Bean
    fun contentTypeSoapMarshaller(): Jaxb2Marshaller = Jaxb2Marshaller().apply {
        setClassesToBeBound(
            SearchContentTypesRequest::class.java,
            SearchContentTypesResponse::class.java,
            ContentTypeList::class.java,
            ContentTypeDto::class.java,
            *FieldDto::class.sealedSubclasses.map { it.java }.toTypedArray()
        )
    }

    @Bean
    fun contentTypeSoapConfigurer(
        @Qualifier("contentTypeSoapMarshaller")
        marshaller: Jaxb2Marshaller
    ): WsConfigurer {
        val processor = MarshallingPayloadMethodProcessor(marshaller)

        return object : WsConfigurer {
            override fun addArgumentResolvers(argumentResolvers: MutableList<MethodArgumentResolver>) {
                argumentResolvers.add(0, processor);
            }

            override fun addReturnValueHandlers(returnValueHandlers: MutableList<MethodReturnValueHandler>) {
                returnValueHandlers.add(0, processor);
            }
        }
    }
}