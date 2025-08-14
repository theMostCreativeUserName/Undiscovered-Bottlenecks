package edu.hm.severin.thesis.client.grafana

import edu.hm.severin.thesis.model.domain.*
import edu.hm.severin.thesis.model.external.grafana.AMRequestBody
import edu.hm.severin.thesis.model.external.grafana.AzureMonitor
import edu.hm.severin.thesis.network.grafana.GrafanaApiDataFactory
import edu.hm.severin.thesis.repo.database.impl.MetricsService
import jakarta.transaction.Transactional
import kotlinx.coroutines.async
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Data loader to load all data from all existing data sources with all saved queries
 *
 * @constructor
 *
 * @param factory ApiDataFactory, provides connections to the data sources and creates their clients
 * @param metricsService  MetricsService, loads metrics from database
 */
@Service
@Transactional
class DataLoader(factory: GrafanaApiDataFactory, metricsService: MetricsService) : IDataLoader {

    private val _dataFactory = factory
    private val _metricsService = metricsService
    private val entryLimit = 1860
    private val logger = KotlinLogging.logger { }

    override fun getTestingData(): DomainInstanceData {
        return getData(false, LocalDateTime.now(ZoneOffset.UTC).minusHours(1), LocalDateTime.now(ZoneOffset.UTC))
    }

    override fun getTestingData(start: LocalDateTime, end: LocalDateTime): DomainInstanceData {
        return getData(false, start, end)
    }

    override fun getProdData(): DomainInstanceData {
        return getData(true, LocalDateTime.now(ZoneOffset.UTC).minusHours(1), LocalDateTime.now(ZoneOffset.UTC))
    }

    override fun getProdData(start: LocalDateTime, end: LocalDateTime): DomainInstanceData {
        return getData(true, start, end)
    }

    private fun getData(isProd: Boolean, start: LocalDateTime, end: LocalDateTime): DomainInstanceData {
        _dataFactory.setProd(isProd)
        val datasource = _dataFactory.makeApiDataConnections()
        var azureData: List<DomainDataAzureMonitor>? = null
        var prometheusData: List<DomainDataPrometheus>? = null
        var lokiData: List<DomainDataLoki>? = null

        runBlocking {
            try {
                val jobAzure = async {
                    azureData = getAzureData(
                        client = datasource[DataQualifierEnum.AZURE_MONITOR.value] as AzureMonitorData,
                        startTime = start.toInstant(ZoneOffset.UTC).toEpochMilli(),
                        endTime = end.toInstant(ZoneOffset.UTC).toEpochMilli(),
                    )
                }
                val jobPrometheus = async {
                    prometheusData = getPrometheusData(
                        client = datasource[DataQualifierEnum.PROMETHEUS.value] as PrometheusData,
                        startTime = start.toEpochSecond(ZoneOffset.UTC),
                        endTime = end.toEpochSecond(ZoneOffset.UTC),
                        steps = 30
                    )
                }
                val jobLoki = async {
                    lokiData = getLokiData(
                        client = datasource[DataQualifierEnum.LOKI.value] as LokiData,
                        start = start.toEpochSecond(ZoneOffset.UTC),
                        end = end.toEpochSecond(ZoneOffset.UTC)
                    )
                }
                joinAll(jobAzure, jobPrometheus, jobLoki)
            } catch (e: Exception) {
                logger.debug { e }
            }
        }
        return DomainInstanceData(
            isProd = true,
            azure = azureData,
            loki = lokiData,
            prometheus = prometheusData
        )
    }

    /**
     * Get loki data from Grafana API
     *
     * @param client ILokiData, to query API
     * @param start starting time of data catch as epoch seconds
     * @param end ending time of data catch as epoch seconds
     * @return List<DomainDataLoki>, queried result
     */
    private fun getLokiData(client: ILokiData, start: Long, end: Long): List<DomainDataLoki>? {
        logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Collecting Loki data..." }
        val result = mutableListOf<DomainDataLoki>()
        _metricsService.getLokiMetrics().map {
            result.addAll(
                client.query(
                    direction = DirectionsEnum.BACKWARD.value,
                    limit = entryLimit,
                    query = it.metric,
                    start = start,
                    end = end,
                    step = 5
                )
            )
        }
        return if (result.isEmpty()) null else result
    }

    /**
     * Get prometheus data from Grafana API
     *
     * @param client IPrometheusData, to query API
     * @param startTime starting time of data catch as epoch seconds
     * @param endTime ending time of data catch as epoch seconds
     * @return List<DomainDataPrometheus>, queried result
     */
    private fun getPrometheusData(
        client: IPrometheusData,
        startTime: Long,
        endTime: Long,
        steps: Int
    ): List<DomainDataPrometheus>? {
        logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Collecting Prometheus data..." }
        val result = mutableListOf<DomainDataPrometheus>()
        runBlocking {
            _metricsService.getPrometheusMetrics().forEach {
                    result.addAll(
                        client.query(
                            startTime = "$startTime",
                            endTime = "$endTime",
                            steps = steps,
                            query = it.metric
                        )
                    )
                logger.info { "!!!!!!!! $result" }

                }
        }
        return if (result.isEmpty()) null else result
    }

    /**
     * Get azure data from Grafana API
     *
     * @param client IAMData, to query API
     * @param startTime starting time of data catch as epoch milliseconds
     * @param endTime ending time of data catch as epoch milliseconds
     * @return List<DomainDataAzureMonitor>, queried result
     */
    private fun getAzureData(
        client: IAMData,
        startTime: Long,
        endTime: Long
    ): List<DomainDataAzureMonitor>? {
        logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Collecting Azure Monitor data..." }
        val result = mutableListOf<DomainDataAzureMonitor>()
        _metricsService.getAzureMonitorMetrics()
            .filter { if (client.getIsProd()) it.resourceGroup.contains("prod") else it.resourceGroup.contains("dev") }
            .map {
                AzureMonitor(
                    resourceGroup = it.resourceGroup,
                    timeGrain = it.timeGrain,
                    metricName = it.metric,
                    dimensionFilters = listOf(),
                    resourceName = it.resourceName,
                    aggregation = it.aggregation,
                    metricNamespace = it.metricNameSpace,
                    metricDefinition = it.metricNameSpace,
                    resourceType = it.resourceType
                )
            }.map {
                result.addAll(
                    client.postQuery(
                        AMRequestBody(
                            from = "$startTime",
                            to = "$endTime",
                            queries = listOf(client.createRequestItem(it))
                        )
                    )
                )
            }
        return if (result.isEmpty()) null else result
    }
}