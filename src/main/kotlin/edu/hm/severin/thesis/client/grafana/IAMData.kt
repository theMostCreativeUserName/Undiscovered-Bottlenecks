package edu.hm.severin.thesis.client.grafana

import edu.hm.severin.thesis.model.domain.DomainDataAzureMonitor
import edu.hm.severin.thesis.model.external.grafana.AMRequestBody
import edu.hm.severin.thesis.model.external.grafana.AzureMonitor
import edu.hm.severin.thesis.model.external.grafana.QueriesItem
import edu.hm.severin.thesis.network.ConfigSecretProperties
import edu.hm.severin.thesis.network.ConfigGrafanaUrlProperties


interface IAMData {
    /**
     * Post query for Azure Monitor
     *
     * @param query AMRequestBody(
     *       from:Int start time of collection as epoch milliseconds,
     *       to:Int end time of collection as epoch milliseconds,
     *       queries:List<QueriesItem> list of all queries to be run
     * @return
     */
    fun postQuery(query: AMRequestBody): List<DomainDataAzureMonitor>

    /**
     * Create request item for querying
     *
     * @param azureQuery AzureMonitor, query specifics
     * @return fully formed QueriesItem with secrets
     */
    fun createRequestItem(azureQuery: AzureMonitor): QueriesItem

    /**
     * Get is prod
     *
     * @return whether instance is production or not
     */
    fun getIsProd(): Boolean


    companion object {
        /**
         * Make instance of the concrete class AzureMonitorData
         *
         * @param properties Properties containing URLS and Calls of Grafana Api
         * @param secretProperties Properties containing needed secrets
         */
        fun make(properties: ConfigGrafanaUrlProperties, secretProperties: ConfigSecretProperties) =
            AzureMonitorData(properties, secretProperties)
    }
}