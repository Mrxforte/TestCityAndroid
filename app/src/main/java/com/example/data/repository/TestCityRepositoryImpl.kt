package com.example.data.repository

import com.example.data.catalog.TestCityCatalogDataSource
import com.example.data.local.dao.TestCityDao
import com.example.data.local.entity.AttemptRecordEntity
import com.example.data.local.entity.CacheEntryEntity
import com.example.data.local.entity.OfflinePackEntity
import com.example.data.local.entity.SavedQuestionEntity
import com.example.domain.model.AttemptRecord
import com.example.domain.model.AuditFinding
import com.example.domain.model.CacheEntryState
import com.example.domain.model.CacheExpirationPolicy
import com.example.domain.model.OfflinePackRecord
import com.example.domain.model.SampleQuestion
import com.example.domain.model.SavedQuestionRecord
import com.example.domain.model.ScreenMetadata
import com.example.domain.model.SubjectProfile
import com.example.domain.repository.TestCityRepository
import java.util.LinkedHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TestCityRepositoryImpl @Inject constructor(
    private val dao: TestCityDao,
    private val catalog: TestCityCatalogDataSource
) : TestCityRepository {

    // Bounded in-memory LRU cache (max 24 items) to prevent high memory usage
    private val memoryCache = object : LinkedHashMap<String, CacheEntryState>(
        CacheExpirationPolicy.MAX_MEMORY_ENTRIES,
        0.75f,
        true
    ) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CacheEntryState>?): Boolean {
            return size > CacheExpirationPolicy.MAX_MEMORY_ENTRIES
        }
    }

    override fun observeActiveCacheEntries(nowMillis: Long): Flow<List<CacheEntryState>> {
        return dao.observeValidCacheEntries(nowMillis).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeAttempts(): Flow<List<AttemptRecord>> {
        return dao.observeAttempts().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeSavedQuestions(): Flow<List<SavedQuestionRecord>> {
        return dao.observeSavedQuestions().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeOfflinePacks(): Flow<List<OfflinePackRecord>> {
        return dao.observeOfflinePacks().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun ensureSeedData(nowMillis: Long) {
        evictExpiredAndEnforceBounds(nowMillis)

        if (dao.countOfflinePacks() == 0) {
            val pack1 = OfflinePackRecord(
                packId = "pack_tarix_7",
                subjectCode = "tarix",
                subjectName = "Tarix",
                grade = 7,
                bookName = "7-sinf O‘zbekiston tarixi",
                questionCount = 30,
                sizeKb = 148,
                downloadedAtMillis = nowMillis,
                expiresAtMillis = CacheExpirationPolicy.computeExpiry(
                    nowMillis,
                    CacheExpirationPolicy.SUBJECT_PACK_TTL_MS
                )
            )
            val pack2 = OfflinePackRecord(
                packId = "pack_matematika_9",
                subjectCode = "matematika",
                subjectName = "Matematika",
                grade = 9,
                bookName = "9-sinf Algebra va tenglamalar",
                questionCount = 20,
                sizeKb = 112,
                downloadedAtMillis = nowMillis,
                expiresAtMillis = CacheExpirationPolicy.computeExpiry(
                    nowMillis,
                    CacheExpirationPolicy.SUBJECT_PACK_TTL_MS
                )
            )
            dao.upsertOfflinePack(OfflinePackEntity.fromDomain(pack1))
            dao.upsertOfflinePack(OfflinePackEntity.fromDomain(pack2))
        }

        if (dao.countSavedQuestions() == 0) {
            dao.insertSavedQuestion(
                SavedQuestionEntity(
                    questionId = "sq_math_linear",
                    subjectCode = "matematika",
                    subjectName = "Matematika",
                    title = "Chiziqli tenglama",
                    prompt = "2x + 6 = 14. x qiymatini toping.",
                    correctOption = "B",
                    explanation = "2x = 14 − 6 = 8. Demak, x = 4.",
                    savedAtMillis = nowMillis - 120_000L
                )
            )
            dao.insertSavedQuestion(
                SavedQuestionEntity(
                    questionId = "sq_hist_capital",
                    subjectCode = "tarix",
                    subjectName = "Tarix",
                    title = "Davlatlar va poytaxtlar",
                    prompt = "O‘zbekiston Respublikasining poytaxti qaysi shahar?",
                    correctOption = "B",
                    explanation = "O‘zbekiston Respublikasining poytaxti Toshkent shahri.",
                    savedAtMillis = nowMillis - 60_000L
                )
            )
        }

        if (dao.countAttempts() == 0) {
            dao.insertAttempt(
                AttemptRecordEntity(
                    attemptId = "att_seed_1",
                    mode = "Mavzuli test",
                    subjectCode = "tarix",
                    subjectName = "Tarix",
                    grade = 7,
                    totalQuestions = 30,
                    correctAnswers = 24,
                    scorePercent = 80,
                    durationFormatted = "18:42",
                    createdAtMillis = nowMillis - 3_600_000L,
                    isSynced = true
                )
            )
            dao.insertAttempt(
                AttemptRecordEntity(
                    attemptId = "att_seed_2",
                    mode = "Aralash test",
                    subjectCode = "matematika",
                    subjectName = "Matematika · Tarix",
                    grade = 9,
                    totalQuestions = 20,
                    correctAnswers = 18,
                    scorePercent = 90,
                    durationFormatted = "14:10",
                    createdAtMillis = nowMillis - 86_400_000L,
                    isSynced = true
                )
            )
        }
    }

    override suspend fun getCachedPayload(key: String, nowMillis: Long): String? {
        synchronized(memoryCache) {
            val inMemory = memoryCache.get(key)
            if (inMemory != null) {
                if (!inMemory.isExpired(nowMillis)) {
                    return inMemory.payloadJson
                } else {
                    memoryCache.remove(key)
                }
            }
        }

        val entity = dao.getCacheEntryByKey(key) ?: return null
        if (CacheExpirationPolicy.isExpired(entity.expiresAtMillis, nowMillis)) {
            dao.deleteExpiredCacheEntries(nowMillis)
            synchronized(memoryCache) { memoryCache.remove(key) }
            return null
        }

        dao.touchCacheEntry(key, nowMillis)
        val refreshed = entity.copy(
            lastAccessedMillis = nowMillis,
            accessCount = entity.accessCount + 1
        ).toDomain()
        synchronized(memoryCache) {
            memoryCache.put(key, refreshed)
        }
        return refreshed.payloadJson
    }

    override suspend fun putCachedPayload(
        key: String,
        category: String,
        payload: String,
        ttlMillis: Long,
        markDirty: Boolean,
        nowMillis: Long
    ) {
        val clampedPayload = CacheExpirationPolicy.clampPayloadForLowMemory(payload)
        val expiresAt = CacheExpirationPolicy.computeExpiry(nowMillis, ttlMillis)
        val existing = dao.getCacheEntryByKey(key)
        val entity = CacheEntryEntity(
            cacheKey = key,
            category = category,
            payloadJson = clampedPayload,
            updatedAtMillis = nowMillis,
            expiresAtMillis = expiresAt,
            lastAccessedMillis = nowMillis,
            accessCount = (existing?.accessCount ?: 0) + 1,
            isDirtyForSync = markDirty
        )
        dao.upsertCacheEntry(entity)
        synchronized(memoryCache) {
            memoryCache.put(key, entity.toDomain())
        }
        dao.trimCacheToMaxEntries(CacheExpirationPolicy.MAX_ROOM_CACHE_ENTRIES)
    }

    override suspend fun evictExpiredAndEnforceBounds(nowMillis: Long): Int {
        val deletedExpired = dao.deleteExpiredCacheEntries(nowMillis)
        val deletedPacks = dao.deleteExpiredOfflinePacks(nowMillis)
        val trimmed = dao.trimCacheToMaxEntries(CacheExpirationPolicy.MAX_ROOM_CACHE_ENTRIES)
        synchronized(memoryCache) {
            val entries = memoryCache.entries.toList()
            for ((k, v) in entries) {
                if (v.isExpired(nowMillis)) {
                    memoryCache.remove(k)
                }
            }
        }
        return deletedExpired + deletedPacks + trimmed
    }

    override suspend fun syncDirtyRecords(nowMillis: Long): Int {
        val syncedCacheCount = dao.markAllCacheEntriesSynced(nowMillis)
        val syncedAttemptCount = dao.markAllAttemptsSynced()
        synchronized(memoryCache) {
            val entries = memoryCache.entries.toList()
            for ((k, v) in entries) {
                if (v.isDirtyForSync) {
                    memoryCache[k] = v.copy(isDirtyForSync = false, updatedAtMillis = nowMillis)
                }
            }
        }
        return syncedCacheCount + syncedAttemptCount
    }

    override suspend fun saveAttempt(record: AttemptRecord) {
        dao.insertAttempt(AttemptRecordEntity.fromDomain(record))
    }

    override suspend fun toggleSavedQuestion(record: SavedQuestionRecord) {
        val existing = dao.getSavedQuestionById(record.questionId)
        if (existing != null) {
            dao.deleteSavedQuestionById(record.questionId)
        } else {
            dao.insertSavedQuestion(SavedQuestionEntity.fromDomain(record))
        }
    }

    override suspend fun downloadOfflinePack(record: OfflinePackRecord) {
        dao.upsertOfflinePack(OfflinePackEntity.fromDomain(record))
    }

    override suspend fun removeOfflinePack(packId: String) {
        dao.deleteOfflinePackById(packId)
    }

    override fun getAllScreens(): List<ScreenMetadata> = catalog.screens

    override fun getScreenById(id: Int): ScreenMetadata {
        return catalog.screens.firstOrNull { it.id == id } ?: catalog.screens[12] // Default Home (13)
    }

    override fun getScreenByKind(kind: String): ScreenMetadata? {
        return catalog.screens.firstOrNull { it.kind == kind }
    }

    override fun getAllSubjects(): List<SubjectProfile> = catalog.subjects

    override fun getSubjectByCode(code: String): SubjectProfile = catalog.getSubject(code)

    override fun getSampleQuestion(subjectCode: String): SampleQuestion =
        catalog.getQuestionForSubject(subjectCode)

    override fun getAuditFindings(): List<AuditFinding> = catalog.auditFindings

    override fun getApiContractsForScreen(screenId: Int): List<String> =
        catalog.getApiContracts(screenId)

    override fun getRouteFlowForScreen(screenId: Int): String =
        catalog.getRouteFlow(screenId)

    override fun getApiStatusForScreen(screenId: Int): String =
        catalog.getApiStatus(screenId)
}
