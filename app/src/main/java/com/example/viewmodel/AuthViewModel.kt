package com.example.viewmodel

import android.app.Activity
import android.content.Context
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthRepository
import com.example.data.OperationType
import com.example.data.PhoneOtpEvent
import com.example.data.UiState
import com.example.data.toUiStateFlow
import com.example.model.FirestoreCollections
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val otpVerificationId: String? = null,
    val otpResendToken: PhoneAuthProvider.ForceResendingToken? = null,
    val otpResendSecondsRemaining: Int = 0
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val firebaseUser: StateFlow<FirebaseUser?> = authRepository.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val userProfileState: StateFlow<UiState<UserProfile?>> = firebaseUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(UiState.Success(null))
            } else {
                authRepository.observeUserProfile(user.uid)
                    .toUiStateFlow("AuthVM", OperationType.GET, "${FirestoreCollections.USERS}/${user.uid}")
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    private var cooldownJob: Job? = null

    fun clearMessages() {
        _authUiState.value = _authUiState.value.copy(errorMessage = null, infoMessage = null)
    }

    fun attemptAutoSignIn(context: Context) {
        viewModelScope.launch {
            authRepository.attemptSilentGoogleSignIn(context)
        }
    }

    fun signInWithEmail(email: String, password: String) {
        if (email.isBlank() || !email.contains("@")) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "সঠিক ইমেইল ঠিকানা লিখুন / Enter a valid email")
            return
        }
        if (password.length < 6) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে / Password min 6 chars")
            return
        }
        viewModelScope.launch {
            _authUiState.value = _authUiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            val result = authRepository.signInWithEmail(email, password)
            _authUiState.value = if (result.isSuccess) {
                _authUiState.value.copy(isLoading = false)
            } else {
                _authUiState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Sign-in failed"
                )
            }
        }
    }

    fun registerWithEmail(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        institution: String,
        photoUrl: String
    ) {
        if (fullName.trim().length < 2) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "পূর্ণ নাম লিখুন / Full name is required")
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "সঠিক ইমেইল লিখুন / Valid email is required")
            return
        }
        if (password.length < 6) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে / Password min 6 chars")
            return
        }
        if (phone.trim().length < 10) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "সঠিক মোবাইল নম্বর দিন / Valid phone number is required")
            return
        }
        if (photoUrl.isNotBlank() && !photoUrl.trim().startsWith("https://", ignoreCase = true)) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "ছবির লিংক অবশ্যই https:// দিয়ে শুরু হতে হবে")
            return
        }

        viewModelScope.launch {
            _authUiState.value = _authUiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            val result = authRepository.registerWithEmail(
                fullName = fullName,
                email = email,
                password = password,
                phone = AuthRepository.normalizeBangladeshPhone(phone),
                institution = institution,
                photoUrl = photoUrl
            )
            _authUiState.value = if (result.isSuccess) {
                _authUiState.value.copy(isLoading = false)
            } else {
                _authUiState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Registration failed"
                )
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank() || !email.contains("@")) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "পাসওয়ার্ড রিসেট করতে ইমেইল লিখুন")
            return
        }
        viewModelScope.launch {
            _authUiState.value = _authUiState.value.copy(isLoading = true, errorMessage = null)
            val result = authRepository.sendPasswordReset(email)
            _authUiState.value = if (result.isSuccess) {
                _authUiState.value.copy(
                    isLoading = false,
                    infoMessage = "পাসওয়ার্ড রিসেট লিংক ইমেইলে পাঠানো হয়েছে।"
                )
            } else {
                _authUiState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Reset email failed"
                )
            }
        }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            _authUiState.value = _authUiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            val result = authRepository.signInWithGoogleInteractive(activity)
            val err = result.exceptionOrNull()
            _authUiState.value = when {
                result.isSuccess -> _authUiState.value.copy(isLoading = false)
                err is GetCredentialCancellationException -> _authUiState.value.copy(isLoading = false)
                else -> _authUiState.value.copy(
                    isLoading = false,
                    errorMessage = err?.localizedMessage ?: "Google Sign-In failed"
                )
            }
        }
    }

    fun sendPhoneOtp(activity: Activity, phone: String, isResend: Boolean = false) {
        if (phone.trim().length < 10) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "সঠিক বাংলাদেশি মোবাইল নম্বর লিখুন (যেমন 018XXXXXXXX)")
            return
        }
        if (isResend && _authUiState.value.otpResendSecondsRemaining > 0) {
            return
        }
        _authUiState.value = _authUiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
        authRepository.startPhoneVerification(
            activity = activity,
            phoneNumber = phone,
            resendToken = if (isResend) _authUiState.value.otpResendToken else null
        ) { event ->
            when (event) {
                is PhoneOtpEvent.CodeSent -> {
                    _authUiState.value = _authUiState.value.copy(
                        isLoading = false,
                        otpVerificationId = event.verificationId,
                        otpResendToken = event.resendToken,
                        infoMessage = "আপনার নম্বরে OTP কোড পাঠানো হয়েছে।"
                    )
                    startOtpCooldown()
                }
                is PhoneOtpEvent.AutoVerified -> {
                    viewModelScope.launch {
                        val res = authRepository.verifyPhoneOtpCredential(event.credential)
                        _authUiState.value = if (res.isSuccess) {
                            _authUiState.value.copy(isLoading = false, otpVerificationId = null)
                        } else {
                            _authUiState.value.copy(
                                isLoading = false,
                                errorMessage = res.exceptionOrNull()?.localizedMessage ?: "Auto verification failed"
                            )
                        }
                    }
                }
                is PhoneOtpEvent.Failed -> {
                    _authUiState.value = _authUiState.value.copy(
                        isLoading = false,
                        errorMessage = event.message
                    )
                }
            }
        }
    }

    fun verifyOtpCode(code: String, fullName: String = "", institution: String = "") {
        val verId = _authUiState.value.otpVerificationId
        if (verId.isNullOrBlank()) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "প্রথমে OTP কোড পাঠান")
            return
        }
        if (code.trim().length < 6) {
            _authUiState.value = _authUiState.value.copy(errorMessage = "৬ সংখ্যার OTP কোড লিখুন")
            return
        }
        viewModelScope.launch {
            _authUiState.value = _authUiState.value.copy(isLoading = true, errorMessage = null)
            val credential = PhoneAuthProvider.getCredential(verId, code.trim())
            val res = authRepository.verifyPhoneOtpCredential(credential, fullName, institution)
            _authUiState.value = if (res.isSuccess) {
                _authUiState.value.copy(isLoading = false, otpVerificationId = null)
            } else {
                _authUiState.value.copy(
                    isLoading = false,
                    errorMessage = res.exceptionOrNull()?.localizedMessage ?: "Invalid OTP code"
                )
            }
        }
    }

    fun resetPhoneOtpSession() {
        cooldownJob?.cancel()
        _authUiState.value = _authUiState.value.copy(
            otpVerificationId = null,
            otpResendToken = null,
            otpResendSecondsRemaining = 0
        )
    }

    fun ensureProfileForCurrentUser() {
        val user = firebaseUser.value ?: return
        viewModelScope.launch {
            authRepository.ensureUserProfileExists(user)
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            authRepository.signOut(context)
        }
    }

    private fun startOtpCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            for (sec in 60 downTo 0) {
                _authUiState.value = _authUiState.value.copy(otpResendSecondsRemaining = sec)
                if (sec > 0) delay(1000L)
            }
        }
    }
}
