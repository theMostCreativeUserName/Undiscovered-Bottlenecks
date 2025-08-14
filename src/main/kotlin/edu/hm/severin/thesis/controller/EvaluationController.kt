package edu.hm.severin.thesis.controller

import edu.hm.severin.thesis.client.evaluation.IEvaluationService
import edu.hm.severin.thesis.controller.EvaluationController.Companion.EVAL_BASE_URL
import edu.hm.severin.thesis.model.domain.*
import edu.hm.severin.thesis.model.domain.exceptions.MalformedRequestBody
import edu.hm.severin.thesis.repo.database.IComparisonDaoService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime
import java.time.ZoneOffset


@RestController
@RequestMapping(EVAL_BASE_URL)
class EvaluationController(
    evaluationService: IEvaluationService, database: IComparisonDaoService
) {
    companion object {
        const val EVAL_BASE_URL = "api/grafana"
        const val AZURE_PATH = "/azure"
        const val LOKI_PATH = "/loki"
        const val PROMETHEUS_PATH = "/prometheus"
        const val DATA_PATH = "/data"
        const val EVALUATION_PATH = "/evaluation"
        const val EVALUATION_TIME_PATH = "/evaluation/byTime"
    }

    private final val _evaluationService = evaluationService
    private final val _database = database

    @GetMapping(EVALUATION_PATH)
    fun evaluate(
        @PathVariable("startTime") start: Long?, @PathVariable("endTime") end: Long?
    ): ResponseEntity<RepoComparisonInstanceData> {
        return if (start != null && end != null) {
            val startTime = LocalDateTime.ofEpochSecond(start, 0, ZoneOffset.UTC)
            val endTime = LocalDateTime.ofEpochSecond(end, 0, ZoneOffset.UTC)
            ResponseEntity(
                _evaluationService.compare(startTime, endTime), HttpStatus.OK
            )
        } else ResponseEntity(
            _evaluationService.compare(), HttpStatus.OK
        )
    }

    @GetMapping(EVALUATION_TIME_PATH)
    fun evaluateByTime(
        @PathVariable("startTime") start: Long?, @PathVariable("endTime") end: Long?
    ): ResponseEntity<List<ComparisonInstanceData>> {
        return if (start != null && end != null) {
            val startTime = LocalDateTime.ofEpochSecond(start, 0, ZoneOffset.UTC)
            val endTime = LocalDateTime.ofEpochSecond(end, 0, ZoneOffset.UTC)
            ResponseEntity(
                _evaluationService.compareByTime(startTime, endTime), HttpStatus.OK
            )
        } else ResponseEntity(
            _evaluationService.compareByTime(), HttpStatus.OK
        )
    }

    // data base related --------------------------------------------------
    @GetMapping(DATA_PATH)
    fun getAllSavedData() = ResponseEntity(_database.getAllData(), HttpStatus.OK)

    @PostMapping(DATA_PATH)
    fun addData(@RequestBody match: RepoComparisonInstanceData) = ResponseEntity(_database.add(match), HttpStatus.CREATED)

    @DeleteMapping(DATA_PATH)
    fun deleteData(@RequestBody match: RepoComparisonInstanceData) =
        ResponseEntity(_database.remove(match), HttpStatus.OK)

    @GetMapping(DATA_PATH + LOKI_PATH)
    fun getLokiData() = ResponseEntity(_database.getLokiData(), HttpStatus.OK)

    @PostMapping(DATA_PATH + LOKI_PATH)
    fun addLokiData(@RequestBody lokiMatch: RepoLokiMatch) =
        if (lokiMatch.isValid()) ResponseEntity(_database.add(lokiMatch), HttpStatus.CREATED)
        else throw MalformedRequestBody()

    @DeleteMapping(DATA_PATH + LOKI_PATH)
    fun deleteLokiData(@RequestBody lokiMatch: RepoLokiMatch) =
        if (lokiMatch.isValid()) ResponseEntity(_database.remove(lokiMatch), HttpStatus.OK)
        else throw MalformedRequestBody()

    @GetMapping(DATA_PATH + AZURE_PATH)
    fun getAzureData() = ResponseEntity(_database.getAzureData(), HttpStatus.OK)

    @PostMapping(DATA_PATH + AZURE_PATH)
    fun addAzureData(@RequestBody azureMatch: DomainDataAzureMonitor) =
        if (azureMatch.isValid()) ResponseEntity(_database.add(azureMatch), HttpStatus.CREATED)
        else throw MalformedRequestBody()

    @DeleteMapping(DATA_PATH + AZURE_PATH)
    fun deleteAzureData(@RequestBody azureMatch: DomainDataAzureMonitor) =
        if (azureMatch.isValid()) ResponseEntity(_database.remove(azureMatch), HttpStatus.OK)
        else throw MalformedRequestBody()

    @GetMapping(DATA_PATH + PROMETHEUS_PATH)
    fun getPromData() = ResponseEntity(_database.getPrometheusData(), HttpStatus.OK)

    @PostMapping(DATA_PATH + PROMETHEUS_PATH)
    fun addPromData(@RequestBody promMatch: DomainDataPrometheus) =
        if (promMatch.isValid()) ResponseEntity(_database.add(promMatch), HttpStatus.CREATED)
        else throw MalformedRequestBody()

    @DeleteMapping(DATA_PATH + PROMETHEUS_PATH)
    fun deletePromData(@RequestBody promMatch: DomainDataPrometheus) =
        if (promMatch.isValid()) ResponseEntity(_database.remove(promMatch), HttpStatus.OK)
        else throw MalformedRequestBody()

    fun DomainDataPrometheus.isValid(): Boolean {
        if (type.isEmpty()) return false
        if (values.isEmpty()) return false
        if (alert == null && failure == null && iot == null && metric == null && kafka == null) return false
        return true
    }

    fun DomainDataAzureMonitor.isValid(): Boolean {
        if (type.isEmpty()) return false
        if (metricNameSpace.isEmpty()) return false
        if (metricName.isEmpty()) return false
        if (valueFrame.isEmpty()) return false
        if (link.isEmpty()) return false
        if (values.isEmpty()) return false
        return true
    }

    fun RepoLokiMatch.isValid(): Boolean {
        if (type.isEmpty()) return false
        if (type.isEmpty()) return false
        if (isProd == null) return false
        if (application.isEmpty()) return false
        if (job.isEmpty()) return false
        if (filename.isEmpty()) return false
        if (log.isEmpty()) return false
        return true
    }
}