package edu.hm.severin.thesis.network.web

import com.google.gson.JsonObject
import edu.hm.severin.thesis.model.external.web.AppGraphQLResponse
import retrofit2.Call
import retrofit2.http.*

/**
 * Interface pulling GraphQlData
 *  This class is specific to the web-application
 *
 */
interface IAPIAppGraphQl {
    //@Headers("Content-Type: application/json")

    @POST
    fun postGraphQLQuery(
        @Body query: JsonObject,
        @Url url: String = "api/middleware/graphql",
    ): Call<AppGraphQLResponse?>
}