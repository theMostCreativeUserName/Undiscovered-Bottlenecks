package edu.hm.severin.thesis.model.external.web

import com.google.gson.annotations.SerializedName

data class AppEnvResponse(

	@field:SerializedName("VITE_KEYCLOAK_URL")
	val keycloakUrl: String? = null,

	@field:SerializedName("VITE_PLATFORM_IOTHUB_ENABLED")
	val iothubEnabled: String? = null,

	@field:SerializedName("VITE_DISABLED_FEATURES")
	val disabledFeatures: String? = null,

	@field:SerializedName("VITE_KEYCLOAK_CLIENT_ID")
	val keycloakClientId: String? = null,

	@field:SerializedName("VITE_KEYCLOAK_REALM")
	val keycloakReal: String? = null,

	@field:SerializedName("VITE_GRAPHQL_WS")
	val qraphqlWs: String? = null,

	@field:SerializedName("VITE_PLATFORM_OPCUA_ENABLED")
	val opcuaEnabled: String? = null
)
