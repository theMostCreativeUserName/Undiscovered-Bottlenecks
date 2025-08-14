package edu.hm.severin.thesis.client.grafana

import edu.hm.severin.thesis.model.domain.DomainDataPrometheus
import edu.hm.severin.thesis.network.ConfigSecretProperties
import edu.hm.severin.thesis.network.ConfigGrafanaUrlProperties

interface IPrometheusData {
    /**
     * Query for prometheus data
     *
     * @param startTime Int, start time of collection as epoch seconds
     * @param endTime Int, end time of collection as epoch seconds
     * @param steps Int, step between each call (default metric s)
     * @param query String, query to look for
     * @return PromData, internal data class containing all received data
     */
    fun query(startTime: String, endTime:String, steps: Int, query:String):List<DomainDataPrometheus>

    companion object {
        /**
         * Make instance of the concrete class PrometheusData
         *
         * @param properties Properties containing URLS and Calls of Grafana Api
         * @param secretProperties Properties containing needed secrets
         */
        fun make(properties: ConfigGrafanaUrlProperties, secretProperties: ConfigSecretProperties) =
            PrometheusData(properties, secretProperties)
    }
}