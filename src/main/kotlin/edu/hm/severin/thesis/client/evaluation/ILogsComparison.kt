package edu.hm.severin.thesis.client.evaluation

import edu.hm.severin.thesis.model.domain.DomainDataLoki
import edu.hm.severin.thesis.model.domain.RepoComparisonInstanceData

interface ILogsComparison {
    companion object{
        /**
         * Make log comparator: compares all logs
         */
        fun makeLogComparator() = LogComparison()
    }

    /**
     * Compare Loki data in regards to the metrics
     *
     * @param testing DomainDataLoki of testing instance
     * @param production DomainDataLoki of production instance
     * @param analysedMetrics DomainInstanceData, with comparison of metrics
     */
    fun compare(testing: List<DomainDataLoki>, production: List<DomainDataLoki>, analysedMetrics: RepoComparisonInstanceData):RepoComparisonInstanceData
}