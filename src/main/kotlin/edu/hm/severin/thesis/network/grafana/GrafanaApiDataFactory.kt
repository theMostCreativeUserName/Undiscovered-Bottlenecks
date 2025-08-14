package edu.hm.severin.thesis.network.grafana


import edu.hm.severin.thesis.client.grafana.IAMData
import edu.hm.severin.thesis.client.grafana.ILokiData
import edu.hm.severin.thesis.client.grafana.IPrometheusData
import edu.hm.severin.thesis.model.domain.DataQualifierEnum
import edu.hm.severin.thesis.model.domain.LoggerEnum
import edu.hm.severin.thesis.model.domain.exceptions.GrafanaHealthException
import edu.hm.severin.thesis.model.domain.exceptions.NoAPIKeyException
import edu.hm.severin.thesis.model.external.grafana.DatasourceResponseItem
import edu.hm.severin.thesis.model.external.grafana.HealthResponse
import edu.hm.severin.thesis.network.APIClientFactory
import edu.hm.severin.thesis.network.ConfigSecretProperties
import edu.hm.severin.thesis.network.ConfigGrafanaUrlProperties
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.springframework.context.annotation.PropertySource
import org.springframework.stereotype.Service

/**
 * Creates connections for each used datasource of Grafana
 *      curently tracked: Loki, Prometheus, AzureMonitor
 *
 * @property urlProperties Properties containing URLS and Calls of Grafana Api
 * @property secretProperties Properties containing needed secrets
 * @constructor Create empty Api data factory
 */
@Service
@PropertySource("classpath:config.properties")
class GrafanaApiDataFactory(
    private val urlProperties: ConfigGrafanaUrlProperties,
    private val secretProperties: ConfigSecretProperties,
) {
    private var isProd = false

    private val logger = KotlinLogging.logger {}
    private val _client =
        if (isProd) APIClientFactory().getInstance(urlProperties.baseProd, secretProperties.prodApiKey)
            .create(
                IAPIResources::class.java
            ) else {
            APIClientFactory().getInstance(urlProperties.baseTest, secretProperties.testApiKey)
                .create(
                    IAPIResources::class.java
                )
        }
    private var _datasource: List<DatasourceResponseItem?>? = null


    /**
     * Make api data connections for each datasource, that exists
     *
     * @return Map of data source name, and its corresponding Data class
     */
    fun makeApiDataConnections(): Map<String, Any> {
        val result = mutableMapOf<String, Any>()
        val resourceNames = getDatasources()?.map { it?.name?.lowercase() }
        val namesWithProxy = getDatasources()?.map { Pair(it?.name?.lowercase(), it?.id) }
        if (resourceNames != null) {
            if (resourceNames.contains(DataQualifierEnum.AZURE_MONITOR.value)) {
                val res = IAMData.make(urlProperties, secretProperties)
                if (namesWithProxy != null) {
                    res.setProxy(namesWithProxy.first { it.first == DataQualifierEnum.AZURE_MONITOR.value }.second!!)
                }
                res.setProd(isProd)
                result[DataQualifierEnum.AZURE_MONITOR.value] = res
                logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "data source contains AM : " + res.toString() }
            }
            if (resourceNames.contains(DataQualifierEnum.LOKI.value)) {
                val res = ILokiData.make(urlProperties, secretProperties)
                if (namesWithProxy != null) {
                    res.setProxy(namesWithProxy.first { it.first == DataQualifierEnum.LOKI.value }.second!!)
                }
                res.setProd(isProd)
                result[DataQualifierEnum.LOKI.value] = res
                logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "data source contains Loki : " + res.toString() }
            }
            if (resourceNames.contains(DataQualifierEnum.PROMETHEUS.value)) {
                val res = IPrometheusData.make(urlProperties, secretProperties)
                if (namesWithProxy != null) {
                    res.setProxy(namesWithProxy.first { it.first == DataQualifierEnum.PROMETHEUS.value }.second!!)
                }
                res.setProd(isProd)
                result[DataQualifierEnum.PROMETHEUS.value] = res
                logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "data source contains Prometheus : " + res.toString() }
            }
        } else{
            logger.warn(LoggerEnum.GRAFANA_FACTORY.logPrefix + "no data sources found")
            throw NoAPIKeyException()
        }
        return result
    }

    /**
     * Get available data sources
     *
     * @return List of DatasourceResponseItems
     */
    fun getDatasources(): List<DatasourceResponseItem?>? {
        getResources()
        return _datasource
    }

    /**
     * Setter for isProd
     *
     * @param isProd Boolean, to determine which instance is currently looked at
     */
    fun setProd(isProd: Boolean) {
        this.isProd = isProd
    }

    /**
     * Get resources from Grafana-API
     *
     */
    private fun getResources() {
        checkHealth()
        var result: List<DatasourceResponseItem?>?
        runBlocking {
            result = _client.getAllDatasources().execute().body()
            _datasource = result
            logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "current data sources = " + _datasource.toString() }
        }
    }

    /**
     * Check health of Grafana instance
     *
     */
    private fun checkHealth(){
        val result: HealthResponse?
        runBlocking {
            result = _client.getHealthStatus().execute().body()
            if (result != null) {
                if (result.database == "ok")
                    logger.debug { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Grafana instance [isProd:$isProd] is healthy"}
                else
                    throw GrafanaHealthException(isProd)
            }
        }
    }
}