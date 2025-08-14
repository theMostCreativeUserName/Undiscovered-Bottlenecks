package edu.hm.severin.thesis.model.external.grafana

import com.google.gson.annotations.SerializedName

data class HealthResponse(

	@field:SerializedName("database")
	val database: String? = null,

	@field:SerializedName("commit")
	val commit: String? = null,

	@field:SerializedName("version")
	val version: String? = null
)
