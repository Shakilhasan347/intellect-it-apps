package com.example.data

import android.content.Context
import com.example.model.AdminDashboardStats
import com.example.model.AdminRecord
import com.example.model.CategoryItem
import com.example.model.ExamAnswerKeyItem
import com.example.model.ExamItem
import com.example.model.ExamQuestionItem
import com.example.model.ExamResultItem
import com.example.model.ExamSubmissionItem
import com.example.model.FirestoreCollections
import com.example.model.NoticeItem
import com.example.model.QuestionItem
import com.example.model.StudyMaterialItem
import com.example.model.SubjectItem
import com.example.model.TopicItem
import com.example.model.UserProfile
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    constructor(context: Context) : this(FirestoreProvider.getInstance(context))

    private fun requireAdminUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Admin authentication required")

    fun observeAllUsers(): Flow<List<UserProfile>> =
        db.collection(FirestoreCollections.USERS)
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllAdmins(): Flow<List<AdminRecord>> =
        db.collection(FirestoreCollections.ADMINS)
            .snapshots()
            .map { snap ->
                snap.toObjects(AdminRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllCategories(): Flow<List<CategoryItem>> =
        db.collection(FirestoreCollections.CATEGORIES)
            .snapshots()
            .map { snap ->
                snap.toObjects(CategoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.orderIndex }
            }

    fun observeAllSubjects(): Flow<List<SubjectItem>> =
        db.collection(FirestoreCollections.SUBJECTS)
            .snapshots()
            .map { snap ->
                snap.toObjects(SubjectItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.orderIndex }
            }

    fun observeAllTopics(): Flow<List<TopicItem>> =
        db.collection(FirestoreCollections.TOPICS)
            .snapshots()
            .map { snap ->
                snap.toObjects(TopicItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.name }
            }

    fun observeAllQuestions(): Flow<List<QuestionItem>> =
        db.collection(FirestoreCollections.QUESTIONS)
            .snapshots()
            .map { snap ->
                snap.toObjects(QuestionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllExams(): Flow<List<ExamItem>> =
        db.collection(FirestoreCollections.EXAMS)
            .snapshots()
            .map { snap ->
                snap.toObjects(ExamItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllSubmissions(): Flow<List<ExamSubmissionItem>> =
        db.collection(FirestoreCollections.EXAM_SUBMISSIONS)
            .snapshots()
            .map { snap ->
                snap.toObjects(ExamSubmissionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.submittedAt ?: Timestamp(0, 0) }
            }

    fun observeAllResults(): Flow<List<ExamResultItem>> =
        db.collection(FirestoreCollections.EXAM_RESULTS)
            .snapshots()
            .map { snap ->
                snap.toObjects(ExamResultItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.gradedAt ?: Timestamp(0, 0) }
            }

    fun observeAllNotices(): Flow<List<NoticeItem>> =
        db.collection(FirestoreCollections.NOTICES)
            .snapshots()
            .map { snap ->
                snap.toObjects(NoticeItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.publishedAt ?: Timestamp(0, 0) }
            }

    fun observeAllStudyMaterials(): Flow<List<StudyMaterialItem>> =
        db.collection(FirestoreCollections.STUDY_MATERIALS)
            .snapshots()
            .map { snap ->
                snap.toObjects(StudyMaterialItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeDashboardStats(
        canManageStudents: Boolean,
        canManageExams: Boolean,
        canManageQuestions: Boolean,
        canManageResults: Boolean,
        canManageNotices: Boolean
    ): Flow<AdminDashboardStats> {
        val usersFlow = if (canManageStudents) observeAllUsers() else kotlinx.coroutines.flow.flowOf(emptyList())
        val examsFlow = if (canManageExams) observeAllExams() else kotlinx.coroutines.flow.flowOf(emptyList())
        val questionsFlow = if (canManageQuestions) observeAllQuestions() else kotlinx.coroutines.flow.flowOf(emptyList())
        val submissionsFlow = if (canManageResults || canManageExams) observeAllSubmissions() else kotlinx.coroutines.flow.flowOf(emptyList())
        val resultsFlow = if (canManageResults) observeAllResults() else kotlinx.coroutines.flow.flowOf(emptyList())
        val noticesFlow = if (canManageNotices) observeAllNotices() else kotlinx.coroutines.flow.flowOf(emptyList())

        return combine(usersFlow, examsFlow, questionsFlow, submissionsFlow, resultsFlow, noticesFlow) { values ->
            @Suppress("UNCHECKED_CAST")
            val users = values[0] as List<UserProfile>
            @Suppress("UNCHECKED_CAST")
            val exams = values[1] as List<ExamItem>
            @Suppress("UNCHECKED_CAST")
            val questions = values[2] as List<QuestionItem>
            @Suppress("UNCHECKED_CAST")
            val submissions = values[3] as List<ExamSubmissionItem>
            @Suppress("UNCHECKED_CAST")
            val results = values[4] as List<ExamResultItem>
            @Suppress("UNCHECKED_CAST")
            val notices = values[5] as List<NoticeItem>

            val students = users.filter { it.role == "student" }
            AdminDashboardStats(
                totalStudents = students.size,
                activeStudents = students.count { it.status == "active" },
                totalExams = exams.size,
                publishedExams = exams.count { it.published },
                totalQuestions = questions.size,
                totalSubmissions = submissions.size,
                publishedResults = results.count { it.published },
                totalNotices = notices.size
            )
        }
    }

    // --- STUDENTS ---
    suspend fun setUserStatus(uid: String, newStatus: String): Result<Unit> {
        val path = "${FirestoreCollections.USERS}/$uid"
        return try {
            requireAdminUid()
            db.collection(FirestoreCollections.USERS).document(uid).update(
                mapOf(
                    "status" to newStatus,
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

    // --- SUPER ADMIN: ADMINS & PERMISSIONS ---
    suspend fun assignAdmin(
        targetUid: String,
        permissions: List<String>,
        role: String = "admin"
    ): Result<Unit> {
        val adminUid = requireAdminUid()
        val userPath = "${FirestoreCollections.USERS}/$targetUid"
        return try {
            val cleanUid = targetUid.trim()
            require(cleanUid.isNotEmpty()) { "Target Firebase UID is required" }
            val userSnap = db.collection(FirestoreCollections.USERS).document(cleanUid).get().await()
            require(userSnap.exists()) { "User document users/$cleanUid not found. Ask user to sign in first." }
            val user = userSnap.toObject(UserProfile::class.java) ?: UserProfile(uid = cleanUid)

            val batch = db.batch()
            batch.set(
                db.collection(FirestoreCollections.ADMINS).document(cleanUid),
                mapOf(
                    "uid" to cleanUid,
                    "name" to user.name,
                    "email" to user.email,
                    "role" to role,
                    "permissions" to permissions,
                    "assignedBy" to adminUid,
                    "createdAt" to (user.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection(FirestoreCollections.USERS).document(cleanUid),
                mapOf(
                    "role" to role,
                    "permissions" to permissions,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun removeAdmin(targetUid: String): Result<Unit> {
        val path = "${FirestoreCollections.ADMINS}/$targetUid"
        return try {
            val adminUid = requireAdminUid()
            require(targetUid != adminUid) { "Super Admin cannot remove their own account" }
            val batch = db.batch()
            batch.delete(db.collection(FirestoreCollections.ADMINS).document(targetUid))
            batch.update(
                db.collection(FirestoreCollections.USERS).document(targetUid),
                mapOf(
                    "role" to "student",
                    "permissions" to emptyList<String>(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- CATEGORIES, SUBJECTS, TOPICS ---
    suspend fun saveCategory(item: CategoryItem): Result<Unit> {
        val uid = requireAdminUid()
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection(FirestoreCollections.CATEGORIES).document()
        else db.collection(FirestoreCollections.CATEGORIES).document(item.id)
        return try {
            val payload = mutableMapOf<String, Any>(
                "title" to item.title.trim(),
                "titleBn" to item.titleBn.trim(),
                "description" to item.description.trim(),
                "orderIndex" to item.orderIndex,
                "published" to item.published,
                "createdBy" to item.createdBy.ifBlank { uid },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(id: String): Result<Unit> =
        deleteDoc(FirestoreCollections.CATEGORIES, id)

    suspend fun saveSubject(item: SubjectItem): Result<Unit> {
        val uid = requireAdminUid()
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection(FirestoreCollections.SUBJECTS).document()
        else db.collection(FirestoreCollections.SUBJECTS).document(item.id)
        return try {
            val payload = mutableMapOf<String, Any>(
                "name" to item.name.trim(),
                "nameBn" to item.nameBn.trim(),
                "categoryId" to item.categoryId.trim(),
                "orderIndex" to item.orderIndex,
                "published" to item.published,
                "createdBy" to item.createdBy.ifBlank { uid },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveTopic(item: TopicItem): Result<Unit> {
        val uid = requireAdminUid()
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection(FirestoreCollections.TOPICS).document()
        else db.collection(FirestoreCollections.TOPICS).document(item.id)
        return try {
            val payload = mutableMapOf<String, Any>(
                "name" to item.name.trim(),
                "nameBn" to item.nameBn.trim(),
                "subjectId" to item.subjectId.trim(),
                "subjectName" to item.subjectName.trim(),
                "published" to item.published,
                "createdBy" to item.createdBy.ifBlank { uid },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // --- QUESTIONS & BULK IMPORT ---
    suspend fun saveQuestion(q: QuestionItem): Result<Unit> {
        val uid = requireAdminUid()
        val isNew = q.id.isBlank()
        val docRef = if (isNew) db.collection(FirestoreCollections.QUESTIONS).document()
        else db.collection(FirestoreCollections.QUESTIONS).document(q.id)
        return try {
            val payload = mutableMapOf<String, Any>(
                "questionText" to q.questionText.trim(),
                "optionA" to q.optionA.trim(),
                "optionB" to q.optionB.trim(),
                "optionC" to q.optionC.trim(),
                "optionD" to q.optionD.trim(),
                "correctOption" to q.correctOption.uppercase(),
                "explanation" to q.explanation.trim(),
                "subject" to q.subject.trim(),
                "topic" to q.topic.trim(),
                "difficulty" to q.difficulty,
                "source" to q.source.trim(),
                "isPreviousYear" to q.isPreviousYear,
                "previousYearCategory" to q.previousYearCategory.trim(),
                "examName" to q.examName.trim(),
                "organization" to q.organization.trim(),
                "examYear" to q.examYear.trim(),
                "verifiedSource" to q.verifiedSource.trim(),
                "published" to q.published,
                "createdBy" to q.createdBy.ifBlank { uid },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun importQuestionsBatch(questions: List<QuestionItem>): Result<Int> {
        val uid = requireAdminUid()
        return try {
            var count = 0
            questions.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { q ->
                    val ref = db.collection(FirestoreCollections.QUESTIONS).document()
                    batch.set(
                        ref,
                        mapOf(
                            "questionText" to q.questionText.trim(),
                            "optionA" to q.optionA.trim(),
                            "optionB" to q.optionB.trim(),
                            "optionC" to q.optionC.trim(),
                            "optionD" to q.optionD.trim(),
                            "correctOption" to q.correctOption.uppercase(),
                            "explanation" to q.explanation.trim(),
                            "subject" to q.subject.trim(),
                            "topic" to q.topic.trim(),
                            "difficulty" to q.difficulty,
                            "source" to q.source.trim(),
                            "isPreviousYear" to q.isPreviousYear,
                            "previousYearCategory" to q.previousYearCategory.trim(),
                            "examName" to q.examName.trim(),
                            "organization" to q.organization.trim(),
                            "examYear" to q.examYear.trim(),
                            "verifiedSource" to q.verifiedSource.trim(),
                            "published" to q.published,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    count++
                }
                batch.commit().await()
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, FirestoreCollections.QUESTIONS)
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(id: String): Result<Unit> =
        deleteDoc(FirestoreCollections.QUESTIONS, id)

    // --- EXAMS & SEPARATE ANSWER KEYS ---
    suspend fun saveExam(exam: ExamItem): Result<String> {
        val uid = requireAdminUid()
        val isNew = exam.id.isBlank()
        val docRef = if (isNew) db.collection(FirestoreCollections.EXAMS).document()
        else db.collection(FirestoreCollections.EXAMS).document(exam.id)
        return try {
            val payload = mutableMapOf<String, Any>(
                "title" to exam.title.trim(),
                "description" to exam.description.trim(),
                "examType" to exam.examType,
                "categoryId" to exam.categoryId,
                "categoryName" to exam.categoryName,
                "subject" to exam.subject,
                "topic" to exam.topic.trim(),
                "totalQuestions" to exam.totalQuestions,
                "totalMarks" to exam.totalMarks,
                "marksPerQuestion" to exam.marksPerQuestion,
                "negativeMarks" to exam.negativeMarks,
                "durationMinutes" to exam.durationMinutes,
                "startDateMillis" to exam.startDateMillis,
                "endDateMillis" to exam.endDateMillis,
                "status" to exam.status,
                "published" to exam.published,
                "resultsPublished" to exam.resultsPublished,
                "allowMultipleAttempts" to exam.allowMultipleAttempts,
                "createdBy" to exam.createdBy.ifBlank { uid },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Attaches a question to an exam by splitting public question prompt (`examQuestions`)
     * from protected answer key & explanation (`examAnswerKeys`) so students NEVER read keys!
     */
    suspend fun addQuestionToExam(
        exam: ExamItem,
        question: QuestionItem,
        orderIndex: Int
    ): Result<Unit> {
        val uid = requireAdminUid()
        val questionDocId = "${exam.id}_q_${System.currentTimeMillis()}_$orderIndex"
        return try {
            val batch = db.batch()
            val eqRef = db.collection(FirestoreCollections.EXAM_QUESTIONS).document(questionDocId)
            batch.set(
                eqRef,
                mapOf(
                    "examId" to exam.id,
                    "orderIndex" to orderIndex,
                    "questionText" to question.questionText.trim(),
                    "optionA" to question.optionA.trim(),
                    "optionB" to question.optionB.trim(),
                    "optionC" to question.optionC.trim(),
                    "optionD" to question.optionD.trim(),
                    "subject" to question.subject.trim(),
                    "topic" to question.topic.trim(),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val keyRef = db.collection(FirestoreCollections.EXAM_ANSWER_KEYS).document(questionDocId)
            batch.set(
                keyRef,
                mapOf(
                    "examId" to exam.id,
                    "questionId" to questionDocId,
                    "correctOption" to question.correctOption.uppercase(),
                    "explanation" to question.explanation.trim(),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val newCount = exam.totalQuestions + 1
            batch.update(
                db.collection(FirestoreCollections.EXAMS).document(exam.id),
                mapOf(
                    "totalQuestions" to newCount,
                    "totalMarks" to newCount * exam.marksPerQuestion,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, FirestoreCollections.EXAM_QUESTIONS)
            Result.failure(e)
        }
    }

    suspend fun fetchExamQuestionsAdmin(examId: String): Result<List<ExamQuestionItem>> {
        return try {
            requireAdminUid()
            val snap = db.collection(FirestoreCollections.EXAM_QUESTIONS)
                .whereEqualTo("examId", examId)
                .get()
                .await()
            Result.success(
                snap.toObjects(ExamQuestionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.orderIndex }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, FirestoreCollections.EXAM_QUESTIONS)
            Result.failure(e)
        }
    }

    suspend fun deleteExam(examId: String): Result<Unit> =
        deleteDoc(FirestoreCollections.EXAMS, examId)

    /**
     * Authorized Admin grading action: reads protected `examAnswerKeys`, grades a pending
     * `examSubmissions` record, writes `examResults`, updates `leaderboards` + ranks.
     */
    suspend fun gradeAndPublishSubmission(submission: ExamSubmissionItem, publishResult: Boolean): Result<Unit> {
        val path = "${FirestoreCollections.EXAM_RESULTS}/${submission.id}"
        return try {
            requireAdminUid()
            val examSnap = db.collection(FirestoreCollections.EXAMS).document(submission.examId).get().await()
            val exam = examSnap.toObject(ExamItem::class.java)
                ?: throw IllegalStateException("Exam ${submission.examId} not found")

            val keysSnap = db.collection(FirestoreCollections.EXAM_ANSWER_KEYS)
                .whereEqualTo("examId", submission.examId)
                .get()
                .await()
            val keys = keysSnap.toObjects(ExamAnswerKeyItem::class.java)

            var correct = 0
            var wrong = 0
            var unanswered = 0
            keys.forEach { key ->
                val qId = key.questionId.ifBlank { key.id }
                val selected = submission.answers[qId]
                when {
                    selected.isNullOrBlank() -> unanswered++
                    selected.equals(key.correctOption, ignoreCase = true) -> correct++
                    else -> wrong++
                }
            }

            val rawMarks = (correct * exam.marksPerQuestion) - (wrong * exam.negativeMarks)
            val obtainedMarks = (rawMarks * 100.0).roundToInt() / 100.0
            val totalMarks = if (exam.totalMarks > 0) exam.totalMarks else keys.size * exam.marksPerQuestion
            val percentage = if (totalMarks > 0) ((obtainedMarks / totalMarks) * 10000.0).roundToInt() / 100.0 else 0.0

            val studentSnap = db.collection(FirestoreCollections.USERS).document(submission.studentId).get().await()
            val photoURL = studentSnap.getString("photoURL") ?: ""

            val batch = db.batch()
            batch.set(
                db.collection(FirestoreCollections.EXAM_RESULTS).document(submission.id),
                mapOf(
                    "examId" to submission.examId,
                    "examTitle" to exam.title,
                    "studentId" to submission.studentId,
                    "studentName" to submission.studentName,
                    "submissionId" to submission.id,
                    "totalQuestions" to keys.size,
                    "correctAnswers" to correct,
                    "wrongAnswers" to wrong,
                    "unansweredQuestions" to unanswered,
                    "obtainedMarks" to obtainedMarks,
                    "totalMarks" to totalMarks,
                    "percentage" to percentage,
                    "timeTakenSeconds" to submission.timeTakenSeconds,
                    "published" to publishResult,
                    "submittedAt" to (submission.submittedAt ?: FieldValue.serverTimestamp()),
                    "gradedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection(FirestoreCollections.LEADERBOARDS).document("${submission.examId}_${submission.studentId}"),
                mapOf(
                    "examId" to submission.examId,
                    "examTitle" to exam.title,
                    "studentId" to submission.studentId,
                    "studentName" to submission.studentName,
                    "photoURL" to photoURL,
                    "obtainedMarks" to obtainedMarks,
                    "totalMarks" to totalMarks,
                    "percentage" to percentage,
                    "timeTakenSeconds" to submission.timeTakenSeconds,
                    "rank" to 1,
                    "published" to publishResult,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection(FirestoreCollections.EXAM_SUBMISSIONS).document(submission.id),
                "gradingStatus",
                "graded"
            )
            batch.commit().await()

            recomputeExamRanks(submission.examId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleResultPublished(result: ExamResultItem, published: Boolean): Result<Unit> {
        val path = "${FirestoreCollections.EXAM_RESULTS}/${result.id}"
        return try {
            requireAdminUid()
            val batch = db.batch()
            batch.update(db.collection(FirestoreCollections.EXAM_RESULTS).document(result.id), "published", published)
            val lbRef = db.collection(FirestoreCollections.LEADERBOARDS).document("${result.examId}_${result.studentId}")
            val lbSnap = lbRef.get().await()
            if (lbSnap.exists()) {
                batch.update(lbRef, mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun recomputeExamRanks(examId: String) {
        val snap = db.collection(FirestoreCollections.LEADERBOARDS)
            .whereEqualTo("examId", examId)
            .get()
            .await()
        val sorted = snap.documents.sortedWith(
            compareByDescending<DocumentSnapshot> { it.getDouble("obtainedMarks") ?: 0.0 }
                .thenBy { it.getLong("timeTakenSeconds") ?: Long.MAX_VALUE }
        )
        val batch = db.batch()
        sorted.forEachIndexed { index, doc ->
            batch.update(doc.reference, mapOf("rank" to (index + 1), "updatedAt" to FieldValue.serverTimestamp()))
        }
        batch.commit().await()
    }

    // --- NOTICES & BROADCAST NOTIFICATIONS ---
    suspend fun saveNotice(notice: NoticeItem, broadcastNotification: Boolean): Result<Unit> {
        val uid = requireAdminUid()
        val isNew = notice.id.isBlank()
        val docRef = if (isNew) db.collection(FirestoreCollections.NOTICES).document()
        else db.collection(FirestoreCollections.NOTICES).document(notice.id)
        return try {
            val payload = mutableMapOf<String, Any>(
                "title" to notice.title.trim(),
                "description" to notice.description.trim(),
                "category" to notice.category,
                "published" to notice.published,
                "expiryDateMillis" to notice.expiryDateMillis,
                "createdBy" to notice.createdBy.ifBlank { uid },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["publishedAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            if (broadcastNotification && notice.published) {
                db.collection(FirestoreCollections.NOTIFICATIONS).document().set(
                    mapOf(
                        "targetUid" to "all",
                        "title" to notice.title.trim(),
                        "message" to notice.description.trim().take(900),
                        "category" to notice.category,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(id: String): Result<Unit> =
        deleteDoc(FirestoreCollections.NOTICES, id)

    // --- STUDY MATERIALS ---
    suspend fun saveStudyMaterial(material: StudyMaterialItem): Result<Unit> {
        val uid = requireAdminUid()
        val isNew = material.id.isBlank()
        val docRef = if (isNew) db.collection(FirestoreCollections.STUDY_MATERIALS).document()
        else db.collection(FirestoreCollections.STUDY_MATERIALS).document(material.id)
        return try {
            val safeUrl = AuthRepository.validateHttpsUrl(material.documentUrl)
            require(material.documentUrl.isBlank() || safeUrl.isNotEmpty()) {
                "Document link must start with https://"
            }
            val payload = mutableMapOf<String, Any>(
                "title" to material.title.trim(),
                "description" to material.description.trim(),
                "contentType" to material.contentType,
                "subject" to material.subject.trim(),
                "topic" to material.topic.trim(),
                "textContent" to material.textContent.trim(),
                "documentUrl" to safeUrl,
                "published" to material.published,
                "createdBy" to material.createdBy.ifBlank { uid },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyMaterial(id: String): Result<Unit> =
        deleteDoc(FirestoreCollections.STUDY_MATERIALS, id)

    private suspend fun deleteDoc(collection: String, id: String): Result<Unit> {
        val path = "$collection/$id"
        return try {
            requireAdminUid()
            db.collection(collection).document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
