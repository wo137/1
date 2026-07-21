package com.silverguard.app.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface SilverGuardApi {

    @POST("report/usage")
    suspend fun reportUsage(@Body usageData: Map<String, Any>): retrofit2.Response<Unit>
}
