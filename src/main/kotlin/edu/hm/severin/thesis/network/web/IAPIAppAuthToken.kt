package edu.hm.severin.thesis.network.web

import edu.hm.severin.thesis.model.external.web.AppTokenResponse
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Url

/**
 * Interface pulling Auth bearer token
 *  This class is specific to the web-application
 *
 */
interface IAPIAppAuthToken {
    @POST
    @FormUrlEncoded
    fun getToken(
        @Url url: String = "",
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
        @Field("grant_type") grantType: String = "client_credentials"
    ): Call<AppTokenResponse>
}