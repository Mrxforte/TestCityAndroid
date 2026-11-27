package com.example

import com.example.data.catalog.TestCityCatalogDataSource
import com.example.data.local.dao.TestCityDao
import com.example.data.local.entity.AttemptRecordEntity
import com.example.data.local.entity.CacheEntryEntity
import com.example.data.local.entity.OfflinePackEntity
import com.example.data.local.entity.SavedQuestionEntity
import com.example.data.repository.TestCityRepositoryImpl
import com.example.domain.model.CacheExpirationPolicy
import com.example.domain.usecase.DownloadSubjectOfflinePackUseCase
import com.example.domain.usecase.EvictExpiredCacheUseCase
import com.example.domain.usecase.PersistUserSelectionCacheUseCase
import com.example.domain.usecase.RecordQuizAttemptUseCase
import com.example.domain.usecase.SyncLocalFirstStateUseCase
import com.example.domain.usecase.ToggleSavedQuestionUseCase
import com.example.ui.viewmodel.TestCityViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeDao: InMemoryFakeTestCityDao
    private lateinit var catalog: TestCityCatalogDataSource
    private lateinit var repository: TestCityRepositoryImpl

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = InMemoryFakeTestCityDao()
        catalog = TestCityCatalogDataSource()
        repository = TestCityRepositoryImpl(dao = fakeDao, catalog = catalog)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `catalog contains all 100 screens and 31 subject profiles`() {
        val screens = catalog.screens
        assertEquals(100, screens.size)
        assertEquals(1, screens.first().id)
        assertEquals("splash", screens.first().kind)
        assertEquals(13, screens.first { it.kind == "home" }.id)
        assertEquals(100, screens.last().id)
        assertEquals("privacy", screens.last().kind)

        val subjects = catalog.subjects
        assertEquals(31, subjects.size)
        assertEquals("Tarix", catalog.getSubject("tarix").name)
        assertEquals("Matematika", catalog.getSubject("matematika").name)
    }

    @Test
    fun `cache expiration policy computes TTL and clamps large payloads for low memory`() {
        val now = 1_750_000_000_000L
        val ttl = 30_000L
        val expiry = CacheExpirationPolicy.computeExpiry(now, ttl)
        assertEquals(now + ttl, expiry)
        assertFalse(CacheExpirationPolicy.isExpired(expiry, now + 10_000L))
        assertTrue(CacheExpirationPolicy.isExpired(expiry, now + 30_000L))

        val oversized = "X".repeat(9_000)
        val clamped = CacheExpirationPolicy.clampPayloadForLowMemory(oversized)
        assertEquals(CacheExpirationPolicy.MAX_PAYLOAD_CHARS, clamped.length)
    }

    @Test
    fun `repository stores cache entries and automatically evicts expired TTL records`() = runTest {
        val baseTime = 1_750_000_000_000L
        repository.putCachedPayload(
            key = "ephemeral_token",
            category = "session",
            payload = "short_ttl_payload",
            ttlMillis = 5_000L,
            markDirty = true,
            nowMillis = baseTime
        )
        repository.putCachedPayload(
            key = "durable_subject",
            category = "user_state",
            payload = "matematika",
            ttlMillis = 60_000L,
            markDirty = true,
            nowMillis = baseTime
        )

        assertEquals("short_ttl_payload", repository.getCachedPayload("ephemeral_token", baseTime + 2_000L))
        assertEquals("matematika", repository.getCachedPayload("durable_subject", baseTime + 2_000L))

        // After 10 seconds, ephemeral_token expires and is evicted
        assertNull(repository.getCachedPayload("ephemeral_token", baseTime + 10_000L))
        assertEquals("matematika", repository.getCachedPayload("durable_subject", baseTime + 10_000L))
    }

    @Test
    fun `repository enforces max Room cache entries to prevent high memory usage`() = runTest {
        val now = 1_750_000_000_000L
        for (i in 1..85) {
            repository.putCachedPayload(
                key = "cache_key_$i",
                category = "pack",
                payload = "value_$i",
                ttlMillis = 120_000L,
                markDirty = false,
                nowMillis = now + i
            )
        }
        val active = repository.observeActiveCacheEntries(now).first()
        assertTrue(active.size <= CacheExpirationPolicy.MAX_ROOM_CACHE_ENTRIES)
    }

    @Test
    fun `local-first sync marks dirty cache entries and attempts as synced`() = runTest {
        val now = 1_750_000_000_000L
        val persistUseCase = PersistUserSelectionCacheUseCase(repository)
        val recordAttemptUseCase = RecordQuizAttemptUseCase(repository)
        val syncUseCase = SyncLocalFirstStateUseCase(repository)

        persistUseCase("selected_subject", "fizika", now)
        recordAttemptUseCase(
            mode = "Mavzuli test",
            subjectCode = "fizika",
            grade = 8,
            totalQuestions = 10,
            correctAnswers = 9,
            nowMillis = now
        )

        val syncedCount = syncUseCase(now + 1_000L)
        assertTrue(syncedCount >= 2)

        val attempts = repository.observeAttempts().first()
        assertTrue(attempts.all { it.isSynced })
    }

    @Test
    fun `viewmodel navigates across 100 screens and updates quiz and game states`() = runTest {
        val vm = TestCityViewModel(
            repository = repository,
            evictExpiredCacheUseCase = EvictExpiredCacheUseCase(repository),
            syncLocalFirstStateUseCase = SyncLocalFirstStateUseCase(repository),
            persistUserSelectionCacheUseCase = PersistUserSelectionCacheUseCase(repository),
            recordQuizAttemptUseCase = RecordQuizAttemptUseCase(repository),
            toggleSavedQuestionUseCase = ToggleSavedQuestionUseCase(repository),
            downloadSubjectOfflinePackUseCase = DownloadSubjectOfflinePackUseCase(repository)
        )

        assertEquals(13, vm.uiState.value.currentScreenId)
        vm.selectSubject("matematika", nextKind = "subject")
        assertEquals(24, vm.uiState.value.currentScreenId)
        assertEquals("matematika", vm.uiState.value.selectedSubjectCode)

        vm.navigateToKind("quiz")
        assertEquals(33, vm.uiState.value.currentScreenId)
        vm.selectQuizAnswer("B")
        vm.submitCurrentAnswer("topic")
        assertEquals(34, vm.uiState.value.currentScreenId) // explanation screen
        assertFalse(vm.uiState.value.isFullScreenGame)

        // Verify true full-screen across all 7 games (Crossword 2026, Word Connect, Bubble Word, Matching, Memory, Sequence, True/False)
        listOf("crossword" to 77, "matching" to 79, "memory" to 80, "word" to 81, "speed" to 82, "sequence" to 83, "truefalse" to 84)
            .forEach { (kind, expectedId) ->
                vm.navigateToKind(kind)
                assertEquals(expectedId, vm.uiState.value.currentScreenId)
                assertTrue(vm.uiState.value.isFullScreenGame)
                assertFalse(vm.uiState.value.shouldShowBottomNav)
            }

        val beforeXp = vm.uiState.value.xpPoints
        vm.awardGameXp(30, "bubble_sky")
        assertEquals(beforeXp + 30, vm.uiState.value.xpPoints)
    }

    @Test
    fun `lottie animation assets exist and contain valid Bodymovin schema`() {
        val rawFiles = listOf(
            "src/main/res/raw/lottie_victory_trophy.json",
            "src/main/res/raw/lottie_confetti_burst.json",
            "src/main/res/raw/lottie_game_transition.json",
            "src/main/res/raw/lottie_ambient_sparkles.json"
        )
        rawFiles.forEach { relPath ->
            val file = listOf(java.io.File(relPath), java.io.File("app/$relPath")).first { it.exists() }
            val json = file.readText().trim()
            assertTrue("Expected JSON object start in ${file.name}", json.startsWith("{") && json.endsWith("}"))
            assertEquals("Balanced curly braces in ${file.name}", json.count { it == '{' }, json.count { it == '}' })
            assertEquals("Balanced brackets in ${file.name}", json.count { it == '[' }, json.count { it == ']' })
            assertTrue("Expected Lottie version in ${file.name}", json.contains("\"v\":"))
            assertTrue("Expected frame rate in ${file.name}", json.contains("\"fr\":"))
            assertTrue("Expected layers array in ${file.name}", json.contains("\"layers\":"))
            assertTrue("Expected shape group transform in ${file.name}", json.contains("\"ty\": \"tr\""))
        }
    }
}

