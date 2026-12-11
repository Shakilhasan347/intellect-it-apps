package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OperationType
import com.example.data.PreferencesRepository
import com.example.data.StudentRepository
import com.example.data.UiState
import com.example.data.toUiStateFlow
import com.example.model.AppLanguage
import com.example.model.BookmarkItem
import com.example.model.CategoryItem
import com.example.model.ExamItem
import com.example.model.ExamQuestionItem
import com.example.model.ExamResultItem
import com.example.model.ExamSubmissionItem
import com.example.model.FirestoreCollections
import com.example.model.LeaderboardEntry
import com.example.model.NoticeItem
import com.example.model.NotificationItem
import com.example.model.OrganizationInfo
import com.example.model.QuestionItem
import com.example.model.StudyMaterialItem
import com.example.model.SubjectItem
import com.example.model.TopicItem
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveExamSession(
    val exam: ExamItem,
    val questions: List<ExamQuestionItem> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, String> = emptyMap(),
    val reviewFlags: Set<String> = emptySet(),
    val remainingSeconds: Long = 0L,
    val totalDurationSeconds: Long = 0L,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val submittedSuccessfully: Boolean = false,
    val submissionMessage: String? = null,
    val errorMessage: String? = null
)

data class QuestionBankUiState(
    val items: List<QuestionItem> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val lastVisible: DocumentSnapshot? = null,
    val searchQuery: String = "",
    val selectedSubject: String? = null,
    val selectedTopic: String? = null,
    val selectedDifficulty: String? = null,
    val previousYearOnly: Boolean = false,
    val selectedPyCategory: String? = null,
    val practiceAnswers: Map<String, String> = emptyMap(),
    val errorMessage: String? = null
)

