package edu.hm.severin.thesis.controller

import com.ninjasquad.springmockk.MockkBean
import edu.hm.severin.thesis.controller.MetricsController.Companion.AZURE_PATH
import edu.hm.severin.thesis.controller.MetricsController.Companion.LOKI_PATH
import edu.hm.severin.thesis.controller.MetricsController.Companion.METRICS_BASE_URL
import edu.hm.severin.thesis.controller.MetricsController.Companion.PROMETHEUS_PATH
import edu.hm.severin.thesis.model.domain.RepoAzureMonitorMetricEntity
import edu.hm.severin.thesis.model.domain.RepoLokiMetricEntity
import edu.hm.severin.thesis.model.domain.RepoPrometheusMetricEntity
import edu.hm.severin.thesis.repo.database.*
import io.mockk.every
import io.mockk.just
import io.mockk.runs
import org.intellij.lang.annotations.Language
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get
import org.springframework.restdocs.payload.FieldDescriptor
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.payload.PayloadDocumentation.responseFields
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@ContextConfiguration(classes = [MetricsControllerDocumentation.Config::class])
class MetricsControllerDocumentation : BaseDocumentation() {
    @Autowired
    private lateinit var metricsController: MetricsController

    @MockkBean
    private lateinit var metricsService: IMetricsService


    private val testAzureMetric = RepoAzureMonitorMetricEntity(
        id = 0,
        service = "Metrics",
        resourceGroup = "example-dev-westeurope",
        resourceType = "Event Hubs Namespace",
        resourceName = "example-dev-westeurope",
        metricNameSpace = "microsoft.eventhug-namespaces",
        metric = "test",
        aggregation = "Total",
        timeGrain = "auto"
    )
    private val testLokiMetric = RepoLokiMetricEntity(
        id = 0,
        metric = "{testMetric}"
    )
    private val testPrometheusMetric = RepoPrometheusMetricEntity(
        id = 0,
        metric = "{testMetric}"
    )

    @Test
    fun getAllMetrics() {
        every { metricsService.getAzureMonitorMetrics() } returns listOf(testAzureMetric)
        every { metricsService.getLokiMetrics() } returns listOf(testLokiMetric)
        every { metricsService.getPrometheusMetrics() } returns listOf(testPrometheusMetric)

        val responseFields = responseFields(arrayListOf(*describeRepoMetricEntityFields().toTypedArray()))
        mockMvc.perform(get(urlContext + METRICS_BASE_URL))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }

