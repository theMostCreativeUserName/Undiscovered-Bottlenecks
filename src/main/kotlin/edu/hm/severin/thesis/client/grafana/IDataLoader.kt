package edu.hm.severin.thesis.client.grafana

import edu.hm.severin.thesis.model.domain.DomainInstanceData
import java.time.LocalDateTime

interface IDataLoader {
    /**
     * Get testing data for the last hour
     *
     * @return DomainInstanceData with all loaded data
     */
    fun getTestingData(): DomainInstanceData

    /**
     * Get production data for the last hour
     *
     * @return DomainInstanceData with all loaded data
     */
    fun getProdData(): DomainInstanceData

    /**
     * Get testing data for a specific timeframe
     *
     * @param start LocalDateTime, start of the query
     * @param end LocalDateTime, end of the query
     * @returnDomainInstanceData with all loaded data
     */
    fun getTestingData(start: LocalDateTime, end: LocalDateTime): DomainInstanceData

    /**
     * Get testing data for a specific timeframe
     * Use this for most cases
     *
     * @param start LocalDateTime, start of the query
     * @param end LocalDateTime, end of the query
     * @returnDomainInstanceData with all loaded data
     */
    fun getProdData(start: LocalDateTime, end: LocalDateTime): DomainInstanceData
}