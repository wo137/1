package com.silverguard.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyUsageSummaryDao {

    @Query("SELECT * FROM daily_usage_summary WHERE date = :date")
    fun getSummaryByDate(date: String): Flow<DailyUsageSummary?>

    @Query("SELECT * FROM daily_usage_summary WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getSummariesByDateRange(startDate: String, endDate: String): Flow<List<DailyUsageSummary>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(summary: DailyUsageSummary)

    @Query("DELETE FROM daily_usage_summary WHERE date < :beforeDate")
    suspend fun deleteOlderThan(beforeDate: String)
}
