package edu.hm.severin.thesis.controller

import com.ninjasquad.springmockk.MockkBean
import edu.hm.severin.thesis.client.evaluation.IEvaluationService
import edu.hm.severin.thesis.controller.EvaluationController.Companion.AZURE_PATH
import edu.hm.severin.thesis.controller.EvaluationController.Companion.DATA_PATH
import edu.hm.severin.thesis.controller.EvaluationController.Companion.EVALUATION_PATH
import edu.hm.severin.thesis.controller.EvaluationController.Companion.EVALUATION_TIME_PATH
import edu.hm.severin.thesis.controller.EvaluationController.Companion.EVAL_BASE_URL
import edu.hm.severin.thesis.controller.EvaluationController.Companion.LOKI_PATH
import edu.hm.severin.thesis.controller.EvaluationController.Companion.PROMETHEUS_PATH
import edu.hm.severin.thesis.model.domain.*
import edu.hm.severin.thesis.repo.database.IComparisonDaoService
import io.mockk.InternalPlatformDsl.toArray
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
import org.springframework.restdocs.payload.FieldDescriptor
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.payload.PayloadDocumentation.responseFields
import org.springframework.restdocs.request.RequestDocumentation.*
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@ContextConfiguration(classes = [EvaluationControllerDocumentation.Config::class])
class EvaluationControllerDocumentation : BaseDocumentation() {
    @Autowired
    private lateinit var controller: EvaluationController

    @MockkBean
    private lateinit var evaluationService: IEvaluationService

    @MockkBean(relaxed = true)
    private lateinit var database: IComparisonDaoService

    private val testPrometheusMetric = DomainDataPrometheusMetric(
        application = "plattform-application",
        endpoint = "http",
        job = "plattform-application-job",
        pod = "pod-id"
    )
    private val testPrometheusAlert = DomainDataPrometheusAlert(
        alertName = "ALERT",
        alertState = "pending",
        severity = "Warning"
    )
    private val testPrometheusFailure = DomainDataPrometheusFailure(
        endpoint = "http",
        job = "plattform-application-job",
        failureType = "iot hub not updated correctly",
        pod = "pod-id",
        scope = "management"
    )
    private val testPrometheusIot = DomainDataPrometheusIot(
        dataset = "dataset/application",
        application = "plattform-application",
        endpoint = "http",
        error = "Dataset malformed",
        exception = "exception",
        edgeDevice = "edge-device-id"
    )
    private val testPrometheusKafka = DomainDataPrometheusKafka(
        application = "plattform-application",
        endpoint = "http",
        clientId = "plattform-application-client-id",
        topic = "kafka-topic",
        job = "plattform-application-job"
    )
    private val testPrometheus = DomainDataPrometheus(
        type = "Metric",
        metricName = "testingname",
        container = "container",
        values = setOf(Pair(1678968353090, 22.3f)),
        alert = null,
        failure = null,
        iot = null,
        metric = null,
        kafka = null
    )
    private val testAzureMonitor = DomainDataAzureMonitor(
        type = "Metric",
        metricName = "example-dev-westeurope",
        metricNameSpace = "microsoft.eventhub-namespaces",
        valueFrame = "frame",
        link = "link to azure monitor",
        values = listOf(Pair(1678968353090, 12358654))
    )
    private val testLoki = RepoLokiMatch(
        type = "Metric",
        application = "plattform-application",
        job = "plattform-application-job",
        filename = "filename in database",
        time = 1678968353090,
        isProd = true,
        log = "this is an example log entry"
    )
    private val testComparisonInstanceData = RepoComparisonInstanceData(
        isProd = null,
        azure = mutableListOf(testAzureMonitor),
        loki = mutableListOf(testLoki),
        prometheus = mutableListOf(
            testPrometheus.copy(alert = testPrometheusAlert),
            testPrometheus.copy(failure = testPrometheusFailure),
            testPrometheus.copy(iot = testPrometheusIot),
            testPrometheus.copy(metric = testPrometheusMetric),
            testPrometheus.copy(kafka = testPrometheusKafka)
        )
    )
    private val testInstanceData = ComparisonInstanceData(
        time = 1234,
        data = testComparisonInstanceData
    )
    @Language("JSON")
    private val requestBodyInstance = """{
            "azure" : [{
                "type" : "Metric",
                "metricName" : "example-dev-westeurope",
                "metricNameSpace" : "microsoft.eventhub-namespaces",
                "valueFrame" : "frame",
                "link" : "link to azure monitor",
                "values" : [{"first": 1678968353090, "second":12358654}]
            }],
            "loki" : [{
                "type" : "Metric",
                "application" : "plattform-application",
                "job" : "plattform-application-job",
                "filename" : "filename in database",
                "time" : 1678968353090,
                "isProd" : true,
                "log" : "this is an example log entry"
            }],
            "prometheus" : [{
                "type" : "Metric",
                "metricName" : "testingname",
                "container" : "container",
                "values" : [{"first":1678968353090, "second":22.3}],
                "alert" : {
                		"alertName": "ALERT",
                		"alertState": "pending",
                		"severity": "Warning"
                	},
                "failure" : null,
                "iot" : null,
                "metric" : null,
                "kafka" : null
            }]
            }
        """.trimIndent()
    @Language("JSON")
    private val requestLoki = """{
                "type" : "Metric",
                "application" : "plattform-application",
                "job" : "plattform-application-job",
                "filename" : "filename in database",
                "time" : 1678968353090,
                "isProd" : true,
                "log" : "this is an example log entry"
            }
        """.trimIndent()
    @Language("JSON")
    private val requestProm = """{
                	"type": "Metric",
                	"metricName": "testingname",
                	"container": "container",
                	"values": [
                		{
                			"first": 1678968353090,
                			"second": 22.3
                		}
                	],
                	"alert": {
                		"alertName": "ALERT",
                		"alertState": "pending",
                		"severity": "Warning"
                	},
                	"failure": null,
                	"iot": null,
                	"metric": null,
                	"kafka": null
                }""".trimIndent()
    @Language("JSON")
    private val requestAzure = """{
                "type" : "Metric",
                "metricName" : "example-dev-westeurope",
                "metricNameSpace" : "microsoft.eventhub-namespaces",
                "valueFrame" : "frame",
                "link" : "link to azure monitor",
                "values" : [{"first":1678968353090, "second":12358654}]
            }
        """.trimIndent()

