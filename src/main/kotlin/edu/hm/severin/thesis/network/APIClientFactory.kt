package edu.hm.severin.thesis.network

import com.google.gson.GsonBuilder
import edu.hm.severin.thesis.model.domain.exceptions.NoAPIKeyException
import mu.KotlinLogging
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.Duration

/**
 * Creates a retrofit/okhttp client
 *
 */
class APIClientFactory {



    /**
     * Get instance of client
     *
     * @param baseurl
     * @return Retrofit instance
     */
    fun getInstance(baseurl: String, bearerToken: String?): Retrofit {
        val logging: HttpLoggingInterceptor = HttpLoggingInterceptor()
            .setLevel(HttpLoggingInterceptor.Level.BODY)
        val client = if (bearerToken != null) {

            OkHttpClient.Builder().addInterceptor(BearerTokenInterceptor(bearerToken))//.addInterceptor(logging)
                .callTimeout(Duration.ofSeconds(60)).build()
        } else {
            KotlinLogging.logger { }.warn { "no API key for $baseurl" }
            throw NoAPIKeyException()
        }

        return Retrofit.Builder()
            .client(client)
            .baseUrl(baseurl)
            .addConverterFactory(
                GsonConverterFactory.create(
                    GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient()
                        .create()
                )
            )
            .build()
    }

    fun getInstanceNoToken(baseurl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseurl)
            .addConverterFactory(
                GsonConverterFactory.create(
                    GsonBuilder()
                        .serializeNulls().serializeSpecialFloatingPointValues().setLenient()
                        .create()
                )
            )
            .build()
    }

}