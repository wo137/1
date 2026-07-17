package com.silverguard.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ChatApiClient {

    private const val DEFAULT_BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/"
    private const val DEFAULT_API_KEY = ""

    private var currentBaseUrl: String = DEFAULT_BASE_URL
    private var currentApiKey: String = DEFAULT_API_KEY

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private var retrofit: Retrofit = buildRetrofit(DEFAULT_BASE_URL)

    private fun buildRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ChatApiService by lazy {
        retrofit.create(ChatApiService::class.java)
    }

    val apiKey: String get() = currentApiKey

    fun configure(baseUrl: String, apiKey: String) {
        if (baseUrl != currentBaseUrl) {
            currentBaseUrl = baseUrl
            retrofit = buildRetrofit(baseUrl)
        }
        currentApiKey = apiKey
    }

    fun isConfigured(): Boolean = currentApiKey.isNotBlank()
}
