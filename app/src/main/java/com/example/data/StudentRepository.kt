package com.example.data

import android.content.Context
import com.example.model.BookmarkItem
import com.example.model.CategoryItem
import com.example.model.ExamItem
import com.example.model.ExamQuestionItem
import com.example.model.ExamResultItem
import com.example.model.ExamSubmissionItem
import com.example.model.FirestoreCollections
import com.example.model.LeaderboardEntry
import com.example.model.NoticeItem
import com.example.model.NotificationItem
import com.example.model.OrganizationInfo
import com.example.model.QuestionItem
import com.example.model.StudyMaterialItem
import com.example.model.SubjectItem
import com.example.model.TopicItem
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class PagedQuestionsResult(
    val items: List<QuestionItem>,
    val lastVisible: DocumentSnapshot?,
    val hasMore: Boolean
)

class StudentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    constructor(context: Context) : this(FirestoreProvider.getInstance(context))

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Authentication required")

    fun observeOrganization(): Flow<OrganizationInfo?> =
        db.collection(FirestoreCollections.ORGANIZATIONS)
            .document("intellect_it")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(OrganizationInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observePublishedCategories(): Flow<List<CategoryItem>> =
        db.collection(FirestoreCollections.CATEGORIES)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(CategoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.orderIndex }
            }

    fun observePublishedSubjects(): Flow<List<SubjectItem>> =
        db.collection(FirestoreCollections.SUBJECTS)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(SubjectItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.orderIndex }
            }

    fun observePublishedTopics(): Flow<List<TopicItem>> =
        db.collection(FirestoreCollections.TOPICS)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(TopicItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.name }
            }

    fun observePublishedExams(): Flow<List<ExamItem>> =
        db.collection(FirestoreCollections.EXAMS)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(ExamItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observePublishedNotices(): Flow<List<NoticeItem>> =
        db.collection(FirestoreCollections.NOTICES)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(NoticeItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.publishedAt ?: Timestamp(0, 0) }
            }

    fun observePublishedStudyMaterials(): Flow<List<StudyMaterialItem>> =
        db.collection(FirestoreCollections.STUDY_MATERIALS)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(StudyMaterialItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeStudentResults(uid: String): Flow<List<ExamResultItem>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection(FirestoreCollections.EXAM_RESULTS)
            .whereEqualTo("studentId", uid)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(ExamResultItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.gradedAt ?: Timestamp(0, 0) }
            }
    }

    fun observeStudentSubmissions(uid: String): Flow<List<ExamSubmissionItem>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection(FirestoreCollections.EXAM_SUBMISSIONS)
            .whereEqualTo("studentId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ExamSubmissionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.submittedAt ?: Timestamp(0, 0) }
            }
    }

    fun observePublishedLeaderboard(): Flow<List<LeaderboardEntry>> =
        db.collection(FirestoreCollections.LEADERBOARDS)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<LeaderboardEntry> { it.rank }.thenByDescending { it.obtainedMarks })
            }

    fun observeBookmarks(uid: String): Flow<List<BookmarkItem>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection(FirestoreCollections.BOOKMARKS)
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(BookmarkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
    }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> {
        if (uid.isBlank()) return flowOf(emptyList())
        val personal = db.collection(FirestoreCollections.NOTIFICATIONS)
            .whereEqualTo("targetUid", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        val broadcast = db.collection(FirestoreCollections.NOTIFICATIONS)
            .whereEqualTo("targetUid", "all")
            .snapshots()
            .map { snap ->
                snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        return combine(personal, broadcast) { p, b ->
            (p + b).distinctBy { it.id }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
    }

    suspend fun fetchQuestionBankPage(
        subjectFilter: String? = null,
        previousYearOnly: Boolean = false,
        lastVisible: DocumentSnapshot? = null,
        pageSize: Long = 25L
    ): Result<PagedQuestionsResult> {
        val path = FirestoreCollections.QUESTIONS
        return try {
            var query: Query = db.collection(path).whereEqualTo("published", true)
            if (!subjectFilter.isNullOrBlank()) {
                query = query.whereEqualTo("subject", subjectFilter)
            }
            if (previousYearOnly) {
                query = query.whereEqualTo("isPreviousYear", true)
            }
            query = query.limit(pageSize)
            if (lastVisible != null) {
                query = query.startAfter(lastVisible)
            }
            val snap = query.get().await()
            val items = snap.toObjects(QuestionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(
                PagedQuestionsResult(
                    items = items,
                    lastVisible = snap.documents.lastOrNull(),
                    hasMore = snap.size() >= pageSize
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchExamQuestions(examId: String): Result<List<ExamQuestionItem>> {
        val path = FirestoreCollections.EXAM_QUESTIONS
        return try {
            requireUserId()
            val snap = db.collection(path)
                .whereEqualTo("examId", examId)
                .whereEqualTo("published", true)
                .get()
                .await()
            val items = snap.toObjects(ExamQuestionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.orderIndex }
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun submitExamAnswers(
        exam: ExamItem,
        studentName: String,
        answers: Map<String, String>,
        timeTakenSeconds: Long
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val submissionId = if (exam.allowMultipleAttempts) {
            "${exam.id}_${uid}_${System.currentTimeMillis()}"
        } else {
            "${exam.id}_$uid"
        }
        val docPath = "${FirestoreCollections.EXAM_SUBMISSIONS}/$submissionId"
        return try {
            val docRef = db.collection(FirestoreCollections.EXAM_SUBMISSIONS).document(submissionId)
            if (!exam.allowMultipleAttempts) {
                val existing = docRef.get().await()
                if (existing.exists()) {
                    return Result.failure(IllegalStateException("আপনি এই পরীক্ষায় ইতিমধ্যে অংশগ্রহণ করেছেন।"))
                }
            }
            val payload = mapOf(
                "examId" to exam.id,
                "examTitle" to exam.title,
                "studentId" to uid,
                "studentName" to studentName.ifBlank { "Student" },
                "answers" to answers,
                "timeTakenSeconds" to timeTakenSeconds.coerceAtLeast(0L),
                "gradingStatus" to "pending",
                "submittedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(submissionId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(question: QuestionItem, currentlyBookmarked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = "${uid}_${question.id}"
        val path = "${FirestoreCollections.BOOKMARKS}/$docId"
        return try {
            val ref = db.collection(FirestoreCollections.BOOKMARKS).document(docId)
            if (currentlyBookmarked) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "questionId" to question.id,
                        "questionText" to question.questionText.take(1900),
                        "subject" to question.subject,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "${FirestoreCollections.NOTIFICATIONS}/$notificationId"
        return try {
            requireUserId()
            db.collection(FirestoreCollections.NOTIFICATIONS)
                .document(notificationId)
                .update("read", true)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStudentProfile(
        name: String,
        phone: String,
        institution: String,
        qualification: String,
        photoUrl: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "${FirestoreCollections.USERS}/$uid"
        return try {
            val cleanName = name.trim()
            require(cleanName.isNotEmpty() && cleanName.length <= 120) { "Valid full name is required" }
            val safePhoto = AuthRepository.validateHttpsUrl(photoUrl)
            require(photoUrl.isBlank() || safePhoto.isNotEmpty()) {
                "Profile photo URL must start with https://"
            }
            db.collection(FirestoreCollections.USERS).document(uid).update(
                mapOf(
                    "name" to cleanName,
                    "phone" to phone.trim().take(30),
                    "institution" to institution.trim().take(180),
                    "qualification" to qualification.trim().take(180),
                    "photoURL" to safePhoto,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
