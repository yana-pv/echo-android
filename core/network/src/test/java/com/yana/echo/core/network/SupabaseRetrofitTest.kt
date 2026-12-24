package com.yana.echo.core.network

import java.io.IOException
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SupabaseRetrofitTest {
    private val projectUrl = "https://echo.example/"
    private val publishableKey = "sb_publishable_test"

    @Test
    fun setsApiKeyAndPreservesUserAuthorization() {
        val client = OkHttpClient.Builder()
            .addInterceptor(SupabaseHeadersInterceptor(projectUrl.toHttpUrl(), publishableKey))
            .addInterceptor { chain ->
                val request = chain.request()
                assertEquals(publishableKey, request.header("apikey"))
                assertEquals("Bearer user-token", request.header("Authorization"))
                Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("{}".toResponseBody())
                    .build()
            }
            .build()
        val request = Request.Builder()
            .url("${projectUrl}rest/v1/answers")
            .header("Authorization", "Bearer user-token")
            .build()

        client.newCall(request).execute().use { assertEquals(200, it.code) }
    }

    @Test
    fun refusesRequestsToAnotherOriginBeforeSendingCredentials() {
        val retrofit = createSupabaseRetrofit(projectUrl, publishableKey)
        val request = Request.Builder().url("https://other.invalid/rest/v1/answers").build()

        val error = assertThrows(IOException::class.java) {
            retrofit.callFactory().newCall(request).execute().close()
        }
        assertEquals("Supabase requests must target the configured project origin.", error.message)
    }
}
