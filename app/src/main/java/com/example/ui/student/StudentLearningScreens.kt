package com.example.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UiState
import com.example.model.AppConstants
import com.example.model.AppLanguage
import com.example.model.BookmarkItem
import com.example.model.NoticeItem
import com.example.model.NotificationItem
import com.example.model.OrganizationInfo
import com.example.model.StudyMaterialItem
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.BrandLogoImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HttpsProfileAvatar
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.bilingual
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldContainer
import com.example.ui.theme.BrandGoldDarkText
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.viewmodel.AuthUiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NoticesScreen(
    language: AppLanguage,
    noticesState: UiState<List<NoticeItem>>
) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(bilingual(language, "সব নোটিশ", "All")) }
                )
            }
            items(AppConstants.NOTICE_CATEGORIES) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat) }
                )
            }
        }

        when (noticesState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(noticesState.message) }
            is UiState.Success -> {
                val filtered = noticesState.data.filter {
                    selectedCategory == null || it.category == selectedCategory
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো নোটিশ প্রকাশ করা হয়নি।",
                            titleEn = "No notices published yet.",
                            language = language,
                            icon = Icons.Rounded.Campaign
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { notice ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(text = notice.category)
                                        val dateStr = notice.publishedAt?.toDate()?.let { dateFormat.format(it) }.orEmpty()
                                        if (dateStr.isNotBlank()) {
                                            Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text(notice.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(notice.description, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudyMaterialsScreen(
    language: AppLanguage,
    materialsState: UiState<List<StudyMaterialItem>>
) {
    val uriHandler = LocalUriHandler.current
    var selectedType by remember { mutableStateOf<String?>(null) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text(bilingual(language, "সবগুলো", "All")) }
                )
            }
            items(AppConstants.MATERIAL_TYPES) { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = if (selectedType == type) null else type },
                    label = { Text(type) }
                )
            }
        }

        when (materialsState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(materialsState.message) }
            is UiState.Success -> {
                val filtered = materialsState.data.filter {
                    selectedType == null || it.contentType == selectedType
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো স্টাডি ম্যাটেরিয়াল যুক্ত করা হয়নি।",
                            titleEn = "No study materials added yet.",
                            language = language,
                            icon = Icons.Rounded.MenuBook
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { mat ->
                            val isExpanded = expandedId == mat.id
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedId = if (isExpanded) null else mat.id }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatusPill(
                                            text = mat.contentType,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = RoyalBlue
                                        )
                                        StatusPill(text = mat.subject)
                                    }
                                    Text(mat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (mat.description.isNotBlank()) {
                                        Text(mat.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (isExpanded && mat.textContent.isNotBlank()) {
                                        HorizontalDivider()
                                        Text(mat.textContent, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (mat.documentUrl.startsWith("https://", ignoreCase = true)) {
                                        OutlinedButton(
                                            onClick = { runCatching { uriHandler.openUri(mat.documentUrl) } },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(bilingual(language, "ডকুমেন্ট / PDF খুলুন", "Open PDF / Document"))
                                            Spacer(Modifier.width(6.dp))
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    language: AppLanguage,
    notificationsState: UiState<List<NotificationItem>>,
    onMarkRead: (String) -> Unit
) {
    when (notificationsState) {
        is UiState.Loading -> LoadingStateBox()
        is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(notificationsState.message) }
        is UiState.Success -> {
            if (notificationsState.data.isEmpty()) {
                Box(Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        titleBn = "কোনো নতুন বিজ্ঞপ্তি নেই।",
                        titleEn = "No notifications yet.",
                        language = language,
                        icon = Icons.Rounded.Notifications
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notificationsState.data, key = { it.id }) { item ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.read) MaterialTheme.colorScheme.surface
                                else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!item.read && item.targetUid != "all") {
                                        onMarkRead(item.id)
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusPill(text = item.category)
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(item.message, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(
    language: AppLanguage,
    bookmarksState: UiState<List<BookmarkItem>>
) {
    when (bookmarksState) {
        is UiState.Loading -> LoadingStateBox()
        is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(bookmarksState.message) }
        is UiState.Success -> {
            if (bookmarksState.data.isEmpty()) {
                Box(Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        titleBn = "আপনি এখনো কোনো প্রশ্ন বুকমার্ক করেননি।",
                        titleEn = "You haven't bookmarked any questions yet.",
                        language = language,
                        icon = Icons.Rounded.Bookmark
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bookmarksState.data, key = { it.id }) { item ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(text = item.subject)
                                Text(item.questionText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentProfileScreen(
    profile: UserProfile,
    organization: OrganizationInfo?,
    language: AppLanguage,
    darkMode: Boolean,
    actionMessage: String?,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateProfile: (name: String, phone: String, institution: String, qualification: String, photoUrl: String) -> Unit,
    onOpenMaterials: () -> Unit,
    onOpenNotices: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onSwitchToAdminPanel: (() -> Unit)?,
    onSignOut: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var name by remember(profile.uid, profile.name) { mutableStateOf(profile.name) }
    var phone by remember(profile.uid, profile.phone) { mutableStateOf(profile.phone) }
    var institution by remember(profile.uid, profile.institution) { mutableStateOf(profile.institution) }
    var qualification by remember(profile.uid, profile.qualification) { mutableStateOf(profile.qualification) }
    var photoUrl by remember(profile.uid, profile.photoURL) { mutableStateOf(profile.photoURL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HttpsProfileAvatar(photoUrl = photoUrl, name = name, size = 68.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(profile.name.ifBlank { "Student" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (profile.email.isNotBlank()) {
                        Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(
                            text = profile.userRole.key.uppercase(),
                            containerColor = BrandGoldContainer,
                            contentColor = BrandGoldDarkText
                        )
                        StatusPill(
                            text = profile.accountStatus.key.uppercase(),
                            containerColor = EmeraldContainer,
                            contentColor = EmeraldSuccess
                        )
                    }
                }
            }
        }

        // Switch to Admin / Super Admin Panel if authorized
        if (profile.userRole == UserRole.ADMIN || profile.userRole == UserRole.SUPER_ADMIN) {
            onSwitchToAdminPanel?.let { openAdmin ->
                Button(
                    onClick = openAdmin,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("switch_to_admin_panel_button")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (profile.userRole == UserRole.SUPER_ADMIN) {
                            bilingual(language, "সুপার এডমিন প্যানেলে প্রবেশ করুন", "Open Super Admin Panel")
                        } else {
                            bilingual(language, "এডমিন প্যানেলে প্রবেশ করুন", "Open Admin Panel")
                        }
                    )
                }
            }
        }

        if (!actionMessage.isNullOrBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = EmeraldContainer)) {
                Text(actionMessage, color = EmeraldSuccess, modifier = Modifier.padding(12.dp))
            }
        }

        // Edit Profile Form (Students cannot edit role/permissions/status)
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = bilingual(language, "প্রোফাইল তথ্য সম্পাদনা", "Edit Profile Information"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(bilingual(language, "পূর্ণ নাম", "Full Name")) },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(bilingual(language, "মোবাইল নম্বর", "Phone Number")) },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = institution,
                    onValueChange = { institution = it },
                    label = { Text(bilingual(language, "শিক্ষাপ্রতিষ্ঠান", "Institution")) },
                    leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = { Text(bilingual(language, "শিক্ষাগত যোগ্যতা", "Educational Qualification")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = photoUrl,
                    onValueChange = { photoUrl = it },
                    label = { Text(bilingual(language, "প্রোফাইল ছবির HTTPS লিংক", "Profile Photo HTTPS URL")) },
                    leadingIcon = { Icon(Icons.Rounded.Image, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PrimaryActionButton(
                    text = bilingual(language, "প্রোফাইল সংরক্ষণ করুন", "Save Profile"),
                    onClick = { onUpdateProfile(name, phone, institution, qualification, photoUrl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_button")
                )
            }
        }

        // Shortcuts & Preferences
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = RoyalBlue)
                        Spacer(Modifier.width(10.dp))
                        Text(bilingual(language, "ভাষা: বাংলা", "Language: English"))
                    }
                    OutlinedButton(onClick = onToggleLanguage) {
                        Text(if (language == AppLanguage.BN) "English" else "বাংলা")
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = RoyalBlue)
                        Spacer(Modifier.width(10.dp))
                        Text(bilingual(language, "ডার্ক থিম", "Dark Theme"))
                    }
                    Switch(checked = darkMode, onCheckedChange = onToggleDarkMode)
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onOpenMaterials, modifier = Modifier.weight(1f)) {
                        Text(bilingual(language, "স্টাডি নোটস", "Materials"))
                    }
                    OutlinedButton(onClick = onOpenNotices, modifier = Modifier.weight(1f)) {
                        Text(bilingual(language, "নোটিশ", "Notices"))
                    }
                    OutlinedButton(onClick = onOpenBookmarks, modifier = Modifier.weight(1f)) {
                        Text(bilingual(language, "বুকমার্ক", "Saved"))
                    }
                }
            }
        }

        // Organization Info Card
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = organization?.name ?: AppConstants.ORG_NAME,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${bilingual(language, "প্রতিষ্ঠাতা", "Founder")}: ${organization?.founder ?: AppConstants.FOUNDER_NAME}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${bilingual(language, "মোবাইল", "Mobile")}: ${organization?.mobile ?: AppConstants.MOBILE_NUMBER}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "WhatsApp: ${organization?.whatsapp ?: AppConstants.WHATSAPP_NUMBER}",
                    style = MaterialTheme.typography.bodySmall
                )
                val site = organization?.website ?: AppConstants.WEBSITE_URL
                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri(site) } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(bilingual(language, "ওয়েবসাইট ভিজিট করুন", "Visit Official Website"))
                }
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            border = BorderStroke(1.dp, CrimsonError),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("sign_out_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CrimsonError)
            Spacer(Modifier.width(8.dp))
            Text(bilingual(language, "লগ আউট করুন", "Sign Out"), color = CrimsonError)
        }
    }
}

@Composable
fun GuestProfileScreen(
    organization: OrganizationInfo?,
    language: AppLanguage,
    darkMode: Boolean,
    authUiState: AuthUiState,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onGoogleSignIn: () -> Unit,
    onOpenAuth: () -> Unit,
    onOpenMaterials: () -> Unit,
    onOpenNotices: () -> Unit
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Guest Account Creation / Sign-In Card
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, BrandGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BrandLogoImage(size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bilingual(language, "অতিথি হিসেবে ভিজিট করছেন", "Browsing as Guest"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = bilingual(
                                language,
                                "পরীক্ষায় অংশ নিতে, প্রশ্ন বুকমার্ক করতে ও ফলাফল সংরক্ষণ করতে একাউন্ট তৈরি করুন।",
                                "Create an account anytime to take exams, bookmark questions, and save your results."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                authUiState.errorMessage?.let { ErrorStateCard(message = it) }

                Button(
                    onClick = onGoogleSignIn,
                    enabled = !authUiState.isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("guest_google_signin_button")
                ) {
                    if (authUiState.isLoading) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.Login, contentDescription = null, tint = BrandGold)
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

                OutlinedButton(
                    onClick = onOpenAuth,
                    enabled = !authUiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("guest_open_auth_button")
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = bilingual(
                            language,
                            "ইমেইল বা ফোন OTP দিয়ে একাউন্ট খুলুন / লগইন",
                            "Sign In / Register with Email or Phone OTP"
                        )
                    )
                }
            }
        }

        // Preferences & Public Shortcuts
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = RoyalBlue)
                        Spacer(Modifier.width(10.dp))
                        Text(bilingual(language, "ভাষা: বাংলা", "Language: English"))
                    }
                    OutlinedButton(onClick = onToggleLanguage) {
                        Text(if (language == AppLanguage.BN) "English" else "বাংলা")
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = RoyalBlue)
                        Spacer(Modifier.width(10.dp))
                        Text(bilingual(language, "ডার্ক থিম", "Dark Theme"))
                    }
                    Switch(checked = darkMode, onCheckedChange = onToggleDarkMode)
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onOpenMaterials, modifier = Modifier.weight(1f)) {
                        Text(bilingual(language, "স্টাডি নোটস", "Materials"))
                    }
                    OutlinedButton(onClick = onOpenNotices, modifier = Modifier.weight(1f)) {
                        Text(bilingual(language, "নোটিশ", "Notices"))
                    }
                }
            }
        }

        // Organization Info Card
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = organization?.name ?: AppConstants.ORG_NAME,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${bilingual(language, "প্রতিষ্ঠাতা", "Founder")}: ${organization?.founder ?: AppConstants.FOUNDER_NAME}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${bilingual(language, "মোবাইল", "Mobile")}: ${organization?.mobile ?: AppConstants.MOBILE_NUMBER}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "WhatsApp: ${organization?.whatsapp ?: AppConstants.WHATSAPP_NUMBER}",
                    style = MaterialTheme.typography.bodySmall
                )
                val site = organization?.website ?: AppConstants.WEBSITE_URL
                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri(site) } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(bilingual(language, "ওয়েবসাইট ভিজিট করুন", "Visit Official Website"))
                }
            }
        }
    }
}

