package com.example.domain.repository

import com.example.domain.model.AttemptRecord
import com.example.domain.model.AuditFinding
import com.example.domain.model.CacheEntryState
import com.example.domain.model.OfflinePackRecord
import com.example.domain.model.SampleQuestion
import com.example.domain.model.SavedQuestionRecord
import com.example.domain.model.ScreenMetadata
import com.example.domain.model.SubjectProfile
import kotlinx.coroutines.flow.Flow

interface TestCityRepository {
    fun observeActiveCacheEntries(nowMillis: Long = System.currentTimeMillis()): Flow<List<CacheEntryState>>
    fun observeAttempts(): Flow<List<AttemptRecord>>
    fun observeSavedQuestions(): Flow<List<SavedQuestionRecord>>
    fun observeOfflinePacks(): Flow<List<OfflinePackRecord>>

    suspend fun ensureSeedData(nowMillis: Long = System.currentTimeMillis())
    suspend fun getCachedPayload(key: String, nowMillis: Long = System.currentTimeMillis()): String?
    suspend fun putCachedPayload(
        key: String,
        category: String,
        payload: String,
        ttlMillis: Long,
        markDirty: Boolean = true,
        nowMillis: Long = System.currentTimeMillis()
    )
    suspend fun evictExpiredAndEnforceBounds(nowMillis: Long = System.currentTimeMillis()): Int
    suspend fun syncDirtyRecords(nowMillis: Long = System.currentTimeMillis()): Int

    suspend fun saveAttempt(record: AttemptRecord)
    suspend fun toggleSavedQuestion(record: SavedQuestionRecord)
    suspend fun downloadOfflinePack(record: OfflinePackRecord)
    suspend fun removeOfflinePack(packId: String)

    fun getAllScreens(): List<ScreenMetadata>
    fun getScreenById(id: Int): ScreenMetadata
    fun getScreenByKind(kind: String): ScreenMetadata?
    fun getAllSubjects(): List<SubjectProfile>
    fun getSubjectByCode(code: String): SubjectProfile
    fun getSampleQuestion(subjectCode: String): SampleQuestion
    fun getAuditFindings(): List<AuditFinding>
    fun getApiContractsForScreen(screenId: Int): List<String>
    fun getRouteFlowForScreen(screenId: Int): String
    fun getApiStatusForScreen(screenId: Int): String
}
