package edu.hm.severin.thesis.repo.database.impl

import com.google.gson.Gson
import com.google.gson.stream.JsonReader
import edu.hm.severin.thesis.model.domain.*
import edu.hm.severin.thesis.model.domain.exceptions.NoMetricsException
import edu.hm.severin.thesis.repo.database.IAzureMonitorMetricsDao
import edu.hm.severin.thesis.repo.database.ILokiMetricsDao
import edu.hm.severin.thesis.repo.database.IMetricsService
import edu.hm.severin.thesis.repo.database.IPrometheusMetricsDao
import jakarta.transaction.Transactional
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.io.*

@Service
@Transactional
class MetricsService(
    lokiRepository: ILokiMetricsDao,
    prometheusRepository: IPrometheusMetricsDao,
    azureMonitorRepository: IAzureMonitorMetricsDao
) : IMetricsService {
    private val _lokiDao = lokiRepository
    private val _prometheusDao = prometheusRepository
    private val _azureMonitorDao = azureMonitorRepository
    private val logger = KotlinLogging.logger {}

    private val resourcePath = "/src/main/resources/metrics"
    private val emptyLog = "You are saving an empty database, previously saved metrics might be lost"

    init {
        val metricFiles = getAllFilesInResources(resourcePath)
        logger.debug { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Found the following datafiles: $metricFiles" }
        metricFiles.forEach { file ->
            when (true) {
                (DataQualifierEnum.LOKI.value in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    Gson().fromJson<Array<RepoLokiMetricEntity>>(reader, Array<RepoLokiMetricEntity>::class.java)
                        .toList()
                        .forEach { add(it) }
                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.LOKI.logPrefix + "No Loki metrics are saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.LOKI.logPrefix + "Loki metrics data was not formatted correctly: Please check $file" }
                }

                (DataQualifierEnum.PROMETHEUS.value in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    Gson().fromJson<Array<RepoPrometheusMetricEntity>>(reader, Array<RepoPrometheusMetricEntity>::class.java)
                        .toList()
                        .forEach { add(it) }
                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.PROM.logPrefix + "No Prometheus metrics are saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.PROM.logPrefix + "Prometheus metrics data was not formatted correctly: Please check $file" }
                }

                (DataQualifierEnum.AZURE_MONITOR.value in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    Gson().fromJson<Array<RepoAzureMonitorMetricEntity>>(reader, Array<RepoAzureMonitorMetricEntity>::class.java)
                        .toList()
                        .forEach { add(it) }
                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.AZURE.logPrefix + "No Azure Monitor metrics are saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.AZURE.logPrefix + "Azure Monitor metrics data was not formatted correctly: Please check $file" }
                }

                else -> {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No metrics could be loaded. Please add some metrics, so that comparisons can be started" }
                    throw NoMetricsException()
                }
            }
        }

    }

    override fun getLokiMetrics(): List<RepoLokiMetricEntity> = _lokiDao.findAll()
    override fun getPrometheusMetrics(): List<RepoPrometheusMetricEntity> = _prometheusDao.findAll()
    override fun getAzureMonitorMetrics(): List<RepoAzureMonitorMetricEntity> = _azureMonitorDao.findAll()
    override fun add(metric: RepoLokiMetricEntity) = _lokiDao.save(metric)
    override fun add(metric: RepoAzureMonitorMetricEntity) = _azureMonitorDao.save(metric)
    override fun add(metric: RepoPrometheusMetricEntity) = _prometheusDao.save(metric)
    override fun remove(metric: RepoLokiMetricEntity) = _lokiDao.delete(metric)

    override fun remove(metric: RepoAzureMonitorMetricEntity) = _azureMonitorDao.delete(metric)

    override fun remove(metric: RepoPrometheusMetricEntity) = _prometheusDao.delete(metric)


    override fun shutdown() {
        getAllFilesInResources(resourcePath).forEach {
            when (true) {
                (DataQualifierEnum.LOKI.value in it) -> {
                    val txt = _lokiDao.findAll()
                    if (txt.isEmpty()) {
                        logger.warn { LoggerEnum.LOKI.logPrefix + emptyLog }
                    }
                    File(it).writeText(Gson().toJson(txt))
                    return@forEach
                }

                (DataQualifierEnum.PROMETHEUS.value in it) -> {
                    val txt = _prometheusDao.findAll()
                    if (txt.isEmpty()) {
                        logger.warn { LoggerEnum.PROM.logPrefix + emptyLog }
                    }

                    File(it).writeText(Gson().toJson(txt))
                    return@forEach
                }

                (DataQualifierEnum.AZURE_MONITOR.value in it) -> {
                    val txt = _azureMonitorDao.findAll()
                    if (txt.isEmpty()) {
                        logger.warn { LoggerEnum.AZURE.logPrefix + emptyLog }
                    }
                    File(it).writeText(Gson().toJson(txt))
                    return@forEach
                }

                else -> {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No metrics could be loaded. No databases could be saved." }

                }
            }

        }
    }

}