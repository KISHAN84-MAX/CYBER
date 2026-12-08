# Cyber Safety and Digital Fraud Awareness App

A Kotlin & Jetpack Compose (Material 3) Android application for cybersecurity education, digital fraud prevention, interactive safety labs, assessments, and cybercrime incident tracking backed by Firebase Firestore & Google Sign-In.

## Architecture & Tech Stack
- **UI**: Jetpack Compose with Material 3 (`CyberSafetyTheme`, Dark Navy & Light Mode, `Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`)
- **Architecture**: MVVM (`MainViewModel` + `CyberRepository` + `CyberRoomDatabase` + `PreferencesManager`)
- **Navigation**: Jetpack Navigation Compose (`AppNavigation.kt`)
- **Backend**: Firebase Authentication (Google Sign-In via Jetpack Credential Manager) & Cloud Firestore (named database `R.string.firestore_database_id`)
- **Local Storage**: Room Database (`cached_tips`, `cached_guides`, `local_quiz_history`) & DataStore Preferences

## Implemented Modules
1. **Splash & Auth Portal**: Animated shield splash, Google Sign-In (User & Admin Portal tabs), 5-character unique username registration & validation, Remember Me, Google Account Recovery link.
2. **User Dashboard**: Awareness Score, Daily Tip, Live Cybercrime Alerts carousel, Learning Progress bar, Quiz completion counter, and all 15 module tiles.
3. **Cyber Safety**: 10 core topics with real-world examples and prevention checklists.
4. **Fake News Detector**: On-device linguistic & URL indicator analysis with confidence-limitation disclosure and trusted fact-checker links.
5. **Password Security Lab**: Strictly local on-device strength meter, entropy estimator, `SecureRandom` password generator, and attack/2FA education.
6. **Social Media Awareness**: Instagram, Facebook, WhatsApp, Social Engineering, Fake Profiles, Cyberbullying, Account Hacking, Privacy Settings, Online Harassment.
7. **Screen Time Control**: Android `UsageStatsManager` integration (with clear permission guidance) plus manual screen-time tracker & daily goal bar chart.
8. **Online Scam Awareness**: 12 fraud playbooks with Description, How it works, Warning signs, Real-world example, Prevention, and Victim action steps.
9. **UPI & Banking Safety**: UPI/GPay/PhonePe/Paytm/ATM/Card/QR/Collect-Request/Screen-Share safety, critical PIN/OTP warning, direct `1930` dialer, and `https://cybercrime.gov.in` link.
10. **Digital Footprint Checker**: Voluntary bio PII exposure analyzer with explicit local-only scope notice.
11. **Awareness Tips & Safety Guides**: 10 point-wise tips and full safety guide reader.
12. **Cybercrime Reporting**: Incident tracker generating `CYB-XXXXXX` reference IDs in Firestore with non-FIR disclaimer and strict no-OTP/PIN policy.
13. **Quiz & Assessment**: 55 cybersecurity questions across all modules with instant feedback, recommendations, and cloud/local history.
14. **Admin Command Console**: Role-verified via Firestore security rules (`isAdmin()`), supporting user directory, incident review/resolution, live alert publishing, tips/guides/question management, and one-tap seed sync.
15. **Settings & About**: Profile editor, Dark/Light mode, notification channel toggles (`POST_NOTIFICATIONS`), Privacy Policy, Terms & Conditions, and Logout.

## Firebase Configuration & Collections
- `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` configure the project and named Firestore database ID.
- **Collections** (documented in `firebase-blueprint.json` and secured in `firestore.rules`):
  - `users/{userId}`, `usernames/{username}`, `admins/{adminId}`
  - `awareness_tips/{tipId}`, `safety_guides/{guideId}`, `cyber_alerts/{alertId}`
  - `quiz_questions/{questionId}`, `quiz_results/{resultId}`, `incident_reports/{reportId}`
- **Optional Firebase Console Manual Setup**: If you wish to enable Firebase Cloud Messaging (remote push triggers) or Firebase Storage in an external Firebase Console, configure those products in the Firebase Console and add the corresponding SDKs.

## Testing Instructions
1. **Firestore Security Rules Emulator Tests**:
   ```bash
   FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
   ```
2. **Local Unit Tests**:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

## Building APKs
- **Debug APK**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
  Output: `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK** (requires `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` environment variables):
  ```bash
  ./gradlew :app:assembleRelease
  ```
  Output: `app/build/outputs/apk/release/app-release.apk`
