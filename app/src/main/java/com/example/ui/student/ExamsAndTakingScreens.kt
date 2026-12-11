package com.example.ui.student

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.AppConstants
import com.example.model.AppLanguage
import com.example.model.ExamItem
import com.example.model.ExamSubmissionItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.PrimaryActionButton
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
import com.example.viewmodel.ActiveExamSession

@Composable
fun ExamsListScreen(
    language: AppLanguage,
    examsState: UiState<List<ExamItem>>,
    submissionsState: UiState<List<ExamSubmissionItem>>,
    onStartExam: (ExamItem) -> Unit
) {
    var selectedType by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var pendingExamConfirm by remember { mutableStateOf<ExamItem?>(null) }

    val mySubmissions = (submissionsState as? UiState.Success)?.data.orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(bilingual(language, "পরীক্ষা খুঁজুন...", "Search exams...")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exams_search_input")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { selectedType = null },
                        label = { Text(bilingual(language, "সব পরীক্ষা", "All Types")) }
                    )
                }
                items(AppConstants.EXAM_TYPES) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = if (selectedType == type) null else type },
                        label = { Text(type) }
                    )
                }
            }
        }

        when (examsState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(examsState.message) }
            is UiState.Success -> {
                val filtered = examsState.data.filter { exam ->
                    (selectedType == null || exam.examType == selectedType) &&
                        (searchQuery.isBlank() ||
                            exam.title.contains(searchQuery, ignoreCase = true) ||
                            exam.subject.contains(searchQuery, ignoreCase = true))
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো পরীক্ষা প্রকাশ করা হয়নি।",
                            titleEn = "No exams available for this filter.",
                            language = language,
                            icon = Icons.Rounded.Assignment
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { exam ->
                            val alreadySubmitted = !exam.allowMultipleAttempts &&
                                mySubmissions.any { it.examId == exam.id }
                            Column {
                                ExamSummaryCard(
                                    exam = exam,
                                    language = language,
                                    onClick = {
                                        if (!alreadySubmitted) pendingExamConfirm = exam
                                    }
                                )
                                if (alreadySubmitted) {
                                    Text(
                                        text = bilingual(
                                            language,
                                            "আপনি এই পরীক্ষায় ইতিমধ্যে অংশগ্রহণ করেছেন।",
                                            "Already submitted."
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSuccess,
                                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingExamConfirm?.let { exam ->
        AlertDialog(
            onDismissRequest = { pendingExamConfirm = null },
            title = { Text(exam.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${bilingual(language, "ধরন", "Type")}: ${exam.examType}")
                    Text("${bilingual(language, "বিষয়", "Subject")}: ${exam.subject}")
                    Text("${bilingual(language, "মোট প্রশ্ন", "Total Questions")}: ${exam.totalQuestions}")
                    Text("${bilingual(language, "মোট নম্বর", "Total Marks")}: ${exam.totalMarks}")
                    Text("${bilingual(language, "প্রতি প্রশ্নে নম্বর", "Marks/Question")}: ${exam.marksPerQuestion}")
                    Text("${bilingual(language, "নেগেটিভ মার্কিং", "Negative Marks")}: -${exam.negativeMarks}")
                    Text("${bilingual(language, "সময়", "Duration")}: ${exam.durationMinutes} ${bilingual(language, "মিনিট", "minutes")}")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = bilingual(
                            language,
                            "পরীক্ষা চলাকালীন সময় শেষ হলে উত্তরপত্র স্বয়ংক্রিয়ভাবে জমা হবে। জমা দেওয়ার আগে উত্তর ও ব্যাখ্যা দেখানো হবে না।",
                            "Answers auto-submit when time expires. Correct answers are hidden until grading & publication."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingExamConfirm = null
                        onStartExam(exam)
                    },
                    modifier = Modifier.testTag("confirm_start_exam_button")
                ) {
                    Text(bilingual(language, "পরীক্ষা শুরু করুন", "Start Exam"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingExamConfirm = null }) {
                    Text(bilingual(language, "বাতিল", "Cancel"))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamTakingScreen(
    session: ActiveExamSession,
    language: AppLanguage,
    onSelectOption: (String, String) -> Unit,
    onClearOption: (String) -> Unit,
    onToggleReview: (String) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmitExam: () -> Unit,
    onExitSession: () -> Unit
) {
    var showPalette by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (session.submittedSuccessfully) onExitSession()
        else showExitConfirm = true
    }

    Scaffold(
        topBar = {
            Surface(color = NavyPrimary, contentColor = PureWhite, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (session.submittedSuccessfully) onExitSession()
                        else showExitConfirm = true
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.exam.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            maxLines = 1
                        )
                        if (session.questions.isNotEmpty()) {
                            Text(
                                text = "${bilingual(language, "প্রশ্ন", "Question")} ${session.currentIndex + 1}/${session.questions.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandGold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (session.remainingSeconds <= 60) CrimsonError else RoyalBlue
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            val mins = session.remainingSeconds / 60
                            val secs = session.remainingSeconds % 60
                            Text(
                                text = String.format("%02d:%02d", mins, secs),
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (!session.submittedSuccessfully && session.questions.isNotEmpty()) {
                        IconButton(onClick = { showPalette = true }) {
                            Icon(Icons.Rounded.GridView, contentDescription = "Question Palette", tint = PureWhite)
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (!session.submittedSuccessfully && session.questions.isNotEmpty()) {
                Surface(shadowElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onNavigateQuestion(session.currentIndex - 1) },
                            enabled = session.currentIndex > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(bilingual(language, "পূর্ববর্তী", "Prev"))
                        }

                        if (session.currentIndex < session.questions.lastIndex) {
                            Button(
                                onClick = { onNavigateQuestion(session.currentIndex + 1) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(bilingual(language, "পরবর্তী", "Next"))
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            Button(
                                onClick = { showSubmitConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("exam_submit_button")
                            ) {
                                Text(bilingual(language, "জমা দিন", "Submit"))
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when {
                session.isLoading -> LoadingStateBox()
                session.submittedSuccessfully -> {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = bilingual(language, "উত্তরপত্র জমা হয়েছে", "Exam Submitted"),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = session.submissionMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PrimaryActionButton(
                                text = bilingual(language, "ফিরে যান", "Back to Exams"),
                                onClick = onExitSession,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                session.errorMessage != null && session.questions.isEmpty() -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ErrorStateCard(session.errorMessage)
                        OutlinedButton(onClick = onExitSession, modifier = Modifier.fillMaxWidth()) {
                            Text(bilingual(language, "ফিরে যান", "Go Back"))
                        }
                    }
                }
                session.questions.isNotEmpty() -> {
                    val q = session.questions[session.currentIndex]
                    val selected = session.selectedAnswers[q.id]
                    val markedForReview = session.reviewFlags.contains(q.id)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { (session.currentIndex + 1).toFloat() / session.questions.size.toFloat() },
                            modifier = Modifier.fillMaxWidth(),
                            color = RoyalBlue
                        )

                        session.errorMessage?.let { ErrorStateCard(it) }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${bilingual(language, "উত্তরকৃত", "Answered")}: ${session.selectedAnswers.size}/${session.questions.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilterChip(
                                selected = markedForReview,
                                onClick = { onToggleReview(q.id) },
                                leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(bilingual(language, "পরে রিভিউ", "Review Later")) }
                            )
                        }

                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${session.currentIndex + 1}. ${q.questionText}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        val options = listOf(
                            "A" to q.optionA,
                            "B" to q.optionB,
                            "C" to q.optionC,
                            "D" to q.optionD
                        )
                        options.forEach { (key, text) ->
                            val isSelected = selected == key
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) RoyalBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectOption(q.id, key) }
                                    .testTag("exam_option_$key")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) RoyalBlue else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (selected != null) {
                                TextButton(onClick = { onClearOption(q.id) }) {
                                    Text(bilingual(language, "উত্তর মুছুন", "Clear Selection"))
                                }
                            } else {
                                Spacer(Modifier.width(1.dp))
                            }
                            TextButton(onClick = { showSubmitConfirm = true }) {
                                Text(bilingual(language, "এখনই জমা দিন", "Submit Exam Now"))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPalette) {
        ModalBottomSheet(onDismissRequest = { showPalette = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = bilingual(language, "প্রশ্ন প্যালেট", "Question Palette"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(52.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    itemsIndexed(session.questions) { idx, item ->
                        val answered = session.selectedAnswers.containsKey(item.id)
                        val review = session.reviewFlags.contains(item.id)
                        val bgColor = when {
                            review -> BrandGoldContainer
                            answered -> RoyalBlue
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val txtColor = when {
                            review -> BrandGoldDarkText
                            answered -> PureWhite
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bgColor,
                            border = if (idx == session.currentIndex) BorderStroke(2.dp, NavyPrimary) else null,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    onNavigateQuestion(idx)
                                    showPalette = false
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${idx + 1}", color = txtColor, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSubmitConfirm) {
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text(bilingual(language, "উত্তরপত্র জমা দেবেন?", "Submit Exam?")) },
            text = {
                Text(
                    bilingual(
                        language,
                        "উত্তরকৃত: ${session.selectedAnswers.size} / ${session.questions.size}। জমা দেওয়ার পর আর পরিবর্তন করা যাবে না।",
                        "Answered: ${session.selectedAnswers.size} / ${session.questions.size}. You cannot edit answers after submission."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        onSubmitExam()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                ) {
                    Text(bilingual(language, "নিশ্চিত জমা", "Confirm Submit"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) {
                    Text(bilingual(language, "ফিরে যান", "Cancel"))
                }
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(bilingual(language, "পরীক্ষা থেকে বের হবেন?", "Exit Exam?")) },
            text = {
                Text(
                    bilingual(
                        language,
                        "পরীক্ষা জমা না দিয়ে বের হলে আপনার উত্তর সংরক্ষিত হবে না।",
                        "Your answers will not be saved if you exit without submitting."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExitSession()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text(bilingual(language, "বের হন", "Exit"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text(bilingual(language, "পরীক্ষা চালিয়ে যান", "Continue"))
                }
            }
        )
    }
}
