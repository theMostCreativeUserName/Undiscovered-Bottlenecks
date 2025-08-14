package edu.hm.severin.thesis.model.external.grafana

import com.google.gson.annotations.SerializedName


data class DatasourceResponseItem(

    @field:SerializedName("access")
	val access: String? = null,

    @field:SerializedName("basicAuth")
	val basicAuth: Boolean? = null,

    @field:SerializedName("typeName")
	val typeName: String? = null,

    @field:SerializedName("readOnly")
	val readOnly: Boolean? = null,

    @field:SerializedName("typeLogoUrl")
	val typeLogoUrl: String? = null,

    @field:SerializedName("type")
	val type: String? = null,

    @field:SerializedName("orgId")
	val orgId: Int? = null,

    @field:SerializedName("url")
	val url: String? = null,

    @field:SerializedName("uid")
	val uid: String? = null,

    @field:SerializedName("password")
	val password: String? = null,

    @field:SerializedName("database")
	val database: String? = null,

    @field:SerializedName("isDefault")
	val isDefault: Boolean? = null,

    @field:SerializedName("jsonData")
	val datasourceData: DatasourceData? = null,

    @field:SerializedName("name")
	val name: String? = null,

    @field:SerializedName("id")
	val id: Int? = null,

    @field:SerializedName("user")
	val user: String? = null
)

data class DatasourceData(

	@field:SerializedName("timeInterval")
	val timeInterval: String? = null,

	@field:SerializedName("clientId")
	val clientId: String? = null,

	@field:SerializedName("cloudName")
	val cloudName: String? = null,

	@field:SerializedName("tenantId")
	val tenantId: String? = null,

	@field:SerializedName("subscriptionId")
	val subscriptionId: String? = null,

	@field:SerializedName("azureLogAnalyticsSameAs")
	val azureLogAnalyticsSameAs: Boolean? = null
)
