package com.example.ui.admin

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UiState
import com.example.model.AppConstants
import com.example.model.AppLanguage
import com.example.model.CategoryItem
import com.example.model.ExamItem
import com.example.model.ExamQuestionItem
import com.example.model.QuestionItem
import com.example.model.SubjectItem
import com.example.model.TopicItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.StatusPill
import com.example.ui.components.bilingual
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue

@Composable
fun AdminCategoriesScreen(
    language: AppLanguage,
    categoriesState: UiState<List<CategoryItem>>,
    subjectsState: UiState<List<SubjectItem>>,
    topicsState: UiState<List<TopicItem>>,
    onSaveCategory: (CategoryItem) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveSubject: (SubjectItem) -> Unit,
    onSaveTopic: (TopicItem) -> Unit
) {
    var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var showSubjectDialog by remember { mutableStateOf(false) }
    var showTopicDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingCategory = CategoryItem() },
                containerColor = RoyalBlue,
                contentColor = PureWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Category")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showSubjectDialog = true }, modifier = Modifier.weight(1f)) {
                        Text(bilingual(language, "+ বিষয় যুক্ত করুন", "+ Add Subject"))
                    }
                    OutlinedButton(onClick = { showTopicDialog = true }, modifier = Modifier.weight(1f)) {
                        Text(bilingual(language, "+ টপিক যুক্ত করুন", "+ Add Topic"))
                    }
                }
            }

            item {
                Text(
                    bilingual(language, "প্রস্তুতি ক্যাটাগরিসমূহ", "Preparation Categories"),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            when (categoriesState) {
                is UiState.Loading -> item { LoadingStateBox() }
                is UiState.Error -> item { ErrorStateCard(categoriesState.message) }
                is UiState.Success -> {
                    if (categoriesState.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                titleBn = "এখনো কোনো ক্যাটাগরি তৈরি করা হয়নি।",
                                titleEn = "No categories created yet.",
                                language = language
                            )
                        }
                    } else {
                        items(categoriesState.data, key = { it.id }) { cat ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cat.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (cat.titleBn.isNotBlank()) Text(cat.titleBn, style = MaterialTheme.typography.bodySmall)
                                        Spacer(Modifier.height(4.dp))
                                        StatusPill(
                                            text = if (cat.published) "PUBLISHED" else "DRAFT",
                                            containerColor = if (cat.published) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (cat.published) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { editingCategory = cat }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                val subjCount = (subjectsState as? UiState.Success)?.data?.size ?: 0
                val topicCount = (topicsState as? UiState.Success)?.data?.size ?: 0
                Text(
                    text = "${bilingual(language, "ডাটাবেস বিষয়", "Custom Subjects")}: $subjCount • ${bilingual(language, "টপিক", "Topics")}: $topicCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    editingCategory?.let { initial ->
        var title by remember(initial) { mutableStateOf(initial.title) }
        var titleBn by remember(initial) { mutableStateOf(initial.titleBn) }
        var desc by remember(initial) { mutableStateOf(initial.description) }
        var order by remember(initial) { mutableStateOf(initial.orderIndex.toString()) }
        var published by remember(initial) { mutableStateOf(initial.published) }

        AlertDialog(
            onDismissRequest = { editingCategory = null },
            title = { Text(if (initial.id.isBlank()) "Create Category" else "Edit Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Category Title (EN) *") })
                    OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("Title (Bangla)") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    OutlinedTextField(value = order, onValueChange = { order = it }, label = { Text("Order Index") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = published, onCheckedChange = { published = it })
                        Text("Published")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onSaveCategory(
                            initial.copy(
                                title = title,
                                titleBn = titleBn,
                                description = desc,
                                orderIndex = order.toIntOrNull() ?: 0,
                                published = published
                            )
                        )
                        editingCategory = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) { Text("Cancel") }
            }
        )
    }

    if (showSubjectDialog) {
        var name by remember { mutableStateOf("") }
        var nameBn by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSubjectDialog = false },
            title = { Text("Add Subject") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Subject Name *") })
                    OutlinedTextField(value = nameBn, onValueChange = { nameBn = it }, label = { Text("Subject Name (Bangla)") })
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = {
                    onSaveSubject(SubjectItem(name = name, nameBn = nameBn, published = true))
                    showSubjectDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showSubjectDialog = false }) { Text("Cancel") } }
        )
    }

    if (showTopicDialog) {
        var name by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf(AppConstants.OFFICIAL_SUBJECTS.first()) }
        AlertDialog(
            onDismissRequest = { showTopicDialog = false },
            title = { Text("Add Topic") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Topic Name *") })
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject Name *") })
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank() && subject.isNotBlank(), onClick = {
                    onSaveTopic(TopicItem(name = name, subjectName = subject, published = true))
                    showTopicDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showTopicDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminQuestionsScreen(
    language: AppLanguage,
    questionsState: UiState<List<QuestionItem>>,
    onSaveQuestion: (QuestionItem) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onImportJson: (rawJson: String, defaultSubject: String, isPreviousYear: Boolean) -> Unit
) {
    var editingQuestion by remember { mutableStateOf<QuestionItem?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingQuestion = QuestionItem(subject = AppConstants.OFFICIAL_SUBJECTS.first()) },
                containerColor = RoyalBlue,
                contentColor = PureWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Question")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedButton(onClick = { showImportDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(bilingual(language, "JSON দিয়ে প্রশ্ন ইমপোর্ট করুন", "Bulk Import Questions (JSON)"))
                }
            }

            when (questionsState) {
                is UiState.Loading -> item { LoadingStateBox() }
                is UiState.Error -> item { ErrorStateCard(questionsState.message) }
                is UiState.Success -> {
                    if (questionsState.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                titleBn = "এখনো কোনো প্রশ্ন যুক্ত করা হয়নি।",
                                titleEn = "No questions added yet.",
                                language = language
                            )
                        }
                    } else {
                        items(questionsState.data, key = { it.id }) { q ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusPill(text = q.subject)
                                            StatusPill(text = q.difficulty)
                                            if (q.isPreviousYear) StatusPill(text = "PYQ")
                                        }
                                        Row {
                                            IconButton(onClick = { editingQuestion = q }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { onDeleteQuestion(q.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonError)
                                            }
                                        }
                                    }
                                    Text(q.questionText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("Correct: ${q.correctOption} • ${if (q.published) "Published" else "Draft"}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingQuestion?.let { initial ->
        var qText by remember(initial) { mutableStateOf(initial.questionText) }
        var optA by remember(initial) { mutableStateOf(initial.optionA) }
        var optB by remember(initial) { mutableStateOf(initial.optionB) }
        var optC by remember(initial) { mutableStateOf(initial.optionC) }
        var optD by remember(initial) { mutableStateOf(initial.optionD) }
        var correct by remember(initial) { mutableStateOf(initial.correctOption) }
        var explanation by remember(initial) { mutableStateOf(initial.explanation) }
        var subject by remember(initial) { mutableStateOf(initial.subject.ifBlank { AppConstants.OFFICIAL_SUBJECTS.first() }) }
        var topic by remember(initial) { mutableStateOf(initial.topic) }
        var difficulty by remember(initial) { mutableStateOf(initial.difficulty) }
        var isPyq by remember(initial) { mutableStateOf(initial.isPreviousYear) }
        var pyCat by remember(initial) { mutableStateOf(initial.previousYearCategory) }
        var examName by remember(initial) { mutableStateOf(initial.examName) }
        var org by remember(initial) { mutableStateOf(initial.organization) }
        var year by remember(initial) { mutableStateOf(initial.examYear) }
        var verifiedSource by remember(initial) { mutableStateOf(initial.verifiedSource) }
        var published by remember(initial) { mutableStateOf(initial.published) }

        AlertDialog(
            onDismissRequest = { editingQuestion = null },
            title = { Text(if (initial.id.isBlank()) "Add Question" else "Edit Question") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question *") })
                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A *") })
                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B *") })
                    OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C *") })
                    OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D *") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("A", "B", "C", "D").forEach { opt ->
                            FilterChip(selected = correct == opt, onClick = { correct = opt }, label = { Text(opt) })
                        }
                    }
                    OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") })
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject *") })
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppConstants.DIFFICULTIES.forEach { d ->
                            FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPyq, onCheckedChange = { isPyq = it })
                        Text("Actual Previous Year Question (PYQ)")
                    }
                    if (isPyq) {
                        OutlinedTextField(value = pyCat, onValueChange = { pyCat = it }, label = { Text("PYQ Category (e.g. Bangladesh Bank IT)") })
                        OutlinedTextField(value = examName, onValueChange = { examName = it }, label = { Text("Exam Name") })
                        OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("Organization") })
                        OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Exam Year") })
                        OutlinedTextField(value = verifiedSource, onValueChange = { verifiedSource = it }, label = { Text("Verified Source") })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = published, onCheckedChange = { published = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Published")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank(),
                    onClick = {
                        onSaveQuestion(
                            initial.copy(
                                questionText = qText,
                                optionA = optA,
                                optionB = optB,
                                optionC = optC,
                                optionD = optD,
                                correctOption = correct,
                                explanation = explanation,
                                subject = subject,
                                topic = topic,
                                difficulty = difficulty,
                                isPreviousYear = isPyq,
                                previousYearCategory = if (isPyq) pyCat else "",
                                examName = if (isPyq) examName else "",
                                organization = if (isPyq) org else "",
                                examYear = if (isPyq) year else "",
                                verifiedSource = if (isPyq) verifiedSource else "",
                                published = published
                            )
                        )
                        editingQuestion = null
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingQuestion = null }) { Text("Cancel") } }
        )
    }

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        var defaultSubject by remember { mutableStateOf(AppConstants.OFFICIAL_SUBJECTS.first()) }
        var isPyq by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Bulk Import Questions (JSON Array)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Paste a JSON array of objects with keys: questionText, optionA, optionB, optionC, optionD, correctOption, explanation, subject, topic, difficulty.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(value = defaultSubject, onValueChange = { defaultSubject = it }, label = { Text("Default Subject") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPyq, onCheckedChange = { isPyq = it })
                        Text("Mark as Previous Year Questions")
                    }
                    OutlinedTextField(
                        value = jsonInput,
                        onValueChange = { jsonInput = it },
                        label = { Text("JSON Array *") },
                        minLines = 5,
                        maxLines = 8
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = jsonInput.isNotBlank(),
                    onClick = {
                        onImportJson(jsonInput, defaultSubject, isPyq)
                        showImportDialog = false
                    }
                ) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminExamsScreen(
    language: AppLanguage,
    examsState: UiState<List<ExamItem>>,
    questionsState: UiState<List<QuestionItem>>,
    selectedExamQuestions: List<ExamQuestionItem>,
    onSaveExam: (ExamItem) -> Unit,
    onDeleteExam: (String) -> Unit,
    onLoadExamQuestions: (String) -> Unit,
    onAddQuestionToExam: (ExamItem, QuestionItem) -> Unit
) {
    var editingExam by remember { mutableStateOf<ExamItem?>(null) }
    var managingQuestionsExam by remember { mutableStateOf<ExamItem?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingExam = ExamItem(subject = AppConstants.OFFICIAL_SUBJECTS.first()) },
                containerColor = RoyalBlue,
                contentColor = PureWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create Exam")
            }
        }
    ) { padding ->
        when (examsState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingStateBox() }
            is UiState.Error -> Box(Modifier.padding(padding).padding(16.dp)) { ErrorStateCard(examsState.message) }
            is UiState.Success -> {
                if (examsState.data.isEmpty()) {
                    Box(Modifier.padding(padding).padding(16.dp)) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো পরীক্ষা তৈরি করা হয়নি।",
                            titleEn = "No exams created yet.",
                            language = language
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(examsState.data, key = { it.id }) { exam ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusPill(text = exam.examType)
                                            StatusPill(
                                                text = if (exam.published) "PUBLISHED" else "DRAFT",
                                                containerColor = if (exam.published) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = if (exam.published) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                onLoadExamQuestions(exam.id)
                                                managingQuestionsExam = exam
                                            }) {
                                                Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Add Questions")
                                            }
                                            IconButton(onClick = { editingExam = exam }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { onDeleteExam(exam.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonError)
                                            }
                                        }
                                    }
                                    Text(exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${exam.subject} • ${exam.totalQuestions} Qs • ${exam.durationMinutes} min • Neg -${exam.negativeMarks}",
                                        style = MaterialTheme.typography.bodySmall,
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

    editingExam?.let { initial ->
        var title by remember(initial) { mutableStateOf(initial.title) }
        var desc by remember(initial) { mutableStateOf(initial.description) }
        var examType by remember(initial) { mutableStateOf(initial.examType) }
        var subject by remember(initial) { mutableStateOf(initial.subject.ifBlank { AppConstants.OFFICIAL_SUBJECTS.first() }) }
        var topic by remember(initial) { mutableStateOf(initial.topic) }
        var marksPerQ by remember(initial) { mutableStateOf(initial.marksPerQuestion.toString()) }
        var negMarks by remember(initial) { mutableStateOf(initial.negativeMarks.toString()) }
        var duration by remember(initial) { mutableStateOf(initial.durationMinutes.toString()) }
        var status by remember(initial) { mutableStateOf(initial.status) }
        var published by remember(initial) { mutableStateOf(initial.published) }
        var resultsPublished by remember(initial) { mutableStateOf(initial.resultsPublished) }
        var allowMultiple by remember(initial) { mutableStateOf(initial.allowMultipleAttempts) }

        AlertDialog(
            onDismissRequest = { editingExam = null },
            title = { Text(if (initial.id.isBlank()) "Create Exam" else "Edit Exam") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Exam Title *") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    Text("Exam Type", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AppConstants.EXAM_TYPES) { type ->
                            FilterChip(selected = examType == type, onClick = { examType = type }, label = { Text(type) })
                        }
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject *") })
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") })
                    OutlinedTextField(value = marksPerQ, onValueChange = { marksPerQ = it }, label = { Text("Marks Per Question") })
                    OutlinedTextField(value = negMarks, onValueChange = { negMarks = it }, label = { Text("Negative Marks") })
                    OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration (Minutes)") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("upcoming", "live", "ended", "draft").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = published, onCheckedChange = { published = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Published to Students")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = resultsPublished, onCheckedChange = { resultsPublished = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Auto-Publish Results")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = allowMultiple, onCheckedChange = { allowMultiple = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Allow Multiple Attempts")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && subject.isNotBlank(),
                    onClick = {
                        val mpq = marksPerQ.toDoubleOrNull() ?: 1.0
                        onSaveExam(
                            initial.copy(
                                title = title,
                                description = desc,
                                examType = examType,
                                subject = subject,
                                topic = topic,
                                marksPerQuestion = mpq,
                                totalMarks = initial.totalQuestions * mpq,
                                negativeMarks = negMarks.toDoubleOrNull() ?: 0.0,
                                durationMinutes = (duration.toIntOrNull() ?: 20).coerceAtLeast(1),
                                status = status,
                                published = published,
                                resultsPublished = resultsPublished,
                                allowMultipleAttempts = allowMultiple
                            )
                        )
                        editingExam = null
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingExam = null }) { Text("Cancel") } }
        )
    }

    managingQuestionsExam?.let { exam ->
        val bankQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
        AlertDialog(
            onDismissRequest = { managingQuestionsExam = null },
            title = { Text("Exam Questions: ${exam.title}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Attached (${selectedExamQuestions.size}) — Correct answers are stored securely in examAnswerKeys.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    selectedExamQuestions.forEachIndexed { idx, eq ->
                        Text("${idx + 1}. ${eq.questionText}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Tap a Question Bank item to attach:", style = MaterialTheme.typography.titleSmall)
                    if (bankQuestions.isEmpty()) {
                        Text("No Question Bank items yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        bankQuestions.take(20).forEach { q ->
                            OutlinedButton(
                                onClick = { onAddQuestionToExam(exam, q) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("+ ${q.questionText.take(48)}...", maxLines = 1)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { managingQuestionsExam = null }) { Text("Done") }
            }
        )
    }
}
