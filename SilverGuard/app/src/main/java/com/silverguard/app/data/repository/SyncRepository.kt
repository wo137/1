package com.silverguard.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.silverguard.app.core.ThresholdConfig
import com.silverguard.app.data.remote.SyncApiService
import com.silverguard.app.data.remote.SyncUploadRequest
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SyncRepository(
    private val context: Context,
    private val thresholdRepository: ThresholdRepository
) {

    private val syncPrefs: SharedPreferences by lazy {
        context.getSharedPreferences("sync_prefs", 0)
    }

    private var apiService: SyncApiService? = null

    private val deviceId: String by lazy {
        val existing = syncPrefs.getString("device_id", null)
        if (existing != null) existing else {
            val newId = "elder_" + System.currentTimeMillis().toString(16)
            syncPrefs.edit().putString("device_id", newId).apply()
            newId
        }
    }

    fun setServerUrl(url: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(SyncApiService::class.java)
    }

    suspend fun uploadConfig(config: ThresholdConfig): Result<Unit> {
        val api = apiService
        if (api == null) {
            return Result.failure(IllegalStateException("Sync server not configured"))
        }
        return try {
            val request = SyncUploadRequest(
                deviceId = deviceId,
                singleSessionMinutes = config.singleSessionMinutes,
                dailyAppMinutes = config.dailyAppMinutes,
                dailyTotalMinutes = config.dailyTotalMinutes
            )
            val response = api.uploadConfig(request)
            if (response.isSuccessful) {
                syncPrefs.edit()
                    .putLong("last_upload_time", System.currentTimeMillis())
                    .apply()
                Result.success(Unit)
            } else {
                Result.failure(Exception("Upload failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadConfig(): Result<ThresholdConfig?> {
        val api = apiService
        if (api == null) {
            return Result.failure(IllegalStateException("Sync server not configured"))
        }
        return try {
            val response = api.downloadConfig(deviceId)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val config = ThresholdConfig(
                        singleSessionMinutes = body.singleSessionMinutes,
                        dailyAppMinutes = body.dailyAppMinutes,
                        dailyTotalMinutes = body.dailyTotalMinutes
                    )
                    syncPrefs.edit()
                        .putLong("last_download_time", System.currentTimeMillis())
                        .apply()
                    Result.success(config)
                } else {
                    Result.success(null)
                }
            } else {
                Result.failure(Exception("Download failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncIfNeeded(): SyncResult {
        val lastSync = syncPrefs.getLong("last_sync_time", 0)
        val now = System.currentTimeMillis()

        // Sync every 1 minute when app is foregrounded
        if (now - lastSync < 60_000L) {
            return SyncResult.SKIPPED
        }

        // Upload current config
        val currentConfig = thresholdRepository.getCachedConfig()
        val uploadResult = uploadConfig(currentConfig)
        if (uploadResult.isFailure) {
            return SyncResult.UPLOAD_FAILED
        }

        // Download remote config
        val downloadResult = downloadConfig()
        if (downloadResult.isFailure) {
            // Graceful degradation: keep local config unchanged
            return SyncResult.DOWNLOAD_FAILED
        }

        val remoteConfig = downloadResult.getOrNull()
        if (remoteConfig != null) {
            // Apply remote config locally
            thresholdRepository.updateSingleSession(remoteConfig.singleSessionMinutes)
            thresholdRepository.updateDailyApp(remoteConfig.dailyAppMinutes)
            thresholdRepository.updateDailyTotal(remoteConfig.dailyTotalMinutes)
        }

        syncPrefs.edit().putLong("last_sync_time", now).apply()
        return SyncResult.SUCCESS
    }

    enum class SyncResult {
        SUCCESS,
        SKIPPED,
        UPLOAD_FAILED,
        DOWNLOAD_FAILED
    }
}
