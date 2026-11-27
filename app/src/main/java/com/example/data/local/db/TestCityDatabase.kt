package com.example.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.local.dao.TestCityDao
import com.example.data.local.entity.AttemptRecordEntity
import com.example.data.local.entity.CacheEntryEntity
import com.example.data.local.entity.OfflinePackEntity
import com.example.data.local.entity.SavedQuestionEntity

@Database(
    entities = [
        CacheEntryEntity::class,
        AttemptRecordEntity::class,
        SavedQuestionEntity::class,
        OfflinePackEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TestCityDatabase : RoomDatabase() {
    abstract fun testCityDao(): TestCityDao
}
