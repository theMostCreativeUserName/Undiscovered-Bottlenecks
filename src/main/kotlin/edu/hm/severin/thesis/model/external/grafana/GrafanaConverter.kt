package edu.hm.severin.thesis.model.external.grafana

import edu.hm.severin.thesis.model.domain.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit

class GrafanaConverter {
    companion object {
        fun convertAMResponseToDomainDataAzureMonitor(
            original: AMResponse,
            body: AMRequestBody
        ): List<DomainDataAzureMonitor> {
            val result = mutableListOf<DomainDataAzureMonitor>()
            original.results?.refId?.frames.let {
                it?.let { items ->
                    result.addAll(items.map { framesItem ->
                        val resultingValues = mutableListOf<Pair<Long?, Long?>>()
                        // first element is always time
                        val schemes = framesItem?.schema?.fields?.get(1)
                        val time = framesItem?.aMData?.values?.get(0)
                        val data = framesItem?.aMData?.values?.get(1)
                        for (i in time?.indices!!) {
                            // epoch timestamp in ms is converted to s
                            val passedInSeconds = data?.get(0)
                                ?.let { it1 -> TimeUnit.SECONDS.convert(it1, TimeUnit.MILLISECONDS) }
                            val element: Pair<Long?, Long?> = Pair(
                                passedInSeconds?.let { it1 ->
                                    LocalDateTime.ofInstant(Instant.ofEpochMilli(body.from?.toLong()!!), ZoneOffset.UTC)
                                        .plusSeconds(
                                            it1
                                        ).toEpochSecond(
                                            ZoneOffset.UTC
                                        )
                                }, data?.get(i)
                            )
                            resultingValues.add(element)
                        }
                        DomainDataAzureMonitor(
                            type = DataMetricTypeEnum.METRIC.value,
                            metricName = schemes?.name!!,
                            valueFrame = schemes.typeInfo?.frame!!,
                            link = schemes.config?.links?.get(0)?.url!!,
                            values = resultingValues.distinct(),
                            metricNameSpace = body.queries?.get(0)?.azureMonitor?.metricNamespace!!
                        )
                    })
                }
            }

            return result
        }

        fun convertLokiResponseToDomainDataLoki(original: LokiResponse, startTime: Long): List<DomainDataLoki> {

            return original.lokiData?.result?.map { resultItem ->
                val data: List<Pair<Long, String>> = (resultItem?.values?.map {
                    // first element is always time
                    // epoch nanoseconds needs to be converted to s
                    val seconds = it!![0]?.let { it1 -> TimeUnit.SECONDS.convert(it1.toLong(), TimeUnit.NANOSECONDS) }
                    Pair(seconds!!, it[1].toString())
                }?.toList() ?: mutableListOf())

                DomainDataLoki(
                    type = DataMetricTypeEnum.LOG.value,
                    application = resultItem?.stream?.app!!,
                    job = resultItem.stream.job!!,
                    values = data,
                    filename = resultItem.stream.filename!!
                )
            }?.toList() ?: mutableListOf()
        }

        fun convertPromDataToDomainDataPrometheus(original: PromData): List<DomainDataPrometheus> {
            if (original.result.isNullOrEmpty())
                return emptyList()
            else
                return original.result.stream().map {
                    val data: List<Pair<Long, Float>> =
                        it?.values?.map { item ->
                            // first element is always time
                            // already as epoch seconds
                            Pair(item?.get(0)!!.toLong(), item[1]!!.toFloat())
                        }!!
                    val metrics = it.metric!!
                    val results = DomainDataPrometheus(
                        type = "",
                        metricName = metrics.name!!,
                        container = metrics.container!!,
                        values = data.toSet(),
                        alert = null,
                        failure = null,
                        iot = null,
                        metric = null,
                        kafka = null
                    )
                    // map to different metric types
                    val mapped = when (true) {
                        (metrics.alertName != null) -> results.copy(
                            type = DataMetricTypeEnum.ALERT.value,
                            alert = DomainDataPrometheusAlert(
                                alertName = metrics.alertName,
                                alertState = metrics.alertState,
                                severity = metrics.severity!!
                            )
                        )

                        (metrics.failureType != null) -> results.copy(
                            type = DataMetricTypeEnum.FAILURE.value,
                            failure = DomainDataPrometheusFailure(
                                endpoint = metrics.endpoint!!,
                                job = metrics.job!!,
                                failureType = metrics.failureType,
                                pod = metrics.pod!!,
                                scope = metrics.scope!!
                            )
                        )

                        (metrics.edgeDevice != null) -> results.copy(
                            type = DataMetricTypeEnum.IOT.value,
                            iot = DomainDataPrometheusIot(
                                dataset = metrics.dataSetName,
                                application = metrics.application!!,
                                endpoint = metrics.endpoint!!,
                                error = metrics.error,
                                exception = metrics.exception,
                                edgeDevice = metrics.edgeDevice
                            )
                        )

                        (metrics.clientId != null) -> results.copy(
                            type = DataMetricTypeEnum.KAFKA.value,
                            kafka = DomainDataPrometheusKafka(
                                application = metrics.application!!,
                                endpoint = metrics.endpoint!!,
                                clientId = metrics.clientId,
                                topic = metrics.topic!!,
                                job = metrics.job!!
                            )
                        )

                        else -> results.copy(
                            type = DataMetricTypeEnum.METRIC.value,
                            metric = DomainDataPrometheusMetric(
                                application = metrics.application,
                                endpoint = metrics.endpoint,
                                job = metrics.job,
                                pod = metrics.pod
                            )
                        )
                    }
                    mapped
                }?.toList() ?: mutableListOf()
        }
    }
}