class StudentViewModel(
    private val repository: StudentRepository,
    private val prefsRepository: PreferencesRepository,
    private val currentUserId: String
) : ViewModel() {

    val language: StateFlow<AppLanguage> = prefsRepository.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.BN)

    val darkMode: StateFlow<Boolean> = prefsRepository.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val organization: StateFlow<OrganizationInfo?> = repository.observeOrganization()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val categoriesState: StateFlow<UiState<List<CategoryItem>>> = repository.observePublishedCategories()
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.CATEGORIES)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val subjectsState: StateFlow<UiState<List<SubjectItem>>> = repository.observePublishedSubjects()
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.SUBJECTS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val topicsState: StateFlow<UiState<List<TopicItem>>> = repository.observePublishedTopics()
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.TOPICS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val examsState: StateFlow<UiState<List<ExamItem>>> = repository.observePublishedExams()
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.EXAMS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val noticesState: StateFlow<UiState<List<NoticeItem>>> = repository.observePublishedNotices()
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.NOTICES)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val studyMaterialsState: StateFlow<UiState<List<StudyMaterialItem>>> = repository.observePublishedStudyMaterials()
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.STUDY_MATERIALS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val resultsState: StateFlow<UiState<List<ExamResultItem>>> = repository.observeStudentResults(currentUserId)
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.EXAM_RESULTS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val submissionsState: StateFlow<UiState<List<ExamSubmissionItem>>> = repository.observeStudentSubmissions(currentUserId)
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.EXAM_SUBMISSIONS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observePublishedLeaderboard()
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.LEADERBOARDS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bookmarksState: StateFlow<UiState<List<BookmarkItem>>> = repository.observeBookmarks(currentUserId)
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.BOOKMARKS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> = repository.observeNotifications(currentUserId)
        .toUiStateFlow("StudentVM", OperationType.LIST, FirestoreCollections.NOTIFICATIONS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _questionBankState = MutableStateFlow(QuestionBankUiState())
    val questionBankState: StateFlow<QuestionBankUiState> = _questionBankState.asStateFlow()

    private val _examSession = MutableStateFlow<ActiveExamSession?>(null)
    val examSession: StateFlow<ActiveExamSession?> = _examSession.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadQuestionBankPage(reset = true)
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
            prefsRepository.setLanguage(next)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setDarkMode(enabled)
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    // --- QUESTION BANK & PREVIOUS YEAR QUESTIONS ---
    fun updateQuestionFilters(
        searchQuery: String = _questionBankState.value.searchQuery,
        subject: String? = _questionBankState.value.selectedSubject,
        topic: String? = _questionBankState.value.selectedTopic,
        difficulty: String? = _questionBankState.value.selectedDifficulty,
        previousYearOnly: Boolean = _questionBankState.value.previousYearOnly,
        pyCategory: String? = _questionBankState.value.selectedPyCategory
    ) {
        val reloadServer = subject != _questionBankState.value.selectedSubject ||
            previousYearOnly != _questionBankState.value.previousYearOnly
        _questionBankState.value = _questionBankState.value.copy(
            searchQuery = searchQuery,
            selectedSubject = subject,
            selectedTopic = topic,
            selectedDifficulty = difficulty,
            previousYearOnly = previousYearOnly,
            selectedPyCategory = pyCategory
        )
        if (reloadServer) {
            loadQuestionBankPage(reset = true)
        }
    }

    fun loadQuestionBankPage(reset: Boolean) {
        val current = _questionBankState.value
        if (!reset && (current.isLoadingMore || !current.hasMore)) return

        viewModelScope.launch {
            _questionBankState.value = if (reset) {
                current.copy(isLoading = true, errorMessage = null, lastVisible = null)
            } else {
                current.copy(isLoadingMore = true, errorMessage = null)
            }
            val result = repository.fetchQuestionBankPage(
                subjectFilter = current.selectedSubject,
                previousYearOnly = current.previousYearOnly,
                lastVisible = if (reset) null else current.lastVisible,
                pageSize = 25L
            )
            _questionBankState.value = if (result.isSuccess) {
                val page = result.getOrThrow()
                val merged = if (reset) page.items else (_questionBankState.value.items + page.items).distinctBy { it.id }
                _questionBankState.value.copy(
                    items = merged,
                    isLoading = false,
                    isLoadingMore = false,
                    lastVisible = page.lastVisible,
                    hasMore = page.hasMore
                )
            } else {
                _questionBankState.value.copy(
                    isLoading = false,
                    isLoadingMore = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to load questions"
                )
            }
        }
    }

    fun selectPracticeOption(questionId: String, option: String) {
        val updated = _questionBankState.value.practiceAnswers.toMutableMap()
        updated[questionId] = option
        _questionBankState.value = _questionBankState.value.copy(practiceAnswers = updated)
    }

    fun toggleBookmark(question: QuestionItem, currentlyBookmarked: Boolean) {
        if (currentUserId.isBlank()) {
            _actionMessage.value = "বুকমার্ক করতে অনুগ্রহ করে একাউন্টে সাইন ইন করুন।"
            return
        }
        viewModelScope.launch {
            val res = repository.toggleBookmark(question, currentlyBookmarked)
            if (res.isFailure) {
                _actionMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Bookmark failed"
            }
        }
    }

    // --- LIVE MCQ EXAMINATION ---
    fun startExamSession(exam: ExamItem, studentName: String) {
        if (currentUserId.isBlank()) {
            _actionMessage.value = "পরীক্ষায় অংশগ্রহণ করতে অনুগ্রহ করে সাইন ইন করুন।"
            return
        }
        timerJob?.cancel()
        val durationSecs = (exam.durationMinutes.coerceAtLeast(1)) * 60L
        _examSession.value = ActiveExamSession(
            exam = exam,
            remainingSeconds = durationSecs,
            totalDurationSeconds = durationSecs,
            isLoading = true
        )
        viewModelScope.launch {
            val result = repository.fetchExamQuestions(exam.id)
            val current = _examSession.value ?: return@launch
            if (result.isSuccess) {
                val questions = result.getOrThrow()
                if (questions.isEmpty()) {
                    _examSession.value = current.copy(
                        isLoading = false,
                        errorMessage = "এই পরীক্ষায় এখনো কোনো প্রশ্ন যুক্ত করা হয়নি।"
                    )
                } else {
                    _examSession.value = current.copy(
                        questions = questions,
                        isLoading = false
                    )
                    startCountdownTimer(studentName)
                }
            } else {
                _examSession.value = current.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to load exam questions"
                )
            }
        }
    }

    private fun startCountdownTimer(studentName: String) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _examSession.value ?: break
                if (session.submittedSuccessfully || session.isSubmitting) break
                val next = (session.remainingSeconds - 1L).coerceAtLeast(0L)
                _examSession.value = session.copy(remainingSeconds = next)
                if (next == 0L) {
                    submitCurrentExam(studentName, autoSubmitted = true)
                    break
                }
            }
        }
    }

    fun selectExamAnswer(questionId: String, option: String) {
        val session = _examSession.value ?: return
        if (session.submittedSuccessfully || session.isSubmitting) return
        val updated = session.selectedAnswers.toMutableMap()
        updated[questionId] = option
        _examSession.value = session.copy(selectedAnswers = updated)
    }

    fun clearExamAnswer(questionId: String) {
        val session = _examSession.value ?: return
        val updated = session.selectedAnswers.toMutableMap()
        updated.remove(questionId)
        _examSession.value = session.copy(selectedAnswers = updated)
    }

    fun toggleReviewLater(questionId: String) {
        val session = _examSession.value ?: return
        val updated = session.reviewFlags.toMutableSet()
        if (!updated.add(questionId)) updated.remove(questionId)
        _examSession.value = session.copy(reviewFlags = updated)
    }

    fun navigateToExamQuestion(index: Int) {
        val session = _examSession.value ?: return
        if (index in session.questions.indices) {
            _examSession.value = session.copy(currentIndex = index)
        }
    }

    fun submitCurrentExam(studentName: String, autoSubmitted: Boolean = false) {
        val session = _examSession.value ?: return
        if (session.isSubmitting || session.submittedSuccessfully) return
        timerJob?.cancel()
        val timeTaken = (session.totalDurationSeconds - session.remainingSeconds).coerceAtLeast(0L)
        _examSession.value = session.copy(isSubmitting = true, errorMessage = null)

        viewModelScope.launch {
            val result = repository.submitExamAnswers(
                exam = session.exam,
                studentName = studentName,
                answers = session.selectedAnswers,
                timeTakenSeconds = timeTaken
            )
            val latest = _examSession.value ?: return@launch
            _examSession.value = if (result.isSuccess) {
                val msg = if (autoSubmitted) {
                    "সময় শেষ হওয়ায় উত্তরপত্র স্বয়ংক্রিয়ভাবে জমা হয়েছে। ফলাফল প্রক্রিয়াধীন।"
                } else {
                    "উত্তরপত্র সফলভাবে জমা হয়েছে। ফলাফল যাচাই ও প্রকাশের পর ফলাফল ট্যাবে দেখা যাবে।"
                }
                latest.copy(
                    isSubmitting = false,
                    submittedSuccessfully = true,
                    submissionMessage = msg
                )
            } else {
                latest.copy(
                    isSubmitting = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Submission failed"
                )
            }
        }
    }

    fun closeExamSession() {
        timerJob?.cancel()
        _examSession.value = null
    }

    // --- NOTIFICATIONS & PROFILE ---
    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun updateProfile(
        name: String,
        phone: String,
        institution: String,
        qualification: String,
        photoUrl: String
    ) {
        viewModelScope.launch {
            val res = repository.updateStudentProfile(name, phone, institution, qualification, photoUrl)
            _actionMessage.value = if (res.isSuccess) {
                "প্রোফাইল সফলভাবে হালনাগাদ হয়েছে।"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Profile update failed"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
