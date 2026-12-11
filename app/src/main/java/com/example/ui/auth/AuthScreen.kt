package com.example.ui.auth

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppConstants
import com.example.model.AppLanguage
import com.example.ui.components.BrandLogoImage
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HttpsProfileAvatar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.bilingual
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.viewmodel.AuthUiState
import com.example.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    uiState: AuthUiState,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onContinueAsGuest: (() -> Unit)? = null
) {
    if (onContinueAsGuest != null) {
        BackHandler(onBack = onContinueAsGuest)
    }

    val context = LocalContext.current
    val activity = context as? Activity
    var authTab by remember { mutableIntStateOf(0) } // 0 = Email Login, 1 = Register, 2 = Phone OTP

    // Email login fields
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }

    // Register fields
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var regPhone by remember { mutableStateOf("") }
    var regInstitution by remember { mutableStateOf("") }
    var regPhotoUrl by remember { mutableStateOf("") }

    // Phone OTP fields
    var otpPhone by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var otpFullName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Branded Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyDeep, NavyPrimary, RoyalBlue)))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            if (onContinueAsGuest != null) {
                TextButton(
                    onClick = onContinueAsGuest,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .testTag("auth_back_to_guest_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = bilingual(language, "হোম স্ক্রিনে ফিরুন", "Back to Home"),
                        tint = PureWhite
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = bilingual(language, "হোম", "Home"),
                        color = PureWhite,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            IconButton(
                onClick = onToggleLanguage,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("auth_language_toggle")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Translate, contentDescription = "Language", tint = PureWhite)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (language == AppLanguage.BN) "BN" else "EN",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandGold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BrandLogoImage(size = 84.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = AppConstants.ORG_NAME,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = AppConstants.TAGLINE_BN,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrandGold,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Prominent Google Account Sign-In / Registration Option
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, BrandGold.copy(alpha = 0.7f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = bilingual(
                            language,
                            "Google একাউন্ট দিয়ে দ্রুত শুরু করুন",
                            "Quick Account with Google"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bilingual(
                            language,
                            "নতুন ব্যবহারকারী হলে Google দিয়ে সাথে সাথেই শিক্ষার্থী একাউন্ট তৈরি হয়ে যাবে।",
                            "New users get a student account created automatically with Google."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            if (activity != null) viewModel.signInWithGoogle(activity)
                        },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_signin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Login,
                            contentDescription = null,
                            tint = BrandGold
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = bilingual(
                                language,
                                "Google দিয়ে একাউন্ট তৈরি / সাইন ইন",
                                "Continue / Create Account with Google"
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    bilingual(language, "লগইন", "Sign In"),
                    bilingual(language, "নিবন্ধন", "Register"),
                    bilingual(language, "ফোন OTP", "Phone OTP")
                )
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = authTab == idx,
                        onClick = {
                            authTab = idx
                            viewModel.clearMessages()
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                        modifier = Modifier.testTag("auth_tab_$idx")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            uiState.errorMessage?.let { ErrorStateCard(message = it) }

            uiState.infoMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        color = EmeraldSuccess,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (authTab) {
                        0 -> {
                            Text(
                                text = bilingual(language, "শিক্ষার্থী ও এডমিন লগইন", "Account Sign In"),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = loginEmail,
                                onValueChange = { loginEmail = it },
                                label = { Text(bilingual(language, "ইমেইল", "Email")) },
                                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_email_input")
                            )
                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it },
                                label = { Text(bilingual(language, "পাসওয়ার্ড", "Password")) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { loginPasswordVisible = !loginPasswordVisible }) {
                                        Icon(
                                            imageVector = if (loginPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle password"
                                        )
                                    }
                                },
                                visualTransformation = if (loginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { viewModel.sendPasswordReset(loginEmail) }) {
                                    Text(bilingual(language, "পাসওয়ার্ড ভুলে গেছেন?", "Forgot Password?"))
                                }
                            }
                            PrimaryActionButton(
                                text = bilingual(language, "লগইন করুন", "Sign In"),
                                isLoading = uiState.isLoading,
                                onClick = { viewModel.signInWithEmail(loginEmail, loginPassword) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_submit_button")
                            )
                        }

                        1 -> {
                            Text(
                                text = bilingual(language, "নতুন শিক্ষার্থী নিবন্ধন", "Student Registration"),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = regName,
                                onValueChange = { regName = it },
                                label = { Text(bilingual(language, "পূর্ণ নাম *", "Full Name *")) },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_name_input")
                            )
                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = { regEmail = it },
                                label = { Text(bilingual(language, "ইমেইল *", "Email *")) },
                                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_email_input")
                            )
                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it },
                                label = { Text(bilingual(language, "পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর) *", "Password (min 6 chars) *")) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                                        Icon(
                                            if (regPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle password"
                                        )
                                    }
                                },
                                visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_password_input")
                            )
                            OutlinedTextField(
                                value = regPhone,
                                onValueChange = { regPhone = it },
                                label = { Text(bilingual(language, "মোবাইল নম্বর *", "Phone Number *")) },
                                placeholder = { Text("01XXXXXXXXX") },
                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_phone_input")
                            )
                            OutlinedTextField(
                                value = regInstitution,
                                onValueChange = { regInstitution = it },
                                label = { Text(bilingual(language, "শিক্ষাপ্রতিষ্ঠান (ঐচ্ছিক)", "Institution (Optional)")) },
                                leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regPhotoUrl,
                                onValueChange = { regPhotoUrl = it },
                                label = { Text(bilingual(language, "প্রোফাইল ছবির HTTPS লিংক (ঐচ্ছিক)", "Profile Photo HTTPS URL (Optional)")) },
                                leadingIcon = { Icon(Icons.Rounded.Image, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (regPhotoUrl.startsWith("https://", ignoreCase = true)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HttpsProfileAvatar(photoUrl = regPhotoUrl, name = regName, size = 44.dp)
                                    Text(
                                        text = bilingual(language, "ছবির প্রিভিউ", "Photo preview"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            PrimaryActionButton(
                                text = bilingual(language, "নিবন্ধন সম্পন্ন করুন", "Create Student Account"),
                                isLoading = uiState.isLoading,
                                onClick = {
                                    viewModel.registerWithEmail(
                                        fullName = regName,
                                        email = regEmail,
                                        password = regPassword,
                                        phone = regPhone,
                                        institution = regInstitution,
                                        photoUrl = regPhotoUrl
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_submit_button")
                            )
                        }

                        2 -> {
                            Text(
                                text = bilingual(language, "মোবাইল OTP দিয়ে লগইন", "Phone Number OTP Sign In"),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = otpFullName,
                                onValueChange = { otpFullName = it },
                                label = { Text(bilingual(language, "পূর্ণ নাম (নতুন একাউন্টের জন্য)", "Full Name (for new account)")) },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = otpPhone,
                                onValueChange = { otpPhone = it },
                                label = { Text(bilingual(language, "মোবাইল নম্বর", "Mobile Number")) },
                                placeholder = { Text("01867081891 or +8801867081891") },
                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_phone_input")
                            )
                            if (uiState.otpVerificationId == null) {
                                PrimaryActionButton(
                                    text = bilingual(language, "OTP কোড পাঠান", "Send OTP Code"),
                                    isLoading = uiState.isLoading,
                                    onClick = {
                                        if (activity != null) {
                                            viewModel.sendPhoneOtp(activity, otpPhone, isResend = false)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("send_otp_button")
                                )
                            } else {
                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = { otpCode = it },
                                    label = { Text(bilingual(language, "৬ সংখ্যার OTP কোড", "6-digit OTP Code")) },
                                    leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("otp_code_input")
                                )
                                PrimaryActionButton(
                                    text = bilingual(language, "OTP যাচাই ও লগইন", "Verify OTP & Sign In"),
                                    isLoading = uiState.isLoading,
                                    onClick = { viewModel.verifyOtpCode(otpCode, fullName = otpFullName) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("verify_otp_button")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { viewModel.resetPhoneOtpSession() }) {
                                        Text(bilingual(language, "নম্বর পরিবর্তন", "Change Number"))
                                    }
                                    TextButton(
                                        enabled = uiState.otpResendSecondsRemaining == 0 && !uiState.isLoading,
                                        onClick = {
                                            if (activity != null) {
                                                viewModel.sendPhoneOtp(activity, otpPhone, isResend = true)
                                            }
                                        }
                                    ) {
                                        val label = if (uiState.otpResendSecondsRemaining > 0) {
                                            bilingual(
                                                language,
                                                "পুনরায় পাঠান (${uiState.otpResendSecondsRemaining}s)",
                                                "Resend (${uiState.otpResendSecondsRemaining}s)"
                                            )
                                        } else {
                                            bilingual(language, "পুনরায় OTP পাঠান", "Resend OTP")
                                        }
                                        Text(label)
                                    }
                                }
                            }
                        }
                    }

                }
            }

            if (onContinueAsGuest != null) {
                OutlinedButton(
                    onClick = onContinueAsGuest,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("continue_as_guest_button")
                ) {
                    Text(
                        text = bilingual(
                            language,
                            "অ্যাকাউন্ট ছাড়া অ্যাপ ভিজিট করুন",
                            "Continue Browsing Without Account"
                        )
                    )
                }
            }

            Text(
                text = "INTELLECT IT • Founder: ${AppConstants.FOUNDER_NAME}\nMobile: ${AppConstants.MOBILE_NUMBER} • WhatsApp: ${AppConstants.WHATSAPP_NUMBER}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
fun AccountSuspendedScreen(
    userName: String,
    language: AppLanguage,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = bilingual(language, "একাউন্ট নিষ্ক্রিয় করা হয়েছে", "Account Deactivated"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = bilingual(
                        language,
                        "$userName, আপনার একাউন্টটি সাময়িকভাবে নিষ্ক্রিয় আছে। সহায়তার জন্য INTELLECT IT প্রশাসনের সাথে যোগাযোগ করুন (${AppConstants.MOBILE_NUMBER})।",
                        "$userName, your account is currently deactivated. Contact INTELLECT IT administration (${AppConstants.MOBILE_NUMBER}) for assistance."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(bilingual(language, "সাইন আউট", "Sign Out"))
                }
            }
        }
    }
}