class InMemoryFakeTestCityDao : TestCityDao {
    private val cacheFlow = MutableStateFlow<Map<String, CacheEntryEntity>>(emptyMap())
    private val attemptsFlow = MutableStateFlow<List<AttemptRecordEntity>>(emptyList())
    private val savedFlow = MutableStateFlow<Map<String, SavedQuestionEntity>>(emptyMap())
    private val packsFlow = MutableStateFlow<Map<String, OfflinePackEntity>>(emptyMap())

    override fun observeValidCacheEntries(nowMillis: Long): Flow<List<CacheEntryEntity>> =
        cacheFlow.map { map ->
            map.values.filter { it.expiresAtMillis > nowMillis }
                .sortedByDescending { it.lastAccessedMillis }
        }

    override suspend fun getCacheEntryByKey(key: String): CacheEntryEntity? = cacheFlow.value[key]

    override suspend fun upsertCacheEntry(entry: CacheEntryEntity) {
        cacheFlow.value = cacheFlow.value + (entry.cacheKey to entry)
    }

    override suspend fun touchCacheEntry(key: String, nowMillis: Long) {
        val existing = cacheFlow.value[key] ?: return
        cacheFlow.value = cacheFlow.value + (
            key to existing.copy(
                lastAccessedMillis = nowMillis,
                accessCount = existing.accessCount + 1
            )
            )
    }

