package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UiState
import com.example.model.AdminDashboardStats
import com.example.model.AdminPermission
import com.example.model.AppLanguage
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.BrandGradientHero
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.bilingual
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldContainer
import com.example.ui.theme.BrandGoldDarkText
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue

object AdminRoutes {
    const val DASHBOARD = "admin_dashboard"
    const val STUDENTS = "admin_students"
    const val CATEGORIES = "admin_categories"
    const val EXAMS = "admin_exams"
    const val QUESTIONS = "admin_questions"
    const val RESULTS = "admin_results"
    const val NOTICES = "admin_notices"
    const val MATERIALS = "admin_materials"
    const val SUPER_ADMIN = "admin_super_admin"
}

@Composable
fun AdminDashboardScreen(
    profile: UserProfile,
    language: AppLanguage,
    statsState: UiState<AdminDashboardStats>,
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            BrandGradientHero {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (profile.userRole == UserRole.SUPER_ADMIN) {
                            bilingual(language, "সুপার এডমিন ড্যাশবোর্ড", "Super Admin Dashboard")
                        } else {
                            bilingual(language, "এডমিন ড্যাশবোর্ড", "Admin Dashboard")
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${profile.name} • ${profile.userRole.key.uppercase()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandGold
                    )
                    Text(
                        text = bilingual(
                            language,
                            "সকল পরিসংখ্যান সরাসরি Cloud Firestore থেকে রিয়েল-টাইমে গণনা করা হচ্ছে।",
                            "All metrics are computed live from real Cloud Firestore records."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item {
            Text(
                text = bilingual(language, "লাইভ ডাটাবেস পরিসংখ্যান", "Real-Time Firestore Statistics"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            when (statsState) {
                is UiState.Loading -> LoadingStateBox()
                is UiState.Error -> ErrorStateCard(statsState.message)
                is UiState.Success -> {
                    val s = statsState.data
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(bilingual(language, "মোট শিক্ষার্থী", "Total Students"), s.totalStudents.toString(), Icons.Rounded.Group, RoyalBlue, Modifier.weight(1f))
                            StatCard(bilingual(language, "সক্রিয় শিক্ষার্থী", "Active Students"), s.activeStudents.toString(), Icons.Rounded.Group, EmeraldSuccess, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(bilingual(language, "মোট পরীক্ষা", "Total Exams"), s.totalExams.toString(), Icons.Rounded.Assignment, RoyalBlue, Modifier.weight(1f))
                            StatCard(bilingual(language, "প্রকাশিত পরীক্ষা", "Published Exams"), s.publishedExams.toString(), Icons.Rounded.Assignment, EmeraldSuccess, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(bilingual(language, "মোট প্রশ্ন", "Total Questions"), s.totalQuestions.toString(), Icons.Rounded.Quiz, BrandGoldDarkText, Modifier.weight(1f))
                            StatCard(bilingual(language, "মোট সাবমিশন", "Submissions"), s.totalSubmissions.toString(), Icons.Rounded.UploadFile, RoyalBlue, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(bilingual(language, "প্রকাশিত ফলাফল", "Published Results"), s.publishedResults.toString(), Icons.Rounded.Assessment, EmeraldSuccess, Modifier.weight(1f))
                            StatCard(bilingual(language, "মোট নোটিশ", "Total Notices"), s.totalNotices.toString(), Icons.Rounded.Campaign, BrandGoldDarkText, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = bilingual(language, "দ্রুত অ্যাকশন", "Quick Management Actions"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (profile.hasPermission(AdminPermission.MANAGE_STUDENTS)) {
                    AdminActionRow(
                        title = bilingual(language, "শিক্ষার্থী পরিচালনা", "Manage Students"),
                        subtitle = bilingual(language, "খুঁজুন, প্রোফাইল দেখুন ও সক্রিয়/নিষ্ক্রিয় করুন", "Search, view profiles, activate/deactivate"),
                        icon = Icons.Rounded.Group,
                        onClick = { onNavigate(AdminRoutes.STUDENTS) }
                    )
                }
                if (profile.hasPermission(AdminPermission.MANAGE_CATEGORIES)) {
                    AdminActionRow(
                        title = bilingual(language, "ক্যাটাগরি ও বিষয় পরিচালনা", "Manage Categories, Subjects & Topics"),
                        subtitle = bilingual(language, "প্রস্তুতি ক্যাটাগরি, বিষয় ও টপিক যুক্ত/প্রকাশ করুন", "Create, edit, publish categories & topics"),
                        icon = Icons.Rounded.Category,
                        onClick = { onNavigate(AdminRoutes.CATEGORIES) }
                    )
                }
                if (profile.hasPermission(AdminPermission.MANAGE_EXAMS)) {
                    AdminActionRow(
                        title = bilingual(language, "অনলাইন পরীক্ষা ও প্রশ্ন সেট", "Create & Manage Exams"),
                        subtitle = bilingual(language, "পরীক্ষা তৈরি ও সুরক্ষিত উত্তর কী যুক্ত করুন", "Create exams and attach questions + secure keys"),
                        icon = Icons.Rounded.Assignment,
                        onClick = { onNavigate(AdminRoutes.EXAMS) }
                    )
                }
                if (profile.hasPermission(AdminPermission.MANAGE_QUESTIONS)) {
                    AdminActionRow(
                        title = bilingual(language, "প্রশ্নব্যাংক ও ইমপোর্ট", "Question Bank & Bulk Import"),
                        subtitle = bilingual(language, "প্রশ্ন যুক্ত, বিগত সালের প্রশ্ন ও JSON ইমপোর্ট", "Add/edit questions, PYQ metadata, JSON import"),
                        icon = Icons.Rounded.Quiz,
                        onClick = { onNavigate(AdminRoutes.QUESTIONS) }
                    )
                }
                if (profile.hasPermission(AdminPermission.MANAGE_RESULTS)) {
                    AdminActionRow(
                        title = bilingual(language, "উত্তরপত্র গ্রেডিং ও ফলাফল প্রকাশ", "Grade Submissions & Publish Results"),
                        subtitle = bilingual(language, "গ্রেড করুন এবং লিডারবোর্ড প্রকাশ করুন", "Verify pending answers & publish rankings"),
                        icon = Icons.Rounded.Assessment,
                        onClick = { onNavigate(AdminRoutes.RESULTS) }
                    )
                }
                if (profile.hasPermission(AdminPermission.MANAGE_NOTICES)) {
                    AdminActionRow(
                        title = bilingual(language, "নোটিশ ও ঘোষণা", "Create & Publish Notices"),
                        subtitle = bilingual(language, "পরীক্ষা ও সাধারণ নোটিশ প্রকাশ করুন", "Publish announcements & student alerts"),
                        icon = Icons.Rounded.Campaign,
                        onClick = { onNavigate(AdminRoutes.NOTICES) }
                    )
                }
                if (profile.hasPermission(AdminPermission.MANAGE_MATERIALS)) {
                    AdminActionRow(
                        title = bilingual(language, "স্টাডি ম্যাটেরিয়াল", "Manage Study Materials"),
                        subtitle = bilingual(language, "নোটস, সূত্র ও HTTPS PDF লিংক যুক্ত করুন", "Add notes, formulas, and HTTPS PDF links"),
                        icon = Icons.Rounded.MenuBook,
                        onClick = { onNavigate(AdminRoutes.MATERIALS) }
                    )
                }
                if (profile.userRole == UserRole.SUPER_ADMIN) {
                    AdminActionRow(
                        title = bilingual(language, "সুপার এডমিন ও রোল ম্যানেজমেন্ট", "Super Admin: Admins & Reports"),
                        subtitle = bilingual(language, "এডমিন যোগ/বাতিল ও পারমিশন নির্ধারণ করুন", "Assign admins, permissions & inspect reports"),
                        icon = Icons.Rounded.AdminPanelSettings,
                        containerColor = BrandGoldContainer,
                        onClick = { onNavigate(AdminRoutes.SUPER_ADMIN) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = MaterialTheme.shapes.small, color = containerColor, modifier = Modifier.size(44.dp)) {
                Icon(icon, contentDescription = null, tint = RoyalBlue, modifier = Modifier.padding(10.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
