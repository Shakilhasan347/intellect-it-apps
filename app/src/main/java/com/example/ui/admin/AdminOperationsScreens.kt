package com.example.ui.admin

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
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.model.AdminDashboardStats
import com.example.model.AdminPermission
import com.example.model.AdminRecord
import com.example.model.AppConstants
import com.example.model.AppLanguage
import com.example.model.ExamResultItem
import com.example.model.ExamSubmissionItem
import com.example.model.NoticeItem
import com.example.model.StudyMaterialItem
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HttpsProfileAvatar
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.StatusPill
import com.example.ui.components.bilingual
import com.example.ui.theme.BrandGoldContainer
import com.example.ui.theme.BrandGoldDarkText
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue

@Composable
fun AdminStudentsScreen(
    language: AppLanguage,
    usersState: UiState<List<UserProfile>>,
    onSetStudentStatus: (uid: String, status: String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var selectedStudent by remember { mutableStateOf<UserProfile?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(bilingual(language, "নাম, ইমেইল, ফোন বা UID দিয়ে খুঁজুন...", "Search name, email, phone, UID...")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All") })
                FilterChip(selected = statusFilter == "active", onClick = { statusFilter = "active" }, label = { Text("Active") })
                FilterChip(selected = statusFilter == "deactivated", onClick = { statusFilter = "deactivated" }, label = { Text("Deactivated") })
            }
        }

        when (usersState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(usersState.message) }
            is UiState.Success -> {
                val students = usersState.data.filter { user ->
                    user.role == "student" &&
                        (statusFilter == null || user.status == statusFilter) &&
                        (search.isBlank() ||
                            user.name.contains(search, ignoreCase = true) ||
                            user.email.contains(search, ignoreCase = true) ||
                            user.phone.contains(search, ignoreCase = true) ||
                            user.uid.contains(search, ignoreCase = true))
                }
                if (students.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            titleBn = "কোনো শিক্ষার্থী পাওয়া যায়নি।",
                            titleEn = "No students found.",
                            language = language
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(students, key = { it.uid }) { student ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedStudent = student }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HttpsProfileAvatar(photoUrl = student.photoURL, name = student.name, size = 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(student.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (student.email.isNotBlank()) Text(student.email, style = MaterialTheme.typography.bodySmall)
                                        if (student.phone.isNotBlank()) Text(student.phone, style = MaterialTheme.typography.labelSmall)
                                    }
                                    val isActive = student.status == "active"
                                    OutlinedButton(
                                        onClick = { onSetStudentStatus(student.uid, if (isActive) "deactivated" else "active") }
                                    ) {
                                        Text(
                                            text = if (isActive) "Deactivate" else "Activate",
                                            color = if (isActive) CrimsonError else EmeraldSuccess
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

    selectedStudent?.let { s ->
        AlertDialog(
            onDismissRequest = { selectedStudent = null },
            title = { Text(s.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Firebase UID: ${s.uid}", style = MaterialTheme.typography.bodySmall)
                    Text("Email: ${s.email}")
                    Text("Phone: ${s.phone}")
                    Text("Institution: ${s.institution}")
                    Text("Qualification: ${s.qualification}")
                    Text("Status: ${s.status}")
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedStudent = null }) { Text("Close") }
            }
        )
    }
}

@Composable
fun AdminResultsScreen(
    language: AppLanguage,
    submissionsState: UiState<List<ExamSubmissionItem>>,
    resultsState: UiState<List<ExamResultItem>>,
    onGradeSubmission: (ExamSubmissionItem, Boolean) -> Unit,
    onToggleResultPublished: (ExamResultItem, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = bilingual(language, "অপেক্ষমান উত্তরপত্র (গ্রেডিং)", "Pending Exam Submissions"),
                style = MaterialTheme.typography.titleMedium
            )
        }
        when (submissionsState) {
            is UiState.Loading -> item { LoadingStateBox() }
            is UiState.Error -> item { ErrorStateCard(submissionsState.message) }
            is UiState.Success -> {
                val pending = submissionsState.data.filter { it.gradingStatus == "pending" }
                if (pending.isEmpty()) {
                    item {
                        EmptyStateCard(
                            titleBn = "কোনো অপেক্ষমান উত্তরপত্র নেই।",
                            titleEn = "No pending submissions.",
                            language = language
                        )
                    }
                } else {
                    items(pending, key = { it.id }) { sub ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(sub.examTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${sub.studentName} • ${sub.answers.size} answered • ${sub.timeTakenSeconds}s", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onGradeSubmission(sub, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Grade & Publish")
                                    }
                                    OutlinedButton(
                                        onClick = { onGradeSubmission(sub, false) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Grade (Draft)")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = bilingual(language, "সকল ফলাফল", "Graded Exam Results"),
                style = MaterialTheme.typography.titleMedium
            )
        }
        when (resultsState) {
            is UiState.Loading -> item { LoadingStateBox() }
            is UiState.Error -> item { ErrorStateCard(resultsState.message) }
            is UiState.Success -> {
                if (resultsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো গ্রেড করা ফলাফল নেই।",
                            titleEn = "No graded results yet.",
                            language = language
                        )
                    }
                } else {
                    items(resultsState.data, key = { it.id }) { res ->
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
                                    Text(res.examTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${res.studentName} • ${res.obtainedMarks}/${res.totalMarks} (${res.percentage}%)", style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = res.published,
                                    onCheckedChange = { onToggleResultPublished(res, it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminNoticesScreen(
    language: AppLanguage,
    noticesState: UiState<List<NoticeItem>>,
    onSaveNotice: (NoticeItem, Boolean) -> Unit,
    onDeleteNotice: (String) -> Unit
) {
    var editingNotice by remember { mutableStateOf<NoticeItem?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingNotice = NoticeItem() },
                containerColor = RoyalBlue,
                contentColor = PureWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Notice")
            }
        }
    ) { padding ->
        when (noticesState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingStateBox() }
            is UiState.Error -> Box(Modifier.padding(padding).padding(16.dp)) { ErrorStateCard(noticesState.message) }
            is UiState.Success -> {
                if (noticesState.data.isEmpty()) {
                    Box(Modifier.padding(padding).padding(16.dp)) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো নোটিশ প্রকাশ করা হয়নি।",
                            titleEn = "No notices created yet.",
                            language = language
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(noticesState.data, key = { it.id }) { notice ->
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
                                        StatusPill(text = notice.category)
                                        Text(notice.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(notice.description, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                    }
                                    IconButton(onClick = { editingNotice = notice }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { onDeleteNotice(notice.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingNotice?.let { initial ->
        var title by remember(initial) { mutableStateOf(initial.title) }
        var desc by remember(initial) { mutableStateOf(initial.description) }
        var category by remember(initial) { mutableStateOf(initial.category) }
        var published by remember(initial) { mutableStateOf(initial.published) }
        var broadcast by remember(initial) { mutableStateOf(initial.id.isBlank()) }

        AlertDialog(
            onDismissRequest = { editingNotice = null },
            title = { Text(if (initial.id.isBlank()) "Create Notice" else "Edit Notice") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notice Title *") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description *") }, minLines = 3)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AppConstants.NOTICE_CATEGORIES) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = published, onCheckedChange = { published = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Published")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = broadcast, onCheckedChange = { broadcast = it })
                        Text("Send Student Notification")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && desc.isNotBlank(),
                    onClick = {
                        onSaveNotice(
                            initial.copy(title = title, description = desc, category = category, published = published),
                            broadcast
                        )
                        editingNotice = null
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingNotice = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminMaterialsScreen(
    language: AppLanguage,
    materialsState: UiState<List<StudyMaterialItem>>,
    onSaveMaterial: (StudyMaterialItem) -> Unit,
    onDeleteMaterial: (String) -> Unit
) {
    var editing by remember { mutableStateOf<StudyMaterialItem?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = StudyMaterialItem(subject = AppConstants.OFFICIAL_SUBJECTS.first()) },
                containerColor = RoyalBlue,
                contentColor = PureWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Study Material")
            }
        }
    ) { padding ->
        when (materialsState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingStateBox() }
            is UiState.Error -> Box(Modifier.padding(padding).padding(16.dp)) { ErrorStateCard(materialsState.message) }
            is UiState.Success -> {
                if (materialsState.data.isEmpty()) {
                    Box(Modifier.padding(padding).padding(16.dp)) {
                        EmptyStateCard(
                            titleBn = "এখনো কোনো স্টাডি ম্যাটেরিয়াল যুক্ত করা হয়নি।",
                            titleEn = "No study materials created yet.",
                            language = language
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(materialsState.data, key = { it.id }) { mat ->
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
                                        StatusPill(text = "${mat.contentType} • ${mat.subject}")
                                        Text(mat.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(onClick = { editing = mat }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { onDeleteMaterial(mat.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { initial ->
        var title by remember(initial) { mutableStateOf(initial.title) }
        var desc by remember(initial) { mutableStateOf(initial.description) }
        var contentType by remember(initial) { mutableStateOf(initial.contentType) }
        var subject by remember(initial) { mutableStateOf(initial.subject.ifBlank { AppConstants.OFFICIAL_SUBJECTS.first() }) }
        var topic by remember(initial) { mutableStateOf(initial.topic) }
        var textContent by remember(initial) { mutableStateOf(initial.textContent) }
        var docUrl by remember(initial) { mutableStateOf(initial.documentUrl) }
        var published by remember(initial) { mutableStateOf(initial.published) }

        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (initial.id.isBlank()) "Add Study Material" else "Edit Study Material") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Summary") })
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AppConstants.MATERIAL_TYPES) { type ->
                            FilterChip(selected = contentType == type, onClick = { contentType = type }, label = { Text(type) })
                        }
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject *") })
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") })
                    OutlinedTextField(value = textContent, onValueChange = { textContent = it }, label = { Text("Notes / Formulas Content") }, minLines = 3)
                    OutlinedTextField(value = docUrl, onValueChange = { docUrl = it }, label = { Text("External HTTPS PDF URL (Optional)") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = published, onCheckedChange = { published = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Published")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && subject.isNotBlank(),
                    onClick = {
                        onSaveMaterial(
                            initial.copy(
                                title = title,
                                description = desc,
                                contentType = contentType,
                                subject = subject,
                                topic = topic,
                                textContent = textContent,
                                documentUrl = docUrl,
                                published = published
                            )
                        )
                        editing = null
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun SuperAdminScreen(
    language: AppLanguage,
    currentUid: String,
    adminsState: UiState<List<AdminRecord>>,
    usersState: UiState<List<UserProfile>>,
    statsState: UiState<AdminDashboardStats>,
    onAssignAdmin: (uid: String, permissions: List<String>, role: String) -> Unit,
    onRemoveAdmin: (uid: String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingAdmin by remember { mutableStateOf<AdminRecord?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(bilingual(language, "নতুন এডমিন যোগ করুন", "Add / Promote Admin"))
            }
        }

        item {
            (statsState as? UiState.Success)?.data?.let { s ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = BrandGoldContainer.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("System Report Summary", style = MaterialTheme.typography.titleSmall, color = BrandGoldDarkText, fontWeight = FontWeight.Bold)
                        Text("Students: ${s.activeStudents}/${s.totalStudents} active • Exams: ${s.publishedExams}/${s.totalExams} published")
                        Text("Questions: ${s.totalQuestions} • Submissions: ${s.totalSubmissions} • Published Results: ${s.publishedResults}")
                    }
                }
            }
        }

        item {
            Text(bilingual(language, "এডমিন তালিকা", "Configured Admins"), style = MaterialTheme.typography.titleMedium)
        }

        when (adminsState) {
            is UiState.Loading -> item { LoadingStateBox() }
            is UiState.Error -> item { ErrorStateCard(adminsState.message) }
            is UiState.Success -> {
                if (adminsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            titleBn = "কোনো অতিরিক্ত এডমিন যুক্ত করা হয়নি।",
                            titleEn = "No admin records found.",
                            language = language
                        )
                    }
                } else {
                    items(adminsState.data, key = { it.uid }) { admin ->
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(admin.name.ifBlank { admin.uid }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${admin.email} • ${admin.role.uppercase()}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (admin.uid != currentUid) {
                                        Row {
                                            IconButton(onClick = { editingAdmin = admin }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Permissions")
                                            }
                                            IconButton(onClick = { onRemoveAdmin(admin.uid) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Remove Admin", tint = CrimsonError)
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = "Permissions: ${if (admin.permissions.isEmpty()) "All / None" else admin.permissions.joinToString(", ")}",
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

    if (showAddDialog) {
        var targetUid by remember { mutableStateOf("") }
        var selectedPerms by remember { mutableStateOf(setOf<String>()) }
        val registeredUsers = (usersState as? UiState.Success)?.data?.filter { it.role == "student" }.orEmpty()

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Promote Registered User to Admin") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = targetUid,
                        onValueChange = { targetUid = it },
                        label = { Text("User Firebase UID *") }
                    )
                    if (registeredUsers.isNotEmpty()) {
                        Text("Or tap a registered user:", style = MaterialTheme.typography.labelSmall)
                        registeredUsers.take(8).forEach { u ->
                            OutlinedButton(onClick = { targetUid = u.uid }, modifier = Modifier.fillMaxWidth()) {
                                Text("${u.name} (${u.email.ifBlank { u.phone }})", maxLines = 1)
                            }
                        }
                    }
                    Text("Assign Permissions:", style = MaterialTheme.typography.titleSmall)
                    AdminPermission.entries.forEach { perm ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = selectedPerms.contains(perm.key),
                                onCheckedChange = { checked ->
                                    selectedPerms = if (checked) selectedPerms + perm.key else selectedPerms - perm.key
                                }
                            )
                            Text(perm.labelEn)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = targetUid.isNotBlank(),
                    onClick = {
                        onAssignAdmin(targetUid.trim(), selectedPerms.toList(), "admin")
                        showAddDialog = false
                    }
                ) { Text("Assign Admin") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    editingAdmin?.let { admin ->
        var selectedPerms by remember(admin) { mutableStateOf(admin.permissions.toSet()) }
        AlertDialog(
            onDismissRequest = { editingAdmin = null },
            title = { Text("Edit Permissions: ${admin.name.ifBlank { admin.uid }}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    AdminPermission.entries.forEach { perm ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = selectedPerms.contains(perm.key),
                                onCheckedChange = { checked ->
                                    selectedPerms = if (checked) selectedPerms + perm.key else selectedPerms - perm.key
                                }
                            )
                            Text(perm.labelEn)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAssignAdmin(admin.uid, selectedPerms.toList(), admin.role)
                    editingAdmin = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingAdmin = null }) { Text("Cancel") } }
        )
    }
}