    override suspend fun deleteExpiredCacheEntries(nowMillis: Long): Int {
        val before = cacheFlow.value.size
        cacheFlow.value = cacheFlow.value.filterValues { it.expiresAtMillis > nowMillis }
        return before - cacheFlow.value.size
    }

    override suspend fun trimCacheToMaxEntries(maxEntries: Int): Int {
        val current = cacheFlow.value
        if (current.size <= maxEntries) return 0
        val kept = current.values
            .sortedByDescending { it.lastAccessedMillis }
            .take(maxEntries)
            .associateBy { it.cacheKey }
        val removed = current.size - kept.size
        cacheFlow.value = kept
        return removed
    }

    override suspend fun countDirtyCacheEntries(): Int =
        cacheFlow.value.values.count { it.isDirtyForSync }

    override suspend fun markAllCacheEntriesSynced(nowMillis: Long): Int {
        var count = 0
        cacheFlow.value = cacheFlow.value.mapValues { (_, v) ->
            if (v.isDirtyForSync) {
                count++
                v.copy(isDirtyForSync = false, updatedAtMillis = nowMillis)
            } else {
                v
            }
        }
        return count
    }

    override fun observeAttempts(): Flow<List<AttemptRecordEntity>> = attemptsFlow

    override suspend fun countAttempts(): Int = attemptsFlow.value.size

    override suspend fun insertAttempt(attempt: AttemptRecordEntity) {
        attemptsFlow.value = listOf(attempt) + attemptsFlow.value.filterNot { it.attemptId == attempt.attemptId }
    }

    override suspend fun markAllAttemptsSynced(): Int {
        var count = 0
        attemptsFlow.value = attemptsFlow.value.map {
            if (!it.isSynced) {
                count++
                it.copy(isSynced = true)
            } else {
                it
            }
        }
        return count
    }

    override fun observeSavedQuestions(): Flow<List<SavedQuestionEntity>> =
        savedFlow.map { it.values.sortedByDescending { q -> q.savedAtMillis } }

    override suspend fun countSavedQuestions(): Int = savedFlow.value.size

    override suspend fun getSavedQuestionById(id: String): SavedQuestionEntity? = savedFlow.value[id]

    override suspend fun insertSavedQuestion(question: SavedQuestionEntity) {
        savedFlow.value = savedFlow.value + (question.questionId to question)
    }

    override suspend fun deleteSavedQuestionById(id: String) {
        savedFlow.value = savedFlow.value - id
    }

    override fun observeOfflinePacks(): Flow<List<OfflinePackEntity>> =
        packsFlow.map { it.values.sortedByDescending { p -> p.downloadedAtMillis } }

    override suspend fun countOfflinePacks(): Int = packsFlow.value.size

    override suspend fun upsertOfflinePack(pack: OfflinePackEntity) {
        packsFlow.value = packsFlow.value + (pack.packId to pack)
    }

    override suspend fun deleteOfflinePackById(packId: String) {
        packsFlow.value = packsFlow.value - packId
    }

    override suspend fun deleteExpiredOfflinePacks(nowMillis: Long): Int {
        val before = packsFlow.value.size
        packsFlow.value = packsFlow.value.filterValues { it.expiresAtMillis > nowMillis }
        return before - packsFlow.value.size
    }
}
