package edu.hm.severin.thesis.client.evaluation

import edu.hm.severin.thesis.model.domain.DomainInstanceData
import edu.hm.severin.thesis.model.domain.RepoComparisonInstanceData

interface IMetricalComparison {
    companion object{
        /**
         * Make metrical comparator: compares all number-valued metrics
         * comparison is calculated testing-production for numerical values
         *
         */
        fun makeMetricalComparator() =MetricalComparison()
    }

    /**
     * Compare both instances
     *
     * @param testing DomainInstanceData of the testing instance, with all available data sources queried
     * @param production DomainInstanceData of the production instance, with all available data sources queried
     * @return DomainInstanceData, with all data points compared
     */
    fun compare(testing: DomainInstanceData, production: DomainInstanceData):RepoComparisonInstanceData
    /**
     * Compare both instances and remove values that do not show a change between them
     *
     * @param testing DomainInstanceData of the testing instance, with all available data sources queried
     * @param production DomainInstanceData of the production instance, with all available data sources queried
     * @return DomainInstanceData, with all data points compared
     */
    fun simplifiedCompare(testing: DomainInstanceData, production: DomainInstanceData):RepoComparisonInstanceData

}