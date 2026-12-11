const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");

admin.initializeApp();
const db = admin.firestore();

/**
 * Trusted server-side MCQ grading trigger.
 * Runs automatically when a student creates a document in examSubmissions/{submissionId}.
 * Reads protected examAnswerKeys (inaccessible to students), calculates marks & negative marks,
 * writes verified examResults/{submissionId}, and updates exam leaderboards/{examId}_{studentId}.
 */
exports.gradeExamSubmission = onDocumentCreated(
  "examSubmissions/{submissionId}",
  async (event) => {
    const snap = event.data;
    if (!snap) return;

    const submission = snap.data();
    const submissionId = event.params.submissionId;
    const { examId, studentId, studentName, answers = {}, timeTakenSeconds = 0 } = submission;

    if (!examId || !studentId) return;

    const examRef = db.collection("exams").doc(examId);
    const examSnap = await examRef.get();
    if (!examSnap.exists) return;

    const exam = examSnap.data();
    const marksPerQuestion = Number(exam.marksPerQuestion || 1);
    const negativeMarks = Number(exam.negativeMarks || 0);
    const resultsPublished = Boolean(exam.resultsPublished);

    // Fetch protected answer keys
    const keysSnap = await db
      .collection("examAnswerKeys")
      .where("examId", "==", examId)
      .get();

    let correctAnswers = 0;
    let wrongAnswers = 0;
    let unansweredQuestions = 0;
    const totalQuestions = keysSnap.size;

    keysSnap.forEach((doc) => {
      const keyData = doc.data();
      const qId = keyData.questionId || doc.id;
      const selected = answers[qId];
      if (!selected) {
        unansweredQuestions += 1;
      } else if (selected === keyData.correctOption) {
        correctAnswers += 1;
      } else {
        wrongAnswers += 1;
      }
    });

    const rawMarks = correctAnswers * marksPerQuestion - wrongAnswers * negativeMarks;
    const obtainedMarks = Math.round(rawMarks * 100) / 100;
    const totalMarks = Number(exam.totalMarks || totalQuestions * marksPerQuestion);
    const percentage =
      totalMarks > 0 ? Math.round((obtainedMarks / totalMarks) * 10000) / 100 : 0;

    const userSnap = await db.collection("users").doc(studentId).get();
    const photoURL = userSnap.exists ? (userSnap.data().photoURL || "") : "";

    const batch = db.batch();

    const resultRef = db.collection("examResults").doc(submissionId);
    batch.set(resultRef, {
      examId,
      examTitle: exam.title || submission.examTitle || "",
      studentId,
      studentName: studentName || "Student",
      submissionId,
      totalQuestions,
      correctAnswers,
      wrongAnswers,
      unansweredQuestions,
      obtainedMarks,
      totalMarks,
      percentage,
      timeTakenSeconds: Number(timeTakenSeconds),
      published: resultsPublished,
      submittedAt: submission.submittedAt || admin.firestore.FieldValue.serverTimestamp(),
      gradedAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    const leaderboardRef = db.collection("leaderboards").doc(`${examId}_${studentId}`);
    batch.set(leaderboardRef, {
      examId,
      examTitle: exam.title || submission.examTitle || "",
      studentId,
      studentName: studentName || "Student",
      photoURL,
      obtainedMarks,
      totalMarks,
      percentage,
      timeTakenSeconds: Number(timeTakenSeconds),
      rank: 1, // Recomputed below
      published: resultsPublished,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    batch.update(snap.ref, { gradingStatus: "graded" });

    await batch.commit();

    // Recompute ranks for this exam
    const lbSnap = await db
      .collection("leaderboards")
      .where("examId", "==", examId)
      .orderBy("obtainedMarks", "desc")
      .orderBy("timeTakenSeconds", "asc")
      .get();

    const rankBatch = db.batch();
    let rank = 1;
    lbSnap.forEach((doc) => {
      rankBatch.update(doc.ref, { rank });
      rank += 1;
    });
    await rankBatch.commit();
  }
);
