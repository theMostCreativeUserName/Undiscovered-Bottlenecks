package edu.hm.severin.thesis.client.grafana

import edu.hm.severin.thesis.model.domain.DomainDataLoki
import edu.hm.severin.thesis.network.ConfigSecretProperties
import edu.hm.severin.thesis.network.ConfigGrafanaUrlProperties

interface ILokiData {
    /**
     * Range-Query for Loki data
     *
     * @param direction String, direction of the list, can be BACKWARD and FORWARD
     * @param limit Int, maximum amount of data displayed
     * @param query String, query to look for
     * @param start Long, start time of collection as epoch seconds
     * @param end Long, end time of collection as epoch seconds
     * @param step Int, step between each call (default metric s)
     * @return List of LokiLogData, internal data class containing all information of a log entry
     */
    fun query(direction: String, limit: Int, query: String, start: Long, end: Long, step: Int): List<DomainDataLoki>

    /**
     * Query for Loki data
     *
     * @param direction String, direction of the list, can be BACKWARD and FORWARD
     * @param limit Int, maximum amount of data displayed
     * @param query String, query to look for
     * @param time Long, time of the data as epoch seconds
     * @return List of LokiLogData, internal data class containing all information of a log entry
     */
    fun query(direction: String, limit: Int, query: String, time: Long): List<DomainDataLoki>

    /**
     * Query for Loki data, for the current time
     *
     * @param direction String, direction of the list, can be BACKWARD and FORWARD
     * @param limit Int, maximum amount of data displayed
     * @param query String, query to look for
     * @return List of LokiLogData, internal data class containing all information of a log entry
     */
    fun query(direction: String, limit: Int, query: String): List<DomainDataLoki>

    companion object {
        /**
         * Make instance of the concrete class LokiData
         *
         * @param properties Properties containing URLS and Calls of Grafana Api
         * @param secretProperties Properties containing needed secrets
         */
        fun make(properties: ConfigGrafanaUrlProperties, secretProperties: ConfigSecretProperties) =
            LokiData(properties, secretProperties)
    }
}