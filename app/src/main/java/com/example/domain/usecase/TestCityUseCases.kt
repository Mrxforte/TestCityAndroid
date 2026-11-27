package com.example.domain.usecase

import com.example.domain.model.AttemptRecord
import com.example.domain.model.CacheExpirationPolicy
import com.example.domain.model.OfflinePackRecord
import com.example.domain.model.SavedQuestionRecord
import com.example.domain.repository.TestCityRepository
import javax.inject.Inject

class EvictExpiredCacheUseCase @Inject constructor(
    private val repository: TestCityRepository
) {
    suspend operator fun invoke(nowMillis: Long = System.currentTimeMillis()): Int {
        return repository.evictExpiredAndEnforceBounds(nowMillis)
    }
}

class SyncLocalFirstStateUseCase @Inject constructor(
    private val repository: TestCityRepository
) {
    suspend operator fun invoke(nowMillis: Long = System.currentTimeMillis()): Int {
        repository.evictExpiredAndEnforceBounds(nowMillis)
        return repository.syncDirtyRecords(nowMillis)
    }
}

class PersistUserSelectionCacheUseCase @Inject constructor(
    private val repository: TestCityRepository
) {
    suspend operator fun invoke(
        key: String,
        value: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        repository.putCachedPayload(
            key = key,
            category = "user_state",
            payload = value,
            ttlMillis = CacheExpirationPolicy.USER_STATE_TTL_MS,
            markDirty = true,
            nowMillis = nowMillis
        )
    }
}

class RecordQuizAttemptUseCase @Inject constructor(
    private val repository: TestCityRepository
) {
    suspend operator fun invoke(
        mode: String,
        subjectCode: String,
        grade: Int,
        totalQuestions: Int,
        correctAnswers: Int,
        durationFormatted: String = "12:34",
        nowMillis: Long = System.currentTimeMillis()
    ): AttemptRecord {
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val safeCorrect = correctAnswers.coerceIn(0, safeTotal)
        val percent = ((safeCorrect.toDouble() / safeTotal.toDouble()) * 100.0).toInt()
        val subject = repository.getSubjectByCode(subjectCode)
        val attempt = AttemptRecord(
            attemptId = "att_${nowMillis}_${subjectCode}",
            mode = mode,
            subjectCode = subjectCode,
            subjectName = subject.name,
            grade = grade,
            totalQuestions = safeTotal,
            correctAnswers = safeCorrect,
            scorePercent = percent,
            durationFormatted = durationFormatted,
            createdAtMillis = nowMillis,
            isSynced = false
        )
        repository.saveAttempt(attempt)
        repository.putCachedPayload(
            key = "last_attempt_${subjectCode}",
            category = "attempt_snapshot",
            payload = "${attempt.scorePercent}% (${attempt.correctAnswers}/${attempt.totalQuestions})",
            ttlMillis = CacheExpirationPolicy.SESSION_CACHE_TTL_MS,
            markDirty = true,
            nowMillis = nowMillis
        )
        return attempt
    }
}

class ToggleSavedQuestionUseCase @Inject constructor(
    private val repository: TestCityRepository
) {
    suspend operator fun invoke(
        subjectCode: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val subject = repository.getSubjectByCode(subjectCode)
        val question = repository.getSampleQuestion(subjectCode)
        val record = SavedQuestionRecord(
            questionId = "sq_${subjectCode}_${question.text.hashCode()}",
            subjectCode = subjectCode,
            subjectName = subject.name,
            title = "${subject.name} · Muhim savol",
            prompt = question.text,
            correctOption = question.correctOption,
            explanation = question.explanation,
            savedAtMillis = nowMillis
        )
        repository.toggleSavedQuestion(record)
    }
}

class DownloadSubjectOfflinePackUseCase @Inject constructor(
    private val repository: TestCityRepository
) {
    suspend operator fun invoke(
        subjectCode: String,
        grade: Int,
        questionCount: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): OfflinePackRecord {
        val subject = repository.getSubjectByCode(subjectCode)
        val book = subject.books.firstOrNull { it.startsWith("$grade-") }
            ?: subject.books.firstOrNull()
            ?: "${grade}-sinf ${subject.name}"
        val pack = OfflinePackRecord(
            packId = "pack_${subjectCode}_$grade",
            subjectCode = subjectCode,
            subjectName = subject.name,
            grade = grade,
            bookName = book.replace('_', ' ').replace('-', ' '),
            questionCount = questionCount,
            sizeKb = (questionCount * 6).coerceAtLeast(64),
            downloadedAtMillis = nowMillis,
            expiresAtMillis = CacheExpirationPolicy.computeExpiry(
                nowMillis = nowMillis,
                ttlMillis = CacheExpirationPolicy.SUBJECT_PACK_TTL_MS
            )
        )
        repository.downloadOfflinePack(pack)
        repository.putCachedPayload(
            key = "offline_pack_${pack.packId}",
            category = "offline_pack",
            payload = "${pack.subjectName} · ${pack.grade}-sinf · ${pack.questionCount} savol",
            ttlMillis = CacheExpirationPolicy.SUBJECT_PACK_TTL_MS,
            markDirty = false,
            nowMillis = nowMillis
        )
        return pack
    }
}
