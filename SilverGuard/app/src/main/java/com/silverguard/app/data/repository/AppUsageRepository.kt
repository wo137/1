package com.silverguard.app.data.repository

import com.silverguard.app.data.local.AppUsageDao
import com.silverguard.app.data.local.AppUsageEntity
import com.silverguard.app.data.local.DailyUsageSummary
import com.silverguard.app.data.local.DailyUsageSummaryDao
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppUsageRepository(
    private val dao: AppUsageDao,
    private val summaryDao: DailyUsageSummaryDao
) {

    private val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())

    fun getTodayUsage(): Flow<List<AppUsageEntity>> {
        return dao.getUsageByDate(dateFormat.format(Date()))
    }

    fun getUsageByDate(date: String): Flow<List<AppUsageEntity>> {
        return dao.getUsageByDate(date)
    }

    fun getTodayTotalUsage(): Flow<Long?> {
        return dao.getTotalUsageByDate(dateFormat.format(Date()))
    }

    fun getTodaySummary(): Flow<DailyUsageSummary?> {
        return summaryDao.getSummaryByDate(dateFormat.format(Date()))
    }

    fun getUsageByDateRange(startDate: String, endDate: String): Flow<List<AppUsageEntity>> {
        return dao.getUsageByDateRange(startDate, endDate)
    }

    fun getSummariesByDateRange(startDate: String, endDate: String): Flow<List<DailyUsageSummary>> {
        return summaryDao.getSummariesByDateRange(startDate, endDate)
    }

    suspend fun saveUsage(entity: AppUsageEntity) {
        dao.insertOrUpdate(entity)
    }

    suspend fun saveSummary(summary: DailyUsageSummary) {
        summaryDao.insertOrUpdate(summary)
    }

    suspend fun cleanOldRecords() {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -30)
        val beforeDate = dateFormat.format(cal.time)
        dao.deleteOlderThan(beforeDate)
        summaryDao.deleteOlderThan(beforeDate)
    }
}
