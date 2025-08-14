package edu.hm.severin.thesis.controller

import edu.hm.severin.thesis.controller.MetricsController.Companion.METRICS_BASE_URL
import edu.hm.severin.thesis.model.domain.RepoAzureMonitorMetricEntity
import edu.hm.severin.thesis.model.domain.RepoLokiMetricEntity
import edu.hm.severin.thesis.model.domain.RepoMetricEntity
import edu.hm.severin.thesis.model.domain.RepoPrometheusMetricEntity
import edu.hm.severin.thesis.model.domain.exceptions.MalformedRequestBody
import edu.hm.severin.thesis.repo.database.IMetricsService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(METRICS_BASE_URL)
class MetricsController(
    metricsService: IMetricsService
) {

    companion object {
        const val METRICS_BASE_URL = "api/metrics"
        const val AZURE_PATH = "/azure"
        const val LOKI_PATH = "/loki"
        const val PROMETHEUS_PATH = "/prometheus"
        const val SHUTDOWN_PATH = "/shutdown"
    }

    private var _metricsService = metricsService

    @GetMapping
    fun getAllMetrics(): ResponseEntity<RepoMetricEntity> {
        return ResponseEntity(
            RepoMetricEntity(
                azure = _metricsService.getAzureMonitorMetrics(),
                loki = _metricsService.getLokiMetrics(),
                prometheus = _metricsService.getPrometheusMetrics()
            ), HttpStatus.OK
        )
    }

    @PostMapping(AZURE_PATH)
    fun postNewAzureMetric(@RequestBody azureMetric: RepoAzureMonitorMetricEntity): ResponseEntity<RepoAzureMonitorMetricEntity> {
        if (azureMetric.isValid())
            return ResponseEntity(_metricsService.add(azureMetric), HttpStatus.CREATED)
        else throw MalformedRequestBody()
    }

    @PostMapping(LOKI_PATH)
    fun postNewLokiMetric(@RequestBody lokiMetricEntity: RepoLokiMetricEntity): ResponseEntity<RepoLokiMetricEntity> {
        if (lokiMetricEntity.isValid())
            return ResponseEntity(_metricsService.add(lokiMetricEntity), HttpStatus.CREATED)
        else throw MalformedRequestBody()
    }

    @PostMapping(PROMETHEUS_PATH)
    fun postNewPromMetric(@RequestBody prometheusMetricEntity: RepoPrometheusMetricEntity): ResponseEntity<RepoPrometheusMetricEntity> {
        if (prometheusMetricEntity.isValid())
            return ResponseEntity(_metricsService.add(prometheusMetricEntity), HttpStatus.CREATED)
        else throw MalformedRequestBody()
    }

    @DeleteMapping(PROMETHEUS_PATH)
    fun deleteNewPromMetric(@RequestBody prometheusMetricEntity: RepoPrometheusMetricEntity): ResponseEntity<RepoPrometheusMetricEntity> {
        _metricsService.remove(prometheusMetricEntity)
        return ResponseEntity(prometheusMetricEntity, HttpStatus.OK)
    }

    @DeleteMapping(AZURE_PATH)
    fun deleteNewAzureMetric(@RequestBody azureMetric: RepoAzureMonitorMetricEntity): ResponseEntity<RepoAzureMonitorMetricEntity> {
        _metricsService.remove(azureMetric)
        return ResponseEntity(azureMetric, HttpStatus.OK)
    }

    @DeleteMapping(LOKI_PATH)
    fun deleteNewLokiMetric(@RequestBody lokiMetricEntity: RepoLokiMetricEntity): ResponseEntity<RepoLokiMetricEntity> {
        _metricsService.remove(lokiMetricEntity)
        return ResponseEntity(lokiMetricEntity, HttpStatus.OK)
    }

    @GetMapping(SHUTDOWN_PATH)
    fun shutdown(): ResponseEntity<RepoMetricEntity> {
        _metricsService.shutdown()
        return ResponseEntity(
            RepoMetricEntity(
                azure = _metricsService.getAzureMonitorMetrics(),
                loki = _metricsService.getLokiMetrics(),
                prometheus = _metricsService.getPrometheusMetrics()
            ), HttpStatus.OK
        )
    }

    fun RepoPrometheusMetricEntity.isValid(): Boolean {
        if (metric.isEmpty()) return false
        return true
    }
    fun RepoLokiMetricEntity.isValid(): Boolean {
        if (metric.isEmpty()) return false
        return true
    }
    fun RepoAzureMonitorMetricEntity.isValid(): Boolean {
        if (service.isEmpty()) return false
        if (resourceGroup.isEmpty()) return false
        if (resourceType.isEmpty()) return false
        if (resourceName.isEmpty()) return false
        if (metricNameSpace.isEmpty()) return false
        if (metric.isEmpty()) return false
        if (aggregation.isEmpty()) return false
        if (timeGrain.isEmpty()) return false
        return true
    }
}