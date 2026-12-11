package com.example.ui.student

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.UiState
import com.example.model.AppLanguage
import com.example.model.ExamResultItem
import com.example.model.ExamSubmissionItem
import com.example.model.LeaderboardEntry
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HttpsProfileAvatar
import com.example.ui.components.LoadingStateBox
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
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ResultsAndLeaderboardScreen(
    language: AppLanguage,
    resultsState: UiState<List<ExamResultItem>>,
    submissionsState: UiState<List<ExamSubmissionItem>>,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    isGuest: Boolean = false,
    onGoogleSignIn: () -> Unit = {},
    onOpenAuth: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = My Results, 1 = Leaderboard
    var selectedExamFilter by remember { mutableStateOf<String?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            listOf(
                bilingual(language, "আমার ফলাফল", "My Results"),
                bilingual(language, "লিডারবোর্ড", "Leaderboard")
            ).forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                ) {
                    Text(label)
                }
            }
        }

        if (selectedTab == 0) {
            if (isGuest) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Assessment,
                                contentDescription = null,
                                tint = RoyalBlue
                            )
                            Text(
                                text = bilingual(
                                    language,
                                    "ব্যক্তিগত ফলাফল দেখতে সাইন ইন করুন",
                                    "Sign In to View Your Exam Results"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = bilingual(
                                    language,
                                    "একাউন্ট তৈরি করলে আপনার সব পরীক্ষার নম্বর ও অগ্রগতি স্থায়ীভাবে সংরক্ষিত থাকবে।",
                                    "Create an account with Google, Email, or Phone OTP to save and view your exam scores."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onGoogleSignIn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary,
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("results_guest_google_button")
                            ) {
                                Icon(Icons.Rounded.Login, contentDescription = null, tint = BrandGold)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    bilingual(
                                        language,
                                        "Google দিয়ে একাউন্ট তৈরি / সাইন ইন",
                                        "Continue with Google"
                                    )
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenAuth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("results_guest_auth_button")
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    bilingual(
                                        language,
                                        "ইমেইল / ফোন OTP দিয়ে লগইন",
                                        "Sign In / Register with Email or Phone"
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
                val pendingSubmissions = (submissionsState as? UiState.Success)?.data
                    ?.filter { it.gradingStatus == "pending" }
                    .orEmpty()

                when (resultsState) {
                    is UiState.Loading -> LoadingStateBox()
                    is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(resultsState.message) }
                is UiState.Success -> {
                    if (resultsState.data.isEmpty() && pendingSubmissions.isEmpty()) {
                        Box(Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                titleBn = "এখনো কোনো ফলাফল প্রকাশ করা হয়নি।",
                                titleEn = "No published results yet.",
                                language = language,
                                icon = Icons.Rounded.Assessment
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (pendingSubmissions.isNotEmpty()) {
                                items(pendingSubmissions, key = { "pending_${it.id}" }) { sub ->
                                    Card(
                                        shape = MaterialTheme.shapes.medium,
                                        colors = CardDefaults.cardColors(containerColor = BrandGoldContainer.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StatusPill(text = bilingual(language, "প্রক্রিয়াধীন", "Pending Grading"))
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(sub.examTitle, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    text = bilingual(
                                                        language,
                                                        "উত্তরপত্র জমা হয়েছে — ফলাফল যাচাই ও প্রকাশের অপেক্ষায়।",
                                                        "Submission received — awaiting server/admin grading & publication."
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            items(resultsState.data, key = { it.id }) { res ->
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
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(res.examTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(res.studentName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            StatusPill(
                                                text = "${res.percentage}%",
                                                containerColor = EmeraldContainer,
                                                contentColor = EmeraldSuccess
                                            )
                                        }
                                        HorizontalDivider()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            MetricMini(bilingual(language, "প্রাপ্ত নম্বর", "Marks"), "${res.obtainedMarks}/${res.totalMarks}", RoyalBlue)
                                            MetricMini(bilingual(language, "সঠিক", "Correct"), "${res.correctAnswers}", EmeraldSuccess)
                                            MetricMini(bilingual(language, "ভুল", "Wrong"), "${res.wrongAnswers}", CrimsonError)
                                            MetricMini(bilingual(language, "বাকি", "Skipped"), "${res.unansweredQuestions}", MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${bilingual(language, "মোট প্রশ্ন", "Total Qs")}: ${res.totalQuestions}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${bilingual(language, "সময়", "Time")}: ${res.timeTakenSeconds}s",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        val dateStr = res.submittedAt?.toDate()?.let { dateFormat.format(it) }
                                            ?: res.gradedAt?.toDate()?.let { dateFormat.format(it) }
                                            ?: ""
                                        if (dateStr.isNotBlank()) {
                                            Text(
                                                text = "${bilingual(language, "তারিখ", "Date")}: $dateStr",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
        } else {
            when (leaderboardState) {
                is UiState.Loading -> LoadingStateBox()
                is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(leaderboardState.message) }
                is UiState.Success -> {
                    val entries = leaderboardState.data
                    val examNames = entries.map { it.examTitle }.distinct()
                    val visibleEntries = entries.filter {
                        selectedExamFilter == null || it.examTitle == selectedExamFilter
                    }
                    if (entries.isEmpty()) {
                        Box(Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                titleBn = "এখনো কোনো লিডারবোর্ড তালিকা তৈরি হয়নি।",
                                titleEn = "No published leaderboard entries yet.",
                                language = language,
                                icon = Icons.Rounded.EmojiEvents
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedExamFilter == null,
                                        onClick = { selectedExamFilter = null },
                                        label = { Text(bilingual(language, "সব পরীক্ষা", "All Exams")) }
                                    )
                                }
                                items(examNames) { name ->
                                    FilterChip(
                                        selected = selectedExamFilter == name,
                                        onClick = { selectedExamFilter = if (selectedExamFilter == name) null else name },
                                        label = { Text(name) }
                                    )
                                }
                            }
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(visibleEntries, key = { it.id }) { entry ->
                                    Card(
                                        shape = MaterialTheme.shapes.medium,
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StatusPill(
                                                text = "#${entry.rank}",
                                                containerColor = if (entry.rank <= 3) BrandGoldContainer else MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = if (entry.rank <= 3) BrandGoldDarkText else RoyalBlue
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            HttpsProfileAvatar(photoUrl = entry.photoURL, name = entry.studentName, size = 38.dp)
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(entry.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                                Text(entry.examTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "${entry.obtainedMarks}/${entry.totalMarks}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = RoyalBlue,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${entry.percentage}% • ${entry.timeTakenSeconds}s",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}

@Composable
private fun MetricMini(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