    @Test
    fun postNewAzure() {
        every { metricsService.add(testAzureMetric) } returns testAzureMetric
        @Language("JSON")
        val requestBody =
            """{"service": "Metrics",
                "resourceGroup": "example-dev-westeurope",
                "resourceType": "Event Hubs Namespace",
                "resourceName": "example-dev-westeurope",
                "metricNameSpace": "microsoft.eventhug-namespaces",
                "metric": "test",
                "aggregation": "Total",
                "timeGrain": "auto"}""".trimIndent()
        mockMvc.perform(
            RestDocumentationRequestBuilders.post(urlContext + METRICS_BASE_URL + AZURE_PATH)
                .content(requestBody)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields(arrayListOf(*describeRepoAzureFields("").toTypedArray()))
                )
            )
    }

    @Test
    fun postNewLoki() {
        every { metricsService.add(testLokiMetric) } returns testLokiMetric
        @Language("JSON")
        val requestBody = """{"metric": "{testMetric}"}"""
        mockMvc.perform(
            RestDocumentationRequestBuilders.post(urlContext + METRICS_BASE_URL + LOKI_PATH)
                .content(requestBody)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields(arrayListOf(*describeRepoLokiFields("").toTypedArray()))
                )
            )
    }

    @Test
    fun postNewProm() {
        every { metricsService.add(testPrometheusMetric) } returns testPrometheusMetric
        @Language("JSON")
        val requestBody =
            """{"metric": "{testMetric}"}""".trimIndent()
        mockMvc.perform(
            RestDocumentationRequestBuilders.post(urlContext + METRICS_BASE_URL + PROMETHEUS_PATH)
                .content(requestBody)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields(arrayListOf(*describeRepoPromFields("").toTypedArray()))
                )
            )
    }

    @Test
    fun deleteAzure() {
        every { metricsService.remove(testAzureMetric) } returns Unit
        @Language("JSON")
        val requestBody =
            """{"service" : "Metrics",
                "resourceGroup" : "example-dev-westeurope",
                "resourceType" : "Event Hubs Namespace",
                "resourceName" : "example-dev-westeurope",
                "metricNameSpace" : "microsoft.eventhug-namespaces",
                "metric" : "test",
                "aggregation" : "Total",
                "timeGrain" : "auto"}""".trimIndent()
        mockMvc.perform(
            RestDocumentationRequestBuilders.delete(urlContext + METRICS_BASE_URL + AZURE_PATH)
                .content(requestBody)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields(arrayListOf(*describeRepoAzureFields("").toTypedArray()))
                )
            )
    }

    @Test
    fun deleteLoki() {
        every { metricsService.remove(testLokiMetric) } just runs
        @Language("JSON")
        val requestBody = """{"metric": "{testMetric}"}"""
        mockMvc.perform(
            RestDocumentationRequestBuilders.delete(urlContext + METRICS_BASE_URL + LOKI_PATH)
                .content(requestBody)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields(arrayListOf(*describeRepoLokiFields("").toTypedArray()))
                )
            )
    }

    @Test
    fun deleteProm() {
        every { metricsService.remove(testPrometheusMetric) } just runs
        @Language("JSON")
        val requestBody = """{"metric": "{testMetric}"}"""
        mockMvc.perform(
            RestDocumentationRequestBuilders.delete(urlContext + METRICS_BASE_URL + PROMETHEUS_PATH)
                .content(requestBody)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields(arrayListOf(*describeRepoPromFields("").toTypedArray()))
                )
            )
    }

    @Test
    fun getShutdown() {
        every { metricsService.getAzureMonitorMetrics() } returns listOf(testAzureMetric)
        every { metricsService.getLokiMetrics() } returns listOf(testLokiMetric)
        every { metricsService.getPrometheusMetrics() } returns listOf(testPrometheusMetric)

        val responseFields = responseFields(arrayListOf(*describeRepoMetricEntityFields().toTypedArray()))
        mockMvc.perform(get(urlContext + METRICS_BASE_URL))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }

    private fun describeRepoMetricEntityFields(): List<FieldDescriptor> {
        return listOf(
            *describeRepoAzureFields("azure.[].").toTypedArray(),
            *describeRepoLokiFields("loki.[].").toTypedArray(),
            *describeRepoPromFields("prometheus.[].").toTypedArray(),
            fieldWithPath("azure").type(JsonFieldType.ARRAY)
                .description("all saved azure metrics (saved under resources/metrics)"),
            fieldWithPath("loki").type(JsonFieldType.ARRAY)
                .description("all saved loki metrics (saved under resources/metrics)"),
            fieldWithPath("prometheus").type(JsonFieldType.ARRAY)
                .description("all saved prometheus metrics (saved under resources/metrics)")
        )
    }

    private fun describeRepoLokiFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun lokiField(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            lokiField("id").type(JsonFieldType.NUMBER).description("ID of the loki metric"),
            lokiField("metric").type(JsonFieldType.STRING).description("the queried loki metric"),
        )
    }

    private fun describeRepoPromFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun prometheusField(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            prometheusField("id").type(JsonFieldType.NUMBER).description("ID of the prometheus metric"),
            prometheusField("metric").type(JsonFieldType.STRING).description("the queried prometheus metric"),
        )
    }

    private fun describeRepoAzureFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun azureField(field: String) = fieldWithPath("$prefix$field")

        return mutableListOf(
            azureField("id").type(JsonFieldType.NUMBER).description("ID of the azure metric"),
            azureField("service").type(JsonFieldType.STRING).description("descriptor of the type of data"),
            azureField("resourceGroup").type(JsonFieldType.STRING).description("resource group of this Azure instance"),
            azureField("resourceType").type(JsonFieldType.STRING).description("resource type of the queried metric"),
            azureField("resourceName").type(JsonFieldType.STRING).description("resource name of the queried metric"),
            azureField("metricNameSpace").type(JsonFieldType.STRING).description("name space of the selected metric"),
            azureField("metric").type(JsonFieldType.STRING).description("name of the queried metric"),
            azureField("aggregation").type(JsonFieldType.STRING)
                .description("data aggregation (most of the time either Total or Average)"),
            azureField("timeGrain").type(JsonFieldType.STRING)
                .description("time Grain of the query (most of the time Auto)"),
        )
    }

    @Configuration
    internal class Config {
        @Bean
        fun metricsController(
            @Suppress("SpringJavaInjectionAutowiringInspection") metricsService: IMetricsService
        ) = MetricsController(metricsService)
    }

    override fun getControllers(): Array<Any> {
        return arrayOf(metricsController)
    }
}