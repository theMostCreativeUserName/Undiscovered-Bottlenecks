package edu.hm.severin.thesis.model.external.grafana

import com.google.gson.annotations.SerializedName

data class PrometheusResponse(

    @field:SerializedName("data")
    val data: PromData? = null,

    @field:SerializedName("status")
    val status: String? = null
)

data class PromData(

    @field:SerializedName("result")
    val result: List<PromResultItem?>? = null,

    @field:SerializedName("resultType")
    val resultType: String? = null
)

data class PromResultItem(

    @field:SerializedName("metric")
    val metric: Metric? = null,

    @field:SerializedName("values")
    val values: List<List<String?>?>? = null
)

data class Metric(

    @field:SerializedName("container")
    val container: String? = null,

    @field:SerializedName("pod")
    val pod: String? = null,

    @field:SerializedName("client_id")
    val clientId: String? = null,

    @field:SerializedName("endpoint")
    val endpoint: String? = null,

    @field:SerializedName("application")
    val application: String? = null,

    @field:SerializedName("__name__")
    val name: String? = null,

    @field:SerializedName("service")
    val service: String? = null,

    @field:SerializedName("namespace")
    val namespace: String? = null,

    @field:SerializedName("job")
    val job: String? = null,

    @field:SerializedName("resource")
    val resource: String? = null,

    @field:SerializedName("unit")
    val unit: String? = null,

    @field:SerializedName("severity")
    val severity: String? = null,

    @field:SerializedName("dataSetName")
    val dataSetName: String? = null,

    @field:SerializedName("error")
    val error: String? = null,

    @field:SerializedName("alertstate")
    val alertState: String? = null,

    @field:SerializedName("alertname")
    val alertName: String? = null,

    @field:SerializedName("edge_device")
    val edgeDevice: String? = null,

    @field:SerializedName("iothub")
    val iothub: String? = null,

    @field:SerializedName("exception")
    val exception: String? = null,

    @field:SerializedName("failure_type")
    val failureType: String? = null,

    @field:SerializedName("scope")
    val scope: String? = null,

    @field:SerializedName("topic")
    val topic: String? = null,
)
