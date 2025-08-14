package edu.hm.severin.thesis.network.grafana

import edu.hm.severin.thesis.model.external.grafana.LokiResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface to connect to Grafana Loki
 */
interface IAPILoki {
    /**
     * get query response from Grafana Loki instance over a range of time
     * @param direction direction of the list, can be BACKWARD and FORWARD
     * @param limit maximum amount of data displayed
     * @param query query to look for eg:{app="service3"}
     * @param start start time for catch as a nanosecond Unix epoch
     * @param end end time for catch as a nanosecond Unix epoch
     * @param step step between each call (default metric s)
     */
    @GET("query_range")
    fun getQueryRangeResponse(
        @Query("direction") direction: String,
        @Query("limit") limit: Int,
        @Query("query") query: String,
        @Query("start") start: Long,
        @Query("end") end: Long,
        @Query("step") step: Int
    ): Call<LokiResponse?>

    /**
     * get query response from Grafana Loki instance for one specific time
     * @param direction direction of the list, can be BACKWARD and FORWARD
     * @param limit maximum amount of data displayed
     * @param query query to look for eg:{app="service3"}
     * @param time time of as a nanosecond Unix epoch
     */
    @GET
    fun getQueryResponse(
        @Query("direction") direction: String,
        @Query("limit") limit: Int,
        @Query("query") query: String,
        @Query("time") time: Long
    ): Call<LokiResponse?>

    /**
     * get query response from Grafana Loki instance for current time
     * @param direction direction of the list, can be BACKWARD and FORWARD
     * @param limit maximum amount of data displayed
     * @param query query to look for eg:{app="service3"}
     * @param step step between each call (default metric s)
     */
    @GET("query")
    fun getQueryNowResponse(
        @Query("direction") direction: String,
        @Query("limit") limit: Int,
        @Query("query") query: String
    ): Call<LokiResponse?>
}