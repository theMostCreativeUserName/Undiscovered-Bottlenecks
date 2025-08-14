package edu.hm.severin.thesis.repo.database.impl

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.stream.JsonReader
import edu.hm.severin.thesis.model.domain.*
import edu.hm.severin.thesis.model.domain.exceptions.NoMetricsException
import edu.hm.severin.thesis.repo.database.ICSVConverter
import kotlinx.coroutines.async
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.io.*

@Service
class UtilsCSVConverter : ICSVConverter {
    private val logger = KotlinLogging.logger {}
    private val resourcePath = "/src/main/resources/res"
    private val resourcePathTest = "/src/main/resources/res"

    override fun compToCsv() {
        val files = getAllFilesInResources(resourcePath)
        val loadMap = mutableMapOf<String, List<RepoComparisonInstanceData>>()


        files.forEach { file ->
            when (true) {
                ("Before" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["before"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<Array<ComparisonInstanceData>>(
                                reader,
                                Array<ComparisonInstanceData>::class.java
                            )
                            .toList().map { it.data }
                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                ("basecompAfter" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["base"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<Array<ComparisonInstanceData>>(
                                reader,
                                Array<ComparisonInstanceData>::class.java
                            )
                            .toList().map { it.data }

                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                ("50" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["50"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<Array<ComparisonInstanceData>>(
                                reader,
                                Array<ComparisonInstanceData>::class.java
                            )
                            .toList().map { it.data }

                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                ("100" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["100"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<Array<ComparisonInstanceData>>(
                                reader,
                                Array<ComparisonInstanceData>::class.java
                            )
                            .toList().map { it.data }

                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                ("200" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["200"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<Array<ComparisonInstanceData>>(
                                reader,
                                Array<ComparisonInstanceData>::class.java
                            ).toList().map { it.data }

                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                else -> {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No metrics could be loaded. Please add some metrics, so that comparisons can be started" }
                    throw NoMetricsException()
                }
            }
        }
        val resList = mutableListOf<UtilsCSV>()
        val lokiList = mutableListOf<UtilsLokiCSV>()
        runBlocking {
            //prom
            val jobPrometheus = async {
                val prom = loadMap.map { entry -> Pair(entry.key, entry.value.map { it.prometheus }) }
                prom.forEach { load ->
                    load.second.forEach { prom ->
                        prom?.forEach {
                            val row = UtilsCSV(
                                type = "prom",
                                metricName = it.metricName ?: "",
                                container = it.container,
                                alertName = it.alert?.alertName,
                                alertSeverity = it.alert?.severity,
                                failureType = it.failure?.failureType,
                                iotError = it.iot?.error,
                                iotException = it.iot?.exception
                            )
                            if (!resList.contains(row)) {
                                when (true) {
                                    (load.first == "base") -> {
                                        resList.add(row.copy(loadBase = it.values.first().second))
                                    }

                                    (load.first == "before") -> {
                                        resList.add(row.copy(valueBase = it.values.first().second))
                                    }

                                    (load.first == "50") -> {
                                        resList.add(row.copy(load50 = it.values.first().second))
                                    }

                                    (load.first == "100") -> {
                                        resList.add(row.copy(load100 = it.values.first().second))
                                    }

                                    (load.first == "200") -> {
                                        resList.add(row.copy(load200 = it.values.first().second))
                                    }

                                    else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                                }
                            } else {
                                val prev = resList[resList.indexOf(row)]
                                resList.remove(prev)
                                when (true) {
                                    (load.first == "base") -> {
                                        resList.add(prev.copy(loadBase = it.values.first().second))
                                    }

                                    (load.first == "before") -> {
                                        resList.add(prev.copy(valueBase = it.values.first().second))
                                    }

                                    (load.first == "50") -> {
                                        resList.add(prev.copy(load50 = it.values.first().second))
                                    }

                                    (load.first == "100") -> {
                                        resList.add(prev.copy(load100 = it.values.first().second))
                                    }

                                    (load.first == "200") -> {
                                        resList.add(prev.copy(load200 = it.values.first().second))
                                    }

                                    else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                                }

                            }
                        }

                    }
                }
            }
            //azure
            val jobAzure = async {
                val azure = loadMap.map { entry -> Pair(entry.key, entry.value.map { it.azure }) }
                azure.forEach { load ->
                    load.second.forEach { azureList ->
                        azureList?.forEach {
                            val row = UtilsCSV(
                                type = "azure",
                                metricName = it.metricName,
                                metricNamespace = it.metricNameSpace
                            )
                            if (!resList.contains(row)) {
                                when (true) {
                                    (load.first == "base") -> {
                                        resList.add(row.copy(loadBase = it.values.first().second))
                                    }

                                    (load.first == "before") -> {
                                        resList.add(row.copy(valueBase = it.values.first().second))
                                    }

                                    (load.first == "50") -> {
                                        resList.add(row.copy(load50 = it.values.first().second))
                                    }

                                    (load.first == "100") -> {
                                        resList.add(row.copy(load100 = it.values.first().second))
                                    }

                                    (load.first == "200") -> {
                                        resList.add(row.copy(load200 = it.values.first().second))
                                    }

                                    else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                                }
                            } else {
                                val prev = resList[resList.indexOf(row)]
                                resList.remove(prev)
                                when (true) {
                                    (load.first == "base") -> {
                                        resList.add(prev.copy(loadBase = it.values.first().second))
                                    }

                                    (load.first == "before") -> {
                                        resList.add(prev.copy(valueBase = it.values.first().second))
                                    }

                                    (load.first == "50") -> {
                                        resList.add(prev.copy(load50 = it.values.first().second))
                                    }

                                    (load.first == "100") -> {
                                        resList.add(prev.copy(load100 = it.values.first().second))
                                    }

                                    (load.first == "200") -> {
                                        resList.add(prev.copy(load200 = it.values.first().second))
                                    }

                                    else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                                }

                            }
                        }

                    }
                }
            }
            //loki -> extra file with RepoLokiMatch
            val lokiJob = async {
                val loki = loadMap.map { entry -> Pair(entry.key, entry.value.map { it.loki }) }
                loki.forEach { load ->
                    load.second.forEach { prom ->
                        prom?.forEach {
                            val row = UtilsLokiCSV(
                                application = it.application,
                                job = it.job,
                                filename = it.filename,
                                log = it.log
                            )
                            when (true) {
                                (load.first == "base") -> {
                                    lokiList.add(row.copy(type = "base"))
                                }

                                (load.first == "before") -> {
                                    lokiList.add(row.copy(type = "before"))
                                }

                                (load.first == "50") -> {
                                    lokiList.add(row.copy(type = "50"))
                                }

                                (load.first == "100") -> {
                                    lokiList.add(row.copy(type = "100"))
                                }

                                (load.first == "200") -> {
                                    lokiList.add(row.copy(type = "200"))
                                }

                                else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                            }

                        }

                    }
                }
            }
            joinAll(jobPrometheus, jobAzure, lokiJob)
        }
        // data
        fun OutputStream.writeCsv(cs: List<UtilsCSV>) {
            val writer = bufferedWriter()
            writer.write(""""Type", "valueBase", "loadBase", "load50", "load100", "load200", "metricName", "metricNamespace", "container", "alertName", "alertSeverity", "failureType", "iotError", "iotException""")
            writer.newLine()
            cs.forEach {
                writer.write("\"${it.type}\", ${it.valueBase}, ${it.loadBase}, ${it.load50}, ${it.load100}, ${it.load200},\"${it.metricName}\",\"${it.metricNamespace}\",\"${it.container}\",\"${it.alertName}\",\"${it.alertSeverity}\",\"${it.failureType}\",\"${it.iotError}\",\"${it.iotException}\"")
                writer.newLine()
            }
            writer.flush()
        }
        FileOutputStream("target/full.csv").apply { writeCsv(resList) }
        fun OutputStream.writeCsv(utilsLokiCSVS: List<UtilsLokiCSV>) {
            val writer = bufferedWriter()
            writer.write(""""Type", "Application", "Job", "Filename", "log"""")
            writer.newLine()
            utilsLokiCSVS.forEach {
                writer.write("\"${it.type}\", ${it.application}, ${it.job}, ${it.filename}, ${it.log}")
                writer.newLine()
            }
            writer.flush()
        }
        FileOutputStream("target/loki.csv").apply { writeCsv(lokiList) }
    }

    override fun testingToCSV() {
        val files = getAllFilesInResources(resourcePathTest)
        val loadMap = mutableMapOf<String, DomainInstanceData>()

        files.forEach { file ->
            when (true) {
                ("base" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["base"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<DomainInstanceData>(
                                reader,
                                DomainInstanceData::class.java
                            )

                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                ("50" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["50"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<DomainInstanceData>(
                                reader,
                                DomainInstanceData::class.java
                            )

                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                ("100" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["100"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<DomainInstanceData>(
                                reader,
                                DomainInstanceData::class.java
                            )

                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                ("200" in file) -> try {
                    val reader = JsonReader(FileReader(file))
                    loadMap["200"] =
                        GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                            .fromJson<DomainInstanceData>(
                                reader,
                                DomainInstanceData::class.java
                            )

                } catch (e: FileNotFoundException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No data saved" }
                } catch (e: EOFException) {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "Data was not formatted correctly: Please check $file" }
                }

                else -> {
                    logger.info { LoggerEnum.GRAFANA_FACTORY.logPrefix + "No metrics could be loaded. Please add some metrics, so that comparisons can be started" }
                    throw NoMetricsException()
                }
            }
        }
        val resList = mutableListOf<UtilsCSV>()
        val lokiList = mutableListOf<UtilsLokiCSV>()
        runBlocking {
            //prom
            val jobPrometheus = async {
                val prom = loadMap.map { entry -> Pair(entry.key, entry.value.prometheus) }
                prom.forEach { load ->
                    load.second?.forEach {
                        val row = UtilsCSV(
                            type = "prom",
                            metricName = it.metricName ?: "",
                            container = it.container,
                            alertName = it.alert?.alertName,
                            alertSeverity = it.alert?.severity,
                            failureType = it.failure?.failureType,
                            iotError = it.iot?.error,
                            iotException = it.iot?.exception
                        )
                        if (!resList.contains(row)) {
                            when (true) {
                                (load.first == "base") -> {
                                    resList.add(row.copy(loadBase = it.values.first().second))
                                }

                                (load.first == "before") -> {
                                    resList.add(row.copy(valueBase = it.values.first().second))
                                }

                                (load.first == "50") -> {
                                    resList.add(row.copy(load50 = it.values.first().second))
                                }

                                (load.first == "100") -> {
                                    resList.add(row.copy(load100 = it.values.first().second))
                                }

                                (load.first == "200") -> {
                                    resList.add(row.copy(load200 = it.values.first().second))
                                }

                                else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                            }
                        } else {
                            val prev = resList[resList.indexOf(row)]
                            resList.remove(prev)
                            when (true) {
                                (load.first == "base") -> {
                                    resList.add(prev.copy(loadBase = it.values.first().second))
                                }

                                (load.first == "before") -> {
                                    resList.add(prev.copy(valueBase = it.values.first().second))
                                }

                                (load.first == "50") -> {
                                    resList.add(prev.copy(load50 = it.values.first().second))
                                }

                                (load.first == "100") -> {
                                    resList.add(prev.copy(load100 = it.values.first().second))
                                }

                                (load.first == "200") -> {
                                    resList.add(prev.copy(load200 = it.values.first().second))
                                }

                                else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                            }

                        }
                    }

                }
            }
            //azure
            val jobAzure = async {
                val azure = loadMap.map { entry -> Pair(entry.key, entry.value.azure) }
                azure.forEach { load ->
                    load.second?.forEach {
                        val row = UtilsCSV(
                            type = "azure",
                            metricName = it.metricName,
                            metricNamespace = it.metricNameSpace
                        )
                        if (!resList.contains(row)) {
                            when (true) {
                                (load.first == "base") -> {
                                    resList.add(row.copy(loadBase = it.values.first().second))
                                }

                                (load.first == "before") -> {
                                    resList.add(row.copy(valueBase = it.values.first().second))
                                }

                                (load.first == "50") -> {
                                    resList.add(row.copy(load50 = it.values.first().second))
                                }

                                (load.first == "100") -> {
                                    resList.add(row.copy(load100 = it.values.first().second))
                                }

                                (load.first == "200") -> {
                                    resList.add(row.copy(load200 = it.values.first().second))
                                }

                                else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                            }
                        } else {
                            val prev = resList[resList.indexOf(row)]
                            resList.remove(prev)
                            when (true) {
                                (load.first == "base") -> {
                                    resList.add(prev.copy(loadBase = it.values.first().second))
                                }

                                (load.first == "before") -> {
                                    resList.add(prev.copy(valueBase = it.values.first().second))
                                }

                                (load.first == "50") -> {
                                    resList.add(prev.copy(load50 = it.values.first().second))
                                }

                                (load.first == "100") -> {
                                    resList.add(prev.copy(load100 = it.values.first().second))
                                }

                                (load.first == "200") -> {
                                    resList.add(prev.copy(load200 = it.values.first().second))
                                }

                                else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                            }

                        }
                    }


                }
            }
            //loki -> extra file with RepoLokiMatch
            val lokiJob = async {
                val loki = loadMap.map { entry -> Pair(entry.key, entry.value.loki) }
                loki.forEach { load ->
                    load.second?.forEach { dataLoki ->
                        dataLoki.values.forEach {
                            if (it.second.isNotEmpty()) {
                                val row = UtilsLokiCSV(
                                    application = dataLoki.application,
                                    job = dataLoki.job,
                                    filename = dataLoki.filename,
                                    log = it.second
                                )
                                when (true) {
                                    (load.first == "base") -> {
                                        lokiList.add(row.copy(type = "base"))
                                    }

                                    (load.first == "before") -> {
                                        lokiList.add(row.copy(type = "before"))
                                    }

                                    (load.first == "50") -> {
                                        lokiList.add(row.copy(type = "50"))
                                    }

                                    (load.first == "100") -> {
                                        lokiList.add(row.copy(type = "100"))
                                    }

                                    (load.first == "200") -> {
                                        lokiList.add(row.copy(type = "200"))
                                    }

                                    else -> logger.warn { "UTILS-CSV: There is a mistake here" }
                                }
                            }
                        }
                    }
                }
            }
            joinAll(jobPrometheus, jobAzure, lokiJob)
        }
        // data
        fun OutputStream.writeCsv(cs: List<UtilsCSV>) {
            val writer = bufferedWriter()
            writer.write(""""Type", "valueBase", "loadBase", "load50", "load100", "load200", "metricName", "metricNamespace", "container", "alertName", "alertSeverity", "failureType", "iotError", "iotException""")
            writer.newLine()
            cs.forEach {
                writer.write("\"${it.type}\", ${it.valueBase}, ${it.loadBase}, ${it.load50}, ${it.load100}, ${it.load200},\"${it.metricName}\",\"${it.metricNamespace}\",\"${it.container}\",\"${it.alertName}\",\"${it.alertSeverity}\",\"${it.failureType}\",\"${it.iotError}\",\"${it.iotException}\"")
                writer.newLine()
            }
            writer.flush()
        }
        FileOutputStream("target/full.csv").apply { writeCsv(resList) }
        fun OutputStream.writeCsv(utilsLokiCSVS: List<UtilsLokiCSV>) {
            val writer = bufferedWriter()
            writer.write(""""Type", "Application", "Job", "Filename", "log"""")
            writer.newLine()
            utilsLokiCSVS.forEach {
                writer.write("\"${it.type}\", ${it.application}, ${it.job}, ${it.filename}, ${it.log}")
                writer.newLine()
            }
            writer.flush()
        }
        FileOutputStream("target/loki.csv").apply { writeCsv(lokiList) }
    }

    override fun shutdown() = Unit

}


