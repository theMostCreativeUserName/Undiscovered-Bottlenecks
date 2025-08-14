package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.RepoAzureMonitorMetricEntity
import edu.hm.severin.thesis.model.domain.RepoLokiMetricEntity
import edu.hm.severin.thesis.model.domain.RepoPrometheusMetricEntity

interface IMetricsService: IRepoService {
    fun getLokiMetrics(): List<RepoLokiMetricEntity>
    fun getPrometheusMetrics(): List<RepoPrometheusMetricEntity>
    fun getAzureMonitorMetrics(): List<RepoAzureMonitorMetricEntity>
    fun add(metric:RepoLokiMetricEntity): RepoLokiMetricEntity
    fun add(metric:RepoAzureMonitorMetricEntity): RepoAzureMonitorMetricEntity
    fun add(metric:RepoPrometheusMetricEntity): RepoPrometheusMetricEntity

    fun remove(metric:RepoLokiMetricEntity)
    fun remove(metric:RepoAzureMonitorMetricEntity)
    fun remove(metric:RepoPrometheusMetricEntity)
}