package edu.hm.severin.thesis.controller

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.http.converter.ByteArrayHttpMessageConverter
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.restdocs.RestDocumentationContextProvider
import org.springframework.restdocs.RestDocumentationExtension
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.documentationConfiguration
import org.springframework.restdocs.mockmvc.RestDocumentationResultHandler
import org.springframework.restdocs.operation.preprocess.Preprocessors.*
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder

@ExtendWith(SpringExtension::class, RestDocumentationExtension::class)
abstract class GeneralBaseDocumentation {
    protected lateinit var documentationHandler: RestDocumentationResultHandler
    protected lateinit var mockMvc: MockMvc
    private val objectMapper = ObjectMapper().apply {
        configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        configure(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS, false)
        registerModule(JavaTimeModule())
        registerKotlinModule()
        disable(DeserializationFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE)
    }

    @BeforeEach
    open fun setUp(restDocumentation: RestDocumentationContextProvider) {

        documentationHandler = document(
            "{method-name}", preprocessRequest(prettyPrint()),
            preprocessResponse(prettyPrint())
        )

        val documentationConfigurer = documentationConfiguration(restDocumentation)

        documentationConfigurer.uris()
            .withScheme("https")
            .withHost("env-placeholder.DOMAIN.com")
            .withPort(443)

        mockMvc = customMockMvcInitialSetup(MockMvcBuilders.standaloneSetup(*getControllers()))
            .alwaysDo<StandaloneMockMvcBuilder>(this.documentationHandler)
            .apply<StandaloneMockMvcBuilder>(documentationConfigurer)
            .setMessageConverters(MappingJackson2HttpMessageConverter(objectMapper), ByteArrayHttpMessageConverter())
            .setControllerAdvice(*getControllerAdvice())
            .build()
    }

    protected open fun customMockMvcInitialSetup(mockMvcBuilder: StandaloneMockMvcBuilder): StandaloneMockMvcBuilder {
        return mockMvcBuilder
    }

    protected abstract fun getControllers(): Array<Any>
    protected open fun getControllerAdvice(): Array<Any> = emptyArray()
    protected abstract val urlContext: String
    protected abstract val projectName: String


    protected inline fun <reified E : Enum<E>> asciiDoc() =
        enumValues<E>().joinToString("`, `", "`", "`")


//    companion object {
//        const val OPTIONAL_PREFIX = "_(Optional)_ "
//
//        fun mandatoryField(id: String, description: String): FieldDescriptor {
//            return PayloadDocumentation.fieldWithPath(id).description(description)
//        }
//
//        fun optionalField(id: String, description: String): FieldDescriptor {
//            return PayloadDocumentation.fieldWithPath(id).description(OPTIONAL_PREFIX + description).optional()
//        }
//
//        fun mandatoryParameter(id: String, description: String): ParameterDescriptor {
//            return RequestDocumentation.parameterWithName(id).description(description)
//        }
//
//        fun optionalParameter(id: String, description: String): ParameterDescriptor {
//            return RequestDocumentation.parameterWithName(id).description(OPTIONAL_PREFIX + description).optional()
//        }
//
//        fun optionalHeader(id: String, description: String): HeaderDescriptor {
//            return HeaderDocumentation.headerWithName(id).description(OPTIONAL_PREFIX + description).optional()
//        }
//
//        fun mandatoryHeader(id: String, description: String): HeaderDescriptor {
//            return HeaderDocumentation.headerWithName(id).description(description)
//        }
//    }

}