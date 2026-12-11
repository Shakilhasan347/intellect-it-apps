package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AdminRepository
import com.example.data.AuthRepository
import com.example.data.FirestoreProvider
import com.example.data.PreferencesRepository
import com.example.data.StudentRepository
import com.example.data.UiState
import com.example.model.AccountStatus
import com.example.model.AppLanguage
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.admin.AdminMainScreen
import com.example.ui.auth.AccountSuspendedScreen
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.SplashScreen
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.bilingual
import com.example.ui.student.StudentMainScreen
import com.example.ui.theme.IntellectItTheme
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.StudentViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefsRepo = remember { PreferencesRepository(context) }
            val darkMode by prefsRepo.darkModeFlow.collectAsStateWithLifecycle(initialValue = false)
            val language by prefsRepo.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.BN)
            val scope = rememberCoroutineScope()

            IntellectItTheme(darkTheme = darkMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    IntellectItAppRoot(
                        language = language,
                        onToggleLanguage = {
                            scope.launch {
                                val next = if (language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
                                prefsRepo.setLanguage(next)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun IntellectItAppRoot(
    language: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var showSplash by remember { mutableStateOf(true) }
    var showAuthScreen by remember { mutableStateOf(false) }

    val authViewModel: AuthViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                AuthViewModel(AuthRepository(app))
            }
        }
    )

    val firebaseUser by authViewModel.firebaseUser.collectAsStateWithLifecycle()
    val profileState by authViewModel.userProfileState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.authUiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        authViewModel.attemptAutoSignIn(context)
    }

    LaunchedEffect(firebaseUser?.uid) {
        if (firebaseUser != null) {
            showAuthScreen = false
        }
    }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    val user = firebaseUser
    if (user == null) {
        if (showAuthScreen) {
            AuthScreen(
                viewModel = authViewModel,
                uiState = authUiState,
                language = language,
                onToggleLanguage = onToggleLanguage,
                onContinueAsGuest = {
                    authViewModel.clearMessages()
                    showAuthScreen = false
                }
            )
        } else {
            val guestStudentViewModel: StudentViewModel = viewModel(
                key = "student_guest",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirestoreProvider.getInstance(app)
                        StudentViewModel(
                            repository = StudentRepository(db),
                            prefsRepository = PreferencesRepository(app),
                            currentUserId = ""
                        )
                    }
                }
            )
            StudentMainScreen(
                profile = null,
                viewModel = guestStudentViewModel,
                authUiState = authUiState,
                onSwitchToAdminPanel = null,
                onSignOut = {},
                onOpenAuth = {
                    authViewModel.clearMessages()
                    showAuthScreen = true
                },
                onGoogleSignIn = {
                    if (activity != null) {
                        authViewModel.signInWithGoogle(activity)
                    }
                }
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            when (val state = profileState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = bilingual(language, "প্রোফাইল লোড হচ্ছে...", "Loading user profile..."),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ErrorStateCard(state.message)
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = { authViewModel.signOut(context) }) {
                                Text(bilingual(language, "সাইন আউট", "Sign Out"))
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    val profile = state.data
                    if (profile == null) {
                        LaunchedEffect(uid) {
                            authViewModel.ensureProfileForCurrentUser()
                        }
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (profile.accountStatus == AccountStatus.DEACTIVATED) {
                        AccountSuspendedScreen(
                            userName = profile.name,
                            language = language,
                            onSignOut = { authViewModel.signOut(context) }
                        )
                    } else {
                        AuthenticatedRoleRouter(
                            uid = uid,
                            profile = profile,
                            language = language,
                            onToggleLanguage = onToggleLanguage,
                            onSignOut = { authViewModel.signOut(context) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedRoleRouter(
    uid: String,
    profile: UserProfile,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit
) {
    val isPrivileged = profile.userRole == UserRole.ADMIN || profile.userRole == UserRole.SUPER_ADMIN
    var openAdminMode by remember(uid, profile.role) { mutableStateOf(isPrivileged) }

    val studentViewModel: StudentViewModel = viewModel(
        key = "student_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirestoreProvider.getInstance(app)
                StudentViewModel(
                    repository = StudentRepository(db),
                    prefsRepository = PreferencesRepository(app),
                    currentUserId = uid
                )
            }
        }
    )

    if (isPrivileged && openAdminMode) {
        val adminViewModel: AdminViewModel = viewModel(
            key = "admin_${uid}_${profile.role}_${profile.permissions.joinToString(",")}",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = FirestoreProvider.getInstance(app)
                    AdminViewModel(
                        repository = AdminRepository(db),
                        currentProfile = profile
                    )
                }
            }
        )
        AdminMainScreen(
            profile = profile,
            viewModel = adminViewModel,
            language = language,
            onToggleLanguage = onToggleLanguage,
            onSwitchToStudentView = { openAdminMode = false }
        )
    } else {
        StudentMainScreen(
            profile = profile,
            viewModel = studentViewModel,
            onSwitchToAdminPanel = if (isPrivileged) ({ openAdminMode = true }) else null,
            onSignOut = onSignOut
        )
    }
}