    @Test
    fun getEvaluation() {
        every { evaluationService.compare() } returns testComparisonInstanceData

        val responseFields =
            responseFields(
                arrayListOf(
                    *describeInstanceData().toTypedArray(),
                    *describeAzureFields("azure.[].").toTypedArray(),
                    *describeLokiFields("loki.[].").toTypedArray(),
                    *describePrometheusFields("prometheus.[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + EVAL_BASE_URL + EVALUATION_PATH)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )

    }

    @Test
    fun getEvaluationByTime() {
        every { evaluationService.compareByTime() } returns listOf(testInstanceData)

        val responseFields =
            responseFields(
                arrayListOf(
                    *describeData("[].").toTypedArray(),
                    *describeInstanceData("[].data.").toTypedArray(),
                    *describeAzureFields("[].data.azure.[].").toTypedArray(),
                    *describeLokiFields("[].data.loki.[].").toTypedArray(),
                    *describePrometheusFields("[].data.prometheus.[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + EVAL_BASE_URL + EVALUATION_TIME_PATH)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )

    }

    @Test
    fun getEvaluationWithParam() {
        every { evaluationService.compare() } returns testComparisonInstanceData

        val responseFields =
            responseFields(
                arrayListOf(
                    *describeInstanceData().toTypedArray(),
                    *describeAzureFields("azure.[].").toTypedArray(),
                    *describeLokiFields("loki.[].").toTypedArray(),
                    *describePrometheusFields("prometheus.[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + EVAL_BASE_URL + EVALUATION_PATH)
                .queryParam("startTime", "1678446060")
                .queryParam("endTime", "1678446060")
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    queryParameters(
                        parameterWithName("startTime").description("start time for fetching data in epoch seconds"),
                        parameterWithName("endTime").description("end time for fetching data in epoch seconds")
                    ),
                    responseFields
                )
            )

    }

    @Test
    fun getEvaluationWithParamByTime() {
        every { evaluationService.compareByTime() } returns listOf(testInstanceData)

        val responseFields =
            responseFields(
                arrayListOf(
                    *describeData("[].").toTypedArray(),
                    *describeInstanceData("[].data.").toTypedArray(),
                    *describeAzureFields("[].data.azure.[].").toTypedArray(),
                    *describeLokiFields("[].data.loki.[].").toTypedArray(),
                    *describePrometheusFields("[].data.prometheus.[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + EVAL_BASE_URL + EVALUATION_TIME_PATH)
                .queryParam("startTime", "1678446060")
                .queryParam("endTime", "1678446060")
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    queryParameters(
                        parameterWithName("startTime").description("start time for fetching data in epoch seconds"),
                        parameterWithName("endTime").description("end time for fetching data in epoch seconds")
                    ),
                    responseFields
                )
            )

    }

    // database ---------------------
    @Test
    fun getAllSavedData(){
        every { database.getAllData() } returns testComparisonInstanceData

        val responseFields =
            responseFields(
                arrayListOf(
                    *describeInstanceData().toTypedArray(),
                    *describeAzureFields("azure.[].").toTypedArray(),
                    *describeLokiFields("loki.[].").toTypedArray(),
                    *describePrometheusFields("prometheus.[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + EVAL_BASE_URL + DATA_PATH)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }
    @Test
    fun postData(){
        every { database.add(eq(testComparisonInstanceData)) } returns testComparisonInstanceData
        val responseFields =
            responseFields(
                arrayListOf(
                    *describeInstanceData().toTypedArray(),
                    *describeAzureFields("azure.[].").toTypedArray(),
                    *describeLokiFields("loki.[].").toTypedArray(),
                    *describePrometheusFields("prometheus.[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.post(urlContext + EVAL_BASE_URL + DATA_PATH)
                .content(requestBodyInstance)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }
    @Test
    fun deleteData(){
        every { database.remove(eq(testComparisonInstanceData)) } just runs
        val responseFields =
            responseFields(
                arrayListOf(
                    *describeInstanceData().toTypedArray(),
                    *describeAzureFields("azure.[].").toTypedArray(),
                    *describeLokiFields("loki.[].").toTypedArray(),
                    *describePrometheusFields("prometheus.[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.delete(urlContext + EVAL_BASE_URL + DATA_PATH)
                .content(requestBodyInstance)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
    }

    @Test
    fun getLokiData(){
        every { database.getLokiData() } returns listOf(testLoki)

        val responseFields =
            responseFields(
                arrayListOf(
                    *describeLokiFields(".[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + EVAL_BASE_URL + DATA_PATH + LOKI_PATH)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }
    @Test
    fun postLokiData(){
        every { database.add(testLoki) } returns testLoki
        val responseFields =
            responseFields(
                arrayListOf(
                    *describeLokiFields("").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.post(urlContext + EVAL_BASE_URL + DATA_PATH + LOKI_PATH)
                .content(requestLoki)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }
    @Test
    fun deleteLokiData(){
        every { database.remove(testLoki) } just runs
        mockMvc.perform(
            RestDocumentationRequestBuilders.delete(urlContext + EVAL_BASE_URL + DATA_PATH + LOKI_PATH)
                .content(requestLoki)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
    }

    @Test
    fun getAzureData(){
        every { database.getAzureData() } returns listOf(testAzureMonitor)

        val responseFields =
            responseFields(
                arrayListOf(
                    *describeAzureFields(".[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + EVAL_BASE_URL + DATA_PATH + AZURE_PATH)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }
    @Test
    fun postAzureData(){
        every { database.add(testAzureMonitor) } returns testAzureMonitor
        val responseFields =
            responseFields(
                arrayListOf(
                    *describeAzureFields("").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.post(urlContext + EVAL_BASE_URL + DATA_PATH + AZURE_PATH)
                .content(requestAzure)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }
    @Test
    fun deleteAzureData(){
        every { database.remove(testAzureMonitor) } just runs
        mockMvc.perform(
            RestDocumentationRequestBuilders.delete(urlContext + EVAL_BASE_URL + DATA_PATH + AZURE_PATH)
                .content(requestAzure)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
    }

    @Test
    fun getPromData(){
        every { database.getPrometheusData() } returns listOf(testPrometheus)

        val responseFields =
            responseFields(
                arrayListOf(
                    *describePrometheusFields(".[].").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.get(urlContext + EVAL_BASE_URL + DATA_PATH + PROMETHEUS_PATH)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }
    @Test
    fun postPromData(){
        every { database.add(eq(testPrometheus)) } returns testPrometheus
        val responseFields =
            responseFields(
                arrayListOf(
                    *describePrometheusFields("").toTypedArray()
                )
            )
        mockMvc.perform(
            RestDocumentationRequestBuilders.post(urlContext + EVAL_BASE_URL + DATA_PATH + PROMETHEUS_PATH)
                .content(requestProm)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andDo(
                documentationHandler.document(
                    responseFields
                )
            )
    }
    @Test
    fun deletePromData(){
        every { database.remove(eq(testPrometheus)) } just runs
        mockMvc.perform(
            RestDocumentationRequestBuilders.delete(urlContext + EVAL_BASE_URL + DATA_PATH + PROMETHEUS_PATH)
                .content(requestProm)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
    }


    private fun describeInstanceData(prefix: String = ""): List<FieldDescriptor> {
        fun field(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            field("isProd").type(JsonFieldType.BOOLEAN)
                .description("Describing wich instance the data came from, null if it is a comparison").optional(),
            field("azure").type(JsonFieldType.ARRAY).description("Possible azure metrics").optional(),
            field("loki").type(JsonFieldType.ARRAY).description("Possible loki metrics").optional(),
            field("prometheus").type(JsonFieldType.ARRAY).description("Possible prometheus metrics").optional()
        )
    }
    private fun describeData(prefix: String = ""): List<FieldDescriptor> {
        fun field(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            field("time").type(JsonFieldType.NUMBER)
                .description("Describing the time of this data in epoch seconds").optional(),
            field("data").type(JsonFieldType.OBJECT).description("Collected data").optional()
        )
    }

    private fun describeAzureFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun azureField(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            azureField("id").type(JsonFieldType.NUMBER).description("ID of the Azure Monitor comparison").optional(),
            azureField("type").type(JsonFieldType.STRING)
                .description("Type of the comparisons, usually \"metric-comparison\"").optional(),
            azureField("metricNameSpace").type(JsonFieldType.STRING).description("name space of the selected metric")
                .optional(),
            azureField("metricName").type(JsonFieldType.STRING).description("name of the azure data").optional(),
            azureField("valueFrame").type(JsonFieldType.STRING).description("type of the data being recorded")
                .optional(),
            azureField("link").type(JsonFieldType.STRING).description("link to the azure monitor value").optional(),
            azureField("values").type(JsonFieldType.ARRAY)
                .description("all compared values").optional(),
            azureField("values.[].first").type(JsonFieldType.NUMBER)
                .description("timestamp in epoch seconds").optional(),
            azureField("values.[].second").type(JsonFieldType.NUMBER)
                .description("compared metrics as (testing - production))").optional(),

            )
    }

    private fun describeLokiFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun lokiField(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            lokiField("id").type(JsonFieldType.NUMBER).description("ID of the Loki comparison").optional(),
            lokiField("type").type(JsonFieldType.STRING)
                .description("Type of the comparison, usually \"log-comparison\"").optional(),
            lokiField("time").type(JsonFieldType.NUMBER).description("timestamp of the comparison in epoch seconds")
                .optional(),
            lokiField("isProd").type(JsonFieldType.BOOLEAN)
                .description("Shows if the data is from production or from testing").optional(),
            lokiField("application").type(JsonFieldType.STRING).description("Application the log comes from")
                .optional(),
            lokiField("job").type(JsonFieldType.STRING).description("Job the log focuses on").optional(),
            lokiField("filename").type(JsonFieldType.STRING).description("name of the file the log is saved in")
                .optional(),
            lokiField("log").type(JsonFieldType.STRING).description("text of the log").optional()
        )
    }

    private fun describePrometheusFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun prometheusField(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            prometheusField("id").type(JsonFieldType.NUMBER).description("ID of the Prometheus comparison").optional(),
            prometheusField("type").type(JsonFieldType.STRING)
                .description("Type of the comparison: can be either: metric-comparison, failure-comparison, alert-comparison, iot-comparison, kafka-comparison ")
                .optional(),
            prometheusField("metricName").type(JsonFieldType.STRING).description("Name of the compared metric")
                .optional(),
            prometheusField("container").type(JsonFieldType.STRING).description("Container the metric runs in")
                .optional(),
            prometheusField("values").type(JsonFieldType.ARRAY)
                .description("Values in the form of Pairs").optional(),
            prometheusField("alert").type(JsonFieldType.OBJECT)
                .description("Contains more data, if the entry is an alert").optional(),
            prometheusField("failure").type(JsonFieldType.OBJECT)
                .description("Contains more data, if the entry is a failure").optional(),
            prometheusField("iot").type(JsonFieldType.OBJECT)
                .description("Contains more data, if the entry is an iot metric").optional(),
            prometheusField("metric").type(JsonFieldType.OBJECT)
                .description("Contains more data, if the entry is a general metric").optional(),
            prometheusField("kafka").type(JsonFieldType.OBJECT)
                .description("Contains more data, if the entry is a kafka metric").optional(),
            prometheusField("values.[].first").type(JsonFieldType.NUMBER).description("Timestamp in epoch seconds")
                .optional(),
            prometheusField("values.[].second").type(JsonFieldType.NUMBER)
                .description("Values as (testing - production)").optional(),
            *describePrometheusIOTFields("${prefix}.iot.").toTypedArray(),
            *describePrometheusFailureFields("${prefix}.failure.").toTypedArray(),
            *describePrometheusKafkaFields("${prefix}.kafka.").toTypedArray(),
            *describePrometheusMetricFields("${prefix}.metric.").toTypedArray(),
            *describePrometheusAlertsFields("${prefix}.alert.").toTypedArray()

        )
    }

    private fun describePrometheusFailureFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun field(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            field("id").type(JsonFieldType.NUMBER).description("ID of the Prometheus Failure").optional(),
            field("endpoint").type(JsonFieldType.STRING).description("Endpoint of the failure").optional(),
            field("job").type(JsonFieldType.STRING).description("Job of the metric").optional(),
            field("failureType").type(JsonFieldType.STRING).description("Type of the failure").optional(),
            field("pod").type(JsonFieldType.STRING).description("Pod the failure occurred in").optional(),
            field("scope").type(JsonFieldType.STRING).description("Scope of the failure").optional()
        )
    }

    private fun describePrometheusIOTFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun field(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            field("id").type(JsonFieldType.NUMBER).description("ID of the Prometheus IOT Metric").optional(),
            field("endpoint").type(JsonFieldType.STRING).description("Endpoint of the iot metric").optional(),
            field("dataset").type(JsonFieldType.STRING).description("Dataset of the metric").optional(),
            field("application").type(JsonFieldType.STRING).description("Application of the iot metric").optional(),
            field("error").type(JsonFieldType.STRING).description("Possible error that occurred").optional(),
            field("exception").type(JsonFieldType.STRING).description("Possible exception that occurred").optional(),
            field("edgeDevice").type(JsonFieldType.STRING).description("Identifying name of the edge device").optional()
        )
    }

    private fun describePrometheusMetricFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun field(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            field("id").type(JsonFieldType.NUMBER).description("ID of the Prometheus Metric").optional(),
            field("endpoint").type(JsonFieldType.STRING).description("Endpoint of the metric").optional(),
            field("job").type(JsonFieldType.STRING).description("Job of the metric").optional(),
            field("pod").type(JsonFieldType.STRING).description("Pod the metric happened in").optional(),
            field("application").type(JsonFieldType.STRING).description("Application of the metric").optional()
        )
    }

    private fun describePrometheusKafkaFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun field(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            field("id").type(JsonFieldType.NUMBER).description("ID of the Prometheus Kafka Metric").optional(),
            field("application").type(JsonFieldType.STRING).description("Application of the metric").optional(),
            field("endpoint").type(JsonFieldType.STRING).description("Endpoint of the metric").optional(),
            field("clientId").type(JsonFieldType.STRING).description("ID of the client that ran this metric")
                .optional(),
            field("topic").type(JsonFieldType.STRING).description("Topic of the kafka metric").optional(),
            field("job").type(JsonFieldType.STRING).description("Job of the metric").optional()
        )
    }

    private fun describePrometheusAlertsFields(
        prefix: String = ""
    ): List<FieldDescriptor> {
        fun field(field: String) = fieldWithPath("$prefix$field")
        return mutableListOf(
            field("id").type(JsonFieldType.NUMBER).description("ID of the Prometheus Kafka Metric").optional(),
            field("alertName").type(JsonFieldType.STRING).description("Alert name of the prometheus data").optional(),
            field("alertState").type(JsonFieldType.STRING).description("State of the alert").optional(),
            field("severity").type(JsonFieldType.STRING).description("Severity of the alert").optional()
        )
    }

    @Configuration
    internal class Config {
        @Bean
        fun controller(
            @Suppress("SpringJavaInjectionAutowiringInspection") evaluationService: IEvaluationService,
            @Suppress("SpringJavaInjectionAutowiringInspection") database: IComparisonDaoService
        ) = EvaluationController(evaluationService, database)
    }

    override fun getControllers(): Array<Any> = arrayOf(controller)
}