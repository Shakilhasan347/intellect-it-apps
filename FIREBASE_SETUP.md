# INTELLECT IT — Firebase Console & Build Setup Guide

## 1. Firebase Authentication Setup (Console: `intellect-it-app`)
In Firebase Console -> **Authentication -> Sign-in method**, enable:
1. **Email/Password**
2. **Google**
   - In **Project Settings -> Your Apps -> Android App (`com.intellectit.app`)**, add your debug and release **SHA-1** and **SHA-256** fingerprints.
   - Re-download `google-services.json` (so `oauth_client` is populated and `default_web_client_id` is generated) and replace `app/google-services.json`.
3. **Phone**
   - Ensure Play Integrity / SafetyNet / SHA-256 fingerprints are registered in Firebase Console for OTP delivery.

## 2. Cloud Firestore & Security Rules
1. Ensure Cloud Firestore `(default)` database is created in Firebase Console.
2. Deploy the hardened rules from the project root:
   ```bash
   firebase deploy --only firestore:rules
   ```

## 3. Bootstrapping the Super Admin (Manual — No Hardcoded UIDs/Passwords)
1. Create the Super Admin account in **Firebase Authentication** (Email/Password, Google, or Phone) and copy its **User UID**.
2. In **Firestore Database**, create/update two documents using that exact UID:
   - Collection `users/{SUPER_ADMIN_UID}`:
     - `uid`: `<SUPER_ADMIN_UID>`
     - `name`: `"Md. Shakil Hasan"`
     - `email`: `"<your-email>"`
     - `phone`: `"01867081891"`
     - `photoURL`: `""`
     - `institution`: `"INTELLECT IT"`
     - `qualification`: `"Founder & Super Admin"`
     - `role`: `"super_admin"`
     - `permissions`: `["manage_students", "manage_categories", "manage_exams", "manage_questions", "manage_results", "manage_notices", "manage_materials", "view_reports"]`
     - `status`: `"active"`
     - `createdAt`: `<Server Timestamp>`
     - `updatedAt`: `<Server Timestamp>`
   - Collection `admins/{SUPER_ADMIN_UID}`:
     - `uid`: `<SUPER_ADMIN_UID>`
     - `name`: `"Md. Shakil Hasan"`
     - `email`: `"<your-email>"`
     - `role`: `"super_admin"`
     - `permissions`: `["manage_students", "manage_categories", "manage_exams", "manage_questions", "manage_results", "manage_notices", "manage_materials", "view_reports"]`
     - `assignedBy`: `<SUPER_ADMIN_UID>`
     - `createdAt`: `<Server Timestamp>`
     - `updatedAt`: `<Server Timestamp>`

## 4. Trusted Server-Side Exam Grading (Cloud Functions)
Students are strictly blocked by `firestore.rules` from reading `examAnswerKeys` or writing `examResults` / `leaderboards`.
- **Automated Server Grading (Recommended):** Deploy `functions/index.js` (`gradeExamSubmission`):
  ```bash
  cd functions && npm install && cd ..
  firebase deploy --only functions
  ```
- **Admin Manual Grading Fallback:** Before Cloud Functions are deployed (or on Spark plan), authorized Admins (`manage_results`) can click **Grade & Publish** inside the Admin Panel -> Result Management, which securely grades pending submissions using `examAnswerKeys` and publishes `examResults` + `leaderboards`.

## 5. Building the Android App & Generating APK/AAB in Android Studio
1. Open this project folder in **Android Studio**.
2. Wait for Gradle Sync to complete.
3. Build Debug APK: **Build -> Build Bundle(s) / APK(s) -> Build APK(s)** (or `./gradlew :app:assembleDebug`).
4. Build Signed Release APK/AAB: **Build -> Generate Signed Bundle / APK...** and use your release keystore (and register the release SHA-1 & SHA-256 in Firebase Console!).
