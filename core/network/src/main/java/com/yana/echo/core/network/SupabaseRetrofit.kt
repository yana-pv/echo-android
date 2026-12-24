package com.yana.echo.core.network

import java.io.IOException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

fun createSupabaseRetrofit(projectUrl: String, publishableKey: String): Retrofit {
    val baseUrl = projectUrl.toHttpUrl()
    require(baseUrl.isHttps) { "Supabase requires an HTTPS URL." }
    require(Regex("sb_publishable_[A-Za-z0-9_-]+").matches(publishableKey)) {
        "Set SUPABASE_PUBLISHABLE_KEY to the project's publishable key."
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(SupabaseHeadersInterceptor(baseUrl, publishableKey))
        .followRedirects(false)
        .build()

    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
        .build()
}

internal class SupabaseHeadersInterceptor(
    private val baseUrl: HttpUrl,
    private val publishableKey: String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        if (url.scheme != baseUrl.scheme || url.host != baseUrl.host || url.port != baseUrl.port) {
            throw IOException("Supabase requests must target the configured project origin.")
        }

        return chain.proceed(request.newBuilder().header("apikey", publishableKey).build())
    }
}
