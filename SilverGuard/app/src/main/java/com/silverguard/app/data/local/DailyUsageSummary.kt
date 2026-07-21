package com.silverguard.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_usage_summary",
    indices = [Index(value = ["date"], unique = true)]
)
data class DailyUsageSummary(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val totalScreenTime: Long,
    val appCount: Int,
    val recordDate: Long = System.currentTimeMillis()
)
