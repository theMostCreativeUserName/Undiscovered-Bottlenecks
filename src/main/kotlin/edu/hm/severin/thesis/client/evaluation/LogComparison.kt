package edu.hm.severin.thesis.client.evaluation

import edu.hm.severin.thesis.model.domain.*
import mu.KotlinLogging

/**
 * Log comparison: Compare Logs
 *
 */
class LogComparison : ILogsComparison {
    val logger = KotlinLogging.logger { }


    override fun compare(
        testing: List<DomainDataLoki>,
        production: List<DomainDataLoki>,
        analysedMetrics: RepoComparisonInstanceData
    ): RepoComparisonInstanceData {
        val result: MutableList<RepoLokiMatch> = mutableListOf()
        logger.info { LoggerEnum.LOKI.logPrefix + "Comparing Loki data...." }
        val setTime: MutableList<Long> = mutableListOf()
        // creating map-keys for analysed data
        analysedMetrics.azure?.forEach { domainDataAzureMonitor ->
            domainDataAzureMonitor.values.forEach { it?.first?.let { it1 -> setTime.add(it1)} }
        }
        analysedMetrics.prometheus?.forEach { domainDataPrometheus ->
            domainDataPrometheus.values.forEach { setTime.add(it.first) }
        }
        // map Logs
        testing.forEach { domainDataLoki ->
            domainDataLoki.values.map {
                if (setTime.contains(it.first)) {
                    result.add(
                        RepoLokiMatch(
                            time = it.first,
                            type = "compared-${DataMetricTypeEnum.LOG}",
                            isProd = false,
                            application = domainDataLoki.application,
                            job = domainDataLoki.job,
                            filename = domainDataLoki.filename,
                            log = it.second
                        )
                    )
                }
            }
        }
        production.forEach { domainDataLoki ->
            domainDataLoki.values.map {
                if (setTime.contains(it.first)) {
                    result.add(
                        RepoLokiMatch(
                            time = it.first,
                            type = "compared-${DataMetricTypeEnum.LOG}",
                            isProd = true,
                            application = domainDataLoki.application,
                            job = domainDataLoki.job,
                            filename = domainDataLoki.filename,
                            log = it.second
                        )
                    )
                }
            }
        }
        return analysedMetrics.copy(loki = result.filter { !it.log.endsWith("Node 0 disconnected") }.toMutableList())
    }
}

