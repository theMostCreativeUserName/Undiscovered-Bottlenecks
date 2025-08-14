package edu.hm.severin.thesis.repo.database.impl

import com.google.gson.Gson
import com.google.gson.stream.JsonReader
import edu.hm.severin.thesis.model.domain.*
import edu.hm.severin.thesis.repo.database.IAzureComparisonDoa
import edu.hm.severin.thesis.repo.database.IComparisonDaoService
import edu.hm.severin.thesis.repo.database.ILokiComparisonDao
import edu.hm.severin.thesis.repo.database.IPrometheusComparisonDao
import jakarta.transaction.Transactional
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.io.EOFException
import java.io.File
import java.io.FileNotFoundException
import java.io.FileReader
import java.nio.file.NoSuchFileException

@Service
@Transactional
class GrafanaComparisonDaoService(
    lokiRepository: ILokiComparisonDao,
    prometheusRepository: IPrometheusComparisonDao,
    azureRepository: IAzureComparisonDoa
) : IComparisonDaoService {
    private val _lokiDao = lokiRepository
    private val _prometheusDao = prometheusRepository
    private val _azureMonitorDao = azureRepository
    private val logger = KotlinLogging.logger {}

    private val resourcePath = "/src/main/resources/comparisons"
    private val emptyLog = "You are saving an empty database, previously saved comparison might be lost"

    init {
        try {
            val metricFiles = getAllFilesInResources(resourcePath)
            logger.debug { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Found the following datafiles: $metricFiles" }
            metricFiles.forEach { file ->
                when (true) {
                    (DataQualifierEnum.LOKI.value in file) -> try {
                        val reader = JsonReader(FileReader(file))
                        Gson().fromJson<Array<RepoLokiMatch>>(reader, Array<RepoLokiMatch>::class.java)
                            .toList()
                            .forEach { add(it) }
                    } catch (e: FileNotFoundException) {
                        logger.info { LoggerEnum.LOKI.logPrefix + "No Loki comparisons are saved" }
                    } catch (e: EOFException) {
                        logger.info { LoggerEnum.LOKI.logPrefix + "Loki comparison data was not formatted correctly: Please check $file" }
                    }

                    (DataQualifierEnum.PROMETHEUS.value in file) -> try {
                        val reader = JsonReader(FileReader(file))
                        Gson().fromJson<Array<DomainDataPrometheus>>(reader, Array<DomainDataPrometheus>::class.java)
                            .toList()
                            .forEach { add(it) }
                    } catch (e: FileNotFoundException) {
                        logger.info { LoggerEnum.PROM.logPrefix + "No Prometheus comparisons are saved" }
                    } catch (e: EOFException) {
                        logger.info { LoggerEnum.PROM.logPrefix + "Prometheus comparison data was not formatted correctly: Please check $file" }
                    }

                    (DataQualifierEnum.AZURE_MONITOR.value in file) -> try {
                        val reader = JsonReader(FileReader(file))
                        Gson().fromJson<Array<DomainDataAzureMonitor>>(reader, Array<DomainDataAzureMonitor>::class.java)
                            .toList()
                            .forEach { add(it) }
                    } catch (e: FileNotFoundException) {
                        logger.info { LoggerEnum.AZURE.logPrefix + "No Azure Monitor comparisons are saved" }
                    } catch (e: EOFException) {
                        logger.info { LoggerEnum.AZURE.logPrefix + "Azure Monitor comparison data was not formatted correctly: Please check $file" }
                    }

                    else -> {
                        logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No comparisons saved so far" }

                    }
                }
            }
        } catch (e:NoSuchFileException){
            logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No comparison data was previously saved, continuing without . . ." }
        }

    }

    override fun getLokiData(): List<RepoLokiMatch> = _lokiDao.findAll()

    override fun getPrometheusData(): List<DomainDataPrometheus> = _prometheusDao.findAll()

    override fun getAzureData(): List<DomainDataAzureMonitor> = _azureMonitorDao.findAll()

    override fun getAllData(): RepoComparisonInstanceData = RepoComparisonInstanceData(
        isProd = null,
        azure = getAzureData().toMutableList(),
        loki = getLokiData().toMutableList(),
        prometheus = getPrometheusData().toMutableList()
    )

    override fun add(comparison: RepoLokiMatch): RepoLokiMatch = _lokiDao.save(comparison)

    override fun add(comparison: DomainDataPrometheus): DomainDataPrometheus = _prometheusDao.save(comparison)

    override fun add(comparison: DomainDataAzureMonitor): DomainDataAzureMonitor =
        _azureMonitorDao.save(comparison)

    override fun add(comparison: RepoComparisonInstanceData): RepoComparisonInstanceData =
        RepoComparisonInstanceData(
            isProd = null,
            azure = if (comparison.azure != null) _azureMonitorDao.saveAll(comparison.azure) else null,
            prometheus = if (comparison.prometheus != null) _prometheusDao.saveAll(comparison.prometheus) else null,
            loki = if (comparison.loki != null) _lokiDao.saveAll(comparison.loki) else null
        )

    override fun remove(comparison: RepoLokiMatch) = _lokiDao.delete(comparison)

    override fun remove(comparison: DomainDataPrometheus) = _prometheusDao.delete(comparison)

    override fun remove(comparison: DomainDataAzureMonitor) = _azureMonitorDao.delete(comparison)

    override fun remove(comparison: RepoComparisonInstanceData) {
        if (comparison.loki != null) _lokiDao.deleteAll(comparison.loki)
        if (comparison.azure != null) _azureMonitorDao.deleteAll(comparison.azure)
        if (comparison.prometheus != null) _prometheusDao.deleteAll(comparison.prometheus)
    }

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