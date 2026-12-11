package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage { BN, EN }

enum class UserRole(val key: String) {
    STUDENT("student"),
    ADMIN("admin"),
    SUPER_ADMIN("super_admin");

    companion object {
        fun fromKey(raw: String?): UserRole =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: STUDENT
    }
}

enum class AccountStatus(val key: String) {
    ACTIVE("active"),
    DEACTIVATED("deactivated");

    companion object {
        fun fromKey(raw: String?): AccountStatus =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

enum class AdminPermission(val key: String, val labelEn: String, val labelBn: String) {
    MANAGE_STUDENTS("manage_students", "Manage Students", "শিক্ষার্থী পরিচালনা"),
    MANAGE_CATEGORIES("manage_categories", "Manage Categories", "ক্যাটাগরি পরিচালনা"),
    MANAGE_EXAMS("manage_exams", "Manage Exams", "পরীক্ষা পরিচালনা"),
    MANAGE_QUESTIONS("manage_questions", "Manage Questions", "প্রশ্নব্যাংক পরিচালনা"),
    MANAGE_RESULTS("manage_results", "Manage Results", "ফলাফল ও গ্রেডিং"),
    MANAGE_NOTICES("manage_notices", "Manage Notices", "নোটিশ পরিচালনা"),
    MANAGE_MATERIALS("manage_materials", "Manage Study Materials", "স্টাডি ম্যাটেরিয়াল"),
    VIEW_REPORTS("view_reports", "View Reports", "রিপোর্ট দেখুন")
}

object AppConstants {
    const val ORG_NAME = "INTELLECT IT"
    const val FOUNDER_NAME = "Md. Shakil Hasan"
    const val TAGLINE_BN = "নিজে শিখব, অন্যকে শেখাব, জ্ঞানের আলো ছড়িয়ে দেব।"
    const val TAGLINE_EN = "Learn • Prepare • Achieve"
    const val MOBILE_NUMBER = "01867081891"
    const val WHATSAPP_NUMBER = "01733760837"
    const val WEBSITE_URL = "https://intellectitbd.netlify.app/"

    val DEFAULT_PREPARATION_CATEGORIES = listOf(
        "IT Job Preparation",
        "Bank IT Job Preparation",
        "Government IT Job Preparation",
        "Combined Bank Preparation",
        "General Job Preparation",
        "ICT Preparation",
        "Computer Science & Engineering",
        "Previous Year Question Practice"
    )

    val OFFICIAL_SUBJECTS = listOf(
        "Bangla",
        "English",
        "Mathematics",
        "General Knowledge",
        "Computer Fundamentals",
        "Computer Networks",
        "Database Management Systems",
        "Operating Systems",
        "Data Structures and Algorithms",
        "Programming",
        "Software Engineering",
        "Web Engineering",
        "Cyber Security",
        "ICT",
        "Digital Electronics",
        "Basic Electrical Engineering"
    )

    val EXAM_TYPES = listOf(
        "IT MCQ Exam",
        "General MCQ Exam",
        "Combined Exam",
        "Subject-wise Exam",
        "Topic-wise Exam",
        "Previous Year Exam",
        "Practice Test",
        "Model Test"
    )

    val DIFFICULTIES = listOf("Easy", "Medium", "Hard")

    val PREVIOUS_YEAR_CATEGORIES = listOf(
        "Bangladesh Bank IT",
        "Combined Bank IT",
        "Government IT Jobs",
        "BCC",
        "BTCL",
        "Other IT Recruitment Exams"
    )

    val NOTICE_CATEGORIES = listOf(
        "Exam Notice",
        "New Exam Announcement",
        "Result Announcement",
        "Study Update",
        "Important Notice",
        "General Announcement"
    )

    val MATERIAL_TYPES = listOf(
        "Text Notes",
        "PDF Links",
        "Topic-wise Notes",
        "Short Revision Notes",
        "Important Formulas",
        "Exam Preparation Guides"
    )
}

object FirestoreCollections {
    const val ORGANIZATIONS = "organizations"
    const val USERS = "users"
    const val ADMINS = "admins"
    const val CATEGORIES = "categories"
    const val SUBJECTS = "subjects"
    const val TOPICS = "topics"
    const val QUESTIONS = "questions"
    const val EXAMS = "exams"
    const val EXAM_QUESTIONS = "examQuestions"
    const val EXAM_ANSWER_KEYS = "examAnswerKeys"
    const val EXAM_SUBMISSIONS = "examSubmissions"
    const val EXAM_RESULTS = "examResults"
    const val LEADERBOARDS = "leaderboards"
    const val NOTICES = "notices"
    const val STUDY_MATERIALS = "studyMaterials"
    const val BOOKMARKS = "bookmarks"
    const val NOTIFICATIONS = "notifications"
}

@Keep
@IgnoreExtraProperties
data class OrganizationInfo(
    @DocumentId val id: String = "",
    val name: String = AppConstants.ORG_NAME,
    val founder: String = AppConstants.FOUNDER_NAME,
    val tagline: String = AppConstants.TAGLINE_BN,
    val mobile: String = AppConstants.MOBILE_NUMBER,
    val whatsapp: String = AppConstants.WHATSAPP_NUMBER,
    val website: String = AppConstants.WEBSITE_URL,
    val logoUrl: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoURL: String = "",
    val institution: String = "",
    val qualification: String = "",
    val role: String = "student",
    val permissions: List<String> = emptyList(),
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val userRole: UserRole get() = UserRole.fromKey(role)
    val accountStatus: AccountStatus get() = AccountStatus.fromKey(status)
    fun hasPermission(perm: AdminPermission): Boolean =
        userRole == UserRole.SUPER_ADMIN || (userRole == UserRole.ADMIN && permissions.contains(perm.key))
}

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "admin",
    val permissions: List<String> = emptyList(),
    val assignedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleBn: String = "",
    val description: String = "",
    val orderIndex: Int = 0,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubjectItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameBn: String = "",
    val categoryId: String = "",
    val orderIndex: Int = 0,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopicItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameBn: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionItem(
    @DocumentId val id: String = "",
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctOption: String = "A",
    val explanation: String = "",
    val subject: String = "",
    val topic: String = "",
    val difficulty: String = "Medium",
    val source: String = "",
    @get:PropertyName("isPreviousYear")
    @PropertyName("isPreviousYear")
    val isPreviousYear: Boolean = false,
    val previousYearCategory: String = "",
    val examName: String = "",
    val organization: String = "",
    val examYear: String = "",
    val verifiedSource: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val examType: String = "IT MCQ Exam",
    val categoryId: String = "",
    val categoryName: String = "",
    val subject: String = "",
    val topic: String = "",
    val totalQuestions: Int = 0,
    val totalMarks: Double = 0.0,
    val marksPerQuestion: Double = 1.0,
    val negativeMarks: Double = 0.25,
    val durationMinutes: Int = 20,
    val startDateMillis: Long = 0L,
    val endDateMillis: Long = 0L,
    val status: String = "live",
    val published: Boolean = false,
    val resultsPublished: Boolean = false,
    val allowMultipleAttempts: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamQuestionItem(
    @DocumentId val id: String = "",
    val examId: String = "",
    val orderIndex: Int = 0,
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val subject: String = "",
    val topic: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAnswerKeyItem(
    @DocumentId val id: String = "",
    val examId: String = "",
    val questionId: String = "",
    val correctOption: String = "A",
    val explanation: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamSubmissionItem(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val answers: Map<String, String> = emptyMap(),
    val timeTakenSeconds: Long = 0L,
    val gradingStatus: String = "pending",
    @ServerTimestamp val submittedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamResultItem(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val submissionId: String = "",
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val wrongAnswers: Int = 0,
    val unansweredQuestions: Int = 0,
    val obtainedMarks: Double = 0.0,
    val totalMarks: Double = 0.0,
    val percentage: Double = 0.0,
    val timeTakenSeconds: Long = 0L,
    val published: Boolean = false,
    @ServerTimestamp val submittedAt: Timestamp? = null,
    @ServerTimestamp val gradedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val photoURL: String = "",
    val obtainedMarks: Double = 0.0,
    val totalMarks: Double = 0.0,
    val percentage: Double = 0.0,
    val timeTakenSeconds: Long = 0L,
    val rank: Int = 1,
    val published: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoticeItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "General Announcement",
    val published: Boolean = true,
    val expiryDateMillis: Long = 0L,
    val createdBy: String = "",
    @ServerTimestamp val publishedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterialItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val contentType: String = "Text Notes",
    val subject: String = "",
    val topic: String = "",
    val textContent: String = "",
    val documentUrl: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionId: String = "",
    val questionText: String = "",
    val subject: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val targetUid: String = "all",
    val title: String = "",
    val message: String = "",
    val category: String = "General",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AdminDashboardStats(
    val totalStudents: Int = 0,
    val activeStudents: Int = 0,
    val totalExams: Int = 0,
    val publishedExams: Int = 0,
    val totalQuestions: Int = 0,
    val totalSubmissions: Int = 0,
    val publishedResults: Int = 0,
    val totalNotices: Int = 0
)
