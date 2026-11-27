package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.AttemptRecord
import com.example.domain.model.CacheEntryState
import com.example.domain.model.OfflinePackRecord
import com.example.domain.model.SavedQuestionRecord

@Entity(
    tableName = "cache_entries",
    indices = [
        Index(value = ["expiresAtMillis"]),
        Index(value = ["lastAccessedMillis"]),
        Index(value = ["isDirtyForSync"])
    ]
)
data class CacheEntryEntity(
    @PrimaryKey val cacheKey: String,
    val category: String,
    val payloadJson: String,
    val updatedAtMillis: Long,
    val expiresAtMillis: Long,
    val lastAccessedMillis: Long,
    val accessCount: Int,
    val isDirtyForSync: Boolean
) {
    fun toDomain(): CacheEntryState = CacheEntryState(
        cacheKey = cacheKey,
        category = category,
        payloadJson = payloadJson,
        updatedAtMillis = updatedAtMillis,
        expiresAtMillis = expiresAtMillis,
        lastAccessedMillis = lastAccessedMillis,
        accessCount = accessCount,
        isDirtyForSync = isDirtyForSync
    )
}

@Entity(
    tableName = "attempt_records",
    indices = [Index(value = ["createdAtMillis"])]
)
data class AttemptRecordEntity(
    @PrimaryKey val attemptId: String,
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
) {
    fun toDomain(): AttemptRecord = AttemptRecord(
        attemptId = attemptId,
        mode = mode,
        subjectCode = subjectCode,
        subjectName = subjectName,
        grade = grade,
        totalQuestions = totalQuestions,
        correctAnswers = correctAnswers,
        scorePercent = scorePercent,
        durationFormatted = durationFormatted,
        createdAtMillis = createdAtMillis,
        isSynced = isSynced
    )

    companion object {
        fun fromDomain(record: AttemptRecord): AttemptRecordEntity = AttemptRecordEntity(
            attemptId = record.attemptId,
            mode = record.mode,
            subjectCode = record.subjectCode,
            subjectName = record.subjectName,
            grade = record.grade,
            totalQuestions = record.totalQuestions,
            correctAnswers = record.correctAnswers,
            scorePercent = record.scorePercent,
            durationFormatted = record.durationFormatted,
            createdAtMillis = record.createdAtMillis,
            isSynced = record.isSynced
        )
    }
}

@Entity(
    tableName = "saved_questions",
    indices = [Index(value = ["savedAtMillis"])]
)
data class SavedQuestionEntity(
    @PrimaryKey val questionId: String,
    val subjectCode: String,
    val subjectName: String,
    val title: String,
    val prompt: String,
    val correctOption: String,
    val explanation: String,
    val savedAtMillis: Long
) {
    fun toDomain(): SavedQuestionRecord = SavedQuestionRecord(
        questionId = questionId,
        subjectCode = subjectCode,
        subjectName = subjectName,
        title = title,
        prompt = prompt,
        correctOption = correctOption,
        explanation = explanation,
        savedAtMillis = savedAtMillis
    )

    companion object {
        fun fromDomain(record: SavedQuestionRecord): SavedQuestionEntity = SavedQuestionEntity(
            questionId = record.questionId,
            subjectCode = record.subjectCode,
            subjectName = record.subjectName,
            title = record.title,
            prompt = record.prompt,
            correctOption = record.correctOption,
            explanation = record.explanation,
            savedAtMillis = record.savedAtMillis
        )
    }
}

@Entity(
    tableName = "offline_packs",
    indices = [Index(value = ["expiresAtMillis"])]
)
data class OfflinePackEntity(
    @PrimaryKey val packId: String,
    val subjectCode: String,
    val subjectName: String,
    val grade: Int,
    val bookName: String,
    val questionCount: Int,
    val sizeKb: Int,
    val downloadedAtMillis: Long,
    val expiresAtMillis: Long
) {
    fun toDomain(): OfflinePackRecord = OfflinePackRecord(
        packId = packId,
        subjectCode = subjectCode,
        subjectName = subjectName,
        grade = grade,
        bookName = bookName,
        questionCount = questionCount,
        sizeKb = sizeKb,
        downloadedAtMillis = downloadedAtMillis,
        expiresAtMillis = expiresAtMillis
    )

    companion object {
        fun fromDomain(record: OfflinePackRecord): OfflinePackEntity = OfflinePackEntity(
            packId = record.packId,
            subjectCode = record.subjectCode,
            subjectName = record.subjectName,
            grade = record.grade,
            bookName = record.bookName,
            questionCount = record.questionCount,
            sizeKb = record.sizeKb,
            downloadedAtMillis = record.downloadedAtMillis,
            expiresAtMillis = record.expiresAtMillis
        )
    }
}
