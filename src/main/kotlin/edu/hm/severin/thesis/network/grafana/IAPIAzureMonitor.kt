package edu.hm.severin.thesis.network.grafana

import edu.hm.severin.thesis.model.external.grafana.AMRequestBody
import edu.hm.severin.thesis.model.external.grafana.AMResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Url

/**
 * Interface to connect to Azure Monitor
 */
interface IAPIAzureMonitor {
    /**
     * post query request to Azure Monitor instance
     * @param query json request body
     */
    @Headers("Content-Type: application/json")
    @POST
    fun postQuery(@Body query: AMRequestBody, @Url url: String = ""): Call<AMResponse?>
}