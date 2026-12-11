package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.bilingual
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(
    profile: UserProfile,
    viewModel: AdminViewModel,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onSwitchToStudentView: () -> Unit
) {
    var currentRoute by remember { mutableStateOf(AdminRoutes.DASHBOARD) }

    val statsState by viewModel.dashboardStatsState.collectAsStateWithLifecycle()
    val usersState by viewModel.usersState.collectAsStateWithLifecycle()
    val adminsState by viewModel.adminsState.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val subjectsState by viewModel.subjectsState.collectAsStateWithLifecycle()
    val topicsState by viewModel.topicsState.collectAsStateWithLifecycle()
    val questionsState by viewModel.questionsState.collectAsStateWithLifecycle()
    val examsState by viewModel.examsState.collectAsStateWithLifecycle()
    val submissionsState by viewModel.submissionsState.collectAsStateWithLifecycle()
    val resultsState by viewModel.resultsState.collectAsStateWithLifecycle()
    val noticesState by viewModel.noticesState.collectAsStateWithLifecycle()
    val materialsState by viewModel.studyMaterialsState.collectAsStateWithLifecycle()
    val selectedExamQuestions by viewModel.selectedExamQuestions.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    if (currentRoute != AdminRoutes.DASHBOARD) {
        BackHandler {
            viewModel.clearFeedback()
            currentRoute = AdminRoutes.DASHBOARD
        }
    }

    val screenTitle = when (currentRoute) {
        AdminRoutes.DASHBOARD -> if (profile.userRole == UserRole.SUPER_ADMIN) "Super Admin Panel" else "Admin Panel"
        AdminRoutes.STUDENTS -> bilingual(language, "শিক্ষার্থী পরিচালনা", "Manage Students")
        AdminRoutes.CATEGORIES -> bilingual(language, "ক্যাটাগরি ও বিষয়", "Categories & Topics")
        AdminRoutes.EXAMS -> bilingual(language, "পরীক্ষা পরিচালনা", "Manage Exams")
        AdminRoutes.QUESTIONS -> bilingual(language, "প্রশ্নব্যাংক পরিচালনা", "Question Bank")
        AdminRoutes.RESULTS -> bilingual(language, "গ্রেডিং ও ফলাফল", "Results & Grading")
        AdminRoutes.NOTICES -> bilingual(language, "নোটিশ পরিচালনা", "Manage Notices")
        AdminRoutes.MATERIALS -> bilingual(language, "স্টাডি ম্যাটেরিয়াল", "Study Materials")
        AdminRoutes.SUPER_ADMIN -> bilingual(language, "সুপার এডমিন", "Super Admin")
        else -> "Admin Panel"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                navigationIcon = {
                    if (currentRoute != AdminRoutes.DASHBOARD) {
                        IconButton(onClick = {
                            viewModel.clearFeedback()
                            currentRoute = AdminRoutes.DASHBOARD
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onToggleLanguage) {
                        Icon(Icons.Rounded.Translate, contentDescription = "Language", tint = PureWhite)
                    }
                    TextButton(onClick = onSwitchToStudentView) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = BrandGold)
                        Spacer(Modifier.width(4.dp))
                        Text(bilingual(language, "স্টুডেন্ট ভিউ", "Student View"), color = BrandGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = PureWhite
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            feedback?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(msg, color = EmeraldSuccess, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = viewModel::clearFeedback) { Text("OK") }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (currentRoute) {
                    AdminRoutes.DASHBOARD -> AdminDashboardScreen(
                        profile = profile,
                        language = language,
                        statsState = statsState,
                        onNavigate = { route ->
                            viewModel.clearFeedback()
                            currentRoute = route
                        }
                    )
                    AdminRoutes.STUDENTS -> AdminStudentsScreen(
                        language = language,
                        usersState = usersState,
                        onSetStudentStatus = viewModel::setStudentStatus
                    )
                    AdminRoutes.CATEGORIES -> AdminCategoriesScreen(
                        language = language,
                        categoriesState = categoriesState,
                        subjectsState = subjectsState,
                        topicsState = topicsState,
                        onSaveCategory = viewModel::saveCategory,
                        onDeleteCategory = viewModel::deleteCategory,
                        onSaveSubject = viewModel::saveSubject,
                        onSaveTopic = viewModel::saveTopic
                    )
                    AdminRoutes.EXAMS -> AdminExamsScreen(
                        language = language,
                        examsState = examsState,
                        questionsState = questionsState,
                        selectedExamQuestions = selectedExamQuestions,
                        onSaveExam = viewModel::saveExam,
                        onDeleteExam = viewModel::deleteExam,
                        onLoadExamQuestions = viewModel::loadExamQuestions,
                        onAddQuestionToExam = viewModel::addQuestionToExam
                    )
                    AdminRoutes.QUESTIONS -> AdminQuestionsScreen(
                        language = language,
                        questionsState = questionsState,
                        onSaveQuestion = viewModel::saveQuestion,
                        onDeleteQuestion = viewModel::deleteQuestion,
                        onImportJson = viewModel::importQuestionsFromJson
                    )
                    AdminRoutes.RESULTS -> AdminResultsScreen(
                        language = language,
                        submissionsState = submissionsState,
                        resultsState = resultsState,
                        onGradeSubmission = viewModel::gradeSubmission,
                        onToggleResultPublished = viewModel::toggleResultPublished
                    )
                    AdminRoutes.NOTICES -> AdminNoticesScreen(
                        language = language,
                        noticesState = noticesState,
                        onSaveNotice = viewModel::saveNotice,
                        onDeleteNotice = viewModel::deleteNotice
                    )
                    AdminRoutes.MATERIALS -> AdminMaterialsScreen(
                        language = language,
                        materialsState = materialsState,
                        onSaveMaterial = viewModel::saveStudyMaterial,
                        onDeleteMaterial = viewModel::deleteStudyMaterial
                    )
                    AdminRoutes.SUPER_ADMIN -> SuperAdminScreen(
                        language = language,
                        currentUid = profile.uid,
                        adminsState = adminsState,
                        usersState = usersState,
                        statsState = statsState,
                        onAssignAdmin = viewModel::assignAdmin,
                        onRemoveAdmin = viewModel::removeAdmin
                    )
                }
            }
        }
    }
}
