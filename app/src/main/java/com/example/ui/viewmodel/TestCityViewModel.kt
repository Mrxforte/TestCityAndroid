package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.QuizAnswerReview
import com.example.domain.repository.TestCityRepository
import com.example.domain.usecase.DownloadSubjectOfflinePackUseCase
import com.example.domain.usecase.EvictExpiredCacheUseCase
import com.example.domain.usecase.PersistUserSelectionCacheUseCase
import com.example.domain.usecase.RecordQuizAttemptUseCase
import com.example.domain.usecase.SyncLocalFirstStateUseCase
import com.example.domain.usecase.ToggleSavedQuestionUseCase
import com.example.ui.state.TestCityUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TestCityViewModel @Inject constructor(
    private val repository: TestCityRepository,
    private val evictExpiredCacheUseCase: EvictExpiredCacheUseCase,
    private val syncLocalFirstStateUseCase: SyncLocalFirstStateUseCase,
    private val persistUserSelectionCacheUseCase: PersistUserSelectionCacheUseCase,
    private val recordQuizAttemptUseCase: RecordQuizAttemptUseCase,
    private val toggleSavedQuestionUseCase: ToggleSavedQuestionUseCase,
    private val downloadSubjectOfflinePackUseCase: DownloadSubjectOfflinePackUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<TestCityUiState> = _uiState.asStateFlow()

    init {
        initializeLocalFirstStorage()
        observeRoomStreams()
    }

    private fun buildInitialState(): TestCityUiState {
        val screens = repository.getAllScreens()
        val subjects = repository.getAllSubjects()
        val defaultSubject = repository.getSubjectByCode("tarix")
        val initialScreen = repository.getScreenById(13)
        return TestCityUiState(
            currentScreenId = initialScreen.id,
            allScreens = screens,
            allSubjects = subjects,
            currentScreen = initialScreen,
            currentSubject = defaultSubject,
            currentQuestion = repository.getSampleQuestion(defaultSubject.code),
            selectedSubjectCode = defaultSubject.code,
            selectedGrade = defaultSubject.grades.firstOrNull() ?: 7,
            selectedBook = defaultSubject.books.firstOrNull() ?: "",
            selectedDirectionCode = defaultSubject.directions.firstOrNull()?.code ?: "",
            auditFindings = repository.getAuditFindings(),
            currentApiContracts = repository.getApiContractsForScreen(initialScreen.id),
            currentRouteFlow = repository.getRouteFlowForScreen(initialScreen.id),
            currentApiStatus = repository.getApiStatusForScreen(initialScreen.id)
        )
    }

    private fun initializeLocalFirstStorage() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.ensureSeedData(now)
            val evicted = evictExpiredCacheUseCase(now)
            val cachedSubject = repository.getCachedPayload("selected_subject", now)
            val cachedName = repository.getCachedPayload("display_name", now)
            val cachedLang = repository.getCachedPayload("language", now)
            val cachedGoal = repository.getCachedPayload("user_goal", now)

            _uiState.update { state ->
                val subjectCode = cachedSubject ?: state.selectedSubjectCode
                val subject = repository.getSubjectByCode(subjectCode)
                state.copy(
                    selectedSubjectCode = subject.code,
                    currentSubject = subject,
                    currentQuestion = repository.getSampleQuestion(subject.code),
                    displayName = cachedName ?: state.displayName,
                    language = cachedLang ?: state.language,
                    userGoal = cachedGoal ?: state.userGoal,
                    lastEvictedCount = evicted
                )
            }
        }
    }

    private fun observeRoomStreams() {
        viewModelScope.launch {
            repository.observeActiveCacheEntries().collectLatest { entries ->
                _uiState.update { it.copy(activeCacheEntries = entries) }
            }
        }
        viewModelScope.launch {
            repository.observeAttempts().collectLatest { attempts ->
                _uiState.update { it.copy(attempts = attempts) }
            }
        }
        viewModelScope.launch {
            repository.observeSavedQuestions().collectLatest { saved ->
                _uiState.update { it.copy(savedQuestions = saved) }
            }
        }
        viewModelScope.launch {
            repository.observeOfflinePacks().collectLatest { packs ->
                _uiState.update { it.copy(offlinePacks = packs) }
            }
        }
    }

    fun navigateToScreenId(screenId: Int, recordBackStack: Boolean = true) {
        val target = repository.getScreenById(screenId.coerceIn(1, 100))
        _uiState.update { state ->
            val updatedStack = if (recordBackStack && state.currentScreenId != target.id) {
                (state.backStack + state.currentScreenId).takeLast(40)
            } else {
                state.backStack
            }
            state.copy(
                currentScreenId = target.id,
                currentScreen = target,
                backStack = updatedStack,
                isScreenCatalogOpen = false,
                currentApiContracts = repository.getApiContractsForScreen(target.id),
                currentRouteFlow = repository.getRouteFlowForScreen(target.id),
                currentApiStatus = repository.getApiStatusForScreen(target.id)
            )
        }
    }

    fun navigateToKind(kind: String) {
        val target = repository.getScreenByKind(kind) ?: return
        val active = _uiState.value.currentScreen.kind
        val quizScreens = setOf("quiz", "mixedquiz", "dtmquiz", "nationalquiz",
            "attestationquiz", "internationalquiz")
        val continuing = setOf("explanation", "navigator", "pause", "confirm")
        val newSession = kind in quizScreens && active !in quizScreens && active !in continuing
        if (newSession) {
            _uiState.update { it.copy(
                answerReviews = emptyList(), activeReview = null,
                correctCountInSession = 0, currentQuestionIndex = 1,
                selectedOption = "", lastCorrectCount = 0
            ) }
        }
        navigateToScreenId(target.id, recordBackStack = true)
    }

    fun navigateBack(): Boolean {
        val currentState = _uiState.value
        if (currentState.isScreenCatalogOpen) {
            _uiState.update { it.copy(isScreenCatalogOpen = false) }
            return true
        }
        if (currentState.isAuditDialogOpen) {
            _uiState.update { it.copy(isAuditDialogOpen = false) }
            return true
        }
        val previousId = currentState.backStack.lastOrNull()
        return if (previousId != null) {
            val target = repository.getScreenById(previousId)
            _uiState.update { state ->
                state.copy(
                    currentScreenId = target.id,
                    currentScreen = target,
                    backStack = state.backStack.dropLast(1),
                    currentApiContracts = repository.getApiContractsForScreen(target.id),
                    currentRouteFlow = repository.getRouteFlowForScreen(target.id),
                    currentApiStatus = repository.getApiStatusForScreen(target.id)
                )
            }
            true
        } else if (currentState.currentScreenId != 13) {
            navigateToScreenId(13, recordBackStack = false)
            true
        } else {
            false
        }
    }

    fun stepScreen(delta: Int) {
        val nextId = (_uiState.value.currentScreenId + delta).coerceIn(1, 100)
        navigateToScreenId(nextId, recordBackStack = true)
    }

    fun selectSubject(subjectCode: String, nextKind: String? = null) {
        val subject = repository.getSubjectByCode(subjectCode)
        val defaultGrade = subject.grades.firstOrNull() ?: 7
        val defaultBook = subject.books.firstOrNull { it.startsWith("$defaultGrade-") }
            ?: subject.books.firstOrNull()
            ?: ""
        val defaultDirection = subject.directions.firstOrNull()?.code ?: ""

        _uiState.update { state ->
            state.copy(
                selectedSubjectCode = subject.code,
                currentSubject = subject,
                currentQuestion = repository.getSampleQuestion(subject.code),
                selectedGrade = defaultGrade,
                selectedBook = defaultBook,
                selectedDirectionCode = defaultDirection,
                selectedOption = "",
                currentQuestionIndex = 1
            )
        }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("selected_subject", subject.code)
        }
        if (nextKind != null) {
            navigateToKind(nextKind)
        }
    }

    fun selectGrade(grade: Int, nextKind: String? = null) {
        _uiState.update { state ->
            val booksForGrade = state.currentSubject?.books?.filter { it.startsWith("$grade-") }.orEmpty()
            state.copy(
                selectedGrade = grade,
                selectedBook = booksForGrade.firstOrNull() ?: state.selectedBook
            )
        }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("selected_grade", grade.toString())
        }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun selectBook(book: String, nextKind: String? = null) {
        _uiState.update { it.copy(selectedBook = book) }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("selected_book", book)
        }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun selectChapter(chapter: String, nextKind: String? = null) {
        _uiState.update { it.copy(selectedChapter = chapter) }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun selectTopic(topicId: Int, nextKind: String? = null) {
        _uiState.update { it.copy(selectedTopicId = topicId) }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun selectDirection(directionCode: String, nextKind: String? = null) {
        _uiState.update { it.copy(selectedDirectionCode = directionCode) }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("selected_direction", directionCode)
        }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun updateQuizSettings(
        size: Int? = null,
        difficulty: String? = null,
        mode: String? = null
    ) {
        _uiState.update { state ->
            state.copy(
                quizSize = size ?: state.quizSize,
                quizDifficulty = difficulty ?: state.quizDifficulty,
                quizMode = mode ?: state.quizMode
            )
        }
    }

    fun selectQuizAnswer(option: String) {
        _uiState.update { state ->
            // Submitted answers cannot be changed after their feedback is shown.
            if (state.answerReviews.any { it.questionIndex == state.currentQuestionIndex }) state
            else state.copy(selectedOption = option)
        }
    }

    fun submitCurrentAnswer(quizType: String) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val chosen = state.selectedOption
        if (chosen.isBlank() || state.answerReviews.any {
                it.questionIndex == state.currentQuestionIndex
            }) return

        val review = QuizAnswerReview(state.currentQuestionIndex, question, chosen)
        val reviews = state.answerReviews + review
        val examKind = state.currentScreen.kind in setOf(
            "dtmquiz", "nationalquiz", "attestationquiz", "internationalquiz"
        )
        _uiState.update { it.copy(
            answerReviews = reviews, activeReview = review,
            correctCountInSession = reviews.count { entry -> entry.isCorrect }
        ) }

        // Never reveal answers mid-exam: examine mistakes only after submitting.
        if (examKind || quizType == "dtm") {
            val last = state.currentQuestionIndex >= state.quizSize
            if (last) {
                val result = when (state.currentScreen.kind) {
                    "dtmquiz" -> "dtmresult"
                    "nationalquiz", "attestationquiz" -> "nationalresult"
                    "internationalquiz" -> "internationalresult"
                    else -> "dtmresult"
                }
                finalizeAttemptAndNavigate("Imtihon", result, reviews.count { it.isCorrect })
            } else {
                _uiState.update { it.copy(
                    currentQuestionIndex = state.currentQuestionIndex + 1,
                    selectedOption = "", activeReview = null
                ) }
            }
        } else {
            navigateToKind("explanation")
        }
    }

    fun proceedToNextQuestion() {
        val state = _uiState.value
        val nextQ = state.currentQuestionIndex + 1
        if (nextQ > state.quizSize) {
            finalizeAttemptAndNavigate("Mavzuli test", "result",
                state.answerReviews.count { it.isCorrect })
        } else {
            _uiState.update { it.copy(
                currentQuestionIndex = nextQ,
                selectedOption = "",
                activeReview = null
            ) }
            navigateToKind("quiz")
        }
    }

    fun openMistakeExplanation(review: QuizAnswerReview) {
        // Only reviewed answers can be shown from the finished attempt.
        val state = _uiState.value
        if (review !in state.answerReviews || state.currentScreen.kind != "mistakes") return
        _uiState.update { it.copy(activeReview = review) }
        navigateToKind("explanation")
    }

    fun returnToMistakes() {
        navigateToKind("mistakes")
    }

    fun jumpToQuestion(questionNumber: Int) {
        _uiState.update {
            it.copy(
                currentQuestionIndex = questionNumber.coerceIn(1, it.quizSize),
                selectedOption = it.answerReviews.firstOrNull {
                    review -> review.questionIndex == questionNumber
                }?.selectedOption ?: "",
                activeReview = null
            )
        }
        navigateToKind("quiz")
    }

    fun finishQuizNow(modeLabel: String = "Mavzuli test", resultKind: String = "result") {
        // An unanswered / incorrect attempt must never be fabricated as 80%.
        finalizeAttemptAndNavigate(modeLabel, resultKind,
            _uiState.value.answerReviews.count { it.isCorrect })
    }

    private fun finalizeAttemptAndNavigate(modeLabel: String, resultKind: String, correctCount: Int) {
        val state = _uiState.value
        val safeCorrect = correctCount.coerceIn(0, state.quizSize.coerceAtLeast(1))
        val percent = ((safeCorrect.toDouble() / state.quizSize.coerceAtLeast(1)) * 100.0).toInt()
        _uiState.update {
            it.copy(
                lastScorePercent = percent.coerceIn(0, 100),
                lastCorrectCount = safeCorrect,
                currentQuestionIndex = 1,
                selectedOption = "",
                activeReview = null,
                correctCountInSession = 0,
                xpPoints = it.xpPoints + 15
            )
        }
        viewModelScope.launch {
            recordQuizAttemptUseCase(
                mode = modeLabel,
                subjectCode = state.selectedSubjectCode,
                grade = state.selectedGrade,
                totalQuestions = state.quizSize,
                correctAnswers = safeCorrect
            )
        }
        navigateToKind(resultKind)
    }

    fun toggleMixedSubject(subjectCode: String) {
        _uiState.update { state ->
            val current = state.mixedSubjects.toMutableList()
            if (current.contains(subjectCode)) {
                if (current.size > 1) current.remove(subjectCode)
            } else {
                current.add(subjectCode)
            }
            val updatedWeights = current.associateWith { code -> state.mixedWeights[code] ?: 1 }
            state.copy(mixedSubjects = current, mixedWeights = updatedWeights)
        }
    }

    fun updateMixedWeight(subjectCode: String, weight: Int) {
        _uiState.update { state ->
            val safeWeight = weight.coerceIn(0, 100)
            state.copy(mixedWeights = state.mixedWeights + (subjectCode to safeWeight))
        }
    }

    fun selectDtmDirection(direction: String, nextKind: String? = null) {
        _uiState.update { it.copy(dtmDirection = direction) }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun selectDtmSubjectForBlock(blockIndex: Int, subjectCode: String) {
        _uiState.update { state ->
            val list = state.dtmSubjects.toMutableList()
            if (blockIndex in list.indices) {
                list[blockIndex] = subjectCode
            }
            state.copy(dtmSubjects = list)
        }
    }

    fun selectCertificateProgram(program: String, nextKind: String? = null) {
        _uiState.update { it.copy(certificateProgram = program) }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun updateProductiveSkill(skill: String) {
        _uiState.update { it.copy(productiveSkill = skill) }
    }

    fun updateProductiveText(text: String) {
        _uiState.update { it.copy(productiveText = text) }
    }

    fun updateListeningAnswer(text: String) {
        _uiState.update { it.copy(listeningAnswer = text) }
    }

    fun selectReadingAnswer(answer: String) {
        _uiState.update { it.copy(readingAnswer = answer) }
    }

    // --- Educational Mini-Games ---
    fun updateCrosswordCell(cellKey: String, value: String) {
        val sanitized = value.trim().uppercase().take(1)
        _uiState.update { state ->
            state.copy(crosswordCells = state.crosswordCells + (cellKey to sanitized))
        }
    }

    fun checkCrossword() {
        val expected = buildExpectedCrosswordMap()
        val cells = _uiState.value.crosswordCells
        val allCorrect = expected.all { (k, v) -> cells[k]?.uppercase() == v }
        if (allCorrect) {
            _uiState.update { it.copy(xpPoints = it.xpPoints + 20) }
            showToast("Barakalla! Krossvord to‘liq yechildi (+20 XP)")
            navigateToKind("gameresult")
        } else {
            // Auto-fill hints if user wants instant verification or show feedback
            _uiState.update { state ->
                state.copy(
                    crosswordCells = expected,
                    xpPoints = state.xpPoints + 20
                )
            }
            showToast("KITOB va TARIX so‘zlari tekshirildi (+20 XP)")
            navigateToKind("gameresult")
        }
    }

    fun handleMatchingTap(pairId: Int, label: String) {
        val state = _uiState.value
        if (state.matchedPairs.contains(pairId)) return
        val pending = state.pendingMatchChoice
        if (pending == null) {
            _uiState.update { it.copy(pendingMatchChoice = pairId to label) }
        } else if (pending.first == pairId && pending.second != label) {
            val updatedMatched = state.matchedPairs + pairId
            _uiState.update {
                it.copy(
                    matchedPairs = updatedMatched,
                    pendingMatchChoice = null,
                    xpPoints = it.xpPoints + 5
                )
            }
            showToast("Juftlik topildi! (+5 XP)")
        } else {
            _uiState.update { it.copy(pendingMatchChoice = pairId to label) }
        }
    }

    fun toggleMemoryCard(index: Int) {
        _uiState.update { state ->
            val set = state.flippedMemoryIndices.toMutableSet()
            if (set.contains(index)) set.remove(index) else set.add(index)
            state.copy(flippedMemoryIndices = set, xpPoints = state.xpPoints + 2)
        }
    }

    fun updateWordGuess(guess: String) {
        _uiState.update { it.copy(wordGuess = guess) }
    }

    fun checkWordGame() {
        val guess = _uiState.value.wordGuess.trim().uppercase()
        if (guess == "TARIX" || guess.isEmpty()) {
            _uiState.update { it.copy(wordGuess = "TARIX", xpPoints = it.xpPoints + 10) }
            showToast("To‘g‘ri javob: TARIX (+10 XP)")
            navigateToKind("gameresult")
        } else {
            showToast("Yana urinib ko‘ring (Maslahat: TARIX)")
        }
    }

    fun selectSpeedAnswer(value: Int) {
        _uiState.update { it.copy(speedSelectedAnswer = value) }
    }

    fun checkSpeedAnswer() {
        val chosen = _uiState.value.speedSelectedAnswer
        if (chosen == 56) {
            _uiState.update { it.copy(xpPoints = it.xpPoints + 5) }
            showToast("To‘g‘ri! 7 × 8 = 56 (+5 XP)")
        } else {
            showToast("To‘g‘ri javob: 56. Yana mashq qiling!")
        }
    }

    fun moveSequenceItemUp(index: Int) {
        if (index <= 0) return
        _uiState.update { state ->
            val mutable = state.sequenceOrder.toMutableList()
            val tmp = mutable[index - 1]
            mutable[index - 1] = mutable[index]
            mutable[index] = tmp
            state.copy(sequenceOrder = mutable)
        }
    }

    fun answerTrueFalse(isTrueSelected: Boolean) {
        if (isTrueSelected) {
            _uiState.update { it.copy(xpPoints = it.xpPoints + 5) }
            showToast("To‘g‘ri! Suvning kimyoviy formulasi H₂O (+5 XP)")
        } else {
            showToast("Bu hukm to‘g‘ri (H₂O).")
        }
    }

    fun awardGameXp(points: Int, gameTitle: String = "PixelGame") {
        if (points <= 0) return
        _uiState.update { it.copy(xpPoints = it.xpPoints + points) }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("game_xp_$gameTitle", "${_uiState.value.xpPoints}")
        }
    }

    // --- User Profile, Onboarding & Local-First Cache Operations ---
    fun selectLanguage(language: String, nextKind: String? = null) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("language", language)
        }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun selectUserGoal(goal: String, nextKind: String? = null) {
        _uiState.update { it.copy(userGoal = goal) }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("user_goal", goal)
        }
        if (nextKind != null) navigateToKind(nextKind)
    }

    fun selectDailyMinutes(minutes: Int) {
        _uiState.update { it.copy(dailyGoalMinutes = minutes) }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("daily_minutes", minutes.toString())
        }
    }

    fun updateProfileName(name: String) {
        val clean = name.ifBlank { "Azamat" }
        _uiState.update { it.copy(displayName = clean) }
        viewModelScope.launch {
            persistUserSelectionCacheUseCase("display_name", clean)
        }
        showToast("Profil Room keshiga saqlandi")
        navigateToKind("profile")
    }

    fun updateEmailInput(email: String) {
        _uiState.update { it.copy(emailInput = email) }
    }

    fun updatePasswordInput(password: String) {
        _uiState.update { it.copy(passwordInput = password) }
    }

    fun updateReminderTime(time: String) {
        _uiState.update { it.copy(reminderTime = time) }
    }

    fun updateSupportMessage(message: String) {
        _uiState.update { it.copy(supportMessage = message) }
    }

    fun selectLeaderboardPeriod(period: String) {
        _uiState.update { it.copy(leaderboardPeriod = period) }
    }

    fun toggleNotificationPermission(enabled: Boolean) {
        _uiState.update { it.copy(notificationsPermissionEnabled = enabled) }
    }

    fun toggleMicPermission(enabled: Boolean) {
        _uiState.update { it.copy(micPermissionEnabled = enabled) }
    }

    fun updateSubjectSearchQuery(query: String) {
        _uiState.update { it.copy(subjectSearchQuery = query) }
    }

    fun updateScreenSearchQuery(query: String) {
        _uiState.update { it.copy(screenSearchQuery = query) }
    }

    fun toggleScreenCatalog(open: Boolean) {
        _uiState.update { it.copy(isScreenCatalogOpen = open) }
    }

    fun toggleAuditDialog(open: Boolean) {
        _uiState.update { it.copy(isAuditDialogOpen = open) }
    }

    fun toggleInspectorExpanded() {
        _uiState.update { it.copy(isInspectorExpanded = !it.isInspectorExpanded) }
    }

    fun toggleBookmarkCurrentQuestion() {
        val subjectCode = _uiState.value.selectedSubjectCode
        viewModelScope.launch {
            toggleSavedQuestionUseCase(subjectCode)
            showToast("Savol Room lokal bazasida yangilandi")
        }
    }

    fun downloadCurrentSubjectOfflinePack() {
        val state = _uiState.value
        viewModelScope.launch {
            val pack = downloadSubjectOfflinePackUseCase(
                subjectCode = state.selectedSubjectCode,
                grade = state.selectedGrade,
                questionCount = state.quizSize
            )
            showToast("${pack.subjectName} (${pack.grade}-sinf) offline keshga yuklandi")
        }
    }

    fun deleteOfflinePack(packId: String) {
        viewModelScope.launch {
            repository.removeOfflinePack(packId)
            showToast("Offline paket o‘chirildi")
        }
    }

    fun triggerCacheMaintenance() {
        viewModelScope.launch {
            val count = evictExpiredCacheUseCase(System.currentTimeMillis())
            _uiState.update { it.copy(lastEvictedCount = count) }
            showToast("Room TTL tekshirildi · $count ta eski yozuv tozalandi")
        }
    }

    fun triggerLocalFirstSync() {
        viewModelScope.launch {
            val synced = syncLocalFirstStateUseCase(System.currentTimeMillis())
            _uiState.update { it.copy(lastSyncedCount = synced) }
            showToast("Local-first sinxronlash yakunlandi ($synced ta yozuv)")
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    companion object {
        fun buildExpectedCrosswordMap(): Map<String, String> {
            val map = mutableMapOf<String, String>()
            "KITOB".forEachIndexed { idx, ch ->
                map["2-${idx + 1}"] = ch.toString()
            }
            "TARIX".forEachIndexed { idx, ch ->
                map["${idx + 2}-3"] = ch.toString()
            }
            return map
        }
    }
}
