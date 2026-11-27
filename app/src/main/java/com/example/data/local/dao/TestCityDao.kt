package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.AttemptRecordEntity
import com.example.data.local.entity.CacheEntryEntity
import com.example.data.local.entity.OfflinePackEntity
import com.example.data.local.entity.SavedQuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TestCityDao {
    // --- Cache Entries with Expiration & Memory-Safe LRU Eviction ---
    @Query("SELECT * FROM cache_entries WHERE expiresAtMillis > :nowMillis ORDER BY lastAccessedMillis DESC")
    fun observeValidCacheEntries(nowMillis: Long): Flow<List<CacheEntryEntity>>

    @Query("SELECT * FROM cache_entries WHERE cacheKey = :key LIMIT 1")
    suspend fun getCacheEntryByKey(key: String): CacheEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCacheEntry(entry: CacheEntryEntity)

    @Query("UPDATE cache_entries SET lastAccessedMillis = :nowMillis, accessCount = accessCount + 1 WHERE cacheKey = :key")
    suspend fun touchCacheEntry(key: String, nowMillis: Long)

    @Query("DELETE FROM cache_entries WHERE expiresAtMillis <= :nowMillis")
    suspend fun deleteExpiredCacheEntries(nowMillis: Long): Int

    @Query(
        """
        DELETE FROM cache_entries 
        WHERE cacheKey NOT IN (
            SELECT cacheKey FROM cache_entries 
            ORDER BY lastAccessedMillis DESC 
            LIMIT :maxEntries
        )
        """
    )
    suspend fun trimCacheToMaxEntries(maxEntries: Int): Int

    @Query("SELECT COUNT(*) FROM cache_entries WHERE isDirtyForSync = 1")
    suspend fun countDirtyCacheEntries(): Int

    @Query("UPDATE cache_entries SET isDirtyForSync = 0, updatedAtMillis = :nowMillis WHERE isDirtyForSync = 1")
    suspend fun markAllCacheEntriesSynced(nowMillis: Long): Int

    // --- Attempt Records ---
    @Query("SELECT * FROM attempt_records ORDER BY createdAtMillis DESC LIMIT 50")
    fun observeAttempts(): Flow<List<AttemptRecordEntity>>

    @Query("SELECT COUNT(*) FROM attempt_records")
    suspend fun countAttempts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: AttemptRecordEntity)

    @Query("UPDATE attempt_records SET isSynced = 1 WHERE isSynced = 0")
    suspend fun markAllAttemptsSynced(): Int

    // --- Saved Questions ---
    @Query("SELECT * FROM saved_questions ORDER BY savedAtMillis DESC")
    fun observeSavedQuestions(): Flow<List<SavedQuestionEntity>>

    @Query("SELECT COUNT(*) FROM saved_questions")
    suspend fun countSavedQuestions(): Int

    @Query("SELECT * FROM saved_questions WHERE questionId = :id LIMIT 1")
    suspend fun getSavedQuestionById(id: String): SavedQuestionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedQuestion(question: SavedQuestionEntity)

    @Query("DELETE FROM saved_questions WHERE questionId = :id")
    suspend fun deleteSavedQuestionById(id: String)

    // --- Offline Packs ---
    @Query("SELECT * FROM offline_packs ORDER BY downloadedAtMillis DESC")
    fun observeOfflinePacks(): Flow<List<OfflinePackEntity>>

    @Query("SELECT COUNT(*) FROM offline_packs")
    suspend fun countOfflinePacks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflinePack(pack: OfflinePackEntity)

    @Query("DELETE FROM offline_packs WHERE packId = :packId")
    suspend fun deleteOfflinePackById(packId: String)

    @Query("DELETE FROM offline_packs WHERE expiresAtMillis <= :nowMillis")
    suspend fun deleteExpiredOfflinePacks(nowMillis: Long): Int
}
