const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_UID = "student_101";
const OTHER_STUDENT_UID = "student_202";
const ADMIN_UID = "admin_303";
const SUPER_ADMIN_UID = "super_admin_999";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users can browse published exams but cannot read answerKeys, users, or write", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(db.collection("exams").where("published", "==", true).get());
  await assertFails(db.collection("exams").get());
  await assertFails(db.collection("examAnswerKeys").get());
  await assertFails(db.collection("users").doc(STUDENT_UID).get());
  await assertFails(
    db.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      name: "Test",
      role: "student",
      permissions: [],
      status: "active",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Student registration enforces role=student and prevents self-escalation", async () => {
  const db = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    db.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      name: "Sneaky User",
      role: "super_admin",
      permissions: ["manage_exams"],
      status: "active",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      name: "Rahim Uddin",
      email: "rahim@example.com",
      phone: "+8801700000000",
      photoURL: "",
      institution: "DUET",
      qualification: "B.Sc in CSE",
      role: "student",
      permissions: [],
      status: "active",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot escalate own role on update
  await assertFails(
    db.collection("users").doc(STUDENT_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Can update own profile fields
  await assertSucceeds(
    db.collection("users").doc(STUDENT_UID).update({
      institution: "BUET",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Students cannot read examAnswerKeys or forge examResults", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 5000);
    await db.collection("exams").doc("exam_1").set({
      title: "Bank IT Model Test",
      examType: "Bank IT Exam",
      subject: "Computer Networks",
      totalQuestions: 1,
      totalMarks: 1,
      marksPerQuestion: 1,
      negativeMarks: 0.25,
      durationMinutes: 10,
      status: "live",
      published: true,
      resultsPublished: false,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("examQuestions").doc("exam_1_q1").set({
      examId: "exam_1",
      orderIndex: 0,
      questionText: "Which protocol operates at Transport Layer?",
      optionA: "IP",
      optionB: "TCP",
      optionC: "ARP",
      optionD: "ICMP",
      subject: "Computer Networks",
      published: true,
      createdAt: now,
    });
    await db.collection("examAnswerKeys").doc("exam_1_q1").set({
      examId: "exam_1",
      questionId: "exam_1_q1",
      correctOption: "B",
      explanation: "TCP operates at Layer 4.",
      createdBy: ADMIN_UID,
      createdAt: now,
    });
  });

  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  await assertSucceeds(
    studentDb.collection("examQuestions").where("examId", "==", "exam_1").where("published", "==", true).get()
  );
  await assertFails(studentDb.collection("examAnswerKeys").doc("exam_1_q1").get());
  await assertFails(studentDb.collection("examAnswerKeys").where("examId", "==", "exam_1").get());

  // Student submits pending answer sheet
  await assertSucceeds(
    studentDb.collection("examSubmissions").doc("exam_1_" + STUDENT_UID).set({
      examId: "exam_1",
      examTitle: "Bank IT Model Test",
      studentId: STUDENT_UID,
      studentName: "Rahim Uddin",
      answers: { exam_1_q1: "B" },
      timeTakenSeconds: 42,
      gradingStatus: "pending",
      submittedAt: new Date(Date.now() - 500),
    })
  );

  // Student cannot forge examResults
  await assertFails(
    studentDb.collection("examResults").doc("exam_1_" + STUDENT_UID).set({
      examId: "exam_1",
      examTitle: "Bank IT Model Test",
      studentId: STUDENT_UID,
      studentName: "Rahim Uddin",
      submissionId: "exam_1_" + STUDENT_UID,
      totalQuestions: 1,
      correctAnswers: 1,
      wrongAnswers: 0,
      unansweredQuestions: 0,
      obtainedMarks: 1,
      totalMarks: 1,
      percentage: 100,
      timeTakenSeconds: 42,
      published: true,
      gradedAt: new Date(Date.now() - 500),
    })
  );
});

test("Super Admin can add Admins and Admin permissions are enforced", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 5000);
    await db.collection("admins").doc(SUPER_ADMIN_UID).set({
      uid: SUPER_ADMIN_UID,
      name: "Md. Shakil Hasan",
      role: "super_admin",
      permissions: [],
      assignedBy: SUPER_ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("admins").doc(ADMIN_UID).set({
      uid: ADMIN_UID,
      name: "Exam Moderator",
      role: "admin",
      permissions: ["manage_notices"],
      assignedBy: SUPER_ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
  });

  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const superDb = testEnv.authenticatedContext(SUPER_ADMIN_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Admin with manage_notices can create notice, but cannot create exam without manage_exams
  await assertSucceeds(
    adminDb.collection("notices").doc("notice_1").set({
      title: "Exam Date",
      description: "Exam starts tomorrow.",
      category: "Exam Notice",
      published: true,
      createdBy: ADMIN_UID,
      publishedAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    adminDb.collection("exams").doc("exam_2").set({
      title: "Unauthorized Exam",
      examType: "IT MCQ Exam",
      subject: "ICT",
      totalQuestions: 10,
      totalMarks: 10,
      marksPerQuestion: 1,
      negativeMarks: 0,
      durationMinutes: 10,
      status: "draft",
      published: false,
      resultsPublished: false,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Super Admin can grant permissions
  await assertSucceeds(
    superDb.collection("admins").doc(ADMIN_UID).update({
      permissions: ["manage_notices", "manage_exams"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
