package edu.hm.severin.thesis.client.grafana

import edu.hm.severin.thesis.model.domain.DomainDataLoki
import edu.hm.severin.thesis.model.domain.LoggerEnum
import edu.hm.severin.thesis.model.external.grafana.GrafanaConverter
import edu.hm.severin.thesis.network.*
import edu.hm.severin.thesis.network.grafana.IAPILoki
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.time.Instant

/**
 * Create Loki data instance
 *
 * @param props Properties containing URLS and Calls of Grafana Api
 * @param secretProperties Properties containing needed secrets
 */
@Service
class LokiData(
    props: ConfigGrafanaUrlProperties,
    secretProperties: ConfigSecretProperties
) :
    ILokiData {
    private var isProd = false
    private var proxyIndex = -1
    private val _prop = props
    private val _secret = secretProperties
    private var _response: List<DomainDataLoki> = listOf()

    private val logger = KotlinLogging.logger { }
    private val loggingString = "Received following data for URL %s "


    override fun query(
        direction: String,
        limit: Int,
        query: String,
        start: Long,
        end: Long,
        step: Int
    ): List<DomainDataLoki> {
        queryApiRoutine(direction, limit, query, start, end, step)
        return _response
    }

    override fun query(direction: String, limit: Int, query: String, time: Long): List<DomainDataLoki> {
        queryApiRoutine(direction, limit, query, time)
        return _response
    }

    override fun query(direction: String, limit: Int, query: String): List<DomainDataLoki> {
        queryApiRoutine(direction, limit, query)
        return _response
    }

    override fun toString(): String {
        return "LokiData(isProd=$isProd, proxy=$proxyIndex)"
    }

    private fun queryApiRoutine(direction: String, limit: Int, query: String, start: Long, end: Long, step: Int) {

        runBlocking {
            val result = getClient().getQueryRangeResponse(direction, limit, query, start, end, step).execute()
            if (result.isSuccessful) {
                logger.debug { LoggerEnum.LOKI.logPrefix + String.format(loggingString, result.raw().request.url) }
                _response = GrafanaConverter.convertLokiResponseToDomainDataLoki(result.body()!!, start)
            } else
                logger.debug { LoggerEnum.LOKI.logPrefix + "FAILURE. " + result }
        }
    }

    private fun queryApiRoutine(direction: String, limit: Int, query: String, time: Long) {
        runBlocking {
            var result = getClient().getQueryResponse(direction, limit, query, time).execute()
            if (result.isSuccessful) {
                logger.debug { LoggerEnum.LOKI.logPrefix + loggingString + result }
                _response = GrafanaConverter.convertLokiResponseToDomainDataLoki(result.body()!!, time)
            }
        }
    }

    private fun queryApiRoutine(direction: String, limit: Int, query: String) {
        runBlocking {
            var result = getClient()
                .getQueryNowResponse(direction, limit, query).execute()
            if (result.isSuccessful) {
                logger.debug { LoggerEnum.LOKI.logPrefix + loggingString + result }
                _response = GrafanaConverter.convertLokiResponseToDomainDataLoki(result.body()!!, Instant.now().epochSecond)
            }
        }
    }

    /**
     * Get client for loading Loki data
     *
     * @return client with correct proxy and instance
     */
    private fun getClient(): IAPILoki {
        return if (isProd) APIClientFactory().getInstance(
            urlBuilder(
                _prop.baseProd,
                _prop.lokiExt,
                proxyIndex
            ), _secret.prodApiKey
        )
            .create(
                IAPILoki::class.java
            )
        else APIClientFactory().getInstance(
            urlBuilder(
                _prop.baseTest,
                _prop.lokiExt,
                proxyIndex
            ), _secret.testApiKey
        ).create(
            IAPILoki::class.java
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
}
