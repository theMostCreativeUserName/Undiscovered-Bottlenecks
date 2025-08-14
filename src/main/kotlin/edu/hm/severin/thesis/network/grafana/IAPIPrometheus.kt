package edu.hm.severin.thesis.network.grafana

import edu.hm.severin.thesis.model.external.grafana.PrometheusResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface to connect to Prometheus
 */
interface IAPIPrometheus {
    /**
     * query prometheus instance
     * @param startTime start time for catch
     * @param endTime end time for catch
     * @param steps step between each call (default metric s)
     * @param query query to look for (predefined in properties)
     */
    @GET("query_range")
    fun getQueryResponse(
        @Query("start") startTime: String,
        @Query("end") endTime: String,
        @Query("step") steps: Int,
        @Query("query") query: String
    ): Call<PrometheusResponse?>
}