package com.example.domain.model

data class ScreenMetadata(
    val id: Int,
    val title: String,
    val kind: String,
    val group: String
)

data class SubjectDirection(
    val code: String,
    val name: String,
    val sourceKinds: List<String> = emptyList()
)

data class SubjectProfile(
    val code: String,
    val name: String,
    val family: String,
    val archetype: String,
    val status: String,
    val grades: List<Int>,
    val directions: List<SubjectDirection>,
    val books: List<String>,
    val qualityNotes: List<String> = emptyList()
)

data class SampleQuestion(
    val subjectCode: String,
    val text: String,
    val options: List<String>,
    val correctOption: String = "B",
    val explanation: String,
    val visualBanner: String? = null,
    // Optional source-proof fields: backend banks can populate them without
    // breaking legacy bundled sample questions.
    val sourceBook: String? = null,
    val sourcePage: Int? = null,
    val sourceQuote: String? = null,
    val sourceRule: String? = null,
    val distractorReasons: Map<String, String> = emptyMap(),
    val directionCode: String? = null,
    val topicCode: String? = null,
    /** Human-readable verified topic title provided by the question source. */
    val topicTitle: String? = null
)

/** One immutable answer snapshot; retained when a new question is displayed. */
data class QuizAnswerReview(
    val questionIndex: Int,
    val question: SampleQuestion,
    val selectedOption: String
) {
    val isCorrect: Boolean get() = selectedOption == question.correctOption
    val selectedText: String?
        get() = question.options.getOrNull(selectedOption.firstOrNull()?.uppercaseChar()?.minus('A') ?: -1)
    val correctText: String?
        get() = question.options.getOrNull(question.correctOption.firstOrNull()?.uppercaseChar()?.minus('A') ?: -1)
    val mistakeReason: String?
        get() = selectedText?.let(question.distractorReasons::get)
            ?: question.distractorReasons[selectedOption]
}


data class AuditFinding(
    val area: String,
    val finding: String,
    val sourcePath: String
)

data class CacheEntryState(
    val cacheKey: String,
    val category: String,
    val payloadJson: String,
    val updatedAtMillis: Long,
    val expiresAtMillis: Long,
    val lastAccessedMillis: Long,
    val accessCount: Int,
    val isDirtyForSync: Boolean
) {
    fun isExpired(nowMillis: Long): Boolean = nowMillis >= expiresAtMillis
}

data class AttemptRecord(
    val attemptId: String,
    val mode: String,
    val subjectCode: String,
    val subjectName: String,
    val grade: Int,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val scorePercent: Int,
    val durationFormatted: String,
    val createdAtMillis: Long,
    val isSynced: Boolean
)

data class SavedQuestionRecord(
    val questionId: String,
    val subjectCode: String,
    val subjectName: String,
    val title: String,
    val prompt: String,
    val correctOption: String,
    val explanation: String,
    val savedAtMillis: Long
)

data class OfflinePackRecord(
    val packId: String,
    val subjectCode: String,
    val subjectName: String,
    val grade: Int,
    val bookName: String,
    val questionCount: Int,
    val sizeKb: Int,
    val downloadedAtMillis: Long,
    val expiresAtMillis: Long
) {
    fun isExpired(nowMillis: Long): Boolean = nowMillis >= expiresAtMillis
}

/**
 * Single-Responsibility Policy for Room & In-Memory Cache TTL expiration and memory cap.
 */
object CacheExpirationPolicy {
    const val MAX_MEMORY_ENTRIES = 24
    const val MAX_ROOM_CACHE_ENTRIES = 64
    const val MAX_PAYLOAD_CHARS = 4096

    const val USER_STATE_TTL_MS = 7L * 24 * 60 * 60 * 1000L // 7 days
    const val SUBJECT_PACK_TTL_MS = 24L * 60 * 60 * 1000L   // 24 hours
    const val SESSION_CACHE_TTL_MS = 2L * 60 * 60 * 1000L   // 2 hours

    fun computeExpiry(nowMillis: Long, ttlMillis: Long): Long {
        val safeTtl = ttlMillis.coerceAtLeast(1_000L)
        return nowMillis + safeTtl
    }

    fun isExpired(expiresAtMillis: Long, nowMillis: Long): Boolean {
        return nowMillis >= expiresAtMillis
    }

    fun clampPayloadForLowMemory(payload: String): String {
        return if (payload.length <= MAX_PAYLOAD_CHARS) {
            payload
        } else {
            payload.take(MAX_PAYLOAD_CHARS)
        }
    }
}
