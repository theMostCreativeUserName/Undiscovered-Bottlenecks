package edu.hm.severin.thesis.model.external.grafana

import com.google.gson.annotations.SerializedName

data class AMRequestBody(

    @field:SerializedName("from")
    val from: String? = null,

    @field:SerializedName("to")
    val to: String? = null,

    @field:SerializedName("queries")
    val queries: List<QueriesItem?>? = null
)

data class AzureMonitor(

    @field:SerializedName("resourceGroup")
    val resourceGroup: String? = null,

    @field:SerializedName("timeGrain")
    val timeGrain: String? = null,

    @field:SerializedName("metricName")
    val metricName: String? = null,

    @field:SerializedName("dimensionFilters")
    val dimensionFilters: List<Any?>? = null,

    @field:SerializedName("top")
    val top: String? = null,

    @field:SerializedName("alias")
    val alias: String? = null,

    @field:SerializedName("resourceName")
    val resourceName: String? = null,

    @field:SerializedName("aggregation")
    val aggregation: String? = null,

    @field:SerializedName("metricNamespace")
    val metricNamespace: String? = null,

    @field:SerializedName("metricDefinition")
    val metricDefinition: String? = null,

    @field:SerializedName("resourceType")
    val resourceType: String? = null
)

data class QueriesItem(

    @field:SerializedName("intervalMs")
    val intervalMs: Int? = null,

    @field:SerializedName("maxDataPoints")
    val maxDataPoints: Int? = null,

    @field:SerializedName("datasourceId")
    val datasourceId: Int? = null,

    @field:SerializedName("refId")
    val refId: String? = null,

    @field:SerializedName("subscription")
    val subscription: String? = null,

    @field:SerializedName("azureMonitor")
    val azureMonitor: AzureMonitor? = null,

    @field:SerializedName("queryType")
    val queryType: String? = null
)
