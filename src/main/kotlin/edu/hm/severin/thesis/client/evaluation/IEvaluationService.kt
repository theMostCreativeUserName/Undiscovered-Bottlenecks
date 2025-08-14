package edu.hm.severin.thesis.client.evaluation

import edu.hm.severin.thesis.model.domain.ComparisonInstanceData
import edu.hm.severin.thesis.model.domain.RepoComparisonInstanceData
import java.time.LocalDateTime

interface IEvaluationService {

    /**
     * Compare all gathered metrics
     *
     * @param startTime starting time of evaluation
     * @param endTime ending time of evaluation
     * @return RepoComparisonInstanceData, with all data compared
     */
    fun compare(
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ): RepoComparisonInstanceData

    /**
     * Compare all gathered metrics, for the last hour
     *
     * @return RepoComparisonInstanceData, with all data compared
     */
    fun compare(): RepoComparisonInstanceData

    /**
     * Compare all gathered metrics, sorted by time
     *
     * @param startTime starting time of evaluation
     * @param endTime ending time of evaluation
     * @return Map<Long, RepoComparisonInstanceData>, with all data compared as the value and the key of time in epoch seconds
     */
    fun compareByTime(
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ):  List<ComparisonInstanceData>

    /**
     * Compare all gathered metrics, sorted by time, for the past hour
     *
     * @return Map<Long, RepoComparisonInstanceData>, with all data compared as the value and the key of time in epoch seconds
     */
    fun compareByTime():  List<ComparisonInstanceData>
}