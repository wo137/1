package com.silverguard.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserConfigDao {

    @Query("SELECT value FROM user_config WHERE key = :key")
    suspend fun getConfig(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setConfig(config: UserConfigEntity)

    @Query("DELETE FROM user_config WHERE key = :key")
    suspend fun deleteConfig(key: String)
}
