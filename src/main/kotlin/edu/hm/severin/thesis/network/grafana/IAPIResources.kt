package edu.hm.severin.thesis.network.grafana

import edu.hm.severin.thesis.model.external.grafana.DatasourceResponseItem
import edu.hm.severin.thesis.model.external.grafana.HealthResponse
import retrofit2.Call
import retrofit2.http.GET

/**
 * Interface to connect to Grafana data sources
 */
interface IAPIResources {

    /**
     * Get all available data sources
     */
    @GET("datasources")
    fun getAllDatasources(): Call<List<DatasourceResponseItem?>?>

    @GET("health")
    fun getHealthStatus(): Call<HealthResponse?>
}