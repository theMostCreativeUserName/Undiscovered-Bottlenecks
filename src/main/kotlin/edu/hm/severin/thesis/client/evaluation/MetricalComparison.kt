package edu.hm.severin.thesis.client.evaluation

import edu.hm.severin.thesis.model.domain.*
import kotlinx.coroutines.*

import mu.KotlinLogging

/**
 * Metrical comparison: compares Number-values of AzureMonitor and Prometheus
 *
 */
class MetricalComparison : IMetricalComparison {
    val logger = KotlinLogging.logger { }

    override fun compare(testing: DomainInstanceData, production: DomainInstanceData): RepoComparisonInstanceData =
        runBlocking {
            async { compare(false, testing, production) }
        }.getCompleted()


    override fun simplifiedCompare(
        testing: DomainInstanceData,
        production: DomainInstanceData
    ): RepoComparisonInstanceData = runBlocking {
        async { compare(true, testing, production) }
    }.getCompleted()

    private suspend fun compare(
        simple: Boolean,
        testing: DomainInstanceData,
        production: DomainInstanceData
    ): RepoComparisonInstanceData {
        var azureData: List<DomainDataAzureMonitor>? = null
        var prometheusData: List<DomainDataPrometheus>? = null

        coroutineScope {
            try {
                val jobAzure = async { azureData = compareAzure(simple, testing.azure, production.azure) }
                val jobPrometheus =
                    async { prometheusData = comparePrometheus(simple, testing.prometheus, production.prometheus) }
                joinAll(jobAzure, jobPrometheus)
            } catch (e: Exception) {
                logger.debug { e }
            }
        }
        return RepoComparisonInstanceData(
            isProd = null,
            azure = azureData?.toMutableList(),
            loki = null,
            prometheus = prometheusData?.toMutableList()
        )
    }

    /**
     * Compare azure metrics
     *
     * @param simple determines, if data should be simplified or not (meaning 0 values are removed)
     * @param testing result from testing instance
     * @param production results from production instance
     * @return list<DomainDataAzureMonitor>, where values are displayed as Pair<Timestamp, (testingValue - productionValue)>
     */
    private fun compareAzure(
        simple: Boolean,
        testing: List<DomainDataAzureMonitor>?,
        production: List<DomainDataAzureMonitor>?
    ): List<DomainDataAzureMonitor> {
        return if (testing != null && production != null) {
            logger.info { LoggerEnum.AZURE.logPrefix + "Comparing azure data..." }
            val comparison: MutableList<DomainDataAzureMonitor?> = mutableListOf()
            runBlocking {
                testing.map { domainDataAzureMonitor ->
                    launch { comparison.add(mapAzureMonitor(simple, production, domainDataAzureMonitor)) }
                }.map { it.join() }
            }
            logger.info { LoggerEnum.AZURE.logPrefix + comparison.joinToString() }
            logger.info { LoggerEnum.AZURE.logPrefix + "Comparing azure data finished" }
            if (simple) comparison.filterNotNull().filter { it.values.isNotEmpty() }
            else comparison.filterNotNull()
        } else {
            logger.warn {
                LoggerEnum.AZURE.logPrefix +
                        "Either production or testing data was not present:: prod=${production.isNullOrEmpty()}, test=${testing.isNullOrEmpty()}"
            }
            emptyList()
        }
    }

    /**
     * Compare Prometheus metrics
     *
     * @param simple determines, if data should be simplified or not (meaning 0 values are removed)
     * @param testing result from testing instance
     * @param production results from production instance
     * @return list<DomainDataPrometheus>, where values are displayed as Pair<Timestamp, (testingValue - productionValue)>
     */
    private fun comparePrometheus(
        simple: Boolean,
        testing: List<DomainDataPrometheus>?,
        production: List<DomainDataPrometheus>?
    ): List<DomainDataPrometheus> {
        if (testing != null && production != null) {
            logger.info { LoggerEnum.PROM.logPrefix + "Comparing prometheus data..." }
            val comparison: MutableList<DomainDataPrometheus> = mutableListOf()
            runBlocking {
                testing.map { domainDataAzureMonitor ->
                    launch { comparison.add(mapPrometheus(simple, production, domainDataAzureMonitor)) }
                }.map { it.join() }
            }

            logger.info { LoggerEnum.PROM.logPrefix + "Comparing prometheus data finished" }
            return if (simple) comparison.filter { it.values.isNotEmpty() } else comparison
        } else {
            logger.warn {
                LoggerEnum.AZURE.logPrefix +
                        "Either production or testing data was not present:: prod=${production.isNullOrEmpty()}, test=${testing.isNullOrEmpty()}"
            }
            return emptyList()
        }
    }

