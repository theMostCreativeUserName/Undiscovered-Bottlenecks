package edu.hm.severin.thesis.controller

import com.ninjasquad.springmockk.MockkBean
import edu.hm.severin.thesis.controller.LoadTestingController.Companion.LOAD_BASE_URL
import edu.hm.severin.thesis.controller.LoadTestingController.Companion.TOKEN_PATH
import edu.hm.severin.thesis.model.domain.DomainDataWebCallResult
import edu.hm.severin.thesis.model.domain.DomainDataWebQuery
import edu.hm.severin.thesis.model.external.web.AppTokenResponse
import edu.hm.severin.thesis.network.web.WebAPIDataFactory
import edu.hm.severin.thesis.repo.database.IMetricsService
import io.mockk.every
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.FieldDescriptor
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@ContextConfiguration(classes = [LoadTestingControllerDocumentation.Config::class])
class LoadTestingControllerDocumentation : BaseDocumentation() {
    @Autowired
    private lateinit var loadController: LoadTestingController

    @MockkBean
    private lateinit var dataFactory: WebAPIDataFactory

    private val testWebCall = listOf(
        DomainDataWebCallResult(
            elapsed = 666,
            query = DomainDataWebQuery(keyword = "example-component", operations = listOf("example Query"))
        ),
        DomainDataWebCallResult(
            elapsed = 1234,
            query = DomainDataWebQuery(keyword = "", operations = listOf("all")))
    )

    private val testToken = AppTokenResponse(
        accessToken = "access-Token",
        refreshToken = "refresh-token",
        refreshExpiresIn = 123,
        notBeforePolicy = 1,
        scope = "test-scope",
        idToken = "id",
        tokenType = "bearer",
        sessionState = "session state",
        expiresIn = 123
    )

    @Test
    fun getFullLoadTesting() {
        every { dataFactory.testApp() } returns testWebCall

        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + LOAD_BASE_URL)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    PayloadDocumentation.responseFields(arrayListOf(*describeDomainDataWebCallResult("").toTypedArray()))
                )
            )
    }

    @Test
    fun getToken() {
        every { dataFactory.getTokenTest() } returns testToken
        every { dataFactory.getTokenProd() } returns testToken

        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + LOAD_BASE_URL + TOKEN_PATH)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    PayloadDocumentation.responseFields(arrayListOf(*describeAppTokenResponse("[].").toTypedArray()))
                )
            )
    }
    private fun describeAppTokenResponse(
        prefix: String = ""
    ): List<FieldDescriptor>{
        fun field(field: String) = PayloadDocumentation.fieldWithPath("$prefix$field")
        return mutableListOf(
            field("accessToken").type(JsonFieldType.STRING).description("Keycloak Access Token providing authorization for the plattform"),
            field("refreshToken").type(JsonFieldType.STRING).description("Refresh Token of the plattform"),
            field("refreshExpiresIn").type(JsonFieldType.NUMBER).description("Active time of the refresh token in seconds"),
            field("notBeforePolicy").type(JsonFieldType.NUMBER).description("Not before Policy"),
            field("scope").type(JsonFieldType.STRING).description("Scope this token is eligible for"),
            field("sessionState").type(JsonFieldType.STRING).description("session state of the current keycloak session"),
            field("expiresIn").type(JsonFieldType.NUMBER).description("Active time of the access token in seconds"),
            field("idToken").type(JsonFieldType.STRING).description("Id of the Token"),
            field("tokenType").type(JsonFieldType.STRING).description("Type of the token, will be a Bearer token for this instance")
               )
    }

    private fun describeDomainDataWebCallResult(
        prefix: String = ""
    ): List<FieldDescriptor>{
        fun field(field: String) = PayloadDocumentation.fieldWithPath("$prefix$field")
        return mutableListOf(
            field("[0].elapsed").type(JsonFieldType.NUMBER).description("Elapsed time for this operation in ms"),
            field("[0].query").type(JsonFieldType.OBJECT).description("Query type for the run operation"),
            field("[0].query.keyword").type(JsonFieldType.STRING).description("keyword of the run operation, identifies the component that was tested"),
            field("[0].query.operations").type(JsonFieldType.ARRAY).description("Array of the run queries"),
            field("[1].elapsed").type(JsonFieldType.NUMBER).description("Elapsed time for all operations in ms"),
            field("[1].query").type(JsonFieldType.OBJECT).description("Query type for the run operation"),
            field("[1].query.keyword").type(JsonFieldType.STRING).description("keyword is left empty if all operations are tracked"),
            field("[1].query.operations").type(JsonFieldType.ARRAY).description("'all' refers to this item to be the summed up time of all run operations")
            )
    }

    @Configuration
    internal class Config {
        @Bean
        fun metricsController(
            @Suppress("SpringJavaInjectionAutowiringInspection") webAPIDataFactory: WebAPIDataFactory
        ) = LoadTestingController(webAPIDataFactory)
    }

    override fun getControllers(): Array<Any> {
        return arrayOf(loadController)
    }
}