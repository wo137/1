package com.silverguard.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppUsageDao {

    @Query("SELECT * FROM app_usage WHERE date = :date ORDER BY totalTimeInForeground DESC")
    fun getUsageByDate(date: String): Flow<List<AppUsageEntity>>

    @Query("SELECT SUM(totalTimeInForeground) FROM app_usage WHERE date = :date")
    fun getTotalUsageByDate(date: String): Flow<Long?>

    @Query("SELECT * FROM app_usage WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC, totalTimeInForeground DESC")
    fun getUsageByDateRange(startDate: String, endDate: String): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE packageName = :pkg AND date = :date")
    suspend fun getAppUsageForDate(pkg: String, date: String): AppUsageEntity?

    @Query("SELECT COUNT(DISTINCT packageName) FROM app_usage WHERE date = :date")
    fun getAppCountByDate(date: String): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(usage: AppUsageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(usageList: List<AppUsageEntity>)

    @Query("DELETE FROM app_usage WHERE date < :beforeDate")
    suspend fun deleteOlderThan(beforeDate: String)
}
