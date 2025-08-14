package edu.hm.severin.thesis.client.grafana

import edu.hm.severin.thesis.model.domain.DomainDataPrometheus
import edu.hm.severin.thesis.model.domain.LoggerEnum
import edu.hm.severin.thesis.model.external.grafana.GrafanaConverter
import edu.hm.severin.thesis.model.external.grafana.PrometheusResponse
import edu.hm.severin.thesis.network.*
import edu.hm.severin.thesis.network.grafana.IAPIPrometheus
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.springframework.stereotype.Service
import retrofit2.Response
import java.net.SocketTimeoutException

/**
 * Create Prometheus data instance
 *
 * @param props Properties containing URLS and Calls of Grafana Api
 * @param secretProperties Properties containing needed secrets
 */
@Service
class PrometheusData(
    props: ConfigGrafanaUrlProperties,
    secretProperties: ConfigSecretProperties
) :
    IPrometheusData {

    private var isProd = false
    private var proxyIndex = -1
    private val _prop = props
    private val _secret = secretProperties
    private var _response: List<DomainDataPrometheus> = listOf()

    private val logger = KotlinLogging.logger { }
    private val loggingString = "Received following data: "


    override fun query(startTime: String, endTime: String, steps: Int, query: String): List<DomainDataPrometheus> {
        queryRoutine(startTime, endTime, steps, query)
        return _response
    }

    override fun toString(): String {
        return "PrometheusData(isProd=$isProd, proxy=$proxyIndex)"
    }

    private fun queryRoutine(startTime: String, endTime: String, steps: Int, query: String) {
        runBlocking {
            var result: Response<PrometheusResponse?>? = null
            try {
                result =
                    getClient().getQueryResponse(startTime = startTime, endTime = endTime, steps = steps, query = query)
                        .execute()
                if (result.isSuccessful) {
                    logger.debug { LoggerEnum.PROM.logPrefix + loggingString + result }
                    _response = result.body()?.data?.let { GrafanaConverter.convertPromDataToDomainDataPrometheus(it) }!!
                } else {
                    logger.debug { LoggerEnum.PROM.logPrefix + "Data couldn't be loaded: " + result }
                }
            } catch (timeout: SocketTimeoutException) {
                if (result != null) {
                    logger.warn { "Http Socket timed out for ${result.raw().request.url}" }
                }
            }
        }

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
     * Set proxy of Prometheus data source
     *
     * @param proxyIndex Int, declares under which proxy the prometheus data runs
     */
    fun setProxy(proxyIndex: Int) {
        this.proxyIndex = proxyIndex
    }

    /**
     * Get client for loading Loki data
     *
     * @return client with correct proxy and instance
     */
    private fun getClient(): IAPIPrometheus {
        return if (isProd) APIClientFactory().getInstance(
            urlBuilder(
                _prop.baseProd,
                _prop.prometheusExt,
                proxyIndex
            ), _secret.prodApiKey
        )
            .create(
                IAPIPrometheus::class.java
            )
        else APIClientFactory().getInstance(
            urlBuilder(
                _prop.baseTest,
                _prop.prometheusExt,
                proxyIndex
            ), _secret.testApiKey
        ).create(
            IAPIPrometheus::class.java
        )
    }
}