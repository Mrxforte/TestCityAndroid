package com.example.ui.state

import com.example.domain.model.AttemptRecord
import com.example.domain.model.AuditFinding
import com.example.domain.model.CacheEntryState
import com.example.domain.model.OfflinePackRecord
import com.example.domain.model.QuizAnswerReview
import com.example.domain.model.SampleQuestion
import com.example.domain.model.SavedQuestionRecord
import com.example.domain.model.ScreenMetadata
import com.example.domain.model.SubjectProfile

data class TestCityUiState(
    val currentScreenId: Int = 13,
    val backStack: List<Int> = emptyList(),
    val allScreens: List<ScreenMetadata> = emptyList(),
    val allSubjects: List<SubjectProfile> = emptyList(),
    val currentScreen: ScreenMetadata = ScreenMetadata(13, "Bosh sahifa", "home", "Bosh sahifa"),
    val currentSubject: SubjectProfile? = null,
    val currentQuestion: SampleQuestion? = null,
    val selectedSubjectCode: String = "tarix",
    val selectedGrade: Int = 7,
    val selectedBook: String = "7-sinf_Ozbekiston_tarixi",
    val selectedChapter: String = "1-bob · Asosiy tushunchalar",
    val selectedTopicId: Int = 1,
    val selectedDirectionCode: String = "EVENT",
    val quizSize: Int = 10,
    val quizDifficulty: String = "Barchasi",
    val quizMode: String = "Mashq",
    val currentQuestionIndex: Int = 1,
    val selectedOption: String = "",
    val correctCountInSession: Int = 0,
    val answerReviews: List<QuizAnswerReview> = emptyList(),
    val activeReview: QuizAnswerReview? = null,
    val lastCorrectCount: Int = 0,
    val lastScorePercent: Int = 80,
    val mixedSubjects: List<String> = listOf("tarix", "matematika"),
    val mixedWeights: Map<String, Int> = mapOf("tarix" to 1, "matematika" to 1),
    val dtmDirection: String = "Aniq fanlar",
    val dtmAdmissionProgram: String = "Mashq dasturi",
    val dtmSubjects: List<String> = listOf("matematika", "fizika", "ona-tili"),
    val certificateProgram: String = "IELTS Academic",
    val productiveSkill: String = "Writing",
    val productiveText: String = "",
    val listeningAnswer: String = "",
    val readingAnswer: String = "Study together",
    val xpPoints: Int = 45,
    val crosswordCells: Map<String, String> = emptyMap(),
    val matchedPairs: Set<Int> = emptySet(),
    val pendingMatchChoice: Pair<Int, String>? = null,
    val flippedMemoryIndices: Set<Int> = emptySet(),
    val wordGuess: String = "",
    val speedSelectedAnswer: Int = 56,
    val sequenceOrder: List<String> = listOf("Qadimgi davr", "O‘rta asrlar", "Yangi davr"),
    val leaderboardPeriod: String = "Haftalik",
    val language: String = "O‘zbekcha",
    val userGoal: String = "DTM tayyorgarligi",
    val dailyGoalMinutes: Int = 20,
    val displayName: String = "Azamat",
    val emailInput: String = "azamat@testcity.uz",
    val passwordInput: String = "",
    val reminderTime: String = "19:00",
    val supportMessage: String = "",
    val notificationsPermissionEnabled: Boolean = true,
    val micPermissionEnabled: Boolean = false,
    val subjectSearchQuery: String = "",
    val screenSearchQuery: String = "",
    val isScreenCatalogOpen: Boolean = false,
    val isAuditDialogOpen: Boolean = false,
    val isInspectorExpanded: Boolean = false,
    val toastMessage: String? = null,
    val activeCacheEntries: List<CacheEntryState> = emptyList(),
    val attempts: List<AttemptRecord> = emptyList(),
    val savedQuestions: List<SavedQuestionRecord> = emptyList(),
    val offlinePacks: List<OfflinePackRecord> = emptyList(),
    val auditFindings: List<AuditFinding> = emptyList(),
    val currentApiContracts: List<String> = emptyList(),
    val currentRouteFlow: String = "",
    val currentApiStatus: String = "",
    val lastEvictedCount: Int = 0,
    val lastSyncedCount: Int = 0
) {
    val isFullScreenGame: Boolean
        get() = currentScreen.kind in setOf(
            "crossword", "word", "speed", "matching", "memory", "sequence", "truefalse"
        )

    val shouldShowBottomNav: Boolean
        get() = currentScreenId > 12 && !isFullScreenGame && currentScreen.kind !in setOf(
            "quiz", "dtmquiz", "mixedquiz", "listening", "productive"
        )

    val dirtyCacheCount: Int
        get() = activeCacheEntries.count { it.isDirtyForSync } + attempts.count { !it.isSynced }
}
