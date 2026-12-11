package com.example.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.UiState
import com.example.model.AppLanguage
import com.example.model.ExamItem
import com.example.model.UserProfile
import com.example.ui.components.IntellectTopHeader
import com.example.ui.components.bilingual
import com.example.ui.theme.BrandGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.viewmodel.AuthUiState
import com.example.viewmodel.StudentViewModel

object StudentRoutes {
    const val HOME = "student_home"
    const val EXAMS = "student_exams"
    const val QUESTION_BANK = "student_question_bank"
    const val RESULTS = "student_results"
    const val PROFILE = "student_profile"
    const val NOTICES = "student_notices"
    const val MATERIALS = "student_materials"
    const val NOTIFICATIONS = "student_notifications"
    const val BOOKMARKS = "student_bookmarks"
}

private data class StudentNavItem(
    val route: String,
    val labelBn: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentMainScreen(
    profile: UserProfile?,
    viewModel: StudentViewModel,
    authUiState: AuthUiState = AuthUiState(),
    onSwitchToAdminPanel: (() -> Unit)?,
    onSignOut: () -> Unit,
    onOpenAuth: () -> Unit = {},
    onGoogleSignIn: () -> Unit = {}
) {
    val isGuest = profile == null
    var showAuthPromptDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isGuest) {
        if (!isGuest) showAuthPromptDialog = false
    }

    val activeSession by viewModel.examSession.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val organization by viewModel.organization.collectAsStateWithLifecycle()

    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val subjectsState by viewModel.subjectsState.collectAsStateWithLifecycle()
    val topicsState by viewModel.topicsState.collectAsStateWithLifecycle()
    val examsState by viewModel.examsState.collectAsStateWithLifecycle()
    val noticesState by viewModel.noticesState.collectAsStateWithLifecycle()
    val materialsState by viewModel.studyMaterialsState.collectAsStateWithLifecycle()
    val resultsState by viewModel.resultsState.collectAsStateWithLifecycle()
    val submissionsState by viewModel.submissionsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val questionBankState by viewModel.questionBankState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    // Full-screen exam interface takes over cleanly when active
    activeSession?.let { session ->
        ExamTakingScreen(
            session = session,
            language = language,
            onSelectOption = viewModel::selectExamAnswer,
            onClearOption = viewModel::clearExamAnswer,
            onToggleReview = viewModel::toggleReviewLater,
            onNavigateQuestion = viewModel::navigateToExamQuestion,
            onSubmitExam = { viewModel.submitCurrentExam(profile?.name.orEmpty()) },
            onExitSession = viewModel::closeExamSession
        )
        return
    }

    if (showAuthPromptDialog) {
        AlertDialog(
            onDismissRequest = { showAuthPromptDialog = false },
            title = {
                Text(
                    bilingual(
                        language,
                        "একাউন্ট তৈরি বা সাইন ইন করুন",
                        "Sign In or Create Account"
                    )
                )
            },
            text = {
                Text(
                    bilingual(
                        language,
                        "পরীক্ষায় অংশগ্রহণ, প্রশ্ন বুকমার্ক এবং ব্যক্তিগত ফলাফল সংরক্ষণের জন্য আপনার একটি একাউন্ট প্রয়োজন।",
                        "Please sign in or create a free student account with Google, Email, or Phone OTP to take exams and save your progress."
                    )
                )
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            showAuthPromptDialog = false
                            onGoogleSignIn()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Login, contentDescription = null, tint = BrandGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            bilingual(
                                language,
                                "Google দিয়ে চালিয়ে যান",
                                "Continue with Google"
                            )
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showAuthPromptDialog = false
                            onOpenAuth()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            bilingual(
                                language,
                                "ইমেইল / ফোন OTP দিয়ে লগইন",
                                "Email / Phone OTP Sign In"
                            )
                        )
                    }
                    TextButton(
                        onClick = { showAuthPromptDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(bilingual(language, "পরে করবো", "Continue Browsing"))
                    }
                }
            }
        )
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val navItems = listOf(
        StudentNavItem(StudentRoutes.HOME, "হোম", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
        StudentNavItem(StudentRoutes.EXAMS, "পরীক্ষা", "Exams", Icons.Rounded.Assignment, Icons.Outlined.Assignment),
        StudentNavItem(StudentRoutes.QUESTION_BANK, "প্রশ্নব্যাংক", "Q-Bank", Icons.Rounded.Quiz, Icons.Outlined.Quiz),
        StudentNavItem(StudentRoutes.RESULTS, "ফলাফল", "Results", Icons.Rounded.Assessment, Icons.Outlined.Assessment),
        StudentNavItem(StudentRoutes.PROFILE, "প্রোফাইল", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
    )

    val isMainTab = navItems.any { it.route == currentRoute }
    val unreadNotifCount = if (isGuest) 0 else {
        (notificationsState as? UiState.Success)?.data?.count { !it.read } ?: 0
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun handleStartExam(exam: ExamItem) {
        if (isGuest) {
            showAuthPromptDialog = true
        } else {
            viewModel.startExamSession(exam, profile!!.name)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        if (!actionMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(actionMessage!!)
            viewModel.clearActionMessage()
        }
    }
    LaunchedEffect(isGuest, authUiState.errorMessage) {
        val err = authUiState.errorMessage
        if (isGuest && !err.isNullOrBlank()) {
            snackbarHostState.showSnackbar(err)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (isMainTab) {
                    IntellectTopHeader(
                        userName = profile?.name.orEmpty(),
                        photoUrl = profile?.photoURL.orEmpty(),
                        unreadNotificationCount = unreadNotifCount,
                        language = language,
                        onLanguageToggle = viewModel::toggleLanguage,
                        onNotificationsClick = {
                            if (isGuest) showAuthPromptDialog = true
                            else navController.navigate(StudentRoutes.NOTIFICATIONS)
                        },
                        onProfileClick = { navigateTopTab(StudentRoutes.PROFILE) },
                        isGuest = isGuest,
                        onSignInClick = onOpenAuth
                    )
                } else {
                    val title = when (currentRoute) {
                        StudentRoutes.NOTICES -> bilingual(language, "নোটিশ ও ঘোষণা", "Notices & Announcements")
                        StudentRoutes.MATERIALS -> bilingual(language, "স্টাডি ম্যাটেরিয়াল", "Study Materials")
                        StudentRoutes.NOTIFICATIONS -> bilingual(language, "বিজ্ঞপ্তি", "Notifications")
                        StudentRoutes.BOOKMARKS -> bilingual(language, "বুকমার্ক করা প্রশ্ন", "Bookmarked Questions")
                        else -> "INTELLECT IT"
                    }
                    TopAppBar(
                        title = { Text(title) },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NavyPrimary,
                            titleContentColor = PureWhite
                        )
                    )
                }
            },
            bottomBar = {
                if (isMainTab && !useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        val dest = backStackEntry?.destination
                        navItems.forEach { item ->
                            val selected = dest?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.labelEn
                                    )
                                },
                                label = {
                                    Text(if (language == AppLanguage.BN) item.labelBn else item.labelEn, maxLines = 1)
                                },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isMainTab && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        val dest = backStackEntry?.destination
                        navItems.forEach { item ->
                            val selected = dest?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.labelEn
                                    )
                                },
                                label = {
                                    Text(if (language == AppLanguage.BN) item.labelBn else item.labelEn)
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = StudentRoutes.HOME
                    ) {
                        composable(StudentRoutes.HOME) {
                            StudentHomeScreen(
                                language = language,
                                categoriesState = categoriesState,
                                examsState = examsState,
                                noticesState = noticesState,
                                resultsState = resultsState,
                                leaderboardState = leaderboardState,
                                onNavigateExams = { navigateTopTab(StudentRoutes.EXAMS) },
                                onNavigateQuestionBank = { pyOnly ->
                                    viewModel.updateQuestionFilters(previousYearOnly = pyOnly)
                                    navigateTopTab(StudentRoutes.QUESTION_BANK)
                                },
                                onNavigateResults = { navigateTopTab(StudentRoutes.RESULTS) },
                                onNavigateNotices = { navController.navigate(StudentRoutes.NOTICES) },
                                onNavigateMaterials = { navController.navigate(StudentRoutes.MATERIALS) },
                                onNavigateBookmarks = {
                                    if (isGuest) showAuthPromptDialog = true
                                    else navController.navigate(StudentRoutes.BOOKMARKS)
                                },
                                onStartExam = ::handleStartExam
                            )
                        }
                        composable(StudentRoutes.EXAMS) {
                            ExamsListScreen(
                                language = language,
                                examsState = examsState,
                                submissionsState = submissionsState,
                                onStartExam = ::handleStartExam
                            )
                        }
                        composable(StudentRoutes.QUESTION_BANK) {
                            QuestionBankScreen(
                                language = language,
                                uiState = questionBankState,
                                subjectsState = subjectsState,
                                topicsState = topicsState,
                                bookmarksState = bookmarksState,
                                onUpdateFilters = viewModel::updateQuestionFilters,
                                onSelectPracticeOption = viewModel::selectPracticeOption,
                                onToggleBookmark = { question, bookmarked ->
                                    if (isGuest) showAuthPromptDialog = true
                                    else viewModel.toggleBookmark(question, bookmarked)
                                },
                                onLoadMore = { viewModel.loadQuestionBankPage(reset = false) },
                                onRetry = { viewModel.loadQuestionBankPage(reset = true) }
                            )
                        }
                        composable(StudentRoutes.RESULTS) {
                            ResultsAndLeaderboardScreen(
                                language = language,
                                resultsState = resultsState,
                                submissionsState = submissionsState,
                                leaderboardState = leaderboardState,
                                isGuest = isGuest,
                                onGoogleSignIn = onGoogleSignIn,
                                onOpenAuth = onOpenAuth
                            )
                        }
                        composable(StudentRoutes.PROFILE) {
                            if (profile == null) {
                                GuestProfileScreen(
                                    organization = organization,
                                    language = language,
                                    darkMode = darkMode,
                                    authUiState = authUiState,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onGoogleSignIn = onGoogleSignIn,
                                    onOpenAuth = onOpenAuth,
                                    onOpenMaterials = { navController.navigate(StudentRoutes.MATERIALS) },
                                    onOpenNotices = { navController.navigate(StudentRoutes.NOTICES) }
                                )
                            } else {
                                StudentProfileScreen(
                                    profile = profile,
                                    organization = organization,
                                    language = language,
                                    darkMode = darkMode,
                                    actionMessage = actionMessage,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onUpdateProfile = viewModel::updateProfile,
                                    onOpenMaterials = { navController.navigate(StudentRoutes.MATERIALS) },
                                    onOpenNotices = { navController.navigate(StudentRoutes.NOTICES) },
                                    onOpenBookmarks = { navController.navigate(StudentRoutes.BOOKMARKS) },
                                    onSwitchToAdminPanel = onSwitchToAdminPanel,
                                    onSignOut = onSignOut
                                )
                            }
                        }
                        composable(StudentRoutes.NOTICES) {
                            NoticesScreen(language = language, noticesState = noticesState)
                        }
                        composable(StudentRoutes.MATERIALS) {
                            StudyMaterialsScreen(language = language, materialsState = materialsState)
                        }
                        composable(StudentRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                language = language,
                                notificationsState = notificationsState,
                                onMarkRead = viewModel::markNotificationRead
                            )
                        }
                        composable(StudentRoutes.BOOKMARKS) {
                            BookmarksScreen(language = language, bookmarksState = bookmarksState)
                        }
                    }
                }
            }
        }
    }
}
