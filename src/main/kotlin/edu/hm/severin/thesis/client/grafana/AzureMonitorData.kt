package edu.hm.severin.thesis.client.grafana

import edu.hm.severin.thesis.model.domain.DomainDataAzureMonitor
import edu.hm.severin.thesis.model.domain.LoggerEnum
import edu.hm.severin.thesis.model.external.grafana.AMRequestBody
import edu.hm.severin.thesis.model.external.grafana.AzureMonitor
import edu.hm.severin.thesis.model.external.grafana.GrafanaConverter
import edu.hm.severin.thesis.model.external.grafana.QueriesItem
import edu.hm.severin.thesis.network.*
import edu.hm.severin.thesis.network.grafana.IAPIAzureMonitor
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.net.SocketTimeoutException

/**
 * Create Azure Monitor data instance
 *
 * @param props Properties containing URLS and Calls of Grafana Api
 * @param secretProperties Properties containing needed secrets
 */
@Service
class AzureMonitorData(
    props: ConfigGrafanaUrlProperties,
    secretProperties: ConfigSecretProperties
) :
    IAMData {
    private var isProd = false
    private var proxyIndex = -1
    private val _prop = props
    private val _secret = secretProperties
    private var _response = listOf<DomainDataAzureMonitor>()

    private val logger = KotlinLogging.logger { }
    private val loggingString = "Received response for: "

    override fun postQuery(query: AMRequestBody): List<DomainDataAzureMonitor> {
        requestApi(query)
        return _response
    }

    override fun createRequestItem(azureQuery: AzureMonitor): QueriesItem {
        val subscription = if (isProd) _secret.prodSubscription else _secret.testSubscription
        return QueriesItem(
            intervalMs = 2000,
            maxDataPoints = 1860,
            datasourceId = proxyIndex,
            refId = "A",
            subscription = subscription,
            azureMonitor = azureQuery,
            queryType = "Azure Monitor"
        )
    }

    /**
     * Request api of Azure Monitor instance
     *
     * @param query AMRequestBody with all query parameters
     */
    private fun requestApi(query: AMRequestBody) {
        runBlocking {
            try {
                val result = getClient().postQuery(query).execute()
                if (result.isSuccessful) {
                    logger.debug { LoggerEnum.AZURE.logPrefix + loggingString + query.queries }

                    _response = GrafanaConverter.convertAMResponseToDomainDataAzureMonitor(result.body()!!, query)
                } else
                    logger.debug { LoggerEnum.AZURE.logPrefix + "FAILURE. " + result + "for metric ${query.queries}" }
            }catch (e:SocketTimeoutException){
                logger.debug { LoggerEnum.AZURE.logPrefix + "Socket timed out for $query" }
            }
        }
    }

    override fun toString(): String {
        return "AMData(isProd=$isProd, proxy=$proxyIndex)"
    }

    /**
     * Get client for loading Loki data
     *
     * @return client with correct proxy and instance
     */
    private fun getClient(): IAPIAzureMonitor {
        return if (isProd) APIClientFactory().getInstance(
            urlBuilder(
                _prop.baseProd,
                _prop.azureMonitorExt
            ), _secret.prodApiKey
        )
            .create(
                IAPIAzureMonitor::class.java
            )
        else APIClientFactory().getInstance(
            urlBuilder(
                _prop.baseTest,
                _prop.azureMonitorExt
            ), _secret.testApiKey
        ).create(
            IAPIAzureMonitor::class.java
        )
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
     * Set proxy of Loki data source
     *
     * @param proxyIndex Int, declares under which proxy the loki data runs
     */
    fun setProxy(proxyIndex: Int) {
        this.proxyIndex = proxyIndex
    }

    /**
     * Get prod
     *
     * @return isProd
     */
    override fun getIsProd(): Boolean {
        return isProd
    }
}