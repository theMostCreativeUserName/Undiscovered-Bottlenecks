package edu.hm.severin.thesis.model.external.grafana

import com.google.gson.annotations.SerializedName

data class LokiResponse(

    @field:SerializedName("data")
	val lokiData: LokiResultData? = null,

    @field:SerializedName("status")
	val status: String? = null
)

data class Summary(

	@field:SerializedName("bytesProcessedPerSecond")
	val bytesProcessedPerSecond: Int? = null,

	@field:SerializedName("execTime")
	val execTime: Any? = null,

	@field:SerializedName("totalLinesProcessed")
	val totalLinesProcessed: Int? = null,

	@field:SerializedName("linesProcessedPerSecond")
	val linesProcessedPerSecond: Int? = null,

	@field:SerializedName("totalBytesProcessed")
	val totalBytesProcessed: Int? = null
)

data class Stats(

    @field:SerializedName("summary")
	val summary: Summary? = null,

    @field:SerializedName("ingester")
	val ingester: Ingester? = null,

    @field:SerializedName("store")
	val store: Store? = null
)

data class Store(

	@field:SerializedName("headChunkBytes")
	val headChunkBytes: Int? = null,

	@field:SerializedName("decompressedBytes")
	val decompressedBytes: Int? = null,

	@field:SerializedName("totalChunksDownloaded")
	val totalChunksDownloaded: Int? = null,

	@field:SerializedName("decompressedLines")
	val decompressedLines: Int? = null,

	@field:SerializedName("totalChunksRef")
	val totalChunksRef: Int? = null,

	@field:SerializedName("headChunkLines")
	val headChunkLines: Int? = null,

	@field:SerializedName("totalDuplicates")
	val totalDuplicates: Int? = null,

	@field:SerializedName("compressedBytes")
	val compressedBytes: Int? = null,

	@field:SerializedName("chunksDownloadTime")
	val chunksDownloadTime: Any? = null
)

data class LokiResultItem(

    @field:SerializedName("stream")
	val stream: Stream? = null,

    @field:SerializedName("values")
	val values: List<List<String?>?>? = null
)

data class Stream(

	@field:SerializedName("app")
	val app: String? = null,

	@field:SerializedName("container")
	val container: String? = null,

	@field:SerializedName("filename")
	val filename: String? = null,

	@field:SerializedName("pod")
	val pod: String? = null,

	@field:SerializedName("stream")
	val stream: String? = null,

	@field:SerializedName("namespace")
	val namespace: String? = null,

	@field:SerializedName("node_name")
	val nodeName: String? = null,

	@field:SerializedName("job")
	val job: String? = null
)

data class Ingester(

	@field:SerializedName("headChunkBytes")
	val headChunkBytes: Int? = null,

	@field:SerializedName("decompressedBytes")
	val decompressedBytes: Int? = null,

	@field:SerializedName("totalLinesSent")
	val totalLinesSent: Int? = null,

	@field:SerializedName("decompressedLines")
	val decompressedLines: Int? = null,

	@field:SerializedName("totalReached")
	val totalReached: Int? = null,

	@field:SerializedName("headChunkLines")
	val headChunkLines: Int? = null,

	@field:SerializedName("totalDuplicates")
	val totalDuplicates: Int? = null,

	@field:SerializedName("totalChunksMatched")
	val totalChunksMatched: Int? = null,

	@field:SerializedName("totalBatches")
	val totalBatches: Int? = null,

	@field:SerializedName("compressedBytes")
	val compressedBytes: Int? = null
)

data class LokiResultData(

    @field:SerializedName("result")
	val result: List<LokiResultItem?>? = null,

    @field:SerializedName("stats")
	val stats: Stats? = null,

    @field:SerializedName("resultType")
	val resultType: String? = null
)
