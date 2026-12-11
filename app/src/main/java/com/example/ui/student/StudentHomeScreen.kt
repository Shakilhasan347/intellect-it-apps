package com.example.ui.student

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UiState
import com.example.model.AppConstants
import com.example.model.AppLanguage
import com.example.model.CategoryItem
import com.example.model.ExamItem
import com.example.model.ExamResultItem
import com.example.model.LeaderboardEntry
import com.example.model.NoticeItem
import com.example.ui.components.BrandGradientHero
import com.example.ui.components.BrandLogoImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.StatusPill
import com.example.ui.components.bilingual
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldContainer
import com.example.ui.theme.BrandGoldDarkText
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue

@Composable
fun StudentHomeScreen(
    language: AppLanguage,
    categoriesState: UiState<List<CategoryItem>>,
    examsState: UiState<List<ExamItem>>,
    noticesState: UiState<List<NoticeItem>>,
    resultsState: UiState<List<ExamResultItem>>,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    onNavigateExams: () -> Unit,
    onNavigateQuestionBank: (previousYearOnly: Boolean) -> Unit,
    onNavigateResults: () -> Unit,
    onNavigateNotices: () -> Unit,
    onNavigateMaterials: () -> Unit,
    onNavigateBookmarks: () -> Unit,
    onStartExam: (ExamItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("student_home_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand Hero Banner
        item {
            BrandGradientHero {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BrandLogoImage(size = 64.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppConstants.ORG_NAME,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = AppConstants.TAGLINE_BN,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandGold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = bilingual(
                                language,
                                "IT Job • Bank IT • Govt IT • General Job Preparation",
                                "IT Job • Bank IT • Govt IT • Competitive Exam Preparation"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Quick Access Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = bilingual(language, "দ্রুত এক্সেস", "Quick Access"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = bilingual(language, "প্রশ্নব্যাংক", "Question Bank"),
                        icon = Icons.Rounded.Quiz,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = RoyalBlue,
                        onClick = { onNavigateQuestionBank(false) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = bilingual(language, "বিগত প্রশ্ন", "Previous Year"),
                        icon = Icons.Rounded.HistoryEdu,
                        containerColor = BrandGoldContainer,
                        iconTint = BrandGoldDarkText,
                        onClick = { onNavigateQuestionBank(true) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = bilingual(language, "স্টাডি ম্যাটেরিয়াল", "Study Materials"),
                        icon = Icons.Rounded.MenuBook,
                        containerColor = EmeraldContainer,
                        iconTint = EmeraldSuccess,
                        onClick = onNavigateMaterials,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = bilingual(language, "নোটিশ ও বুকমার্ক", "Notices & Saved"),
                        icon = Icons.Rounded.Campaign,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = NavyPrimary,
                        onClick = onNavigateNotices,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = bilingual(language, "অনলাইন পরীক্ষা", "Live Exams"),
                        icon = Icons.Rounded.Assignment,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = RoyalBlue,
                        onClick = onNavigateExams,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = bilingual(language, "বুকমার্ক করা প্রশ্ন", "Bookmarks"),
                        icon = Icons.Rounded.Bookmark,
                        containerColor = BrandGoldContainer,
                        iconTint = BrandGoldDarkText,
                        onClick = onNavigateBookmarks,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Preparation Categories
        item {
            SectionHeaderRow(
                title = bilingual(language, "প্রস্তুতির ক্যাটাগরি", "Preparation Categories"),
                actionText = bilingual(language, "পরীক্ষাসমূহ", "Exams"),
                onAction = onNavigateExams
            )
            Spacer(Modifier.height(8.dp))
            when (categoriesState) {
                is UiState.Loading -> LoadingStateBox()
                is UiState.Error -> ErrorStateCard(categoriesState.message)
                is UiState.Success -> {
                    if (categoriesState.data.isEmpty()) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো প্রস্তুতির ক্যাটাগরি প্রকাশ করা হয়নি।",
                            titleEn = "No preparation categories published yet.",
                            language = language
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(categoriesState.data, key = { it.id }) { cat ->
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .width(210.dp)
                                        .clickable { onNavigateExams() }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = if (language == AppLanguage.BN && cat.titleBn.isNotBlank()) cat.titleBn else cat.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (cat.description.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = cat.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upcoming & Available Exams
        item {
            SectionHeaderRow(
                title = bilingual(language, "চলমান ও আসন্ন পরীক্ষাসমূহ", "Upcoming & Available Exams"),
                actionText = bilingual(language, "সব দেখুন", "View All"),
                onAction = onNavigateExams
            )
            Spacer(Modifier.height(8.dp))
            when (examsState) {
                is UiState.Loading -> LoadingStateBox()
                is UiState.Error -> ErrorStateCard(examsState.message)
                is UiState.Success -> {
                    val activeExams = examsState.data.filter { it.status == "live" || it.status == "upcoming" }
                    if (activeExams.isEmpty()) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো পরীক্ষা প্রকাশ করা হয়নি।",
                            titleEn = "No exams published yet.",
                            language = language,
                            icon = Icons.Rounded.Assignment
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activeExams.take(4).forEach { exam ->
                                ExamSummaryCard(
                                    exam = exam,
                                    language = language,
                                    onClick = { onStartExam(exam) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Latest Notices
        item {
            SectionHeaderRow(
                title = bilingual(language, "সর্বশেষ নোটিশ ও ঘোষণা", "Latest Notices"),
                actionText = bilingual(language, "সব নোটিশ", "All Notices"),
                onAction = onNavigateNotices
            )
            Spacer(Modifier.height(8.dp))
            when (noticesState) {
                is UiState.Loading -> LoadingStateBox()
                is UiState.Error -> ErrorStateCard(noticesState.message)
                is UiState.Success -> {
                    if (noticesState.data.isEmpty()) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো নোটিশ প্রকাশ করা হয়নি।",
                            titleEn = "No notices published yet.",
                            language = language,
                            icon = Icons.Rounded.Campaign
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            noticesState.data.take(3).forEach { notice ->
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateNotices() }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StatusPill(text = notice.category)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = notice.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = notice.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Results & Leaderboard Preview
        item {
            SectionHeaderRow(
                title = bilingual(language, "সাম্প্রতিক ফলাফল ও লিডারবোর্ড", "Recent Results & Leaderboard"),
                actionText = bilingual(language, "বিস্তারিত", "Details"),
                onAction = onNavigateResults
            )
            Spacer(Modifier.height(8.dp))
            when (resultsState) {
                is UiState.Loading -> LoadingStateBox()
                is UiState.Error -> ErrorStateCard(resultsState.message)
                is UiState.Success -> {
                    val lbList = (leaderboardState as? UiState.Success)?.data.orEmpty()
                    if (resultsState.data.isEmpty() && lbList.isEmpty()) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো ফলাফল প্রকাশ করা হয়নি।",
                            titleEn = "No results published yet.",
                            language = language,
                            icon = Icons.Rounded.EmojiEvents
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            resultsState.data.take(2).forEach { result ->
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateResults() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(result.examTitle, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${bilingual(language, "প্রাপ্ত নম্বর", "Score")}: ${result.obtainedMarks}/${result.totalMarks}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        StatusPill(
                                            text = "${result.percentage}%",
                                            containerColor = EmeraldContainer,
                                            contentColor = EmeraldSuccess
                                        )
                                    }
                                }
                            }
                            lbList.take(3).forEach { entry ->
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateResults() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(text = "#${entry.rank}")
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(entry.studentName, style = MaterialTheme.typography.titleSmall)
                                            Text(entry.examTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(
                                            text = "${entry.obtainedMarks}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = RoyalBlue,
                                            fontWeight = FontWeight.Bold
                                        )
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
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = containerColor,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionText: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        TextButton(onClick = onAction) {
            Text(actionText)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun ExamSummaryCard(
    exam: ExamItem,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
                StatusPill(
                    text = exam.examType,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = RoyalBlue
                )
                val statusColor = when (exam.status) {
                    "live" -> EmeraldContainer to EmeraldSuccess
                    "upcoming" -> BrandGoldContainer to BrandGoldDarkText
                    else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
                }
                StatusPill(
                    text = exam.status.uppercase(),
                    containerColor = statusColor.first,
                    contentColor = statusColor.second
                )
            }
            Text(
                text = exam.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (exam.description.isNotBlank()) {
                Text(
                    text = exam.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoyalBlue)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${exam.totalQuestions} ${bilingual(language, "প্রশ্ন", "Qs")}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoyalBlue)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${exam.durationMinutes} ${bilingual(language, "মিনিট", "min")}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Text(
                    text = "${bilingual(language, "নেগেটিভ", "Neg")}: -${exam.negativeMarks}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
