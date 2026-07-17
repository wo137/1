package com.silverguard.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_usage",
    indices = [Index(value = ["packageName", "date"], unique = true)]
)
data class AppUsageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val packageName: String,
    val appName: String,
    val totalTimeInForeground: Long,
    val launchCount: Int = 0,
    val date: String,
    val lastUpdated: Long = System.currentTimeMillis()
)
