package edu.hm.severin.thesis.network

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

/**
 * Bearer token interceptor, to add bearer Token Api call
 *
 * @property secretProperties bearer Token
 */
class BearerTokenInterceptor(private val secretProperties: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val newRequest: Request = chain.request().newBuilder()
            .header("Authorization", "Bearer $secretProperties")
            .build()

        return chain.proceed(newRequest)
    }
}