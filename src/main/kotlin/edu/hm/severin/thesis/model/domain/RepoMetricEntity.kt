package edu.hm.severin.thesis.model.domain

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import org.jetbrains.annotations.NotNull


data class RepoMetricEntity(
    val azure: List<RepoAzureMonitorMetricEntity>,
    val loki: List<RepoLokiMetricEntity>,
    val prometheus: List<RepoPrometheusMetricEntity>
)
@Entity
data class RepoPrometheusMetricEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val metric: String = ""
)

@Entity
data class RepoLokiMetricEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val metric: String = ""
)

@Entity
data class RepoAzureMonitorMetricEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val service: String = "",
    @get: NotNull
    val resourceGroup: String = "",
    @get: NotNull
    val resourceType: String = "",
    @get: NotNull
    val resourceName: String = "",
    @get: NotNull
    val metricNameSpace: String = "",
    @get: NotNull
    val metric: String = "",
    @get: NotNull
    val aggregation: String = "",
    @get: NotNull
    val timeGrain: String = ""
)