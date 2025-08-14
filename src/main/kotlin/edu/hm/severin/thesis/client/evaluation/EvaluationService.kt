package edu.hm.severin.thesis.client.evaluation

import edu.hm.severin.thesis.client.grafana.DataLoader
import edu.hm.severin.thesis.model.domain.*
import kotlinx.coroutines.async
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class EvaluationService(
    dataLoader: DataLoader
) : IEvaluationService {
    private final val logsComparator = ILogsComparison.makeLogComparator()
    private final val metricComparator = IMetricalComparison.makeMetricalComparator()
    private final val dataLoader = dataLoader

    override fun compare(startTime: LocalDateTime, endTime: LocalDateTime): RepoComparisonInstanceData {
        val testing = dataLoader.getTestingData(startTime, endTime)
        val production = dataLoader.getProdData(startTime, endTime)
        return if (!testing.loki.isNullOrEmpty() && !production.loki.isNullOrEmpty())
            logsComparator.compare(
                testing.loki,
                production.loki,
                metricComparator.simplifiedCompare(testing, production)
            )
        else metricComparator.simplifiedCompare(testing, production)

    }

    override fun compare(): RepoComparisonInstanceData {
        val time = LocalDateTime.now()
        return compare(time.minusHours(1), time)
    }

    override fun compareByTime(
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ): List<ComparisonInstanceData> {
        val compared = compare(startTime, endTime)
        val byTme = mutableMapOf<Long, RepoComparisonInstanceData>()
        val keys = byTme.keys

        runBlocking {
            val jobAzure = async {
                compared.azure?.forEach { azureMonitor ->
                    azureMonitor.values.forEach {
                        if (keys.contains(it.first))
                            byTme[it.first]?.azure?.add(
                                azureMonitor.copy(values = listOf(it))
                            )
                        else
                            it.first?.let { it1 ->
                                byTme.put(
                                    it1,
                                    RepoComparisonInstanceData(
                                        isProd = null,
                                        azure = mutableListOf(azureMonitor.copy(values = listOf(it))),
                                        loki = mutableListOf(),
                                        prometheus = mutableListOf()
                                    )
                                )
                            }
                    }
                }
            }
            val promJob = async {
                compared.prometheus?.forEach { prometheus ->
                    prometheus.values.forEach {
                        if (keys.contains(it.first))
                            byTme[it.first]?.prometheus?.add(
                                prometheus.copy(values = setOf(it))
                            )
                        else
                            it.first.let { it1 ->
                                byTme.put(
                                    it1,
                                    RepoComparisonInstanceData(
                                        isProd = null,
                                        azure = mutableListOf(),
                                        loki = mutableListOf(),
                                        prometheus = mutableListOf(prometheus.copy(values = setOf(it)))
                                    )
                                )
                            }
                    }
                }
            }
            val lokiJob = async {
                compared.loki?.forEach { lokiMatch ->
                    if (keys.contains(lokiMatch.time))
                        byTme[lokiMatch.time]?.loki?.add(lokiMatch)
                    else
                        byTme[lokiMatch.time] = RepoComparisonInstanceData(
                            isProd = null,
                            azure = mutableListOf(),
                            loki = mutableListOf(lokiMatch),
                            prometheus = mutableListOf()
                        )
                }
            }
            joinAll(jobAzure, promJob, lokiJob)
        }
        return byTme.map { ComparisonInstanceData(it.key, it.value) }
    }

    override fun compareByTime(): List<ComparisonInstanceData> {
        val time = LocalDateTime.now()
        return compareByTime(time.minusHours(1), time)
    }
}