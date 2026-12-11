package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminRepository
import com.example.data.OperationType
import com.example.data.UiState
import com.example.data.toUiStateFlow
import com.example.model.AdminDashboardStats
import com.example.model.AdminPermission
import com.example.model.AdminRecord
import com.example.model.CategoryItem
import com.example.model.ExamItem
import com.example.model.ExamQuestionItem
import com.example.model.ExamResultItem
import com.example.model.ExamSubmissionItem
import com.example.model.FirestoreCollections
import com.example.model.NoticeItem
import com.example.model.QuestionItem
import com.example.model.StudyMaterialItem
import com.example.model.SubjectItem
import com.example.model.TopicItem
import com.example.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray

class AdminViewModel(
    private val repository: AdminRepository,
    private val currentProfile: UserProfile
) : ViewModel() {

    private val isSuperAdmin = currentProfile.userRole.key == "super_admin"

    val dashboardStatsState: StateFlow<UiState<AdminDashboardStats>> =
        repository.observeDashboardStats(
            canManageStudents = currentProfile.hasPermission(AdminPermission.MANAGE_STUDENTS),
            canManageExams = currentProfile.hasPermission(AdminPermission.MANAGE_EXAMS),
            canManageQuestions = currentProfile.hasPermission(AdminPermission.MANAGE_QUESTIONS),
            canManageResults = currentProfile.hasPermission(AdminPermission.MANAGE_RESULTS),
            canManageNotices = currentProfile.hasPermission(AdminPermission.MANAGE_NOTICES)
        )
            .toUiStateFlow("AdminVM", OperationType.LIST, "dashboard")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val usersState: StateFlow<UiState<List<UserProfile>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_STUDENTS)) repository.observeAllUsers() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.USERS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val adminsState: StateFlow<UiState<List<AdminRecord>>> =
        (if (isSuperAdmin) repository.observeAllAdmins() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.ADMINS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val categoriesState: StateFlow<UiState<List<CategoryItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_CATEGORIES)) repository.observeAllCategories() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.CATEGORIES)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val subjectsState: StateFlow<UiState<List<SubjectItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_QUESTIONS)) repository.observeAllSubjects() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.SUBJECTS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val topicsState: StateFlow<UiState<List<TopicItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_QUESTIONS)) repository.observeAllTopics() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.TOPICS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val questionsState: StateFlow<UiState<List<QuestionItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_QUESTIONS)) repository.observeAllQuestions() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.QUESTIONS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val examsState: StateFlow<UiState<List<ExamItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_EXAMS)) repository.observeAllExams() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.EXAMS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val submissionsState: StateFlow<UiState<List<ExamSubmissionItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_RESULTS) || currentProfile.hasPermission(AdminPermission.MANAGE_EXAMS))
            repository.observeAllSubmissions() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.EXAM_SUBMISSIONS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val resultsState: StateFlow<UiState<List<ExamResultItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_RESULTS)) repository.observeAllResults() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.EXAM_RESULTS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val noticesState: StateFlow<UiState<List<NoticeItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_NOTICES)) repository.observeAllNotices() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.NOTICES)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val studyMaterialsState: StateFlow<UiState<List<StudyMaterialItem>>> =
        (if (currentProfile.hasPermission(AdminPermission.MANAGE_MATERIALS)) repository.observeAllStudyMaterials() else flowOf(emptyList()))
            .toUiStateFlow("AdminVM", OperationType.LIST, FirestoreCollections.STUDY_MATERIALS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _selectedExamQuestions = MutableStateFlow<List<ExamQuestionItem>>(emptyList())
    val selectedExamQuestions: StateFlow<List<ExamQuestionItem>> = _selectedExamQuestions.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun setStudentStatus(uid: String, status: String) {
        viewModelScope.launch {
            val res = repository.setUserStatus(uid, status)
            _feedbackMessage.value = if (res.isSuccess) "শিক্ষার্থীর স্ট্যাটাস আপডেট হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun assignAdmin(targetUid: String, permissions: List<String>, role: String = "admin") {
        viewModelScope.launch {
            val res = repository.assignAdmin(targetUid, permissions, role)
            _feedbackMessage.value = if (res.isSuccess) "এডমিন পারমিশন সফলভাবে সেট করা হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun removeAdmin(targetUid: String) {
        viewModelScope.launch {
            val res = repository.removeAdmin(targetUid)
            _feedbackMessage.value = if (res.isSuccess) "এডমিন বাতিল করা হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveCategory(item: CategoryItem) {
        viewModelScope.launch {
            val res = repository.saveCategory(item)
            _feedbackMessage.value = if (res.isSuccess) "ক্যাটাগরি সংরক্ষিত হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            val res = repository.deleteCategory(id)
            _feedbackMessage.value = if (res.isSuccess) "ক্যাটাগরি মুছে ফেলা হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveSubject(item: SubjectItem) {
        viewModelScope.launch {
            val res = repository.saveSubject(item)
            _feedbackMessage.value = if (res.isSuccess) "বিষয় সংরক্ষিত হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveTopic(item: TopicItem) {
        viewModelScope.launch {
            val res = repository.saveTopic(item)
            _feedbackMessage.value = if (res.isSuccess) "টপিক সংরক্ষিত হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveQuestion(item: QuestionItem) {
        viewModelScope.launch {
            val res = repository.saveQuestion(item)
            _feedbackMessage.value = if (res.isSuccess) "প্রশ্ন সংরক্ষিত হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteQuestion(id: String) {
        viewModelScope.launch {
            val res = repository.deleteQuestion(id)
            _feedbackMessage.value = if (res.isSuccess) "প্রশ্ন মুছে ফেলা হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun importQuestionsFromJson(rawJson: String, defaultSubject: String, isPreviousYear: Boolean) {
        viewModelScope.launch {
            try {
                val arr = JSONArray(rawJson.trim())
                val parsed = mutableListOf<QuestionItem>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val qText = obj.optString("questionText").ifBlank { obj.optString("question") }
                    val optA = obj.optString("optionA").ifBlank { obj.optString("a") }
                    val optB = obj.optString("optionB").ifBlank { obj.optString("b") }
                    val optC = obj.optString("optionC").ifBlank { obj.optString("c") }
                    val optD = obj.optString("optionD").ifBlank { obj.optString("d") }
                    val correct = obj.optString("correctOption", "A").ifBlank { obj.optString("answer", "A") }.uppercase()
                    if (qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()) {
                        parsed.add(
                            QuestionItem(
                                questionText = qText,
                                optionA = optA,
                                optionB = optB,
                                optionC = optC,
                                optionD = optD,
                                correctOption = if (correct in listOf("A", "B", "C", "D")) correct else "A",
                                explanation = obj.optString("explanation"),
                                subject = obj.optString("subject").ifBlank { defaultSubject },
                                topic = obj.optString("topic"),
                                difficulty = obj.optString("difficulty").ifBlank { "Medium" },
                                source = obj.optString("source"),
                                isPreviousYear = obj.optBoolean("isPreviousYear", isPreviousYear),
                                previousYearCategory = obj.optString("previousYearCategory"),
                                examName = obj.optString("examName"),
                                organization = obj.optString("organization"),
                                examYear = obj.optString("examYear"),
                                verifiedSource = obj.optString("verifiedSource"),
                                published = obj.optBoolean("published", true)
                            )
                        )
                    }
                }
                if (parsed.isEmpty()) {
                    _feedbackMessage.value = "সঠিক JSON ফরম্যাটে কোনো প্রশ্ন পাওয়া যায়নি।"
                    return@launch
                }
                val res = repository.importQuestionsBatch(parsed)
                _feedbackMessage.value = if (res.isSuccess) {
                    "${res.getOrThrow()} টি প্রশ্ন সফলভাবে ইমপোর্ট হয়েছে।"
                } else {
                    res.exceptionOrNull()?.localizedMessage
                }
            } catch (e: Exception) {
                _feedbackMessage.value = "JSON পার্সিং ত্রুটি: ${e.localizedMessage}"
            }
        }
    }

    fun saveExam(exam: ExamItem) {
        viewModelScope.launch {
            val res = repository.saveExam(exam)
            _feedbackMessage.value = if (res.isSuccess) "পরীক্ষা সংরক্ষিত হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteExam(id: String) {
        viewModelScope.launch {
            val res = repository.deleteExam(id)
            _feedbackMessage.value = if (res.isSuccess) "পরীক্ষা মুছে ফেলা হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun loadExamQuestions(examId: String) {
        viewModelScope.launch {
            val res = repository.fetchExamQuestionsAdmin(examId)
            if (res.isSuccess) {
                _selectedExamQuestions.value = res.getOrThrow()
            }
        }
    }

    fun addQuestionToExam(exam: ExamItem, question: QuestionItem) {
        viewModelScope.launch {
            val nextOrder = _selectedExamQuestions.value.size
            val res = repository.addQuestionToExam(exam, question, nextOrder)
            if (res.isSuccess) {
                loadExamQuestions(exam.id)
                _feedbackMessage.value = "পরীক্ষায় প্রশ্ন ও সুরক্ষিত উত্তর কী যুক্ত হয়েছে।"
            } else {
                _feedbackMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun gradeSubmission(submission: ExamSubmissionItem, publishResult: Boolean) {
        viewModelScope.launch {
            val res = repository.gradeAndPublishSubmission(submission, publishResult)
            _feedbackMessage.value = if (res.isSuccess) {
                "উত্তরপত্র গ্রেড করা হয়েছে।"
            } else {
                res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun toggleResultPublished(result: ExamResultItem, published: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleResultPublished(result, published)
            _feedbackMessage.value = if (res.isSuccess) {
                if (published) "ফলাফল প্রকাশিত হয়েছে।" else "ফলাফল গোপন করা হয়েছে।"
            } else {
                res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun saveNotice(notice: NoticeItem, broadcast: Boolean) {
        viewModelScope.launch {
            val res = repository.saveNotice(notice, broadcast)
            _feedbackMessage.value = if (res.isSuccess) "নোটিশ সংরক্ষিত হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteNotice(id: String) {
        viewModelScope.launch {
            val res = repository.deleteNotice(id)
            _feedbackMessage.value = if (res.isSuccess) "নোটিশ মুছে ফেলা হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveStudyMaterial(material: StudyMaterialItem) {
        viewModelScope.launch {
            val res = repository.saveStudyMaterial(material)
            _feedbackMessage.value = if (res.isSuccess) "স্টাডি ম্যাটেরিয়াল সংরক্ষিত হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteStudyMaterial(id: String) {
        viewModelScope.launch {
            val res = repository.deleteStudyMaterial(id)
            _feedbackMessage.value = if (res.isSuccess) "স্টাডি ম্যাটেরিয়াল মুছে ফেলা হয়েছে।" else res.exceptionOrNull()?.localizedMessage
        }
    }
}
