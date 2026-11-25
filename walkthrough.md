# Security Summary

Pre-publication security audit of the DogDate Android application (`com.example` / `com.aistudio.dogdating.rennes`) covering secrets management, authentication & role verification, Cloud Firestore access controls, logging & privacy, and external URL handling.

## Reviewed Files

- `.env.example`, `.gitignore`, `app/build.gradle.kts`, `app/proguard-rules.pro`
- `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/data_extraction_rules.xml`, `app/src/main/res/xml/backup_rules.xml`
- `firestore.rules`, `firestore.test.js`, `app/google-services.json`, `app/src/main/res/values/firebase_applet_config.xml`
- `app/src/main/java/com/example/data/FirestoreDogDatingRepository.kt`
- `app/src/main/java/com/example/ui/DogDatingViewModel.kt`
- `app/src/main/java/com/example/ui/screens/LoginScreen.kt`, `DiscoveryScreen.kt`, `MyProfileScreen.kt`, `DogMapAndCommunityScreen.kt`, `MatchesAndChatScreen.kt`, `MainActivity.kt`
- `app/src/main/java/com/example/ui/components/ProfileDetailDialog.kt`, `AiSupportChatDialog.kt`, `UserAdminMessagingDialog.kt`, `BetaFeedbackDialog.kt`, `OnboardingTutorialDialog.kt`, `MasterCertificationDialog.kt`, `AdminDashboardDialog.kt`
- `app/src/main/java/com/example/utils/BackgroundEmailHelper.kt`, `SocialMediaHelper.kt`, `GoogleAuthHelper.kt`, `AppCheckHelper.kt`, `GeminiService.kt`, `GoogleSheetsBetaHelper.kt`
- `app/src/main/java/com/example/model/DogDatingModels.kt`

## Issues Resolved

| Finding | Severity | File | Status | Resolution |
| --- | --- | --- | --- | --- |
| Unverified Email/Password or tampered local prefs could unlock client-side Supervisor UI | High | `LoginScreen.kt`, `DogDatingViewModel.kt`, `BackgroundEmailHelper.kt`, `FirestoreDogDatingRepository.kt`, `MainActivity.kt`, `DiscoveryScreen.kt`, `MyProfileScreen.kt`, `DogMapAndCommunityScreen.kt` | Resolved | Added `BackgroundEmailHelper.isAuthenticatedSupervisor()` requiring both `FirebaseAuth.currentUser?.isEmailVerified == true` and matching supervisor account before exposing admin UI or writing admin flags; unverified email logins are signed out immediately. |
| Arbitrary `reportCount` modification on `surveillance_profiles/{userId}` | Medium | `firestore.rules` | Resolved | Enforced `incoming().reportCount == 1` on non-admin `create` and `incoming().reportCount == existing().get('reportCount', 0) + 1` with `isUnderSurveillance == true` on non-admin `update`. |
| Personal supervisor Gmail address and raw surveillance reasons exposed in public UI | Medium | `ProfileDetailDialog.kt`, `AiSupportChatDialog.kt`, `UserAdminMessagingDialog.kt`, `BetaFeedbackDialog.kt`, `OnboardingTutorialDialog.kt`, `MasterCertificationDialog.kt`, `MatchesAndChatScreen.kt`, `MyProfileScreen.kt`, `MainActivity.kt`, `DogDatingViewModel.kt`, `BackgroundEmailHelper.kt`, `FirestoreDogDatingRepository.kt`, `DogDatingModels.kt` | Resolved | Masked raw user-submitted `surveillanceReason` from the public profile card banner and replaced public UI mentions/fallbacks of the personal admin Gmail with the official support address `dogdate@netc.fr`. |
| User identifiers logged to `Log.e` (retained in release builds) | Low | `FirestoreDogDatingRepository.kt` | Resolved | Removed `$userIdOrEmail` and `$userId` from `Log.e` error logs in certification and surveillance update paths. |
| Unvalidated `http://` and arbitrary host URLs accepted in social profile launcher | Low | `SocialMediaHelper.kt` | Resolved | Enforced `https://` scheme in `openUri`, restricted Facebook URLs to official Meta/Facebook hosts, and sanitized handle inputs. |

## Safeguards Verified

| Area | Mechanism | Status |
| --- | --- | --- |
| Credentials & SMTP | Zero Mailo SMTP passwords, zero hardcoded API keys, zero OAuth client secrets in source; `.env` and `debug.keystore` excluded in `.gitignore` | Verified |
| Google & AI Services | Gmail API & Google Sheets use per-session OAuth 2.0 user consent tokens; Gemini uses Firebase AI Logic protected by App Check (`PlayIntegrity` in release) | Verified |
| Release Build Hardening | `isMinifyEnabled = true`, `isShrinkResources = true`, `android:allowBackup="false"`, and ProGuard strips `Log.v/d/i` | Verified |
| Firestore Isolation | Private PII (`users`, `support_requests`, `conversations`, `moderation_reports`) gated by `request.auth.uid` / `email_verified == true`; default-deny rule at root | Verified |

## PoC Verification

1. **Supervisor Access Control (`LoginScreen.kt` + `DogDatingViewModel.kt` + `BackgroundEmailHelper.kt`)**:
   - *Before*: Entering the supervisor email during Email/Password sign-up/sign-in without verifying email or setting `prof_is_admin = true` in `SharedPreferences` unlocked Supervisor UI components in `MyProfileScreen` and `MainActivity` (though Firestore still rejected server writes).
   - *Verification Trace*: `LoginScreen.kt` checks `signInRes.user?.isEmailVerified == true` and calls `auth.signOut()` on failure; `BackgroundEmailHelper.isAuthenticatedSupervisor()` gates `DogDatingViewModel.isCurrentUserAdmin()`, `init`, `login()`, `createOrUpdateAccount()`, `checkExistingFirebaseSession()`, `MainActivity`, `DiscoveryScreen`, `MyProfileScreen`, and `FirestoreDogDatingRepository.saveUserProfile()`.
2. **Surveillance Counter & Reason Privacy (`firestore.rules` + `ProfileDetailDialog.kt`)**:
   - *Before*: Any authenticated user could set an arbitrary `reportCount` integer on `surveillance_profiles/{userId}`, and `ProfileDetailDialog` displayed the raw reporter-submitted `surveillanceReason` to every viewer.
   - *Verification Trace*: `firestore.rules` lines 229–245 strictly validate `incoming().reportCount == 1` on create and `existing().get('reportCount', 0) + 1` on update for non-admins; `ProfileDetailDialog.kt` line 288 renders a fixed generic notice (`"👁️ Profil sous surveillance (vérification en cours)"`), keeping detailed report text restricted to `AdminDashboardDialog`.
3. **External URL Validation (`SocialMediaHelper.kt`)**:
   - *Before*: `openFacebook` accepted any string starting with `http://` or `https://` and passed it to `ACTION_VIEW`.
   - *Verification Trace*: `openUri` rejects non-`https://` URIs and `openFacebook` validates the parsed host against `facebook.com`, `www.facebook.com`, `m.facebook.com`, `fb.com`, and `www.fb.com`, preventing arbitrary intent redirects.
4. **Build, Unit Tests & Firestore Rules Deployment**:
   - Verified via `compile_applet`, `:app:testDebugUnitTest --tests "com.example.ExampleUnitTest"`, `:app:assembleDebug`, and `deploy_firebase`.