    private fun mapPrometheus(
        simple: Boolean,
        production: List<DomainDataPrometheus>,
        domainDataPrometheus: DomainDataPrometheus
    ): DomainDataPrometheus {
        val comparedProd = production.firstOrNull() {
            it.container == domainDataPrometheus.container &&
                    it.metricName == domainDataPrometheus.metricName
        }

        //logger.warn { "!!!!PROM comparing $domainDataPrometheus, and $comparedProd" }
        val prodValues = comparedProd?.values
        production.minus(comparedProd)
        val values = domainDataPrometheus.values.map {
            val comparedValues = prodValues?.firstOrNull() { pair -> pair.first == it.first }
            if (comparedValues != null) {
                Pair(it.first, compareValues(it.second, comparedValues?.second))
            } else Pair(it.first, compareValues(it.second, 0.0f))
        }.filterNot { it.second == 0f }.distinct()
        return DomainDataPrometheus(
            type = "compared-${domainDataPrometheus.type}",
            metricName = domainDataPrometheus.metricName,
            container = domainDataPrometheus.container,
            values = if (simple) values.filter { it.second != 0.toFloat() }.toSet() else values.toSet(),
            alert = domainDataPrometheus.alert,
            failure = domainDataPrometheus.failure?.copy(
                job = "${domainDataPrometheus.failure.job} - ${comparedProd?.failure?.job}",
                pod = "${domainDataPrometheus.failure.pod} - ${comparedProd?.failure?.pod}"
            ),
            iot = domainDataPrometheus.iot?.copy(
                edgeDevice = "${domainDataPrometheus.iot.edgeDevice} - ${comparedProd?.iot?.edgeDevice}"
            ),
            metric = domainDataPrometheus.metric?.copy(
                job = "${domainDataPrometheus.metric.job} - ${comparedProd?.metric?.job}",
                pod = "${domainDataPrometheus.metric.pod} - ${comparedProd?.metric?.pod}"
            ),
            kafka = domainDataPrometheus.kafka?.copy(
                job = "${domainDataPrometheus.kafka.job} - ${comparedProd?.kafka?.job}",
                clientId = "${domainDataPrometheus.kafka.clientId} - ${comparedProd?.kafka?.clientId}"
            )
        )
    }

    private fun mapAzureMonitor(
        simple: Boolean,
        production: List<DomainDataAzureMonitor>,
        domainDataAzureMonitor: DomainDataAzureMonitor
    ): DomainDataAzureMonitor? {
        val comparedProd = production.firstOrNull() { it == domainDataAzureMonitor }
        val prodValues = comparedProd?.values
        production.minus(comparedProd)
        logger.warn { "!!!!!AZURE comparing $domainDataAzureMonitor, and $comparedProd" }
        val values: List<Pair<Long?, Long?>> = domainDataAzureMonitor.values.map {
            val comparedValues = prodValues?.firstOrNull { pair -> pair.first == it.first }
            if (comparedValues != null) {
                Pair(it.first, compareValues(it.second, comparedValues.second))
            } else Pair(it.first, compareValues(it.second, 0))
        }
        return comparedProd?.let { azureMonitor ->
            DomainDataAzureMonitor(
                metricNameSpace = azureMonitor.metricNameSpace,
                metricName = comparedProd.metricName,
                valueFrame = comparedProd.valueFrame,
                link = comparedProd.link + " - " + domainDataAzureMonitor.link,
                type = "compared-Metric",
                values = if (simple) values.filter { it.second?.toInt() != 0 }.filterNotNull()
                    .distinct() else values.filterNotNull().distinct()
            )
        }
    }

    /**
     * Compare two Long values
     *
     * @param testing compared value of testing instance
     * @param production compared value of production instance
     * @return (testing - production)
     */
    private fun compareValues(testing: Long?, production: Long?): Long? {
        return if (testing == null)
            if (production == null)
                0
            else -production
        else
            if (production == null)
                testing
            else testing - production
    }

    /**
     * Compare two Float values (for decimal data)
     *
     * @param testing compared value of testing instance
     * @param production compared value of production instance
     * @return (testing - production)
     */
    private fun compareValues(testing: Float?, production: Float?): Float {
        return if (testing == null)
            if (production == null)
                0.toFloat()
            else 0 - production
        else
            if (production == null)
                testing
            else testing - production
    }

}