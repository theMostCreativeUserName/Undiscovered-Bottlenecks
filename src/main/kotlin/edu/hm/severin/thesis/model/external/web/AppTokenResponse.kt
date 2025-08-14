package edu.hm.severin.thesis.model.external.web

import com.google.gson.annotations.SerializedName

data class AppTokenResponse(

	@field:SerializedName("access_token")
	val accessToken: String? = null,

	@field:SerializedName("refresh_token")
	val refreshToken: String? = null,

	@field:SerializedName("refresh_expires_in")
	val refreshExpiresIn: Int? = null,

	@field:SerializedName("not-before-policy")
	val notBeforePolicy: Int? = null,

	@field:SerializedName("scope")
	val scope: String? = null,

	@field:SerializedName("id_token")
	val idToken: String? = null,

	@field:SerializedName("token_type")
	val tokenType: String? = null,

	@field:SerializedName("session_state")
	val sessionState: String? = null,

	@field:SerializedName("expires_in")
	val expiresIn: Int? = null
)
