package com.silverguard.app.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class SyncUploadRequest(
    val deviceId: String,
    val singleSessionMinutes: Int,
    val dailyAppMinutes: Int,
    val dailyTotalMinutes: Int,
    val timestamp: Long = System.currentTimeMillis()
)

data class SyncDownloadResponse(
    val singleSessionMinutes: Int,
    val dailyAppMinutes: Int,
    val dailyTotalMinutes: Int,
    val timestamp: Long
)

interface SyncApiService {

    @POST("sync/upload")
    suspend fun uploadConfig(@Body request: SyncUploadRequest): Response<Unit>

    @GET("sync/download/{deviceId}")
    suspend fun downloadConfig(@Path("deviceId") deviceId: String): Response<SyncDownloadResponse>
}
