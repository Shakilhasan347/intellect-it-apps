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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UiState
import com.example.model.AppConstants
import com.example.model.AppLanguage
import com.example.model.BookmarkItem
import com.example.model.QuestionItem
import com.example.model.SubjectItem
import com.example.model.TopicItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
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
import com.example.viewmodel.QuestionBankUiState

@Composable
fun QuestionBankScreen(
    language: AppLanguage,
    uiState: QuestionBankUiState,
    subjectsState: UiState<List<SubjectItem>>,
    topicsState: UiState<List<TopicItem>>,
    bookmarksState: UiState<List<BookmarkItem>>,
    onUpdateFilters: (
        searchQuery: String,
        subject: String?,
        topic: String?,
        difficulty: String?,
        previousYearOnly: Boolean,
        pyCategory: String?
    ) -> Unit,
    onSelectPracticeOption: (String, String) -> Unit,
    onToggleBookmark: (QuestionItem, Boolean) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit = {}
) {
    val bookmarkedIds = (bookmarksState as? UiState.Success)?.data?.map { it.questionId }?.toSet() ?: emptySet()
    val dynamicSubjects = (subjectsState as? UiState.Success)?.data?.map { it.name }.orEmpty()
    val allSubjects = (AppConstants.OFFICIAL_SUBJECTS + dynamicSubjects).distinct()
    val dynamicTopics = (topicsState as? UiState.Success)?.data
        ?.filter { uiState.selectedSubject == null || it.subjectName == uiState.selectedSubject }
        ?.map { it.name }
        ?.distinct()
        .orEmpty()

    val filteredItems = uiState.items.filter { q ->
        val matchesSearch = uiState.searchQuery.isBlank() ||
            q.questionText.contains(uiState.searchQuery, ignoreCase = true) ||
            q.topic.contains(uiState.searchQuery, ignoreCase = true) ||
            q.examName.contains(uiState.searchQuery, ignoreCase = true)
        val matchesTopic = uiState.selectedTopic == null || q.topic == uiState.selectedTopic
        val matchesDiff = uiState.selectedDifficulty == null || q.difficulty == uiState.selectedDifficulty
        val matchesPyCat = !uiState.previousYearOnly || uiState.selectedPyCategory == null ||
            q.previousYearCategory == uiState.selectedPyCategory
        matchesSearch && matchesTopic && matchesDiff && matchesPyCat
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = {
                    onUpdateFilters(
                        it,
                        uiState.selectedSubject,
                        uiState.selectedTopic,
                        uiState.selectedDifficulty,
                        uiState.previousYearOnly,
                        uiState.selectedPyCategory
                    )
                },
                placeholder = { Text(bilingual(language, "প্রশ্ন, টপিক বা পরীক্ষা খুঁজুন...", "Search questions, topics, exams...")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("question_bank_search_input")
            )

            // Mode toggle: All Question Bank vs Previous Year Questions
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !uiState.previousYearOnly,
                    onClick = {
                        onUpdateFilters(
                            uiState.searchQuery,
                            uiState.selectedSubject,
                            uiState.selectedTopic,
                            uiState.selectedDifficulty,
                            false,
                            null
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(bilingual(language, "প্রশ্নব্যাংক", "Question Bank")) }
                )
                FilterChip(
                    selected = uiState.previousYearOnly,
                    onClick = {
                        onUpdateFilters(
                            uiState.searchQuery,
                            uiState.selectedSubject,
                            uiState.selectedTopic,
                            uiState.selectedDifficulty,
                            true,
                            uiState.selectedPyCategory
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.HistoryEdu, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(bilingual(language, "বিগত সালের প্রশ্ন", "Previous Year")) }
                )
            }

            // Previous Year Category Chips
            if (uiState.previousYearOnly) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedPyCategory == null,
                            onClick = {
                                onUpdateFilters(
                                    uiState.searchQuery,
                                    uiState.selectedSubject,
                                    uiState.selectedTopic,
                                    uiState.selectedDifficulty,
                                    true,
                                    null
                                )
                            },
                            label = { Text(bilingual(language, "সব বিগত পরীক্ষা", "All PYQ")) }
                        )
                    }
                    items(AppConstants.PREVIOUS_YEAR_CATEGORIES) { pyCat ->
                        FilterChip(
                            selected = uiState.selectedPyCategory == pyCat,
                            onClick = {
                                onUpdateFilters(
                                    uiState.searchQuery,
                                    uiState.selectedSubject,
                                    uiState.selectedTopic,
                                    uiState.selectedDifficulty,
                                    true,
                                    if (uiState.selectedPyCategory == pyCat) null else pyCat
                                )
                            },
                            label = { Text(pyCat) }
                        )
                    }
                }
            }

            // Subject Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.selectedSubject == null,
                        onClick = {
                            onUpdateFilters(
                                uiState.searchQuery,
                                null,
                                null,
                                uiState.selectedDifficulty,
                                uiState.previousYearOnly,
                                uiState.selectedPyCategory
                            )
                        },
                        label = { Text(bilingual(language, "সব বিষয়", "All Subjects")) }
                    )
                }
                items(allSubjects) { subj ->
                    FilterChip(
                        selected = uiState.selectedSubject == subj,
                        onClick = {
                            onUpdateFilters(
                                uiState.searchQuery,
                                if (uiState.selectedSubject == subj) null else subj,
                                null,
                                uiState.selectedDifficulty,
                                uiState.previousYearOnly,
                                uiState.selectedPyCategory
                            )
                        },
                        label = { Text(subj) }
                    )
                }
            }

            // Difficulty & Topic Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppConstants.DIFFICULTIES) { diff ->
                    FilterChip(
                        selected = uiState.selectedDifficulty == diff,
                        onClick = {
                            onUpdateFilters(
                                uiState.searchQuery,
                                uiState.selectedSubject,
                                uiState.selectedTopic,
                                if (uiState.selectedDifficulty == diff) null else diff,
                                uiState.previousYearOnly,
                                uiState.selectedPyCategory
                            )
                        },
                        label = { Text(diff) }
                    )
                }
                items(dynamicTopics) { topic ->
                    FilterChip(
                        selected = uiState.selectedTopic == topic,
                        onClick = {
                            onUpdateFilters(
                                uiState.searchQuery,
                                uiState.selectedSubject,
                                if (uiState.selectedTopic == topic) null else topic,
                                uiState.selectedDifficulty,
                                uiState.previousYearOnly,
                                uiState.selectedPyCategory
                            )
                        },
                        label = { Text(topic) }
                    )
                }
            }
        }

        when {
            uiState.isLoading -> LoadingStateBox()
            uiState.errorMessage != null && filteredItems.isEmpty() -> {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ErrorStateCard(uiState.errorMessage)
                    OutlinedButton(
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(bilingual(language, "পুনরায় চেষ্টা করুন", "Retry"))
                    }
                }
            }
            filteredItems.isEmpty() -> {
                Box(Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        titleBn = if (uiState.previousYearOnly) {
                            "এখনো কোনো বিগত সালের প্রশ্ন যুক্ত করা হয়নি।"
                        } else {
                            "এখনো কোনো প্রশ্ন যুক্ত করা হয়নি।"
                        },
                        titleEn = if (uiState.previousYearOnly) {
                            "No previous year questions added yet."
                        } else {
                            "No questions added to the Question Bank yet."
                        },
                        language = language,
                        icon = if (uiState.previousYearOnly) Icons.Rounded.HistoryEdu else Icons.Rounded.Quiz
                    )
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredItems, key = { it.id }) { q ->
                        val isBookmarked = bookmarkedIds.contains(q.id)
                        val selectedOpt = uiState.practiceAnswers[q.id]
                        QuestionPracticeCard(
                            question = q,
                            selectedOption = selectedOpt,
                            isBookmarked = isBookmarked,
                            language = language,
                            onSelectOption = { opt -> onSelectPracticeOption(q.id, opt) },
                            onToggleBookmark = { onToggleBookmark(q, isBookmarked) }
                        )
                    }

                    if (uiState.hasMore) {
                        item {
                            OutlinedButton(
                                onClick = onLoadMore,
                                enabled = !uiState.isLoadingMore,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (uiState.isLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(bilingual(language, "আরো প্রশ্ন লোড করুন", "Load More Questions"))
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
private fun QuestionPracticeCard(
    question: QuestionItem,
    selectedOption: String?,
    isBookmarked: Boolean,
    language: AppLanguage,
    onSelectOption: (String) -> Unit,
    onToggleBookmark: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    StatusPill(
                        text = question.subject,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = RoyalBlue
                    )
                    StatusPill(text = question.difficulty)
                    if (question.isPreviousYear) {
                        StatusPill(
                            text = bilingual(language, "বিগত প্রশ্ন", "PYQ"),
                            containerColor = EmeraldContainer,
                            contentColor = EmeraldSuccess
                        )
                    }
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark question",
                        tint = if (isBookmarked) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (question.isPreviousYear && (question.examName.isNotBlank() || question.organization.isNotBlank())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = listOfNotNull(
                            question.organization.takeIf { it.isNotBlank() },
                            question.examName.takeIf { it.isNotBlank() },
                            question.examYear.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSuccess
                    )
                }
            }

            Text(
                text = question.questionText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            val options = listOf(
                "A" to question.optionA,
                "B" to question.optionB,
                "C" to question.optionC,
                "D" to question.optionD
            )
            options.forEach { (key, text) ->
                val isAnswered = selectedOption != null
                val isCorrect = key.equals(question.correctOption, ignoreCase = true)
                val isPicked = selectedOption == key

                val bg = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrect -> EmeraldContainer
                    isPicked && !isCorrect -> CrimsonContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val border = when {
                    !isAnswered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    isCorrect -> EmeraldSuccess
                    isPicked && !isCorrect -> CrimsonError
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                }

                Card(
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = bg),
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectOption(key) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isAnswered && isCorrect) EmeraldSuccess else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isAnswered && isCorrect) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(text = text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (selectedOption != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = BrandGoldContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${bilingual(language, "সঠিক উত্তর", "Correct Answer")}: ${question.correctOption}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandGoldDarkText,
                            fontWeight = FontWeight.Bold
                        )
                        if (question.explanation.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        val sourceText = question.verifiedSource.ifBlank { question.source }
                        if (sourceText.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${bilingual(language, "সূত্র", "Source")}: $sourceText",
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
