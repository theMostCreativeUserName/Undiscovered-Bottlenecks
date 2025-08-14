package edu.hm.severin.thesis.model.external.grafana

import com.google.gson.annotations.SerializedName

data class AMResponse(

	@field:SerializedName("results")
	val results: Results? = null
)

data class Labels(
	val any: Any? = null
)

data class Reference(

	@field:SerializedName("frames")
	val frames: List<FramesItem?>? = null
)

data class FieldsItem(

    @field:SerializedName("typeInfo")
	val typeInfo: TypeInfo? = null,

    @field:SerializedName("name")
	val name: String? = null,

    @field:SerializedName("type")
	val type: String? = null,

    @field:SerializedName("config")
	val config: Config? = null,

    @field:SerializedName("labels")
	val labels: Labels? = null
)

data class TypeInfo(

	@field:SerializedName("nullable")
	val nullable: Boolean? = null,

	@field:SerializedName("frame")
	val frame: String? = null
)

data class LinksItem(

	@field:SerializedName("targetBlank")
	val targetBlank: Boolean? = null,

	@field:SerializedName("title")
	val title: String? = null,

	@field:SerializedName("url")
	val url: String? = null
)

data class Schema(

	@field:SerializedName("refId")
	val refId: String? = null,

	@field:SerializedName("fields")
	val fields: List<FieldsItem?>? = null
)

data class Results(

	@field:SerializedName("A")
	val refId: Reference? = null
)

data class Config(

	@field:SerializedName("unit")
	val unit: String? = null,

	@field:SerializedName("links")
	val links: List<LinksItem?>? = null
)

data class AMData(

	@field:SerializedName("values")
	val values: List<List<Long?>?>? = null
)

data class FramesItem(

    @field:SerializedName("schema")
	val schema: Schema? = null,

    @field:SerializedName("data")
	val aMData: AMData? = null
)
